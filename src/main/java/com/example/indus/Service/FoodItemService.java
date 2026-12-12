
package com.example.indus.Service;

import com.example.indus.Entity.FoodItem;
import com.example.indus.Repository.FoodItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FoodItemService {

    private final FoodItemRepository foodItemRepository;

    public FoodItemService(FoodItemRepository foodItemRepository) {
        this.foodItemRepository = foodItemRepository;
    }

    // 1. Get all food items
    public List<FoodItem> getAllFoodItems() {
        return foodItemRepository.findAll();
    }

    // 2. Get food item by ID
    public FoodItem getFoodItemById(Long id) {
        return foodItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food item not found with ID: " + id));
    }

    // 3. Add a new food item
    public FoodItem addFoodItem(FoodItem foodItem) {
        return foodItemRepository.save(foodItem);
    }

    // 4. Update an existing food item
    public FoodItem updateFoodItem(Long id, FoodItem foodItemDetails) {

        FoodItem existingFoodItem = getFoodItemById(id);

        existingFoodItem.setName(foodItemDetails.getName());
        existingFoodItem.setDescription(foodItemDetails.getDescription());
        existingFoodItem.setPrice(foodItemDetails.getPrice());
        existingFoodItem.setImage(foodItemDetails.getImage());
        existingFoodItem.setCategory(foodItemDetails.getCategory());
        existingFoodItem.setAvailable(foodItemDetails.getAvailable());

        return foodItemRepository.save(existingFoodItem);
    }

    // 5. Delete a food item
    public void deleteFoodItem(Long id) {

        FoodItem existingFoodItem = getFoodItemById(id);

        foodItemRepository.delete(existingFoodItem);
    }
}
