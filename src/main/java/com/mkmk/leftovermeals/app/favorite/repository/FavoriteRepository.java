package com.mkmk.leftovermeals.app.favorite.repository;

import com.mkmk.leftovermeals.app.favorite.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Integer> {
    List<Favorite> findByUserIdOrderByAddedAtDesc(Integer userId);

    boolean existsByUserIdAndRecipeId(Integer userId, Integer recipeId);

    void deleteByUserIdAndRecipeId(Integer userId, Integer recipeId);

    @Query("SELECT f.recipeId FROM Favorite f WHERE f.userId = :userId ORDER BY f.addedAt DESC")
    List<Integer> findFavoriteRecipeIdsByUserId(@Param("userId") Integer userId);
}
