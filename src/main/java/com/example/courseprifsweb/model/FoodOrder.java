package com.example.courseprifsweb.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.stream.Collectors;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class FoodOrder implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private Double price;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ManyToOne
    private BasicUser buyer;


    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ManyToMany(
            fetch = FetchType.EAGER,
            cascade = { CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE }
    )
    @JoinTable(
            name = "foodorder_cuisine",
            joinColumns = @JoinColumn(name = "food_order_id"),
            inverseJoinColumns = @JoinColumn(name = "cuisine_id")
    )
    private List<Cuisine> cuisineList;


    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @OneToOne(mappedBy = "foodOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private ChatRoom chatRoom;

    public ChatRoom getChatRoom() {
        return chatRoom;
    }

    public void setChatRoom(ChatRoom chatRoom) {
        this.chatRoom = chatRoom;
    }

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ManyToOne
    private Restaurant restaurant;

    @JsonIgnore
    @ManyToOne
    private Driver driver;

    private String status;

    public FoodOrder(String name, Restaurant restaurant, List<Cuisine> cuisineList, BasicUser buyer, Double price) {
        this.name = name;
        this.restaurant = restaurant;
        this.cuisineList = cuisineList;
        this.buyer = buyer;
        this.price = price;
    }

    @JsonProperty("restaurantId")
    public int getRestaurantId() {
        return restaurant != null ? restaurant.getId() : -1;
    }

    @JsonProperty("buyerId")
    public int getBuyerId() {
        return buyer != null ? buyer.getId() : -1;
    }

    @JsonProperty("cuisineIds")
    public List<Integer> getCuisineIds() {
        if (cuisineList == null) return new ArrayList<>();
        return cuisineList.stream()
                .filter(c -> c != null)
                .map(Cuisine::getId)
                .collect(Collectors.toList());
    }


}
