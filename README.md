# Finance Tracker

## Team Information

### Team Members
- Will Hui
- Gary Chang
- Meshac Sandrakanthan
- Binwen Zheng

---

## Project Description

### Overview

Finance Tracker is a Java desktop application that helps users manage their personal finances. Users can create an account, organize their finances into different financial accounts, and track their income and expenses.

The application also supports multiple currencies and uses AI-powered receipt scanning to extract financial information from receipts and pay stubs.

### Main Features

- **User Authentication:** Register a new profile and securely log in.
- **Account Management:** Create and manage Chequing, Savings, and Cash accounts.
- **Transaction Tracking:** Record and delete income and expense transactions while keeping account balances updated.
- **Currency Management:** Change an account's default currency and retrieve historical exchange-rate information.
- **Receipt Scanning:** Upload a receipt or pay stub and use AI to extract relevant transaction information.
- **Financial Overview:** View income, expenses, and account balances for individual financial accounts.

---

## Use Cases

### Use Case 1: Sign Up

**Primary actor:** New user

**Preconditions:**
- The user does not already have a profile with the chosen username.

**Trigger:** The user requests to register a new profile.

**Success outcome:** A new user profile is created and stored in the application.

**Main success scenario:**
1. The user opens the sign-up interface.
2. The system requests a username, password, and password confirmation.
3. The user enters and submits their information.
4. The system validates the submitted information.
5. The system checks whether the username is already registered.
6. The system hashes the password.
7. The system creates and saves a new user profile.
8. The system informs the user that registration was successful.

**Extensions:**
- **3a.** The user leaves the username or password empty.
  1. The system informs the user that the required information is missing.
  2. The user is given an opportunity to correct the information.

- **3b.** The password confirmation does not match.
  1. The system informs the user that the passwords do not match.
  2. The user is given an opportunity to re-enter their passwords.

- **5a.** The username is already registered.
  1. The system informs the user that the username is unavailable.
  2. The system does not create another profile.

---

### Use Case 2: Log In

**Primary actor:** Registered user

**Preconditions:**
- The user has an existing profile with login credentials.

**Trigger:** The user requests to log in.

**Success outcome:** The user is authenticated and gains access to their personal financial dashboard.

**Main success scenario:**
1. The user opens the login interface.
2. The system requests a username and password.
3. The user enters and submits their credentials.
4. The system retrieves the corresponding user profile.
5. The system verifies the submitted password against the stored password hash.
6. The system authenticates the user.
7. The system opens the user's financial dashboard.

**Extensions:**
- **3a.** The user leaves the username or password empty.
  1. The system informs the user that both fields are required.
  2. The user is given an opportunity to enter their credentials again.

- **4a.** The username does not exist.
  1. The system informs the user that the credentials are incorrect.
  2. The system does not grant access.

- **5a.** The password is incorrect.
  1. The system informs the user that the credentials are incorrect.
  2. The system does not grant access.

---

### Use Case 3: Create a Financial Account

**Primary actor:** Registered user

**Preconditions:**
- The user is logged in.

**Trigger:** The user requests to create a new financial account.

**Success outcome:** A new financial account is created and associated with the user's profile.

**Main success scenario:**
1. The user selects the option to create an account.
2. The system requests an account name, account type, and currency.
3. The user provides the required information.
4. If the user selects a Savings account, the system also requests an annual interest rate.
5. The system validates the submitted information.
6. The system checks whether an account with the same name already exists under the user's profile.
7. The system creates the appropriate account type with an initial balance of zero.
8. The system associates the account with the user's profile.
9. The system saves the account.
10. The system displays the newly created account on the dashboard.

**Extensions:**
- **3a.** The user provides an empty account name or invalid currency.
  1. The system informs the user of the invalid information.
  2. The user is given an opportunity to correct it.

- **4a.** The user provides an invalid interest rate.
  1. The system informs the user that the annual interest rate must be between 0% and 100%.
  2. The user is given an opportunity to enter a valid rate.

- **6a.** An account with the same name already exists under the user's profile.
  1. The system informs the user that the account name is already in use.
  2. The system does not create another account.

