package com.rearrange.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CardDetail {

    private String cardNumber;
    private String balance;

    @JsonProperty("expire-date")
    private String expireDate;

    public CardDetail() {}

    public CardDetail(String cardNumber, String balance, String expireDate) {
        this.cardNumber = cardNumber;
        this.balance = balance;
        this.expireDate = expireDate;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public String getBalance() {
        return balance;
    }

    public String getExpireDate() {
        return expireDate;
    }
}
