package com.rearrange.model;

import java.util.List;

public class Account {

    private String accountNumber;
    private List<Product> products;

    public Account() {}

    public Account(String accountNumber, List<Product> products) {
        this.accountNumber = accountNumber;
        this.products = products;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public List<Product> getProducts() {
        return products;
    }
}