---

### Use Case 4: Record and Manage Transactions

**Primary actor:** Registered user

**Preconditions:**
- The user is logged in.
- The user has at least one financial account.

**Trigger:** The user requests to add or delete a transaction.

**Success outcome:** The user's transaction history and associated account balance are updated.

**Main success scenario — Adding a transaction:**
1. The user selects a financial account.
2. The user requests to add a transaction.
3. The system requests the transaction type, amount, description, date, and currency.
4. The user enters the transaction information.
5. The system validates the submitted information.
6. The system records the transaction as either income or an expense.
7. The system updates the associated account balance.
8. The system refreshes the dashboard and displays the updated information.

**Main success scenario — Deleting a transaction:**
1. The user selects a financial account.
2. The user selects an existing income or expense transaction.
3. The system requests confirmation.
4. The user confirms the deletion.
5. The system removes the transaction from the account's history.
6. The system reverses the transaction's effect on the account balance.
7. The system refreshes the dashboard.

**Extensions:**
- **4a.** The user enters an invalid amount or incomplete transaction information.
  1. The system informs the user of the invalid information.
  2. The user is given an opportunity to correct it.

- **6a.** An expense exceeds the account's permitted withdrawal amount.
  1. The system rejects the transaction.
  2. The account balance remains unchanged.

- **4b.** The user attempts to delete a transaction that cannot be found.
  1. The system informs the user that the transaction could not be found.

---

### Use Case 5: Change Account Currency

**Primary actor:** Registered user

**Preconditions:**
- The user is logged in.
- The user has at least one financial account.

**Trigger:** The user requests to change the default currency of a financial account.

**Success outcome:** The selected account's default currency is updated.

**Main success scenario:**
1. The user selects a financial account.
2. The user requests to change its currency.
3. The system retrieves the supported currency codes.
4. The system displays the available currencies.
5. The user selects a new currency.
6. The system validates the selected currency.
7. The system updates the account's default currency.
8. The system informs the user that the currency was updated successfully.

**Extensions:**
- **5a.** The user selects an unsupported currency.
  1. The system rejects the selection.
  2. The account's currency remains unchanged.

- **2a.** No financial account is selected.
  1. The system asks the user to select or create an account first.

**Additional functionality:** The application can retrieve historical exchange rates from the Bank of Canada for currency-related calculations.

---

### Use Case 6: Scan a Receipt

**Primary actor:** Registered user

**Preconditions:**
- The user is logged in.
- The user is adding a transaction.
- An OpenAI API key is configured.

**Trigger:** The user selects the option to scan a receipt or pay stub.

**Success outcome:** Relevant financial information is extracted and used to prefill the transaction form.

**Main success scenario:**
1. The user opens the transaction form.
2. The user selects the option to scan a document.
3. The system allows the user to select a receipt or pay stub image.
4. The user uploads a JPG or PNG image.
5. The system sends the image to the receipt-scanning service.
6. The AI service extracts the merchant or employer, amount, date, and currency where identifiable.
7. The system displays the extracted information in the transaction form.
8. The user reviews and confirms the extracted information.
9. The user submits the transaction through the normal transaction-recording workflow.

**Extensions:**
- **3a.** The user selects an unsupported image format.
  1. The system informs the user that only JPG and PNG images are supported.
  2. The user is given an opportunity to select another image.

- **5a.** The API key is missing or the scanning service returns an error.
  1. The system informs the user that receipt scanning was unsuccessful.
  2. The user can enter the transaction information manually.

- **6a.** Some information cannot be confidently extracted.
  1. The system leaves the unavailable fields empty.
  2. The user can manually complete the transaction form.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Binwen Zheng | Sign Up |
| Binwen Zheng | Login |
| Will Hui | Create a Financial Account |
| Will Hui | Record and Manage Transactions |
| Gary Chang | Change Account Currency |
| Meshac Sandrakanthan | Scan a Receipt |


---
## Entities

### UserProfile

Represents a registered user. Stores the user's ID, name, password hash, creation date, and associated financial accounts.

