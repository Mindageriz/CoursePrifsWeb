package com.example.courseprifsweb.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DriverOrderDTO {

    private int orderId;
    private String orderName;
    private Double price;
    private String status;
    private String restaurantName;
    private String restaurantAddress;
    private String buyerName;
    private String buyerAddress;
}
