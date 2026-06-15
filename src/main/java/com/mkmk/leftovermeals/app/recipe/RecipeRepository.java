package com.mkmk.leftovermeals.app.recipe;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class RecipeRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public RecipeRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Recipe> recipeRowMapper = (rs, rowNum) -> new Recipe(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getString("instructions"),
            rs.getInt("prep_time_seconds"),
            rs.getInt("cook_time_seconds"),
            rs.getInt("servings"),
            rs.getString("category"),
            new ArrayList<>(),
            null
    );

    private final RowMapper<RecipeIngredient> recipeIngredientRowMapper = (rs, rowNum) -> {
        RecipeIngredient ri = new RecipeIngredient();
        ri.setId(rs.getInt("id"));
        ri.setRecipeId(rs.getInt("recipe_id"));
        ri.setIngredientId(rs.getInt("ingredient_id"));
        ri.setAmount(rs.getDouble("amount"));
        ri.setUnit(rs.getString("unit"));
        ri.setOptional(rs.getBoolean("optional"));
        try {
            ri.setIngredientName(rs.getString("ingredient_name"));
        } catch (Exception ignored) {
        }
        try {
            ri.setIngredientCategory(rs.getString("ingredient_category"));
        } catch (Exception ignored) {
        }
        return ri;
    };

    public List<Recipe> findAll() {
        String sql = "SELECT * FROM recipes";
        List<Recipe> recipes = jdbcTemplate.query(sql, recipeRowMapper);
        populateIngredients(recipes);
        return recipes;
    }

    public Optional<Recipe> findById(Integer id) {
        String sql = "SELECT * FROM recipes WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource("id", id);
        try {
            Recipe recipe = jdbcTemplate.queryForObject(sql, params, recipeRowMapper);
            if (recipe != null) {
                recipe.setIngredients(findIngredientsByRecipeId(id));
            }
            return Optional.ofNullable(recipe);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public List<RecipeIngredient> findIngredientsByRecipeId(Integer recipeId) {
        String sql = "SELECT ri.*, i.name AS ingredient_name, i.category AS ingredient_category FROM recipe_ingredients ri " +
                     "JOIN ingredients i ON ri.ingredient_id = i.id " +
                     "WHERE ri.recipe_id = :recipeId";
        MapSqlParameterSource params = new MapSqlParameterSource("recipeId", recipeId);
        return jdbcTemplate.query(sql, params, recipeIngredientRowMapper);
    }

    private void populateIngredients(List<Recipe> recipes) {
        if (recipes == null || recipes.isEmpty()) {
            return;
        }
        List<Integer> recipeIds = recipes.stream().map(Recipe::getId).collect(Collectors.toList());
        String sql = "SELECT ri.*, i.name AS ingredient_name, i.category AS ingredient_category FROM recipe_ingredients ri " +
                     "JOIN ingredients i ON ri.ingredient_id = i.id " +
                     "WHERE ri.recipe_id IN (:recipeIds)";
        MapSqlParameterSource params = new MapSqlParameterSource("recipeIds", recipeIds);
        List<RecipeIngredient> allIngredients = jdbcTemplate.query(sql, params, recipeIngredientRowMapper);

        Map<Integer, List<RecipeIngredient>> ingredientsByRecipeId = allIngredients.stream()
                .collect(Collectors.groupingBy(RecipeIngredient::getRecipeId));

        for (Recipe r : recipes) {
            r.setIngredients(ingredientsByRecipeId.getOrDefault(r.getId(), new ArrayList<>()));
        }
    }

    public List<Recipe> findByCategory(String category) {
        String sql = "SELECT * FROM recipes WHERE category = :category";
        MapSqlParameterSource params = new MapSqlParameterSource("category", category);
        List<Recipe> recipes = jdbcTemplate.query(sql, params, recipeRowMapper);
        populateIngredients(recipes);
        return recipes;
    }

    public List<Recipe> findByTitleContainingIgnoreCase(String search) {
        String sql = "SELECT * FROM recipes WHERE title ILIKE :search";
        MapSqlParameterSource params = new MapSqlParameterSource("search", "%" + search + "%");
        List<Recipe> recipes = jdbcTemplate.query(sql, params, recipeRowMapper);
        populateIngredients(recipes);
        return recipes;
    }

    public List<Recipe> findByCategoryAndTitleContainingIgnoreCase(String category, String search) {
        String sql = "SELECT * FROM recipes WHERE category = :category AND title ILIKE :search";
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("category", category);
        params.addValue("search", "%" + search + "%");
        List<Recipe> recipes = jdbcTemplate.query(sql, params, recipeRowMapper);
        populateIngredients(recipes);
        return recipes;
    }

    public Recipe save(Recipe recipe) {
        if (recipe.getId() == null) {
            String sql = "INSERT INTO recipes (title, description, instructions, category, prep_time_seconds, cook_time_seconds, servings) " +
                         "VALUES (:title, :description, :instructions, :category, :prepTimeSeconds, :cookTimeSeconds, :servings) " +
                         "RETURNING id";
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("title", recipe.getTitle())
                    .addValue("description", recipe.getDescription())
                    .addValue("instructions", recipe.getInstructions())
                    .addValue("category", recipe.getCategory())
                    .addValue("prepTimeSeconds", recipe.getPrepTimeSeconds())
                    .addValue("cookTimeSeconds", recipe.getCookTimeSeconds())
                    .addValue("servings", recipe.getServings());
            Integer id = jdbcTemplate.queryForObject(sql, params, Integer.class);
            recipe.setId(id);
            return recipe;
        } else {
            String sql = "UPDATE recipes SET title = :title, description = :description, instructions = :instructions, " +
                         "category = :category, prep_time_seconds = :prepTimeSeconds, cook_time_seconds = :cookTimeSeconds, " +
                         "servings = :servings WHERE id = :id";
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("title", recipe.getTitle())
                    .addValue("description", recipe.getDescription())
                    .addValue("instructions", recipe.getInstructions())
                    .addValue("category", recipe.getCategory())
                    .addValue("prepTimeSeconds", recipe.getPrepTimeSeconds())
                    .addValue("cookTimeSeconds", recipe.getCookTimeSeconds())
                    .addValue("servings", recipe.getServings())
                    .addValue("id", recipe.getId());
            jdbcTemplate.update(sql, params);
            return recipe;
        }
    }

    public void deleteById(Integer id) {
        String sql = "DELETE FROM recipes WHERE id = :id";
        jdbcTemplate.update(sql, new MapSqlParameterSource("id", id));
    }

    public RecipeIngredient saveIngredient(RecipeIngredient ri) {
        if (ri.getId() == null) {
            String sql = "INSERT INTO recipe_ingredients (recipe_id, ingredient_id, amount, unit, optional) " +
                         "VALUES (:recipeId, :ingredientId, :amount, :unit, :optional) RETURNING id";
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("recipeId", ri.getRecipeId())
                    .addValue("ingredientId", ri.getIngredientId())
                    .addValue("amount", ri.getAmount())
                    .addValue("unit", ri.getUnit())
                    .addValue("optional", ri.getOptional());
            Integer id = jdbcTemplate.queryForObject(sql, params, Integer.class);
            ri.setId(id);
            return ri;
        } else {
            String sql = "UPDATE recipe_ingredients SET amount = :amount, unit = :unit, optional = :optional " +
                         "WHERE id = :id AND recipe_id = :recipeId";
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("amount", ri.getAmount())
                    .addValue("unit", ri.getUnit())
                    .addValue("optional", ri.getOptional())
                    .addValue("id", ri.getId())
                    .addValue("recipeId", ri.getRecipeId());
            jdbcTemplate.update(sql, params);
            return ri;
        }
    }

    public void deleteIngredient(Integer id, Integer recipeId) {
        String sql = "DELETE FROM recipe_ingredients WHERE id = :id AND recipe_id = :recipeId";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("recipeId", recipeId);
        jdbcTemplate.update(sql, params);
    }
}
