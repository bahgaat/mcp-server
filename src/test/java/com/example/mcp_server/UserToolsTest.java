package com.example.mcp_server;

import com.example.mcp_server.model.Food;
import com.example.mcp_server.model.Meal;
import com.example.mcp_server.model.Oil;
import com.example.mcp_server.model.User;
import com.example.mcp_server.repository.FoodRepository;
import com.example.mcp_server.repository.MealRepository;
import com.example.mcp_server.repository.OilRepository;
import com.example.mcp_server.repository.UserRepository;
import com.example.mcp_server.tools.UserTools;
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
class UserToolsTest {

    @Autowired
    private UserTools userTools;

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
        mealRepository.deleteAll();
        foodRepository.deleteAll();
        userRepository.deleteAll();
        oilRepository.deleteAll();

        testUser = createUser("TestUser", 2000);
    }

    @Test
    void shouldCreateUser() {
        String result = userTools.createUser("Alice", 70.0, 1800);
        assertThat(result).contains("User 'Alice' was created with id=");

        List<User> users = userRepository.findAll();
        Optional<User> maybeAlice = users.stream()
                .filter(u -> "Alice".equals(u.getName()))
                .findFirst();

        assertThat(maybeAlice).isPresent();
        assertThat(maybeAlice.get().getWeight()).isEqualTo(70.0);
        assertThat(maybeAlice.get().getCalories()).isEqualTo(1800);
    }

    @Test
    void shouldRecordEatenFood() {
        Food pizza = createFood("Pizza", 800, 80, 30, 40, createOil("Olive Oil", true));

        String result = userTools.eatFood(testUser.getId(), pizza.getName());

        assertThat(result).isEqualTo("Enjoy your Pizza! It has been logged.");
        List<Meal> meals = mealRepository.findByUserAndDateBetween(testUser, LocalDate.now(), LocalDate.now());
        assertThat(meals).hasSize(1);
        assertThat(meals.get(0).getFood().getName()).isEqualTo("Pizza");
    }

    @Test
    void shouldGetFoodFrequencyForDayAndWeek() {
        Food salad = createFood("Salad", 250, 20, 10, 5, createOil("Vinaigrette", true));
        createMeal(testUser, salad, LocalDate.now());
        createMeal(testUser, salad, LocalDate.now());
        createMeal(testUser, salad, LocalDate.now().minusDays(2));

        long dailyFrequency = userTools.getFoodFrequency(testUser.getId(), salad.getName(), "day");
        long weeklyFrequency = userTools.getFoodFrequency(testUser.getId(), salad.getName(), "week");

        assertThat(dailyFrequency).isEqualTo(2);
        assertThat(weeklyFrequency).isEqualTo(3);
    }

    @Test
    void shouldGetNutrientIntakeForWeek() {
        Food chicken = createFood("Chicken Breast", 300, 10, 50, 5, createOil("Canola Oil", true));
        Food rice = createFood("White Rice", 200, 45, 5, 1, createOil("None", true));
        createMeal(testUser, chicken, LocalDate.now());
        createMeal(testUser, rice, LocalDate.now().minusDays(1));

        Map<String, Double> nutrientIntake = userTools.getNutrientIntake(testUser.getId(), "week");

        assertThat(nutrientIntake).isNotNull();
        assertThat(nutrientIntake.get("carbohydrates")).isEqualTo(10.0 + 45.0);
        assertThat(nutrientIntake.get("protein")).isEqualTo(50.0 + 5.0);
        assertThat(nutrientIntake.get("fat")).isEqualTo(5.0 + 1.0);
    }

    @Test
    void shouldGetHarmfulOilFrequency() {
        Food friedChicken = createFood("Fried Chicken", 600, 30, 40, 35, createOil("Vegetable Oil", false));
        Food grilledChicken = createFood("Grilled Chicken", 350, 5, 60, 10, createOil("Olive Oil", true));
        createMeal(testUser, friedChicken, LocalDate.now());
        createMeal(testUser, friedChicken, LocalDate.now().minusDays(1));
        createMeal(testUser, grilledChicken, LocalDate.now());

        long harmfulOilCount = userTools.getHarmfulOilFrequency(testUser.getId(), "week");
        assertThat(harmfulOilCount).isEqualTo(2);
    }

    @Test
    void shouldGetDailyCalorieIntake() {
        int dailyAllowance = userTools.getDailyCalorieIntake(testUser.getId());
        assertThat(dailyAllowance).isEqualTo(2000);
    }

    @Test
    void shouldGetRemainingCalories() {
        User userWithAllowance = createUser("CalorieCounter", 2500);
        Food burger = createFood("Burger", 700, 50, 40, 30, createOil("Seed Oil", false));
        Food fries = createFood("Fries", 400, 60, 5, 20, createOil("Seed Oil", false));
        createMeal(userWithAllowance, burger, LocalDate.now());
        createMeal(userWithAllowance, fries, LocalDate.now());

        int remainingCalories = userTools.getRemainingCalories(userWithAllowance.getId());

        int expectedRemaining = 2500 - (700 + 400);
        assertThat(remainingCalories).isEqualTo(expectedRemaining);
    }



    // --- Helpers ---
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


