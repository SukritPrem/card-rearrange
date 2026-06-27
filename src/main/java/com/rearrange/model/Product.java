package com.rearrange.model;

import java.util.List;

public class Product {

    private String name;
    private String totalBalance;
    private List<CardDetail> details;

    public Product() {}

    public Product(String name, String totalBalance, List<CardDetail> details) {
        this.name = name;
        this.totalBalance = totalBalance;
        this.details = details;
    }

    public String getName() {
        return name;
    }

    public String getTotalBalance() {
        return totalBalance;
    }

    public List<CardDetail> getDetails() {
        return details;
    }
}
