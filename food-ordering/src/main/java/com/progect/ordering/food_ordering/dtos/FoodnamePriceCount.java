package com.progect.ordering.food_ordering.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class FoodnamePriceCount {
    private String foodName; 
    private double price;
    private int count;
}
