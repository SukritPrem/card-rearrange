# Card Rearrange Program

A Java program that rearranges card information from input JSON files into a new account-grouped format based on a provided JSON schema.

## Prerequisites

- Java 11 or higher
- Apache Maven 3.6+

## Project Structure

```
card-rearrange/
├── pom.xml
├── Input/                          # Place input JSON files and Configuration.xml here
├── Output/                         # Processed output files appear here
└── src/main/java/com/rearrange/
    ├── App.java                    # Main application entry point
    ├── model/
    │   ├── InputData.java          # Input JSON model
    │   ├── Card.java               # Card model
    │   ├── OutputData.java         # Output JSON model
    │   ├── Account.java            # Account model
    │   ├── Product.java            # Product model
    │   └── CardDetail.java         # Card detail model
    └── service/
        ├── ConfigurationReader.java # XML configuration parser
        └── CardRearrangeService.java # Core transformation logic
```

## Build

```bash
cd card-rearrange
mvn clean package
```

## Run

```bash
java -jar target/card-rearrange-1.0-SNAPSHOT.jar
```

The program will start and continuously watch for `Configuration.xml` in the `Input/` folder.

## How It Works

1. Place one or more `.json` input files into the `Input/` folder.
2. Place a `Configuration.xml` file into the `Input/` folder to trigger processing.
3. The program detects `Configuration.xml`, reads the configuration, processes all `.json` files, and writes results to the `Output/` folder.
4. After processing, input `.json` files and `Configuration.xml` are deleted.
5. The program continues watching for the next `Configuration.xml` trigger.

## Configuration

Create a `Configuration.xml` file with the following format:

```xml
<Configuration>
    <Thread>10</Thread>
    <Mode>1</Mode>
</Configuration>
```

| Field    | Description                                                                                              |
|----------|----------------------------------------------------------------------------------------------------------|
| `Thread` | Number of threads for parallel processing (1-10)                                                         |
| `Mode`   | `1` = Each input file produces a separate output file. `2` = All input files are aggregated into one output file named `aggregated-result_yyyyMMdd_HHmmss.json` |

## Data Transformation

The program performs the following transformations on each input file:

- **Group by account**: Cards are grouped by `accountNumber`.
- **Group by product**: Within each account, cards are grouped by `productName`.
- **Sum balances**: Balances of cards with the same product are summed into `totalBalance`.
- **Convert dates**: `expire-date` is converted from `ddMMyyyy` (Buddhist year) to `yyyy-MM-dd` (Christian year) by subtracting 543 from the year.
- **Sort**: Accounts are sorted by `accountNumber` and cards are sorted by `cardNumber` in ascending order.

## Example

### Input (`Input/sample.json`)

```json
{
  "cardTotal": 3,
  "cards": [
    {
      "productName": "debit-card",
      "cardNumber": "1234567890123456",
      "accountNumber": "1234567890123",
      "balance": "55.24",
      "expire-date": "01092568"
    },
    {
      "productName": "debit-card",
      "cardNumber": "1234567890123457",
      "accountNumber": "1234567890123",
      "balance": "999.89",
      "expire-date": "01052569"
    },
    {
      "productName": "prepaid-card",
      "cardNumber": "1234567890123458",
      "accountNumber": "1234567890123",
      "balance": "150.00",
      "expire-date": "01032569"
    }
  ]
}
```

### Output (`Output/sample.json`)

```json
{
  "accountTotal": 1,
  "accounts": [
    {
      "accountNumber": "1234567890123",
      "products": [
        {
          "name": "debit-card",
          "totalBalance": "1055.13",
          "details": [
            {
              "cardNumber": "1234567890123456",
              "balance": "55.24",
              "expire-date": "2025-09-01"
            },
            {
              "cardNumber": "1234567890123457",
              "balance": "999.89",
              "expire-date": "2026-05-01"
            }
          ]
        },
        {
          "name": "prepaid-card",
          "totalBalance": "150.00",
          "details": [
            {
              "cardNumber": "1234567890123458",
              "balance": "150.00",
              "expire-date": "2026-03-01"
            }
          ]
        }
      ]
    }
  ]
}
```
