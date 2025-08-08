package com.example.mcp_server.tools;

import com.example.mcp_server.model.Food;
import com.example.mcp_server.model.Meal;
import com.example.mcp_server.model.Oil;
import com.example.mcp_server.model.User;
import com.example.mcp_server.repository.FoodRepository;
import com.example.mcp_server.repository.MealRepository;
import com.example.mcp_server.repository.OilRepository;
import com.example.mcp_server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FoodTools {

    private final FoodRepository foodRepository;
    private final MealRepository mealRepository;
    private final UserRepository userRepository;
    private final OilRepository oilRepository;

    @Tool(description = "Create a new user with the provided name, weight, and daily calorie allowance.")
    public String createUser(
            @ToolParam(description = "The user's display name") String name,
            @ToolParam(description = "The user's weight in kilograms") double weight,
            @ToolParam(description = "The user's daily calorie allowance") int calories) {
        User user = new User();
        user.setName(name);
        user.setWeight(weight);
        user.setCalories(calories);
        User saved = userRepository.save(user);
        return "User '" + saved.getName() + "' was created with id=" + saved.getId() + ".";
    }

    @Tool(description = "Add a new food item to the database. Use this when a user wants to add a food they have created.")
    public String addFood(
            @ToolParam(description = "The name of the food, e.g., 'Chicken Salad'") String name,
            @ToolParam(description = "The number of calories in the food") int calories,
            @ToolParam(description = "The amount of carbohydrates in grams") double carbs,
            @ToolParam(description = "The amount of protein in grams") double protein,
            @ToolParam(description = "The amount of fat in grams") double fat,
            @ToolParam(description = "The name of the oil used, e.g., 'Olive Oil'") String oilName) {

        Oil oil = oilRepository.findById(oilName)
                .orElseGet(() -> {
                    Oil newOil = new Oil();
                    newOil.setName(oilName);
                    newOil.setHealthy(true); // Default to healthy, can be adjusted
                  //  newOil.setFatType("Unsaturated");
                    return oilRepository.save(newOil);
                });

        Food food = new Food();
        food.setName(name);
        food.setCalories(calories);
        food.setCarbs(carbs);
        food.setProtein(protein);
        food.setFat(fat);
        food.setOil(oil);
        foodRepository.save(food);
        return "Food '" + name + "' was added successfully.";
    }

    @Tool(description = "Record that a user has eaten a specific food. This logs a meal.")
    public String eatFood(
            @ToolParam(description = "The ID of the user who is eating") Long userId,
            @ToolParam(description = "The name of the food being eaten") String foodName) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Food food = foodRepository.findById(foodName).orElseThrow(() -> new IllegalArgumentException("Food not found"));

        Meal meal = new Meal();
        meal.setUser(user);
        meal.setFood(food);
        meal.setDate(LocalDate.now());
        mealRepository.save(meal);
        return "Enjoy your " + foodName + "! It has been logged.";
    }

    @Tool(description = "Find out how many times a user ate a specific food in a given period ('day' or 'week').")
    public long getFoodFrequency(
            @ToolParam(description = "The ID of the user") Long userId,
            @ToolParam(description = "The name of the food to count") String foodName,
            @ToolParam(description = "The time period, either 'day' or 'week'") String period) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        LocalDate end = LocalDate.now();
        LocalDate start = "week".equalsIgnoreCase(period) ? end.with(DayOfWeek.MONDAY) : end;

        return mealRepository.countByUserAndFoodNameAndDateBetween(user, foodName, start, end);
    }

    @Tool(description = "Get the total grams of carbs, protein, and fat a user has consumed in a given period ('day' or 'week').")
    public Map<String, Double> getNutrientIntake(
            @ToolParam(description = "The ID of the user") Long userId,
            @ToolParam(description = "The time period, either 'day' or 'week'") String period) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        LocalDate end = LocalDate.now();
        LocalDate start = "week".equalsIgnoreCase(period) ? end.with(DayOfWeek.MONDAY) : end;

        List<Meal> meals = mealRepository.findByUserAndDateBetween(user, start, end);
        double totalCarbs = meals.stream().mapToDouble(meal -> meal.getFood().getCarbs()).sum();
        double totalProtein = meals.stream().mapToDouble(meal -> meal.getFood().getProtein()).sum();
        double totalFat = meals.stream().mapToDouble(meal -> meal.getFood().getFat()).sum();

        return Map.of("carbohydrates", totalCarbs, "protein", totalProtein, "fat", totalFat);
    }

    @Tool(description = "Find out how many times a user has consumed food with unhealthy oil in a given period ('day' or 'week').")
    public long getHarmfulOilFrequency(
            @ToolParam(description = "The ID of the user") Long userId,
            @ToolParam(description = "The time period, either 'day' or 'week'") String period) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        LocalDate end = LocalDate.now();
        LocalDate start = "week".equalsIgnoreCase(period) ? end.with(DayOfWeek.MONDAY) : end;

        return mealRepository.countHarmfulOilMeals(user, start, end);
    }

    @Tool(description = "Find out the total daily calorie intake allowance for a user.")
    public int getDailyCalorieIntake(
            @ToolParam(description = "The ID of the user") Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return user.getCalories();
    }

    @Tool(description = "Find out how many calories a user has left to consume today.")
    public int getRemainingCalories(
            @ToolParam(description = "The ID of the user") Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        LocalDate today = LocalDate.now();
        List<Meal> mealsToday = mealRepository.findByUserAndDateBetween(user, today, today);
        int caloriesConsumed = mealsToday.stream().mapToInt(meal -> meal.getFood().getCalories()).sum();
        return user.getCalories() - caloriesConsumed;
    }
}