### Account

An abstract class representing a financial account belonging to a user. Stores shared account information, including its ID, owner profile ID, name, balance, currency, and creation date. Defines common operations such as depositing, withdrawing, and changing currency.

### AccountType

An enumeration defining the supported financial account types: `CHEQUING`, `SAVINGS`, and `CASH`.

### ChequingAccount

Extends `Account` and represents a chequing account. Supports overdrafts up to a configurable overdraft limit.

### SavingsAccount

Extends `Account` and represents a savings account. Earns monthly interest based on its configurable annual interest rate and does not allow overdrafts.

### CashAccount

Extends `Account` and represents an account for tracking physical cash. Stores a physical cash location, such as a wallet, and does not allow overdrafts.

### Transaction

Represents a financial transaction. Stores information such as its ID, amount, description, date, transaction type, associated account, and currency. Supports both incoming and outgoing transactions.

### TransactionType

An enumeration distinguishing between `INCOME` and `EXPENSE` transactions.

### UserFactory

Creates `UserProfile` instances, encapsulating the profile creation process.

---

## Account Types

The application supports three types of financial accounts.

| Feature                  | Chequing | Savings | Cash |
|--------------------------|:--------:|:-------:|:----:|
| Deposit                  | Yes      | Yes     | Yes  |
| Withdraw                 | Yes      | Yes     | Yes  |
| Overdraft                | Yes      | No      | No   |
| Interest                 | No       | Yes     | No   |

All newly created accounts start with a balance of zero.

---

## Software Architecture

The application follows **Clean Architecture**, separating the system into four main layers.

### 1. Entities Layer

Contains the core business objects and rules.

Examples:
- `Account`
- `ChequingAccount`
- `SavingsAccount`
- `CashAccount`
- `Transaction`
- `UserProfile`

### 2. Use Case Layer

Contains application-specific business logic and defines the boundaries through which use cases communicate with other layers.

Examples:
- `SignUpInteractor`
- `LoginInteractor`
- `CreateAccountInteractor`
- `TransactionDashboardInteractor`
- `ChangeCurrencyInteractor`
- `ReceiptScanInteractor`

### 3. Interface Adapters Layer

Connects the use cases to the user interface through controllers, presenters, and ViewModels.

Examples:
- Controllers receive user actions and pass input to the appropriate use case.
- Presenters convert use-case output into display-ready information.
- ViewModels hold the information displayed by the GUI.

### 4. Frameworks and Drivers Layer

Contains implementation details and external technologies.

Examples:
- Java Swing graphical interface.
- JSON-based data persistence.
- Bank of Canada exchange-rate integration.
- OpenAI receipt-scanning integration.

### Application Setup

`FinanceTracker.java` acts as the application's central composition root. It creates and connects the required controllers, interactors, presenters, ViewModels, and data access implementations.

This centralised setup allows components to communicate through their interfaces while keeping object creation separate from application logic.

By separating these responsibilities, the application is easier to maintain, test, and extend. For example, the JSON persistence implementation can be replaced without rewriting the core use-case logic.

---

## API Usage

**API Name: OpenAI API**

