package com.rearrange.service;

import com.rearrange.model.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

public class CardRearrangeService {

    public OutputData rearrange(InputData input) {
        Map<String, List<Card>> cardsByAccount = input.getCards().stream()
                .collect(Collectors.groupingBy(Card::getAccountNumber, TreeMap::new, Collectors.toList()));

        // cardsByAccount.forEach((accountNumber, cards) -> {
        //     System.out.println("Account: " + accountNumber);
        //     cards.forEach(card -> System.out.println("  Card: " + card.getCardNumber()));
        // });
        // System.exit(0); // Exit after processing the input data

        List<Account> accounts = new ArrayList<>();

        for (Map.Entry<String, List<Card>> accountEntry : cardsByAccount.entrySet()) {
            String accountNumber = accountEntry.getKey();
            List<Card> accountCards = accountEntry.getValue();

            Map<String, List<Card>> cardsByProduct = accountCards.stream()
                    .collect(Collectors.groupingBy(Card::getProductName, LinkedHashMap::new, Collectors.toList()));

            // cardsByProduct.forEach((productName, cards) -> {
            //     System.out.println("Account: " + accountNumber + ", Product: " + productName);
            //     cards.forEach(card -> System.out.println("  Card: " + card.getCardNumber()));
            // });
            // System.exit(0); // Exit after processing the input data

            List<Product> products = new ArrayList<>();

            for (Map.Entry<String, List<Card>> productEntry : cardsByProduct.entrySet()) {
                String productName = productEntry.getKey();
                List<Card> productCards = productEntry.getValue();

                BigDecimal totalBalance = productCards.stream()
                        .map(card -> new BigDecimal(card.getBalance()))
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
        Map<String, List<Product>> mergedAccounts = new TreeMap<>();

        for (OutputData output : outputs) {
            for (Account account : output.getAccounts()) {
                mergedAccounts.computeIfAbsent(account.getAccountNumber(), k -> new ArrayList<>())
                        .addAll(account.getProducts());
            }
        }
        
        // mergedAccounts.forEach((accountNumber, products) -> {
        //     System.out.println("Account: " + accountNumber);
        //     products.forEach(product -> System.out.println("  Product: " + product.getName()));
        // });
        // System.exit(0); // Exit after processing files in mode 1 or 2

        List<Account> accounts = new ArrayList<>();
        for (Map.Entry<String, List<Product>> entry : mergedAccounts.entrySet()) {
            Map<String, List<Product>> byName = entry.getValue().stream()
                    .collect(Collectors.groupingBy(Product::getName, LinkedHashMap::new, Collectors.toList()));

            
            // byName.forEach((productName, products) -> {
            //     System.out.println("Account: " + entry.getKey() + ", Product: " + productName);
            //     products.forEach(product -> System.out.println("  Product Total Balance: " + product.getTotalBalance()));
            // });
            // System.exit(0); // Exit after processing files in mode 1 or 2
            
            List<Product> mergedProducts = new ArrayList<>();
            for (Map.Entry<String, List<Product>> prodEntry : byName.entrySet()) {
                List<CardDetail> allDetails = prodEntry.getValue().stream()
                        .flatMap(p -> p.getDetails().stream())
                        .sorted(Comparator.comparing(CardDetail::getCardNumber))
                        .collect(Collectors.toList());

                BigDecimal total = allDetails.stream()
                        .map(d -> new BigDecimal(d.getBalance()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                mergedProducts.add(new Product(prodEntry.getKey(), formatBalance(total), allDetails));
            }

            accounts.add(new Account(entry.getKey(), mergedProducts));
        }

        accounts.sort(Comparator.comparing(Account::getAccountNumber));
        return new OutputData(accounts.size(), accounts);
    }

    private String convertDate(String buddhistDate) {
        String dd = buddhistDate.substring(0, 2);
        String mm = buddhistDate.substring(2, 4);
        int buddhistYear = Integer.parseInt(buddhistDate.substring(4, 8));
        int christianYear = buddhistYear - 543;
        return String.format("%d-%s-%s", christianYear, mm, dd);
    }

    private String formatBalance(BigDecimal balance) {
        return balance.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
