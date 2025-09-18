package com.progect.ordering.food_ordering.repos;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.progect.ordering.food_ordering.models.Cart;
import com.progect.ordering.food_ordering.models.Food;
import com.progect.ordering.food_ordering.models.User;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    public List<Cart> findByUserId(Long userId);
    public Optional<Cart> findByUserAndFood(User user, Food food);
}
