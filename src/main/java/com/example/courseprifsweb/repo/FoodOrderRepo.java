package com.example.courseprifsweb.repo;

import com.example.courseprifsweb.model.FoodOrder;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FoodOrderRepo extends JpaRepository<FoodOrder, Integer> {


    @Modifying
    @Query("UPDATE FoodOrder f SET f.status = 'ARCHIVED' WHERE f.id = :id")
    int archiveOrder(@Param("id") int id);


    List<FoodOrder> findByBuyer_IdAndStatusNot(Integer buyerId, String status);

    List<FoodOrder> getFoodOrdersByBuyer_Id(Integer id);
    List<FoodOrder> getFoodOrdersByDriver_Id(Integer id);
    List<FoodOrder> findByStatus(String status);
}
