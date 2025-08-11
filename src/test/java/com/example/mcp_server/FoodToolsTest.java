package com.example.mcp_server;

import com.example.mcp_server.model.Food;
import com.example.mcp_server.model.Oil;
import com.example.mcp_server.repository.FoodRepository;
import com.example.mcp_server.repository.OilRepository;
import com.example.mcp_server.tools.FoodTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class FoodToolsTest {

    @Autowired
    private FoodTools foodTools;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private OilRepository oilRepository;

    @BeforeEach
    void setUp() {
        foodRepository.deleteAll();
        oilRepository.deleteAll();
    }

    @Test
    void shouldAddAndSaveFood() {
        String result = foodTools.addFood("Pasta Carbonara", 500, 60.5, 25.2, 15.8, "Olive Oil");

        assertThat(result).isEqualTo("Food 'Pasta Carbonara' was added successfully.");

        Optional<Food> foundFood = foodRepository.findById("Pasta Carbonara");
        assertThat(foundFood).isPresent();
        assertThat(foundFood.get().getCalories()).isEqualTo(500);
        assertThat(foundFood.get().getProtein()).isEqualTo(25.2);

        Optional<Oil> foundOil = oilRepository.findById("Olive Oil");
        assertThat(foundOil).isPresent();
        assertThat(foundOil.get().isHealthy()).isTrue();
    }

    @Test
    void shouldGetFoodCalories() {
        createFood("Omelette", 300, 2, 18, 22, createOil("Butter", false));
        int calories = foodTools.getFoodCalories("Omelette");
        assertThat(calories).isEqualTo(300);
    }

    @Test
    void shouldGetFoodOil() {
        createFood("Salad", 150, 10, 5, 8, createOil("Olive Oil", true));
        String oilName = foodTools.getFoodOil("Salad");
        assertThat(oilName).isEqualTo("Olive Oil");
    }

    @Test
    void shouldGetFoodMacros() {
        createFood("Chicken Breast", 220, 0, 45, 5, createOil("None", true));
        Map<String, Double> macros = foodTools.getFoodMacros("Chicken Breast");
        assertThat(macros.get("carbohydrates")).isEqualTo(0.0);
        assertThat(macros.get("protein")).isEqualTo(45.0);
        assertThat(macros.get("fat")).isEqualTo(5.0);
    }

    private Oil createOil(String name, boolean isHealthy) {
        Oil oil = new Oil();
        oil.setName(name);
        oil.setHealthy(isHealthy);
        oil.setFatType(isHealthy ? "Natural" : "Not-natural");
        return oilRepository.save(oil);
    }

    private Food createFood(String name, int calories, double carbs, double protein, double fat, Oil oil) {
        Food food = new Food();
        food.setName(name);
        food.setCalories(calories);
        food.setCarbs(carbs);
        food.setProtein(protein);
        food.setFat(fat);
        food.setOil(oil);
        return foodRepository.save(food);
    }
}


