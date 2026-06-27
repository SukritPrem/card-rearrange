package com.rearrange.service;

import com.rearrange.model.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

public class CardRearrangeService {

    public OutputData rearrange(InputData input) {
        if (input == null || input.getCards() == null || input.getCards().isEmpty()) {
            return new OutputData(0, Collections.emptyList());
        }

        List<Card> validCards = input.getCards().stream()
                .filter(this::isValidCard)
                .collect(Collectors.toList());

        if (validCards.isEmpty()) {
            return new OutputData(0, Collections.emptyList());
        }

        Map<String, List<Card>> cardsByAccount = validCards.stream()
                .collect(Collectors.groupingBy(Card::getAccountNumber, TreeMap::new, Collectors.toList()));

        List<Account> accounts = new ArrayList<>();

        for (Map.Entry<String, List<Card>> accountEntry : cardsByAccount.entrySet()) {
            String accountNumber = accountEntry.getKey();
            List<Card> accountCards = accountEntry.getValue();

            Map<String, List<Card>> cardsByProduct = accountCards.stream()
                    .collect(Collectors.groupingBy(Card::getProductName, LinkedHashMap::new, Collectors.toList()));

            List<Product> products = new ArrayList<>();

            for (Map.Entry<String, List<Card>> productEntry : cardsByProduct.entrySet()) {
                String productName = productEntry.getKey();
                List<Card> productCards = productEntry.getValue();

                BigDecimal totalBalance = productCards.stream()
                        .map(card -> parseBigDecimal(card.getBalance()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                List<CardDetail> details = productCards.stream()
                        .map(card -> new CardDetail(
                                card.getCardNumber(),
                                card.getBalance(),
                                convertDate(card.getExpireDate())
                        ))
                        .sorted(Comparator.comparing(CardDetail::getCardNumber))
                        .collect(Collectors.toList());

                products.add(new Product(productName, formatBalance(totalBalance), details));
            }

            accounts.add(new Account(accountNumber, products));
        }

        accounts.sort(Comparator.comparing(Account::getAccountNumber));

        return new OutputData(accounts.size(), accounts);
    }

    public OutputData mergeOutputs(List<OutputData> outputs) {
        if (outputs == null || outputs.isEmpty()) {
            return new OutputData(0, Collections.emptyList());
        }

        Map<String, List<Product>> mergedAccounts = new TreeMap<>();

        for (OutputData output : outputs) {
            if (output == null || output.getAccounts() == null) {
                continue;
            }
            for (Account account : output.getAccounts()) {
                mergedAccounts.computeIfAbsent(account.getAccountNumber(), k -> new ArrayList<>())
                        .addAll(account.getProducts());
            }
        }

        List<Account> accounts = new ArrayList<>();
        for (Map.Entry<String, List<Product>> entry : mergedAccounts.entrySet()) {
            Map<String, List<Product>> byName = entry.getValue().stream()
                    .collect(Collectors.groupingBy(Product::getName, LinkedHashMap::new, Collectors.toList()));

            List<Product> mergedProducts = new ArrayList<>();
            for (Map.Entry<String, List<Product>> prodEntry : byName.entrySet()) {
                List<CardDetail> allDetails = prodEntry.getValue().stream()
                        .flatMap(p -> p.getDetails().stream())
                        .sorted(Comparator.comparing(CardDetail::getCardNumber))
                        .collect(Collectors.toList());

                BigDecimal total = allDetails.stream()
                        .map(d -> parseBigDecimal(d.getBalance()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                mergedProducts.add(new Product(prodEntry.getKey(), formatBalance(total), allDetails));
            }

            accounts.add(new Account(entry.getKey(), mergedProducts));
        }

        accounts.sort(Comparator.comparing(Account::getAccountNumber));
        return new OutputData(accounts.size(), accounts);
    }

    String convertDate(String buddhistDate) {
        if (buddhistDate == null || buddhistDate.trim().isEmpty()) {
            throw new IllegalArgumentException("expire-date cannot be null or empty");
        }
        String trimmed = buddhistDate.trim();
        if (trimmed.length() != 8) {
            throw new IllegalArgumentException("expire-date must be 8 characters (ddMMyyyy), got: " + trimmed);
        }
        try {
            int dd = Integer.parseInt(trimmed.substring(0, 2));
            int mm = Integer.parseInt(trimmed.substring(2, 4));
            int buddhistYear = Integer.parseInt(trimmed.substring(4, 8));

            if (dd < 1 || dd > 31) {
                throw new IllegalArgumentException("Invalid day in expire-date: " + dd);
            }
            if (mm < 1 || mm > 12) {
                throw new IllegalArgumentException("Invalid month in expire-date: " + mm);
            }

            int christianYear = buddhistYear - 543;
            return String.format("%d-%02d-%02d", christianYear, mm, dd);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("expire-date contains non-numeric characters: " + trimmed);
        }
    }

    private boolean isValidCard(Card card) {
        if (card == null) return false;
        if (isBlank(card.getAccountNumber())) return false;
        if (isBlank(card.getProductName())) return false;
        if (isBlank(card.getCardNumber())) return false;
        if (isBlank(card.getBalance())) return false;
        if (isBlank(card.getExpireDate())) return false;
        try {
            new BigDecimal(card.getBalance());
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private BigDecimal parseBigDecimal(String value) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException | NullPointerException e) {
            return BigDecimal.ZERO;
        }
    }

    private String formatBalance(BigDecimal balance) {
        return balance.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
