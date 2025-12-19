package com.example.courseprifsweb.controllers;

import com.example.courseprifsweb.model.*;
import com.example.courseprifsweb.repo.BasicUserRepo;
import com.example.courseprifsweb.repo.DriverRepo;
import com.example.courseprifsweb.repo.RestaurantRepo;
import com.example.courseprifsweb.repo.UserRepo;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.persistence.Basic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Properties;

@RestController
public class UserController {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private BasicUserRepo basicUserRepo;
    @Autowired
    private RestaurantRepo restaurantRepo;
    @Autowired
    private DriverRepo driverRepo;

    //CREATE
    @PostMapping(value = "insertBasicUser")
    public @ResponseBody User createBasicUser(@RequestBody BasicUser user) {
        basicUserRepo.save(user);
        return userRepo.getUserByLoginAndPassword(user.getLogin(), user.getPassword());
    }

    @PostMapping(value = "insertDriver")
    public @ResponseBody User createDriver(@RequestBody Driver user) {
        driverRepo.save(user);
        return userRepo.getUserByLoginAndPassword(user.getLogin(), user.getPassword());
    }

    //READ
    @GetMapping("getUserType/{id}")
    public String getUserType(@PathVariable int id) {
        return userRepo.findById(id).map(user -> user.getClass().getSimpleName()).orElse("NotFound");
    }
    @GetMapping(value = "/allUsers")
    public @ResponseBody Iterable<User> getAllUsers() { return userRepo.findAll(); }

    @GetMapping(value = "/allBasicUsers")
    public @ResponseBody Iterable<BasicUser> getAllBasicUsers() { return basicUserRepo.findAll(); }

    @GetMapping(value = "/allRestaurants")
    public @ResponseBody Iterable<Restaurant> getAllRestaurants() {
        System.out.println(">>> /allRestaurants HIT <<<");
        return restaurantRepo.findAll();
    }

    @GetMapping(value = "/allDrivers")
    public @ResponseBody Iterable<Driver> getAllDrivers() { return driverRepo.findAll(); }

    @PostMapping(value = "/validateUser")
    public @ResponseBody String getUserByCredentials(@RequestBody String info) {
        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);
        var login = properties.getProperty("login");
        var password = properties.getProperty("password");
        User user = userRepo.getUserByLoginAndPassword(login, password);
        if (user == null) return null;
        JsonObject json = new JsonObject();
        String shortType = user.getClass().getSimpleName();
        json.addProperty("userType", shortType);
        json.addProperty("id", user.getId());
        json.addProperty("login", user.getLogin());
        json.addProperty("password", user.getPassword());
        json.addProperty("name", user.getName());
        json.addProperty("surname", user.getSurname());
        json.addProperty("phoneNumber", user.getPhoneNumber());
        json.addProperty("admin", user.isAdmin());
        if (user instanceof BasicUser b) {
            json.addProperty("address", b.getAddress());
        }
        if (user instanceof Driver d) {
            json.addProperty("address", d.getAddress());
            if (d.getBDate() != null)
                json.addProperty("bDate", d.getBDate().toString());
            else
                json.add("bDate", null);
            json.addProperty("licence", d.getLicence());
            json.addProperty("vehicleType", d.getVehicleType().name());
        }
        return gson.toJson(json);
    }


    //UPDATE
    @PutMapping(value = "updateUserById/{id}")
    public @ResponseBody User updateUserById(@RequestBody String info, @PathVariable int id) {
        User user = userRepo.findById(id).orElseThrow(() -> new RuntimeException("User with id " + id + " not found"));
        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);
        var name = properties.getProperty("name");
        var surname = properties.getProperty("surname");
        var login = properties.getProperty("login");
        var password = properties.getProperty("password");
        var phoneNumber = properties.getProperty("phoneNumber");
        var admin = properties.getProperty("admin");
        if (name != null) user.setName(name);
        if (surname != null) user.setSurname(surname);
        if (login != null) user.setLogin(login);
        if (password != null) user.setPassword(password);
        if (phoneNumber != null) user.setPhoneNumber(phoneNumber);
        if (admin != null) user.setAdmin(Boolean.parseBoolean(admin));
        if (user instanceof BasicUser basicUser) {
            var address = properties.getProperty("address");
            if (address != null) basicUser.setAddress(address);
        }
        if (user instanceof Driver driver) {
            var licence = properties.getProperty("licence");
            var vehicleType = properties.getProperty("vehicleType");
            var bDate = properties.getProperty("bDate");
            if (licence != null) driver.setLicence(licence);
            if (vehicleType != null) driver.setVehicleType(VehicleType.valueOf(vehicleType));
            if (bDate != null) driver.setBDate(LocalDate.parse(bDate));
        }
        userRepo.save(user);
        return userRepo.getReferenceById(user.getId());
    }


    //DELETE
    @DeleteMapping(value = "deleteUser/{id}")
    public @ResponseBody String deleteUser(@PathVariable int id) {
        userRepo.deleteById(id);
        User user = userRepo.findById(id).orElse(null);
        if (user != null) {
            return "Failed to delete user";
        }
        return "User deleted";
    }
}
