# Splitter
## Team Information
### Team Members
- Anahita Pathak
- Heer Desai
- Saanvi Tyagi
- Saksham Garg
---
## Project Description
### Domain
Personal finance: shared expense tracking and splitting.

### Description
Splitter is a Java Swing desktop app that helps groups of people (roommates, friends on a trip, club members) keep track of shared expenses and work out who owes whom. Users create a group, log expenses as they happen, and the app splits each cost among the members involved. It keeps a running balance for every member and suggests the fewest payments needed to settle all debts. As an implemented extension, expenses can be entered in different currencies and converted using the Frankfurter exchange-rate API. Accounts, groups, expenses and settlements are stored online in a shared Supabase database, so every member sees the same data from their own computer, and the app falls back to local files when no database is configured.

---
## User Stories
### User Story 1 (Saksham Garg)
As a new user, I want to sign up and log in with my own account, so that my groups and expenses are saved and only visible to me and the members of my group.
### User Story 2 (Anahita Pathak)
As a user, I want to create a group, share a join code so my friends can join, and see everyone in the group, so that we can track shared expenses together.
### User Story 3 (Saanvi Tyagi)
As a group member, I want to record payment information, and edit or delete an expense if I made a mistake, so that I can accurately keep track of my expenses.
### User Story 4 (Heer Desai)
As a group member, I want to see a summary of who owes whom, and get a suggestion for the fewest payments that clear all debts, so I can pay people back and record that payment once it is made.

---
## Use Cases
### Story 1 (Saksham Garg)
### Saksham Garg — Use Case 1: Sign Up (MVP)
#### Main Success Scenario:
+ User opens the app and chooses "Sign Up".
+ User enters their name, email, a password, and confirms the password.
+ System validates the input, checks that no account already uses that email, hashes the password, and saves the new account.
+ System logs the user in and shows their home screen.

#### Alternate Scenarios:
+ A field is empty: show "Please fill in every field.", nothing saved.
+ Name is longer than 40 characters or has invalid characters: show an error, nothing saved.
+ Email is not a valid address: show an error, nothing saved.
+ Password is shorter than 8 characters or the passwords don't match: show an error, nothing saved.
+ An account with this email already exists: show an error, nothing saved.

### Saksham Garg — Use Case 2: Log In (MVP)
#### Main Success Scenario:
+ User enters their email and password and chooses "Log In".
+ System checks the password against the saved hash for that email.
+ System loads the user's groups and shows their home screen.

#### Alternate Scenarios:
+ No account has that email or the password is wrong: show "Incorrect email or password".
+ A field is empty: show an error.

### Saksham Garg — Use Case 3: Log Out
#### Main Success Scenario:
+ User chooses "Log Out".
+ System ends the session and returns to the login screen.

### Story 2 (Anahita Pathak)
### Anahita Pathak — Use Case 1: Create Group (MVP)
#### Main Success Scenario:
+ Logged-in user chooses "Create Group" and enters a group name.
+ System validates the name, creates the group with the user as its first member, and generates a unique join code.
+ System saves the group and shows the group page with its join code.

#### Alternate Scenarios:
+ Group name is empty: show an error, nothing saved.
+ Generated code is already in use: system generates a new one.

### Anahita Pathak — Use Case 2: Join Group (MVP)
#### Main Success Scenario:
+ User chooses "Join Group" and enters a join code.
+ System finds the group with that code and adds the user as a member.
+ System saves the change and shows the group page.

#### Alternate Scenarios:
+ Code doesn't match any group: show "Invalid join code".
+ User is already a member: open the group without adding them twice.

### Anahita Pathak — Use Case 3: View Members (MVP)
#### Main Success Scenario:
+ User opens a group they belong to.
+ System displays the group name, its join code, and a list of all members.

#### Alternate Scenarios:
+ User is the only member: show the list with just them and remind them to share the join code.

### Anahita Pathak — Use Case 4: Delete Group
#### Main Success Scenario:
+ The group's creator opens the group and chooses "Delete group".
+ System asks for confirmation.
+ System deletes the group along with all of its expenses and settlements, and returns to the home screen.

