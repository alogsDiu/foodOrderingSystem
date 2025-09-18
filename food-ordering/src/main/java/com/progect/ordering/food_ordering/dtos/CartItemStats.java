package com.progect.ordering.food_ordering.dtos;

import lombok.Data;

@Data
public class CartItemStats {
    
    // The unique ID of the food item, used for API calls
    private Long foodId;

    // The name of the food item, displayed in the cart
    private String foodName;

    // The quantity of this item in the cart
    private Integer quantity;

    // The cost of a single food item
    private Double cost;
    
}