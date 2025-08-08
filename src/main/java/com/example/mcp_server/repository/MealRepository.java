package com.example.mcp_server.repository;

import com.example.mcp_server.model.Meal;
import com.example.mcp_server.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MealRepository extends JpaRepository<Meal, Long> {

    long countByUserAndFoodNameAndDateBetween(User user, String foodName, LocalDate start, LocalDate end);

    List<Meal> findByUserAndDateBetween(User user, LocalDate start, LocalDate end);

    @Query("SELECT COUNT(m) FROM Meal m WHERE m.user = :user AND m.food.oil.isHealthy = false AND m.date BETWEEN :start AND :end")
    long countHarmfulOilMeals(@Param("user") User user, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