#### Alternate Scenarios:
+ User is not the group's creator: show "Only the person who created the group can delete it", nothing deleted.
+ Group no longer exists: show an error.
+ User cancels at the confirmation step and nothing changes.

### Story 3 (Saanvi Tyagi)
### Saanvi Tyagi — Use Case 1: Add Expense (MVP)
#### Main Success Scenario:
+ User opens a group and chooses "Add Expense". 
+ User enters an amount and description, selects who paid, and selects which members were involved. 
+ System validates the input and splits the amount equally among the involved members. 
+ System saves the expense to the group and shows it in the expense list.

#### Alternate Scenarios:
+ Amount is empty, zero, negative or not a number: show an error, nothing saved. 
+ No payer or no participants selected: show an error, nothing saved. 
+ Payer or participant is not a member of the group: reject the expense.

### Saanvi Tyagi — Use Case 2: Edit Expense
#### Main Success Scenario:
+ User selects an existing expense and chooses "Edit". 
+ User changes the amount, description, payer or participants. 
+ System validates the new values, saves the changes, and the group's balances update automatically.

#### Alternate Scenarios:
+ Invalid input shows an error and the original expense is unchanged. Expense no longer exists: show an error.

### Saanvi Tyagi — Use Case 3: Delete Expense
#### Main Success Scenario:
+ User selects an expense and chooses "Delete".
+ System asks for confirmation.
+ System removes the expense and the group's balances update automatically.

#### Alternate Scenarios:
+ User cancels at the confirmation step and nothing changes.

### Saanvi Tyagi — Use Case 4: Add Expense in a Foreign Currency (Extension)
#### Main Success Scenario:
+ In "Add Expense", the user picks a currency that differs from the group's base currency (e.g., EUR in a CAD group). 
+ System requests the exchange rate for the expense's date from the Frankfurter API. 
+ System converts the amount to the group's base currency and stores the original amount, original currency, rate used, and converted amount with the expense. 
+ System splits the converted amount among the involved members and shows the expense with both amounts.

#### Alternate Scenarios:
+ API is unreachable or returns an error, then show a clear message and do not save the expense. 
+ Currency is not supported by the API, then show an error, nothing saved.  
+ Currency equals the group's base currency, then skip the API call and use a rate of 1.

### Story 4 (Heer Desai)
### Heer Desai — Use Case 1: View Balances (MVP)
#### Main Success Scenario:
+ User opens a group and chooses "Balances". 
+ System calculates each member's net balance from all expenses and recorded settlements. 
+ System displays a summary of who owes whom and how much.

#### Alternate Scenarios:
+ Group has no expenses, display "All settled up".

### Heer Desai — Use Case 2: Settle Up (MVP)
#### Main Success Scenario:
+ User chooses "Settle Up" in a group. 
+ System computes the fewest payments needed to clear all debts and displays them. 
+ After a payment is made in real life, user marks that suggested payment as paid. 
+ System records the payment once and updates the balances.

#### Alternate Scenarios:
+ No outstanding debts, display "Nothing to settle".
+ Payment already recorded, then it is not recorded a second time.

---
## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Saksham Garg | Sign Up, Log In |
| Anahita Pathak | Create Group, Join Group, View Members |
| Saanvi Tyagi | Add Expense |
| Heer Desai | View Balances, Settle Up |
---
## Entities
Members are identified by their email address throughout the app, and money amounts are stored as `BigDecimal` rounded to 2 decimal places.

### Entity 1: User

A person with an account.
+ name, email (unique), password (stored only as a salted PBKDF2 hash, never in plain text)
+ checkPassword(typedPassword)
+ Created by `UserFactory`, which hashes the password for new users and restores saved users from their stored hash

### Entity 2: Group

A group of people sharing expenses.
+ id, name, joinCode (unique, 6 characters), baseCurrency (CAD by default)
+ creatorEmail, memberEmails
+ addMember(email) and isMember(email); a member is never added twice

### Entity 3: Expense

