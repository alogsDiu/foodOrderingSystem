package com.progect.ordering.food_ordering.repos;

import org.springframework.stereotype.Repository;

import com.progect.ordering.food_ordering.models.ProcessingRequest;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface ProcessingRequestRepository extends JpaRepository<ProcessingRequest, Long> {
    
}
