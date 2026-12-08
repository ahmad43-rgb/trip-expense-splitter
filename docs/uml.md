# UML Class Diagram

The diagram shows every class in `ca.yorku.cssd2101.splitter` and how they connect. Getters, `equals` and `hashCode` are left out to keep it readable.

```mermaid
classDiagram
    direction TB

    %% ===== User interface =====
    class Main {
        +main(String[] args)$ void
    }
    class ConsoleApp {
        -TripLedger ledger
        -Scanner scanner
        -PrintStream output
        -TripRepository repository
        -CsvBankImporter importer
        +ConsoleApp(TripLedger, Scanner, PrintStream, TripRepository, CsvBankImporter)
        +run() void
    }
    class ConsoleNotifier {
        +ConsoleNotifier(PrintStream)
        +tripFinished(List~Transfer~ plan) void
    }

    %% ===== Core =====
    class TripLedger {
        -List~Member~ members
        -List~Expense~ expenses
        -List~Transfer~ payments
        -List~TripObserver~ observers
        -TripStatus status
        +TripLedger(SettlementStrategy)
        +addObserver(TripObserver) void
        +addMember(String name) void
        +addExpense(String payer, long cents, String description, List~String~ splitAmong) void
        +recordPayment(String from, String to, long cents) void
        +balances() Map~Member, Long~
        +settlementPlan() List~Transfer~
        +finish() void
        +status() TripStatus
        +members() List~Member~
        +expenses() List~Expense~
        +payments() List~Transfer~
        ~restore(...)$ TripLedger
    }
    class TripStatus {
        <<enumeration>>
        ACTIVE
        FINISHED
        SETTLED
    }
    class BalanceCalculator {
        +balances(List~Member~, List~Expense~) Map~Member, Long~
        +balances(List~Member~, List~Expense~, List~Transfer~) Map~Member, Long~
    }
    class SettlementStrategy {
        <<interface>>
        +settle(Map~Member, Long~ balances) List~Transfer~
    }
    class GreedySettlementStrategy {
        +settle(Map~Member, Long~ balances) List~Transfer~
    }
    class TripObserver {
        <<interface>>
        +tripFinished(List~Transfer~ plan) void
    }
    class Money {
        +format(long cents)$ String
        +parseCents(String text)$ long
    }
    class Member {
        <<record>>
        String name
    }
    class Expense {
        <<record>>
        Member payer
        long amountCents
        String description
        List~Member~ splitAmong
        +shares() Map~Member, Long~
    }
    class Transfer {
        <<record>>
        Member from
        Member to
        long amountCents
    }

    %% ===== Files =====
    class TripRepository {
        <<interface>>
        +save(TripLedger trip) void
        +load() TripLedger
    }
    class FileTripRepository {
        -Path file
        -SettlementStrategy strategy
        +FileTripRepository(Path, SettlementStrategy)
        +save(TripLedger trip) void
        +load() TripLedger
        #writeLines(Path temp, List~String~ lines) void
    }
    class CsvBankImporter {
        +read(Path file) ImportResult
    }
    class ImportResult {
        <<record>>
        List~BankRow~ goodRows
        List~BadRow~ badRows
    }
    class BankRow {
        <<record>>
        LocalDate date
        String description
        long amountCents
    }
    class BadRow {
        <<record>>
        int lineNumber
        String reason
    }

    %% ===== Implements =====
    GreedySettlementStrategy ..|> SettlementStrategy
    FileTripRepository ..|> TripRepository
    ConsoleNotifier ..|> TripObserver

    %% ===== Core relationships =====
    TripLedger --> SettlementStrategy : settles with
    TripLedger --> BalanceCalculator : uses
    TripLedger "1" --> "*" TripObserver : notifies
    TripLedger --> TripStatus
    TripLedger "1" *-- "*" Member : members
    TripLedger "1" *-- "*" Expense : expenses
    TripLedger "1" *-- "*" Transfer : payments
    Expense --> Member : payer, splitAmong
    Transfer --> Member : from, to

    %% ===== Files =====
    FileTripRepository ..> TripLedger : saves and restores
    CsvBankImporter ..> ImportResult : creates
    ImportResult "1" o-- "*" BankRow
    ImportResult "1" o-- "*" BadRow
    CsvBankImporter ..> Money : parses amounts

    %% ===== User interface =====
    Main ..> ConsoleApp : creates
    Main ..> FileTripRepository : creates
    Main ..> GreedySettlementStrategy : creates
    ConsoleApp --> TripLedger : uses
    ConsoleApp --> TripRepository : uses
    ConsoleApp --> CsvBankImporter : uses
    ConsoleApp ..> ConsoleNotifier : creates
    ConsoleApp ..> Money : formats amounts
    ConsoleNotifier ..> Money : formats amounts
```

## How to read it

| Symbol | Meaning |
|---|---|
| `+` / `-` / `#` / `~` | public / private / protected / package-private |
| underlined or `$` | static method |
| dashed arrow with hollow triangle | implements an interface |
| solid arrow | keeps a reference to (uses) |
| filled diamond | owns: the ledger creates and holds its members, expenses and payments |
| hollow diamond | contains: an import result groups the rows it was given |
| dashed arrow | depends on for a moment (creates, formats, saves) |

## Where the patterns are

- **Strategy:** `TripLedger` → `SettlementStrategy` ← `GreedySettlementStrategy`
- **Repository:** `ConsoleApp` → `TripRepository` ← `FileTripRepository`
- **Observer:** `TripLedger` → `TripObserver` ← `ConsoleNotifier`
- **Dependency injection:** `Main` creates the strategy, repository and importer and passes them into `ConsoleApp` and `TripLedger`.

Why each pattern was chosen, with alternatives and costs, is in [`design-rationale.md`](design-rationale.md).
