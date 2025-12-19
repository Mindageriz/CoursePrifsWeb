package com.example.courseprifsweb.controllers;

import com.example.courseprifsweb.dto.DriverOrderDTO;
import com.example.courseprifsweb.model.ChatRoom;
import com.example.courseprifsweb.model.Cuisine;
import com.example.courseprifsweb.model.FoodOrder;
import com.example.courseprifsweb.repo.*;
import com.google.gson.Gson;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@RestController
public class OrderController {
    @Autowired
    private FoodOrderRepo foodOrderRepo;
    @Autowired
    private CuisineRepo cuisineRepo;

    @Autowired
    private BasicUserRepo basicUserRepo;
    @Autowired
    private RestaurantRepo restaurantRepo;
    @Autowired
    private DriverRepo driverRepo;




    //CREATE
@PostMapping(value = "insertFoodOrder")
public @ResponseBody FoodOrder insertFoodOrder(@RequestBody FoodOrder order) {
    if (order.getBuyer() != null && order.getBuyer().getId() > 0) {
        int buyerId = order.getBuyer().getId();
        order.setBuyer(basicUserRepo.getReferenceById(buyerId));
    }
    if (order.getRestaurant() != null && order.getRestaurant().getId() > 0) {
        int restId = order.getRestaurant().getId();
        order.setRestaurant(restaurantRepo.getReferenceById(restId));
    }
    if (order.getCuisineList() != null && !order.getCuisineList().isEmpty()) {
        List<Cuisine> managed = new ArrayList<>();
        for (Cuisine c : order.getCuisineList()) {
            if (c != null && c.getId() > 0) {
                managed.add(cuisineRepo.getReferenceById(c.getId()));
            }
        }
        order.setCuisineList(managed);
    }
    if (order.getStatus() == null || order.getStatus().isEmpty()) {
        order.setStatus("CREATED");
    }
    return foodOrderRepo.save(order);
}

    //READ
    @GetMapping(value = "/allFoodOrders")
    public @ResponseBody Iterable<FoodOrder> getAllFoodOrders() {
        return foodOrderRepo.findAll();
    }
    @GetMapping("/foodOrdersByBuyer/{buyerId}")
    public @ResponseBody List<FoodOrder> getFoodOrdersByBuyer(@PathVariable int buyerId) {
        return foodOrderRepo.findByBuyer_IdAndStatusNot(buyerId, "ARCHIVED");
    }

    @GetMapping(value = "/foodOrdersByDriver/{driverId}")
    public @ResponseBody Iterable<FoodOrder> getFoodOrdersByDriver(@PathVariable int driverId) {
        return foodOrderRepo.getFoodOrdersByDriver_Id(driverId);
    }



    //UPDATE
    @PutMapping(value = "updateFoodOrderById/{id}")
    public @ResponseBody FoodOrder updateFoodOrderById(@RequestBody String info, @PathVariable int id) {

        FoodOrder order = foodOrderRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("FoodOrder with id " + id + " not found"));

        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);

        var name = properties.getProperty("name");
        var priceStr = properties.getProperty("price");
        var status = properties.getProperty("status");

        var buyerIdStr = properties.getProperty("buyerId");
        var restaurantIdStr = properties.getProperty("restaurantId");
        var driverIdStr = properties.getProperty("driverId");

        var cuisineListStr = properties.getProperty("cuisineList");

        if (name != null) order.setName(name);

        if (priceStr != null) {
            order.setPrice(Double.parseDouble(priceStr));
        }

        if (status != null) {
            order.setStatus(status);
        }

        if (buyerIdStr != null) {
            int buyerId = Integer.parseInt(buyerIdStr.trim());
            order.setBuyer(basicUserRepo.getReferenceById(buyerId));
        }

        if (restaurantIdStr != null) {
            int restId = Integer.parseInt(restaurantIdStr.trim());
            order.setRestaurant(restaurantRepo.getReferenceById(restId));
        }

        if (driverIdStr != null) {
            int driverId = Integer.parseInt(driverIdStr.trim());
            order.setDriver(driverRepo.getReferenceById(driverId));
        }

        if (cuisineListStr != null) {
            String[] cuisineIds = cuisineListStr.split(",");
            List<Cuisine> cuisineList = new ArrayList<>();
            for (String cId : cuisineIds) {
                int cuisineId = Integer.parseInt(cId.trim());
                Cuisine cuisine = cuisineRepo.findById(cuisineId)
                        .orElseThrow(() -> new RuntimeException("Cuisine with id " + cuisineId + " not found"));
                cuisineList.add(cuisine);
            }
            order.setCuisineList(cuisineList);
        }

        foodOrderRepo.save(order);
        return foodOrderRepo.getReferenceById(order.getId());
    }






    @Transactional
    @PutMapping("/archiveFoodOrderById/{id}")
    public ResponseEntity<String> archiveFoodOrder(@PathVariable int id) {

        FoodOrder order = foodOrderRepo.findById(id).orElse(null);
        if (order == null) {
            return ResponseEntity.status(404).body("Order not found");
        }

        order.setStatus("ARCHIVED");
        foodOrderRepo.save(order);

        return ResponseEntity.ok("Food order archived");
    }















    //Cuisine:
    //READ
    @GetMapping(value = "/cuisineByRestaurant/{restaurantId}")
    public @ResponseBody Iterable<Cuisine> getCuisinesByRestaurant(@PathVariable int restaurantId) {
        return cuisineRepo.getCuisineByRestaurantId(restaurantId);
    }



    @GetMapping("/driver/orders/created")
    public @ResponseBody List<DriverOrderDTO> getCreatedOrdersForDriver() {

        List<FoodOrder> orders = foodOrderRepo.findByStatus("ACCEPTED");

        List<DriverOrderDTO> result = new ArrayList<>();

        for (FoodOrder o : orders) {
            DriverOrderDTO dto = new DriverOrderDTO();

            dto.setOrderId(o.getId());
            dto.setOrderName(o.getName());
            dto.setPrice(o.getPrice());
            dto.setStatus(o.getStatus());

            if (o.getRestaurant() != null) {
                dto.setRestaurantName(o.getRestaurant().getName());
                dto.setRestaurantAddress(o.getRestaurant().getAddress());
            }

            if (o.getBuyer() != null) {
                dto.setBuyerName(o.getBuyer().getName());
                dto.setBuyerAddress(o.getBuyer().getAddress());
            }

            result.add(dto);
        }

        return result;
    }

    @GetMapping("/driver/orders/byDriver/{driverId}")
    public @ResponseBody List<DriverOrderDTO> getOrdersByDriver(@PathVariable int driverId) {

        List<FoodOrder> orders = foodOrderRepo.getFoodOrdersByDriver_Id(driverId);

        List<DriverOrderDTO> result = new ArrayList<>();

        for (FoodOrder o : orders) {
            DriverOrderDTO dto = new DriverOrderDTO();

            dto.setOrderId(o.getId());
            dto.setOrderName(o.getName());
            dto.setPrice(o.getPrice());
            dto.setStatus(o.getStatus());

            if (o.getRestaurant() != null) {
                dto.setRestaurantName(o.getRestaurant().getName());
                dto.setRestaurantAddress(o.getRestaurant().getAddress());
            }

            if (o.getBuyer() != null) {
                dto.setBuyerName(o.getBuyer().getName());
                dto.setBuyerAddress(o.getBuyer().getAddress());
            }

            result.add(dto);
        }

        return result;
    }



}
