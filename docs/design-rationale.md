# Design Rationale

This document explains the main design decisions in the Trip Expense Splitter: what problem each one solves, what the alternative was, and what it costs. Requirement and rule numbers (U1–U7, R0–R5, F1–F5) refer to the README.

## 1. Overall structure

The app is split into three layers that only depend downwards:

| Layer | Classes | Job |
|---|---|---|
| User interface | `Main`, `ConsoleApp`, `ConsoleNotifier` | Read input, print output |
| Core (domain) | `TripLedger`, `Member`, `Expense`, `Transfer`, `BalanceCalculator`, `SettlementStrategy`, `GreedySettlementStrategy`, `TripStatus`, `Money` | All trip rules |
| Input / output | `TripRepository`, `FileTripRepository`, `CsvBankImporter`, `BankRow`, `BadRow`, `ImportResult` | Files |

`TripLedger` is the single entry point to the core (the "Controller" idea from GRASP): the menu never changes `Expense` or balances directly, so every rule is checked in one place. The core never prints and never touches files, which is why all of it can be tested with plain JUnit and no console or disk.

## 2. Design patterns

### 2.1 Strategy: `SettlementStrategy`

- **Requirement:** U4 and U5 need a list of who pays whom. There is more than one way to compute it (greedy, exact minimum, "everyone pays the organizer").
- **Design:** `TripLedger` receives a `SettlementStrategy` in its constructor and calls `settle(balances)`. `GreedySettlementStrategy` is the one the app uses.
- **Alternative:** write the greedy loop directly inside `TripLedger.settlementPlan()`. This is shorter, but it ties the ledger to one algorithm, and the settle-up logic could only be tested through the whole ledger.
- **Cost:** one extra interface and one constructor argument. In return, the algorithm is tested on its own (`GreedySettlementStrategyTest`), and `TripLedgerTest.usesInjectedSettlementStrategy` passes in a simple test strategy to prove the ledger really uses the one it is given (Open/Closed principle: a new algorithm is a new class, not a change to `TripLedger`).

### 2.2 Repository: `TripRepository`

- **Requirement:** a trip must survive closing the app, and a failed save must not destroy the old file (F4).
- **Design:** `TripRepository` has `save` and `load`; `FileTripRepository` implements it with a versioned text file and a safe save (temporary file plus atomic move).
- **Alternative:** give `TripLedger` its own `saveTo(Path)` method. This mixes trip rules with file details, and every ledger test would then touch the disk.
- **Cost:** one interface and a package-private `TripLedger.restore` method. In return, `TripLedger` has a single responsibility, the file format can change without touching the core, and `ConsoleAppTest` uses a small in-memory repository instead of real files.

### 2.3 Observer: `TripObserver`

- **Requirement:** U4: when the trip is finished, each person is told what they owe.
- **Design:** `TripLedger` keeps a list of `TripObserver`s and calls `tripFinished(plan)` on each one after `finish()` changes the status. `ConsoleNotifier` prints `"<from>, you owe <to> $X.XX"`.
- **Alternative:** print the messages inside `finish()`. That is simpler, but the core would depend on the console, and adding another kind of notification (email, a pop-up) would mean editing `TripLedger`.
- **Cost:** observers are not part of the saved data, so the menu has to attach the notifier again after loading (tested in `ConsoleAppTest.saveLoadAndFinishKeepsNotificationsWorking`). Observers are also called *after* the status change, so if an observer throws, the trip stays finished; this is documented in the Javadoc of `finish()`.

### 2.4 Dependency injection: `ConsoleApp`

- **Requirement:** the menu must be tested like the rest of the app, without a person typing.
- **Design:** `Main` builds the ledger, the repository, the importer, a `Scanner` and a `PrintStream`, and passes them into `ConsoleApp`'s constructor.
- **Alternative:** let `ConsoleApp` create `new Scanner(System.in)` and a `FileTripRepository` itself. Then tests would need real keyboard input and real files.
- **Cost:** a longer constructor and a small `Main`. In return, `ConsoleAppTest` runs whole menu sessions with typed-in text, captured output, and a fake repository (Dependency Inversion: `ConsoleApp` depends on the `TripRepository` interface, not the file class).

## 3. Key decisions

- **Money as `long` cents (R0, R4).** A `double` cannot store values like 0.10 exactly, so balances could drift away from zero. Whole cents in a `long` make every sum exact. Amounts are parsed from text with `BigDecimal` and never pass through `double`. `Money.format` uses `Locale.ROOT` so the output is always `$14.50`, whatever the computer's language. Cost: every amount has to be converted at the edges (input and output).
- **Leftover cents (R4).** $10.00 split 3 ways is 334 + 333 + 333. The leftover cents go one each to the first people in the split, so shares always add up exactly and never differ by more than one cent. Cost: the first person in the list pays one cent more, which is a fixed, predictable rule.
- **Validate first, change second (F1–F5).** Every method checks all its inputs before changing anything, so a failure leaves the trip exactly as it was. The CSV import follows the same idea: the payer is checked before the file is read, every row's split is collected first, and rows are added only at the end.
- **Records and read-only copies.** `Member`, `Expense`, `Transfer`, `BankRow` and `BadRow` are records validated in their constructors, so an invalid one can never exist. `Expense` stores `List.copyOf(splitAmong)`, and `TripLedger.members()`, `expenses()` and `payments()` return copies, so no caller can change the trip behind the ledger's back (Information Expert: each record checks its own rules).
- **Names (U1).** Names are trimmed and compared ignoring capitalization, so "Liam" and "liam " are the same person. Names made only of digits are rejected so a name can never be confused with a menu number. Members cannot be removed, because their past expenses and payments would no longer balance.
- **Duplicates in a split are rejected (R3)**, instead of being silently merged. A duplicate almost always means a typing mistake, and rejecting it is safer than guessing.
- **Payments only after finishing (R2).** A payment cannot exceed the amount on the matching transfer in the current settlement plan. This stops someone paying the wrong person or paying twice.

## 4. Trade-offs and known limitations

- **Greedy settle-up is not always minimal.** Matching the biggest debtor with the biggest creditor always needs at most n − 1 payments for n people with non-zero balances, but sometimes fewer are possible. Finding the true minimum is a much harder problem (it grows exponentially with the number of people), so for a trip-sized group the simple, predictable greedy result was the better choice. Thanks to the Strategy pattern, an exact algorithm could be added later without changing `TripLedger`.
- **Loading does not re-check R2 against the payment history.** `restore` checks that every payment names real members and that the saved status matches the balances, but it does not replay each payment against the plan that existed at the time. A hand-edited file could therefore contain a payment that the app itself would have refused.
- **Observers are not saved.** The user interface must attach them again after loading.
- **One trip per save file**, and a single currency (dollars).
- **The CSV format is fixed** to `date,description,amount`; other bank formats would need a new importer.

## 5. Testing strategy

- **Test-driven:** most classes were written test-first (red, then green).
- **Three kinds of tests per feature:** normal cases (the hand-worked example: Sara pays Liam \$14.50, Brian pays Liam \$5.50), boundary cases (one cent, leftover cents, a single member, empty files), and failure cases (each failure checks the error *and* that the trip did not change).
- **Integration tests:** `ConsoleAppTest` runs complete menu sessions, including save and load with a real file in a temporary folder.
- **Automation:** every push runs `./mvnw clean verify javadoc:javadoc` on GitHub Actions, which builds, runs all tests, and fails on any Javadoc warning.
- The full mapping from requirements to tests is in [`test-map.md`](test-map.md).
