package com.progect.ordering.food_ordering.dtos;

import lombok.Data;

/**
 * Data Transfer Object for handling cart-related requests.
 * It encapsulates the unique food ID sent from the client.
 */
@Data
public class CartRequest {
    private Long foodId;
}