One shared cost. Immutable once created.
+ id, groupId, description, payerEmail, participantEmails, date
+ amount and currency (in the group's base currency)
+ originalAmount, originalCurrency, exchangeRate (1 if no conversion was needed)
+ A `SplitStrategy` (currently `EqualSplitStrategy`) decides each participant's share
+ Description can't be empty, amount must be positive, and there must be at least one participant
+ getShares() returns what each participant owes

### Entity 4: Settlement

A recorded payment from one member to another.
+ id, groupId, fromEmail, toEmail, amount, date
+ Amount must be positive, and a member can't pay themselves

### Supporting classes
+ `BalanceCalculator`: works out each member's net balance from a group's expenses and settlements
+ `TransferSuggester`: turns those balances into the fewest payments that clear all debts, as a list of `SuggestedTransfer` (from, to, amount)
+ `PasswordHasher`: hashes and checks passwords

---
## API Usage
### API 1: Frankfurter

**Documentation:** [https://frankfurter.dev/](https://frankfurter.dev/)

**How it is used in the program:**
Frankfurter is a free exchange-rate API that needs no API key. It is used by the Add Expense in a Foreign Currency use case, and again when an edited expense changes its amount, currency, or date. If the API can't be reached, the user sees a clear error and the expense is not saved.

### API 2: Supabase

**Documentation:** [https://supabase.com/docs](https://supabase.com/docs)

**How it is used in the program:**
Supabase is a hosted Postgres database that gives every table a REST API. The app stores users, groups, expenses, and settlements there, so all group members see the same data from their own computers. The table definitions are in `supabase/schema.sql`, and `SupabaseClient` handles the HTTP requests used by the Supabase data access objects.

---
## Design Diagrams
### UML Class Diagram
```mermaid
classDiagram
direction TB

namespace View {
  class AddExpenseView
  class SettleUpView
  class ViewManager
}
namespace InterfaceAdapter {
  class ViewModel~T~ {
    -PropertyChangeSupport support
    -T state
    +firePropertyChanged()
    +addPropertyChangeListener()
  }
  class ViewManagerModel
  class AddExpenseController
  class AddExpensePresenter
  class AddExpenseViewModel
  class AddExpenseState
  class EditExpenseController
  class EditExpensePresenter
  class SettleUpController
  class SettleUpPresenter
  class SettleUpViewModel
  class ViewBalancesController
  class ViewBalancesPresenter
  class ViewBalancesViewModel
}
namespace UseCase {
  class AddExpenseInputBoundary { <<interface>> }
  class AddExpenseOutputBoundary { <<interface>> }
  class AddExpenseInteractor
  class AddExpenseDataAccessInterface { <<interface>> }
  class AddExpenseInputData
  class AddExpenseOutputData
  class EditExpenseInputBoundary { <<interface>> }
  class EditExpenseOutputBoundary { <<interface>> }
  class EditExpenseInteractor
  class EditExpenseDataAccessInterface { <<interface>> }
  class SuggestTransfersInputBoundary { <<interface>> }
  class RecordSettlementInputBoundary { <<interface>> }
  class SettleUpOutputBoundary { <<interface>> }
  class SuggestTransfersInteractor
  class RecordSettlementInteractor
  class SettleUpDataAccessInterface { <<interface>> }
  class ViewBalancesInputBoundary { <<interface>> }
  class ViewBalancesOutputBoundary { <<interface>> }
  class ViewBalancesInteractor
  class ViewBalancesDataAccessInterface { <<interface>> }
  class GroupFinancialDataAccessInterface { <<interface>> }
  class ExpenseInputChecker
  class ExchangeRateDataAccessInterface { <<interface>> }
}
namespace Entity {
  class Expense {
    -String id
    -String groupId
    -BigDecimal amount
    -BigDecimal originalAmount
    -String originalCurrency
    -BigDecimal exchangeRate
    +getShares() Map
  }
  class SplitStrategy { <<interface>>
    +split(total, emails) Map
  }
  class EqualSplitStrategy
  class Group
  class User
  class UserFactory
  class Settlement
  class SuggestedTransfer
  class BalanceCalculator
  class TransferSuggester
}
namespace DataAccess {
  class ExpenseDataAccess { <<interface>> }
  class GroupDataAccess { <<interface>> }
  class UserDataAccess { <<interface>> }
  class FileExpenseDataAccessObject
  class SupabaseExpenseDataAccessObject
  class FileGroupDataAccessObject
  class SupabaseGroupDataAccessObject
  class FileUserDataAccessObject
  class SupabaseUserDataAccessObject
  class FrankfurterExchangeRateDataAccessObject
  class SupabaseClient
}
class AppBuilder

%% Views listen to their ViewModels (Observer); the ViewModel never imports the view
AddExpenseView ..|> PropertyChangeListener
AddExpenseView --> AddExpenseController : calls
AddExpenseView --> AddExpenseViewModel : listens, reads state
SettleUpView ..|> PropertyChangeListener
SettleUpView --> SettleUpController : calls
SettleUpView --> SettleUpViewModel : listens, reads state
AddExpenseViewModel --|> ViewModel
SettleUpViewModel --|> ViewModel
ViewBalancesViewModel --|> ViewModel
ViewManagerModel --|> ViewModel
AddExpenseViewModel o-- AddExpenseState
ViewManager --> ViewManagerModel : listens

%% Add Expense
AddExpenseController --> AddExpenseInputBoundary
AddExpenseController ..> AddExpenseInputData : creates
AddExpenseInteractor ..|> AddExpenseInputBoundary
AddExpenseInteractor --> AddExpenseOutputBoundary
AddExpenseInteractor --> AddExpenseDataAccessInterface
AddExpenseInteractor --> SplitStrategy
AddExpenseInteractor --> ExchangeRateDataAccessInterface
AddExpenseInteractor ..> ExpenseInputChecker
AddExpenseInteractor ..> Expense : creates
AddExpenseInteractor ..> Group : reads
AddExpenseInteractor ..> AddExpenseOutputData : creates
AddExpensePresenter ..|> AddExpenseOutputBoundary
AddExpensePresenter --> AddExpenseViewModel

%% Edit Expense
EditExpenseController --> EditExpenseInputBoundary
EditExpenseInteractor ..|> EditExpenseInputBoundary
EditExpenseInteractor --> EditExpenseOutputBoundary
EditExpenseInteractor --> EditExpenseDataAccessInterface
EditExpenseInteractor --> SplitStrategy
EditExpenseInteractor --> ExchangeRateDataAccessInterface
EditExpensePresenter ..|> EditExpenseOutputBoundary

%% Settle Up (two use cases share one output boundary and presenter)
SettleUpController --> SuggestTransfersInputBoundary
SettleUpController --> RecordSettlementInputBoundary
SuggestTransfersInteractor ..|> SuggestTransfersInputBoundary
RecordSettlementInteractor ..|> RecordSettlementInputBoundary
SuggestTransfersInteractor --> SettleUpOutputBoundary
RecordSettlementInteractor --> SettleUpOutputBoundary
SuggestTransfersInteractor --> SettleUpDataAccessInterface
RecordSettlementInteractor --> SettleUpDataAccessInterface
SuggestTransfersInteractor ..> BalanceCalculator
SuggestTransfersInteractor ..> TransferSuggester
RecordSettlementInteractor ..> Settlement : creates
RecordSettlementInteractor ..> TransferSuggester : checks payment against suggestions
SettleUpPresenter ..|> SettleUpOutputBoundary
SettleUpPresenter --> SettleUpViewModel

%% View Balances
ViewBalancesController --> ViewBalancesInputBoundary
ViewBalancesInteractor ..|> ViewBalancesInputBoundary
ViewBalancesInteractor --> ViewBalancesOutputBoundary
ViewBalancesInteractor --> ViewBalancesDataAccessInterface
ViewBalancesPresenter ..|> ViewBalancesOutputBoundary
ViewBalancesPresenter --> ViewBalancesViewModel

%% Shared financial-data access
SettleUpDataAccessInterface --|> GroupFinancialDataAccessInterface
ViewBalancesDataAccessInterface --|> GroupFinancialDataAccessInterface
BalanceCalculator ..> Expense
BalanceCalculator ..> Settlement
TransferSuggester ..> SuggestedTransfer

%% Strategy
Expense o-- SplitStrategy
EqualSplitStrategy ..|> SplitStrategy

%% Entities
UserFactory ..> User : creates

%% Data access (dependency inversion: arrows point inward)
ExpenseDataAccess --|> AddExpenseDataAccessInterface
ExpenseDataAccess --|> EditExpenseDataAccessInterface
ExpenseDataAccess --|> SettleUpDataAccessInterface
ExpenseDataAccess --|> ViewBalancesDataAccessInterface
FileExpenseDataAccessObject ..|> ExpenseDataAccess
SupabaseExpenseDataAccessObject ..|> ExpenseDataAccess
FileGroupDataAccessObject ..|> GroupDataAccess
SupabaseGroupDataAccessObject ..|> GroupDataAccess
FileUserDataAccessObject ..|> UserDataAccess
SupabaseUserDataAccessObject ..|> UserDataAccess
FrankfurterExchangeRateDataAccessObject ..|> ExchangeRateDataAccessInterface
SupabaseExpenseDataAccessObject --> SupabaseClient
SupabaseGroupDataAccessObject --> SupabaseClient
SupabaseUserDataAccessObject --> SupabaseClient

%% Wiring
AppBuilder ..> AddExpenseInteractor : constructs + injects
AppBuilder ..> EqualSplitStrategy : injects
```

### Add Expense UML Class Diagram (Clean Architecture layers)
Colours show the layer: blue = frameworks and drivers, green = interface adapters, red = use cases, yellow = entities.

```mermaid
classDiagram
direction LR

class AddExpenseView {
  +propertyChange(evt) void
  +setAddExpenseController(c) void
}
class AddExpenseController {
  -AddExpenseInputBoundary interactor
  +execute(strings, participants) void
}
class AddExpenseInputBoundary {
  <<interface>>
  +execute(inputData) void
}
class AddExpenseInputData {
  -String groupId
  -String description
  -String amount
  -String currency
  -String payerEmail
  -List participantEmails
}
class AddExpenseInteractor {
  -SplitStrategy splitStrategy
  +execute(inputData) void
}
class ExpenseInputChecker {
  +check(group, fields) String
}
class AddExpenseOutputBoundary {
  <<interface>>
  +prepareSuccessView(outputData) void
  +prepareFailView(message) void
}
class AddExpenseOutputData {
  -String expenseId
  -String description
  -BigDecimal amount
  -Map shares
}
class AddExpensePresenter {
  +prepareSuccessView(outputData) void
  +prepareFailView(message) void
}
class AddExpenseViewModel {
  -AddExpenseState state
  +firePropertyChanged() void
}
class AddExpenseDataAccessInterface {
  <<interface>>
  +getGroup(id) Group
  +saveExpense(expense) void
}
class ExchangeRateDataAccessInterface {
  <<interface>>
  +getRate(from, to) BigDecimal
}
class SupabaseExpenseDataAccessObject
class FileExpenseDataAccessObject
class FrankfurterExchangeRateDAO
class Expense {
  -String description
  -BigDecimal amount
  -SplitStrategy splitStrategy
  +getShares() Map
}
class SplitStrategy {
  <<interface>>
  +split(total, emails) Map
}
class EqualSplitStrategy {
  +split(total, emails) Map
}

AddExpenseView --> AddExpenseController : addExpenseController
AddExpenseController --> AddExpenseInputBoundary : interactor
AddExpenseController ..> AddExpenseInputData : creates
AddExpenseInputBoundary <|.. AddExpenseInteractor

AddExpenseInteractor ..> ExpenseInputChecker : uses
AddExpenseInteractor ..> Expense : creates
AddExpenseInteractor --> SplitStrategy : splitStrategy
AddExpenseInteractor --> AddExpenseDataAccessInterface : dataAccessObject
AddExpenseInteractor --> ExchangeRateDataAccessInterface : exchangeRates
AddExpenseInteractor --> AddExpenseOutputBoundary : presenter
AddExpenseInteractor ..> AddExpenseOutputData : creates

AddExpenseOutputBoundary <|.. AddExpensePresenter
AddExpensePresenter --> AddExpenseViewModel : viewModel
AddExpenseView --> AddExpenseViewModel : listens, reads state

AddExpenseDataAccessInterface <|.. SupabaseExpenseDataAccessObject
AddExpenseDataAccessInterface <|.. FileExpenseDataAccessObject
ExchangeRateDataAccessInterface <|.. FrankfurterExchangeRateDAO

Expense o-- SplitStrategy : splitStrategy
SplitStrategy <|.. EqualSplitStrategy

style AddExpenseView fill:#9FC5E8,stroke:#3D85C6,color:#000
style SupabaseExpenseDataAccessObject fill:#9FC5E8,stroke:#3D85C6,color:#000
style FileExpenseDataAccessObject fill:#9FC5E8,stroke:#3D85C6,color:#000
style FrankfurterExchangeRateDAO fill:#9FC5E8,stroke:#3D85C6,color:#000

style AddExpenseController fill:#B6D7A8,stroke:#6AA84F,color:#000
style AddExpensePresenter fill:#B6D7A8,stroke:#6AA84F,color:#000
style AddExpenseViewModel fill:#B6D7A8,stroke:#6AA84F,color:#000

style AddExpenseInputBoundary fill:#EA9999,stroke:#CC0000,color:#000
style AddExpenseInputData fill:#EA9999,stroke:#CC0000,color:#000
style AddExpenseInteractor fill:#EA9999,stroke:#CC0000,color:#000
style ExpenseInputChecker fill:#EA9999,stroke:#CC0000,color:#000
style AddExpenseOutputBoundary fill:#EA9999,stroke:#CC0000,color:#000
style AddExpenseOutputData fill:#EA9999,stroke:#CC0000,color:#000
style AddExpenseDataAccessInterface fill:#EA9999,stroke:#CC0000,color:#000
style ExchangeRateDataAccessInterface fill:#EA9999,stroke:#CC0000,color:#000

style Expense fill:#FFE599,stroke:#BF9000,color:#000
style SplitStrategy fill:#FFE599,stroke:#BF9000,color:#000
style EqualSplitStrategy fill:#FFE599,stroke:#BF9000,color:#000
```

### Settle Up:
```mermaid

sequenceDiagram
    actor User
    participant View as SettleUpView
    participant C1 as SuggestTransfersController
    participant UC1 as SuggestTransfersInteractor
    participant C2 as RecordSettlementController
    participant UC2 as RecordSettlementInteractor
    participant DAO as DataAccessInterface
    participant Calc as BalanceCalculator
    participant Sug as TransferSuggester
    participant Pres as Presenter

    User->>View: open Settle Up
    View->>C1: load suggestions
    C1->>UC1: execute(groupId)
    UC1->>DAO: getGroup(groupId)
    DAO-->>UC1: Group
    UC1->>Calc: calculate(group)
    Calc-->>UC1: net balances
    UC1->>Sug: suggest(balances)
    Sug-->>UC1: transfers
    UC1->>Pres: prepareSuccessView(transfers)
    Pres-->>View: show suggested payments

    User->>View: mark a payment as paid
    View->>C2: markPaid(transfer)
    C2->>UC2: execute(groupId, transfer)
    UC2->>DAO: getGroup(groupId)
    DAO-->>UC2: Group
    UC2->>Sug: suggest(current balances)
    alt transfer is still among the suggestions
        UC2->>UC2: create Settlement, group.addSettlement
        UC2->>DAO: save(group)
        UC2->>Pres: prepareSuccessView(updated transfers)
    else already recorded
        UC2->>Pres: prepareFailView(already recorded)
    end

```


---
## How to Run
### Requirements
+ Java 11 or newer
+ Maven (built into IntelliJ IDEA)

### Steps
1. Clone the repository and open it in IntelliJ IDEA as a Maven project.
2. Run `mvn test` (or the Maven `test` task in IntelliJ) to build the project and run the tests.
3. Run `app.Main` from your IDE.
4. Sign up for an account, create a group, and share its join code. To try joining, log out, sign up as a second user, and enter the code.

### Where data is stored
+ If `supabase.properties` (with a `url` and a `key` line) is in the project folder, the app uses the shared Supabase database. This file is included in the repository, so the app is online by default.
+ If the file is missing, the app stores data locally in `users.csv`, `groups.json`, and `expenses.json` in the project folder. Delete these files to reset the local data.

### Code style
The project uses Checkstyle with the team's configuration in `checkstyle.xml`. Run `mvn checkstyle:check` to check the code.
