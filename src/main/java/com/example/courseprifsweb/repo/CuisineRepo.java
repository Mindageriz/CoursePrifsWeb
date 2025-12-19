package com.example.courseprifsweb.repo;

import com.example.courseprifsweb.model.Cuisine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CuisineRepo extends JpaRepository<Cuisine, Integer> {
    List<Cuisine> getCuisineByRestaurantId(Integer id);
}
