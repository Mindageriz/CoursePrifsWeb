package com.example.courseprifsweb.repo;

import com.example.courseprifsweb.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantRepo extends JpaRepository<Restaurant, Integer> {

}
