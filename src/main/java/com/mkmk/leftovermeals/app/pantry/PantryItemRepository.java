package com.mkmk.leftovermeals.app.pantry;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;
import java.util.Objects;

@Repository
public class PantryItemRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public PantryItemRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<PantryItem> pantryItemRowMapper = (rs, rowNum) -> {
        PantryItem item = new PantryItem();
        item.setId(rs.getInt("id"));
        item.setUserId(rs.getInt("user_id"));
        item.setIngredientId(rs.getInt("ingredient_id"));
        item.setAmount(rs.getDouble("amount"));
        item.setUnit(rs.getString("unit"));
        Date expDate = rs.getDate("expiration_date");
        if (expDate != null) {
            item.setExpirationDate(expDate.toLocalDate());
        }
        try {
            item.setIngredientName(rs.getString("ingredient_name"));
        } catch (Exception ignored) {
        }
        return item;
    };

    public List<PantryItem> findByUserId(Integer userId) {
        String sql = "SELECT pi.*, i.name AS ingredient_name FROM pantry_items pi " +
                     "JOIN ingredients i ON pi.ingredient_id = i.id " +
                     "WHERE pi.user_id = :userId";
        MapSqlParameterSource params = new MapSqlParameterSource("userId", userId);
        return jdbcTemplate.query(sql, params, pantryItemRowMapper);
    }

    public PantryItem save(PantryItem item) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", item.getUserId())
                .addValue("ingredientId", item.getIngredientId())
                .addValue("amount", item.getAmount())
                .addValue("unit", item.getUnit())
                .addValue("expirationDate", item.getExpirationDate() != null ? Date.valueOf(item.getExpirationDate()) : null);

        if (item.getId() == null) {
            String sql = "INSERT INTO pantry_items (user_id, ingredient_id, amount, unit, expiration_date) " +
                         "VALUES (:userId, :ingredientId, :amount, :unit, :expirationDate)";
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(sql, params, keyHolder, new String[]{"id"});
            item.setId(Objects.requireNonNull(keyHolder.getKey()).intValue());
        } else {
            String sql = "UPDATE pantry_items SET user_id = :userId, ingredient_id = :ingredientId, " +
                         "amount = :amount, unit = :unit, expiration_date = :expirationDate " +
                         "WHERE id = :id";
            params.addValue("id", item.getId());
            jdbcTemplate.update(sql, params);
        }
        return item;
    }

    public void deleteById(Integer id) {
        String sql = "DELETE FROM pantry_items WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource("id", id);
        jdbcTemplate.update(sql, params);
    }
}
