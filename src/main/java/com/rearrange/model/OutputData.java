package com.rearrange.model;

import java.util.List;

public class OutputData {

    private int accountTotal;
    private List<Account> accounts;

    public OutputData() {}

    public OutputData(int accountTotal, List<Account> accounts) {
        this.accountTotal = accountTotal;
        this.accounts = accounts;
    }

    public int getAccountTotal() {
        return accountTotal;
    }

    public List<Account> getAccounts() {
        return accounts;
    }
}
