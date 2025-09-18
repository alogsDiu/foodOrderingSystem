package com.progect.ordering.food_ordering.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.progect.ordering.food_ordering.models.Food;

@Repository
public interface FoodRepository extends JpaRepository<Food, Long> {
    List<Food> findByServed(boolean served);
}
