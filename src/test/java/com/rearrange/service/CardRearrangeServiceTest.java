package com.rearrange.service;

import com.rearrange.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CardRearrangeServiceTest {

    private CardRearrangeService service;

    @BeforeEach
    void setUp() {
        service = new CardRearrangeService();
    }

    private Card createCard(String productName, String cardNumber, String accountNumber,
                            String balance, String expireDate) {
        Card card = new Card();
        card.setProductName(productName);
        card.setCardNumber(cardNumber);
        card.setAccountNumber(accountNumber);
        card.setBalance(balance);
        card.setExpireDate(expireDate);
        return card;
    }

    private InputData createInputData(List<Card> cards) {
        InputData input = new InputData();
        input.setCardTotal(cards.size());
        input.setCards(cards);
        return input;
    }

    // ========== Sample data test (from exam example) ==========

    @Nested
    @DisplayName("Sample data from exam")
    class SampleDataTest {

        @Test
        @DisplayName("should produce correct output for the exam sample input")
        void testExamSample() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", "1234567890123456", "1234567890123", "55.24", "01092568"),
                    createCard("debit-card", "1234567890123457", "1234567890123", "999.89", "01052569"),
                    createCard("prepaid-card", "1234567890123458", "1234567890123", "150.00", "01032569")
            );
            InputData input = createInputData(cards);

            OutputData result = service.rearrange(input);

            assertEquals(1, result.getAccountTotal());
            assertEquals(1, result.getAccounts().size());

            Account account = result.getAccounts().get(0);
            assertEquals("1234567890123", account.getAccountNumber());
            assertEquals(2, account.getProducts().size());

            Product debitProduct = account.getProducts().get(0);
            assertEquals("debit-card", debitProduct.getName());
            assertEquals("1055.13", debitProduct.getTotalBalance());
            assertEquals(2, debitProduct.getDetails().size());

            assertEquals("1234567890123456", debitProduct.getDetails().get(0).getCardNumber());
            assertEquals("55.24", debitProduct.getDetails().get(0).getBalance());
            assertEquals("2025-09-01", debitProduct.getDetails().get(0).getExpireDate());

            assertEquals("1234567890123457", debitProduct.getDetails().get(1).getCardNumber());
            assertEquals("999.89", debitProduct.getDetails().get(1).getBalance());
            assertEquals("2026-05-01", debitProduct.getDetails().get(1).getExpireDate());

            Product prepaidProduct = account.getProducts().get(1);
            assertEquals("prepaid-card", prepaidProduct.getName());
            assertEquals("150.00", prepaidProduct.getTotalBalance());
            assertEquals(1, prepaidProduct.getDetails().size());

            assertEquals("1234567890123458", prepaidProduct.getDetails().get(0).getCardNumber());
            assertEquals("150.00", prepaidProduct.getDetails().get(0).getBalance());
            assertEquals("2026-03-01", prepaidProduct.getDetails().get(0).getExpireDate());
        }
    }

    // ========== Grouping tests ==========

    @Nested
    @DisplayName("Grouping logic")
    class GroupingTest {

        @Test
        @DisplayName("should group cards by account number")
        void testMultipleAccounts() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "100.00", "01012568"),
                    createCard("debit-card", "2222222222222222", "ACCT002", "200.00", "01012568"),
                    createCard("debit-card", "3333333333333333", "ACCT001", "300.00", "01012568")
            );
            InputData input = createInputData(cards);

            OutputData result = service.rearrange(input);

            assertEquals(2, result.getAccountTotal());
            assertEquals("ACCT001", result.getAccounts().get(0).getAccountNumber());
            assertEquals("ACCT002", result.getAccounts().get(1).getAccountNumber());
        }

        @Test
        @DisplayName("should group cards by product within each account")
        void testMultipleProducts() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "100.00", "01012568"),
                    createCard("credit-card", "2222222222222222", "ACCT001", "200.00", "01012568"),
                    createCard("debit-card", "3333333333333333", "ACCT001", "50.00", "01012568")
            );
            InputData input = createInputData(cards);

            OutputData result = service.rearrange(input);

            assertEquals(1, result.getAccountTotal());
            Account account = result.getAccounts().get(0);
            assertEquals(2, account.getProducts().size());
        }

        @Test
        @DisplayName("should sum balances for same product")
        void testBalanceSumming() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "100.50", "01012568"),
                    createCard("debit-card", "2222222222222222", "ACCT001", "200.75", "01012568")
            );
            InputData input = createInputData(cards);

            OutputData result = service.rearrange(input);

            Product product = result.getAccounts().get(0).getProducts().get(0);
            assertEquals("301.25", product.getTotalBalance());
        }

        @Test
        @DisplayName("should handle single card input")
        void testSingleCard() {
            List<Card> cards = Collections.singletonList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "500.00", "01012568")
            );
            InputData input = createInputData(cards);

            OutputData result = service.rearrange(input);

            assertEquals(1, result.getAccountTotal());
            assertEquals("500.00", result.getAccounts().get(0).getProducts().get(0).getTotalBalance());
        }
    }

    // ========== Sorting tests ==========

    @Nested
    @DisplayName("Sorting")
    class SortingTest {

        @Test
        @DisplayName("should sort accounts by accountNumber ascending")
        void testAccountSorting() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", "1111111111111111", "ZZZZZZZZZZZZZ", "100.00", "01012568"),
                    createCard("debit-card", "2222222222222222", "AAAAAAAAAAAAA", "200.00", "01012568"),
                    createCard("debit-card", "3333333333333333", "MMMMMMMMMMMMM", "300.00", "01012568")
            );
            InputData input = createInputData(cards);

            OutputData result = service.rearrange(input);

            assertEquals("AAAAAAAAAAAAA", result.getAccounts().get(0).getAccountNumber());
            assertEquals("MMMMMMMMMMMMM", result.getAccounts().get(1).getAccountNumber());
            assertEquals("ZZZZZZZZZZZZZ", result.getAccounts().get(2).getAccountNumber());
        }

        @Test
        @DisplayName("should sort card details by cardNumber ascending within product")
        void testCardSorting() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", "9999999999999999", "ACCT001", "100.00", "01012568"),
                    createCard("debit-card", "1111111111111111", "ACCT001", "200.00", "01012568"),
                    createCard("debit-card", "5555555555555555", "ACCT001", "300.00", "01012568")
            );
            InputData input = createInputData(cards);

            OutputData result = service.rearrange(input);

            List<CardDetail> details = result.getAccounts().get(0).getProducts().get(0).getDetails();
            assertEquals("1111111111111111", details.get(0).getCardNumber());
            assertEquals("5555555555555555", details.get(1).getCardNumber());
            assertEquals("9999999999999999", details.get(2).getCardNumber());
        }
    }

    // ========== Date conversion tests ==========

    @Nested
    @DisplayName("Date conversion")
    class DateConversionTest {

        @Test
        @DisplayName("should convert Buddhist date to Christian date")
        void testStandardConversion() {
            assertEquals("2025-09-01", service.convertDate("01092568"));
        }

        @Test
        @DisplayName("should convert another Buddhist date correctly")
        void testAnotherDate() {
            assertEquals("2026-05-01", service.convertDate("01052569"));
        }

        @Test
        @DisplayName("should handle end of year date")
        void testEndOfYear() {
            assertEquals("2025-12-31", service.convertDate("31122568"));
        }

        @Test
        @DisplayName("should handle beginning of year date")
        void testBeginningOfYear() {
            assertEquals("2025-01-01", service.convertDate("01012568"));
        }

        @Test
        @DisplayName("should handle leap year February date")
        void testLeapYearDate() {
            assertEquals("2024-02-29", service.convertDate("29022567"));
        }

        @Test
        @DisplayName("should throw for null date")
        void testNullDate() {
            assertThrows(IllegalArgumentException.class, () -> service.convertDate(null));
        }

        @Test
        @DisplayName("should throw for empty date")
        void testEmptyDate() {
            assertThrows(IllegalArgumentException.class, () -> service.convertDate(""));
        }

        @Test
        @DisplayName("should throw for date with wrong length")
        void testWrongLengthDate() {
            assertThrows(IllegalArgumentException.class, () -> service.convertDate("0109256"));
            assertThrows(IllegalArgumentException.class, () -> service.convertDate("010925680"));
        }

        @Test
        @DisplayName("should throw for non-numeric date")
        void testNonNumericDate() {
            assertThrows(IllegalArgumentException.class, () -> service.convertDate("ABCD2568"));
        }

        @Test
        @DisplayName("should throw for invalid month")
        void testInvalidMonth() {
            assertThrows(IllegalArgumentException.class, () -> service.convertDate("01132568"));
            assertThrows(IllegalArgumentException.class, () -> service.convertDate("01002568"));
        }

        @Test
        @DisplayName("should throw for invalid day")
        void testInvalidDay() {
            assertThrows(IllegalArgumentException.class, () -> service.convertDate("00012568"));
            assertThrows(IllegalArgumentException.class, () -> service.convertDate("32012568"));
        }
    }

    // ========== Balance formatting tests ==========

    @Nested
    @DisplayName("Balance formatting")
    class BalanceTest {

        @Test
        @DisplayName("should keep two decimal places for whole numbers")
        void testWholeNumber() {
            List<Card> cards = Collections.singletonList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "1000", "01012568")
            );

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals("1000.00", result.getAccounts().get(0).getProducts().get(0).getTotalBalance());
        }

        @Test
        @DisplayName("should handle very small balances")
        void testSmallBalance() {
            List<Card> cards = Collections.singletonList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "0.01", "01012568")
            );

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals("0.01", result.getAccounts().get(0).getProducts().get(0).getTotalBalance());
        }

        @Test
        @DisplayName("should handle very large balances")
        void testLargeBalance() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "999999999.99", "01012568"),
                    createCard("debit-card", "2222222222222222", "ACCT001", "0.01", "01012568")
            );

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals("1000000000.00", result.getAccounts().get(0).getProducts().get(0).getTotalBalance());
        }

        @Test
        @DisplayName("should handle zero balance")
        void testZeroBalance() {
            List<Card> cards = Collections.singletonList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "0.00", "01012568")
            );

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals("0.00", result.getAccounts().get(0).getProducts().get(0).getTotalBalance());
        }

        @Test
        @DisplayName("should sum with high precision")
        void testPrecisionSumming() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "0.10", "01012568"),
                    createCard("debit-card", "2222222222222222", "ACCT001", "0.20", "01012568")
            );

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals("0.30", result.getAccounts().get(0).getProducts().get(0).getTotalBalance());
        }
    }

    // ========== Edge case / null-safety tests ==========

    @Nested
    @DisplayName("Edge cases")
    class EdgeCaseTest {

        @Test
        @DisplayName("should return empty output for null input")
        void testNullInput() {
            OutputData result = service.rearrange(null);

            assertEquals(0, result.getAccountTotal());
            assertTrue(result.getAccounts().isEmpty());
        }

        @Test
        @DisplayName("should return empty output for null cards list")
        void testNullCardsList() {
            InputData input = new InputData();
            input.setCardTotal(0);
            input.setCards(null);

            OutputData result = service.rearrange(input);

            assertEquals(0, result.getAccountTotal());
            assertTrue(result.getAccounts().isEmpty());
        }

        @Test
        @DisplayName("should return empty output for empty cards list")
        void testEmptyCardsList() {
            InputData input = createInputData(Collections.emptyList());

            OutputData result = service.rearrange(input);

            assertEquals(0, result.getAccountTotal());
            assertTrue(result.getAccounts().isEmpty());
        }

        @Test
        @DisplayName("should skip card with null accountNumber")
        void testNullAccountNumber() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", "1111111111111111", null, "100.00", "01012568"),
                    createCard("debit-card", "2222222222222222", "ACCT001", "200.00", "01012568")
            );

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals(1, result.getAccountTotal());
            assertEquals("ACCT001", result.getAccounts().get(0).getAccountNumber());
        }

        @Test
        @DisplayName("should skip card with empty productName")
        void testEmptyProductName() {
            List<Card> cards = Arrays.asList(
                    createCard("", "1111111111111111", "ACCT001", "100.00", "01012568"),
                    createCard("debit-card", "2222222222222222", "ACCT001", "200.00", "01012568")
            );

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals(1, result.getAccountTotal());
            assertEquals(1, result.getAccounts().get(0).getProducts().size());
            assertEquals("200.00", result.getAccounts().get(0).getProducts().get(0).getTotalBalance());
        }

        @Test
        @DisplayName("should skip card with null cardNumber")
        void testNullCardNumber() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", null, "ACCT001", "100.00", "01012568"),
                    createCard("debit-card", "2222222222222222", "ACCT001", "200.00", "01012568")
            );

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals(1, result.getAccountTotal());
            assertEquals("200.00", result.getAccounts().get(0).getProducts().get(0).getTotalBalance());
        }

        @Test
        @DisplayName("should skip card with invalid balance")
        void testInvalidBalance() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "not-a-number", "01012568"),
                    createCard("debit-card", "2222222222222222", "ACCT001", "200.00", "01012568")
            );

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals(1, result.getAccountTotal());
            assertEquals("200.00", result.getAccounts().get(0).getProducts().get(0).getTotalBalance());
        }

        @Test
        @DisplayName("should skip card with null balance")
        void testNullBalance() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", "1111111111111111", "ACCT001", null, "01012568"),
                    createCard("debit-card", "2222222222222222", "ACCT001", "300.00", "01012568")
            );

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals(1, result.getAccountTotal());
            assertEquals("300.00", result.getAccounts().get(0).getProducts().get(0).getTotalBalance());
        }

        @Test
        @DisplayName("should skip card with null expireDate")
        void testNullExpireDate() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "100.00", null),
                    createCard("debit-card", "2222222222222222", "ACCT001", "200.00", "01012568")
            );

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals(1, result.getAccountTotal());
            assertEquals("200.00", result.getAccounts().get(0).getProducts().get(0).getTotalBalance());
        }

        @Test
        @DisplayName("should skip null card in list")
        void testNullCardInList() {
            List<Card> cards = new ArrayList<>();
            cards.add(null);
            cards.add(createCard("debit-card", "1111111111111111", "ACCT001", "100.00", "01012568"));

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals(1, result.getAccountTotal());
        }

        @Test
        @DisplayName("should return empty when all cards are invalid")
        void testAllInvalidCards() {
            List<Card> cards = Arrays.asList(
                    createCard("debit-card", null, "ACCT001", "100.00", "01012568"),
                    createCard("", "1111111111111111", "ACCT001", "100.00", "01012568"),
                    createCard("debit-card", "2222222222222222", null, "100.00", "01012568")
            );

            OutputData result = service.rearrange(createInputData(cards));

            assertEquals(0, result.getAccountTotal());
            assertTrue(result.getAccounts().isEmpty());
        }
    }

    // ========== Merge outputs tests ==========

    @Nested
    @DisplayName("Merge outputs (Mode 2)")
    class MergeOutputsTest {

        @Test
        @DisplayName("should merge two outputs with same account")
        void testMergeSameAccount() {
            List<Card> cards1 = Collections.singletonList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "100.00", "01012568")
            );
            List<Card> cards2 = Collections.singletonList(
                    createCard("debit-card", "2222222222222222", "ACCT001", "200.00", "01012568")
            );

            OutputData output1 = service.rearrange(createInputData(cards1));
            OutputData output2 = service.rearrange(createInputData(cards2));

            OutputData merged = service.mergeOutputs(Arrays.asList(output1, output2));

            assertEquals(1, merged.getAccountTotal());
            Product product = merged.getAccounts().get(0).getProducts().get(0);
            assertEquals("debit-card", product.getName());
            assertEquals("300.00", product.getTotalBalance());
            assertEquals(2, product.getDetails().size());
        }

        @Test
        @DisplayName("should merge outputs with different accounts")
        void testMergeDifferentAccounts() {
            List<Card> cards1 = Collections.singletonList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "100.00", "01012568")
            );
            List<Card> cards2 = Collections.singletonList(
                    createCard("debit-card", "2222222222222222", "ACCT002", "200.00", "01012568")
            );

            OutputData output1 = service.rearrange(createInputData(cards1));
            OutputData output2 = service.rearrange(createInputData(cards2));

            OutputData merged = service.mergeOutputs(Arrays.asList(output1, output2));

            assertEquals(2, merged.getAccountTotal());
            assertEquals("ACCT001", merged.getAccounts().get(0).getAccountNumber());
            assertEquals("ACCT002", merged.getAccounts().get(1).getAccountNumber());
        }

        @Test
        @DisplayName("should merge outputs with different products under same account")
        void testMergeDifferentProducts() {
            List<Card> cards1 = Collections.singletonList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "100.00", "01012568")
            );
            List<Card> cards2 = Collections.singletonList(
                    createCard("credit-card", "2222222222222222", "ACCT001", "500.00", "01012568")
            );

            OutputData output1 = service.rearrange(createInputData(cards1));
            OutputData output2 = service.rearrange(createInputData(cards2));

            OutputData merged = service.mergeOutputs(Arrays.asList(output1, output2));

            assertEquals(1, merged.getAccountTotal());
            assertEquals(2, merged.getAccounts().get(0).getProducts().size());
        }

        @Test
        @DisplayName("should return empty for null output list")
        void testMergeNull() {
            OutputData merged = service.mergeOutputs(null);

            assertEquals(0, merged.getAccountTotal());
            assertTrue(merged.getAccounts().isEmpty());
        }

        @Test
        @DisplayName("should return empty for empty output list")
        void testMergeEmpty() {
            OutputData merged = service.mergeOutputs(Collections.emptyList());

            assertEquals(0, merged.getAccountTotal());
            assertTrue(merged.getAccounts().isEmpty());
        }

        @Test
        @DisplayName("should sort merged card details by cardNumber")
        void testMergeSortsCards() {
            List<Card> cards1 = Collections.singletonList(
                    createCard("debit-card", "9999999999999999", "ACCT001", "100.00", "01012568")
            );
            List<Card> cards2 = Collections.singletonList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "200.00", "01012568")
            );

            OutputData output1 = service.rearrange(createInputData(cards1));
            OutputData output2 = service.rearrange(createInputData(cards2));

            OutputData merged = service.mergeOutputs(Arrays.asList(output1, output2));

            List<CardDetail> details = merged.getAccounts().get(0).getProducts().get(0).getDetails();
            assertEquals("1111111111111111", details.get(0).getCardNumber());
            assertEquals("9999999999999999", details.get(1).getCardNumber());
        }

        @Test
        @DisplayName("should handle merge with null entry in list")
        void testMergeWithNullEntry() {
            List<Card> cards1 = Collections.singletonList(
                    createCard("debit-card", "1111111111111111", "ACCT001", "100.00", "01012568")
            );
            OutputData output1 = service.rearrange(createInputData(cards1));

            OutputData merged = service.mergeOutputs(Arrays.asList(output1, null));

            assertEquals(1, merged.getAccountTotal());
        }
    }
}