**Documentation:** [https://developers.openai.com/api/reference/overview]

**How it is used in the program:**

The OpenAI API is used to power the document-scanning feature. When a user uploads a receipt or paystub, the application sends the image to an OpenAI model, which extracts relevant financial information, including the merchant or employer, transaction amount, date, and currency. The extracted information is then used to automatically populate the transaction form, which the user can review and confirm before saving.

**API Name: Bank of Canada Valet API** 

**Documentation:** [https://www.bankofcanada.ca/valet/docs?utm_source=chatgpt.com]

**How it is used in the program:**

The Bank of Canada Valet API is used to retrieve foreign exchange rates for currency conversion. This allows users to create accounts and record transactions in different currencies while viewing converted values in their account's preferred currency. If exchange-rate data cannot be retrieved from the API, the application can use locally stored CSV exchange-rate data as a fallback.



---

## Data Persistence

The application uses JSON files for local data storage.

| File | Purpose |
|---|---|
| `data/Profiles.json` | Stores user profiles, account information, balances, and transaction history. |
| `data/Currencies.json` | Stores supported currency codes and their corresponding symbols. |
| `data/ExchangeRates.csv` | Stores exchange-rate observations used as a fallback for historical rate retrieval. |

User passwords are stored as password hashes rather than plaintext passwords.

---

## Project Structure

```text
src/
├── main/
│   └── java/
│       ├── app/
│       │   ├── FinanceTracker.java
│       │   ├── LoginApp.java
│       │   ├── SignUpApp.java
│       │   └── CreateAccountApp.java
│       │
│       ├── entity/
│       │   ├── Account.java
│       │   ├── AccountType.java
│       │   ├── CashAccount.java
│       │   ├── ChequingAccount.java
│       │   ├── SavingsAccount.java
│       │   ├── Transaction.java
│       │   ├── TransactionType.java
│       │   ├── UserFactory.java
│       │   └── UserProfile.java
│       │
│       ├── use_case/
│       │   ├── change_currency/
│       │       └── ...
│       │   ├── create_account/
│       │       └── ...
│       │   ├── login/
│       │       └── ...
│       │   ├── signup/
│       │       └── ...
│       │   ├── transactions/
│       │       └── ...
│       │   └── upload_receipt/
│       │       └── ...
│       │
│       ├── interface_adapter/
│       │   ├── change_currency/
│       │   ├── create_account/
│       │   ├── login/
│       │   ├── signup/
│       │   ├── transactions/
│       │   └── upload_receipt/
│       │
│       ├── frameworks_and_drivers/
│       │   ├── currency/
│       │   ├── persistence/
│       │   ├── upload_receipt/
│       │   └── PasswordUtils.java
│       │
│       └── view/
│           ├── FinanceTrackerView.java
│           ├── CreateAccountView.java
│           ├── LoginView.java
│           └── SignUpView.java
│
├── test/
│   └── java/
│       ├── data_access/
│       └── use_case/
│
data/
├── Profiles.json
├── Currencies.json
└── ExchangeRates.csv

README.md
pom.xml
```

---

## Design Diagrams

### Entity Class Diagram

This diagram shows the core entities and their relationships, including the different account types and their shared `Account` abstraction.

[![Entity Layer UML](UML%20Diagram/EntitiesLayer.png)](UML%20Diagram/EntitiesLayer.png)

### Transaction Use Case Diagram

This diagram illustrates how the transaction feature is structured across the Clean Architecture layers, from the view and controller to the interactor, data access interface, and entities.

[![Transaction Use Case UML](UML%20Diagram/TransactionUseCase.png)](UML%20Diagram/TransactionUseCase.png)

### Transaction Sequence Diagram

The transaction workflow is illustrated in the following sequence diagram:

[![Transaction Sequence Diagram](Sequence%20Diagram/TransactionSequence.png)](Sequence%20Diagram/TransactionSequence.png)

---

## How to Run

### Prerequisites

- Java Development Kit (JDK) 11 or later.
- Maven.
- An OpenAI API key if receipt scanning is required.
- Internet access for exchange-rate updates and external API functionality.

### Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/CrabySpy/FinanceTracker.git
   ```

2. Navigate to the project directory:

   ```bash
   cd FinanceTracker
   ```

3. Configure the OpenAI API key if receipt scanning is required. (A valid key will be emailed to the CSC207 email repository for testing.)

   Windows PowerShell:

   ```powershell
   $env:OPENAI_API_KEY="your-api-key"
   ```

4. Open the project in an IDE such as IntelliJ IDEA and allow Maven to resolve the dependencies.

5. Run `app.FinanceTracker` as the main class.

### Running Tests

Run the unit tests using Maven:

```bash
mvn test
```

---

## Notes

- User profiles and financial information are stored locally in JSON files.
- Receipt scanning requires a valid OpenAI API key.
- Exchange-rate retrieval requires internet access; the application also has a CSV fallback.
- Receipt scanning only prefills the transaction form. The user must review and submit the transaction separately.
- New accounts are initialized with a zero balance.