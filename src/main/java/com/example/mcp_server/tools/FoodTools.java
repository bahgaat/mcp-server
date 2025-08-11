package com.example.mcp_server.tools;

import com.example.mcp_server.model.Food;
import com.example.mcp_server.model.Oil;
import com.example.mcp_server.repository.FoodRepository;
import com.example.mcp_server.repository.OilRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class FoodTools {

    private final FoodRepository foodRepository;
    private final OilRepository oilRepository;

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


    @Tool(description = "Find how many calories are in a specific food.")
    public int getFoodCalories(
            @ToolParam(description = "The name of the food") String foodName) {
        Food food = foodRepository.findById(foodName)
                .orElseThrow(() -> new IllegalArgumentException("Food not found"));
        return food.getCalories();
    }

    @Tool(description = "Find which oil is used in a specific food.")
    public String getFoodOil(
            @ToolParam(description = "The name of the food") String foodName) {
        Food food = foodRepository.findById(foodName)
                .orElseThrow(() -> new IllegalArgumentException("Food not found"));
        Oil oil = food.getOil();
        return oil != null ? oil.getName() : null;
    }

    @Tool(description = "Get the grams of carbs, protein, and fat for a specific food.")
    public Map<String, Double> getFoodMacros(
            @ToolParam(description = "The name of the food") String foodName) {
        Food food = foodRepository.findById(foodName)
                .orElseThrow(() -> new IllegalArgumentException("Food not found"));
        return Map.of(
                "carbohydrates", food.getCarbs(),
                "protein", food.getProtein(),
                "fat", food.getFat()
        );
    }
}
