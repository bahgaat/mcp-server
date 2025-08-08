package com.example.mcp_server;

import com.example.mcp_server.model.Food;
import com.example.mcp_server.model.Meal;
import com.example.mcp_server.model.Oil;
import com.example.mcp_server.model.User;
import com.example.mcp_server.repository.FoodRepository;
import com.example.mcp_server.repository.MealRepository;
import com.example.mcp_server.repository.OilRepository;
import com.example.mcp_server.repository.UserRepository;
import com.example.mcp_server.tools.FoodTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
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
    private MealRepository mealRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OilRepository oilRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        // Clean up database before each test to ensure isolation
        mealRepository.deleteAll();
        foodRepository.deleteAll();
        userRepository.deleteAll();
        oilRepository.deleteAll();

        // Create a common user for tests
        testUser = createUser("TestUser", 2000);
    }

    @Test
    void shouldAddAndSaveFood() {
        // When
        String result = foodTools.addFood("Pasta Carbonara", 500, 60.5, 25.2, 15.8, "Olive Oil");

        // Then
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
    void shouldRecordEatenFood() {
        // Given
        Food pizza = createFood("Pizza", 800, 80, 30, 40, createOil("Olive Oil", true));

        // When
        String result = foodTools.eatFood(testUser.getId(), pizza.getName());

        // Then
        assertThat(result).isEqualTo("Enjoy your Pizza! It has been logged.");
        List<Meal> meals = mealRepository.findByUserAndDateBetween(testUser, LocalDate.now(), LocalDate.now());
        assertThat(meals).hasSize(1);
        assertThat(meals.get(0).getFood().getName()).isEqualTo("Pizza");
    }

    @Test
    void shouldGetFoodFrequencyForDayAndWeek() {
        // Given
        Food salad = createFood("Salad", 250, 20, 10, 5, createOil("Vinaigrette", true));
        // Log 2 salads today
        createMeal(testUser, salad, LocalDate.now());
        createMeal(testUser, salad, LocalDate.now());
        // Log 1 salad two days ago
        createMeal(testUser, salad, LocalDate.now().minusDays(2));

        // When
        long dailyFrequency = foodTools.getFoodFrequency(testUser.getId(), salad.getName(), "day");
        long weeklyFrequency = foodTools.getFoodFrequency(testUser.getId(), salad.getName(), "week");

        // Then
        assertThat(dailyFrequency).isEqualTo(2);
        assertThat(weeklyFrequency).isEqualTo(3);
    }

    @Test
    void shouldGetNutrientIntakeForWeek() {
        // Given
        Food chicken = createFood("Chicken Breast", 300, 10, 50, 5, createOil("Canola Oil", true));
        Food rice = createFood("White Rice", 200, 45, 5, 1, createOil("None", true));
        createMeal(testUser, chicken, LocalDate.now());
        createMeal(testUser, rice, LocalDate.now().minusDays(1));

        // When
        Map<String, Double> nutrientIntake = foodTools.getNutrientIntake(testUser.getId(), "week");

        // Then
        assertThat(nutrientIntake).isNotNull();
        assertThat(nutrientIntake.get("carbohydrates")).isEqualTo(10.0 + 45.0);
        assertThat(nutrientIntake.get("protein")).isEqualTo(50.0 + 5.0);
        assertThat(nutrientIntake.get("fat")).isEqualTo(5.0 + 1.0);
    }

    @Test
    void shouldGetHarmfulOilFrequency() {
        // Given
        Food friedChicken = createFood("Fried Chicken", 600, 30, 40, 35, createOil("Vegetable Oil", false)); // Unhealthy
        Food grilledChicken = createFood("Grilled Chicken", 350, 5, 60, 10, createOil("Olive Oil", true)); // Healthy
        createMeal(testUser, friedChicken, LocalDate.now());
        createMeal(testUser, friedChicken, LocalDate.now().minusDays(1));
        createMeal(testUser, grilledChicken, LocalDate.now());

        // When
        long harmfulOilCount = foodTools.getHarmfulOilFrequency(testUser.getId(), "week");

        // Then
        assertThat(harmfulOilCount).isEqualTo(2);
    }

    @Test
    void shouldGetDailyCalorieIntake() {
        // When
        int dailyAllowance = foodTools.getDailyCalorieIntake(testUser.getId());

        // Then
        assertThat(dailyAllowance).isEqualTo(2000);
    }

    @Test
    void shouldGetRemainingCalories() {
        // Given
        User userWithAllowance = createUser("CalorieCounter", 2500);
        Food burger = createFood("Burger", 700, 50, 40, 30, createOil("Seed Oil", false));
        Food fries = createFood("Fries", 400, 60, 5, 20, createOil("Seed Oil", false));
        createMeal(userWithAllowance, burger, LocalDate.now());
        createMeal(userWithAllowance, fries, LocalDate.now());

        // When
        int remainingCalories = foodTools.getRemainingCalories(userWithAllowance.getId());

        // Then
        int expectedRemaining = 2500 - (700 + 400);
        assertThat(remainingCalories).isEqualTo(expectedRemaining);
    }

    @Test
    void shouldCreateUser() {
        // When
        String result = foodTools.createUser("Alice", 70.0, 1800);

        // Then
        assertThat(result).contains("User 'Alice' was created with id=");

        List<User> users = userRepository.findAll();
        Optional<User> maybeAlice = users.stream()
                .filter(u -> "Alice".equals(u.getName()))
                .findFirst();

        assertThat(maybeAlice).isPresent();
        assertThat(maybeAlice.get().getWeight()).isEqualTo(70.0);
        assertThat(maybeAlice.get().getCalories()).isEqualTo(1800);
    }

    // --- Helper Methods ---

    private User createUser(String name, int calories) {
        User user = new User();
        user.setName(name);
        user.setCalories(calories);
        return userRepository.save(user);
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

    private Meal createMeal(User user, Food food, LocalDate date) {
        Meal meal = new Meal();
        meal.setUser(user);
        meal.setFood(food);
        meal.setDate(date);
        return mealRepository.save(meal);
    }
}