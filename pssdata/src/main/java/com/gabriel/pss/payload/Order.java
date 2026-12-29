package com.gabriel.pss.payload;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Order {
    private int id;
    private String customerName;
    private String shippingAddress;
    private String status;
    private List<Item> items = new ArrayList<>();
}
