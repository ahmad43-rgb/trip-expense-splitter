# Trip Expense Splitter

A Java command-line application that turns a group trip's shared expenses into a short list of who pays whom.

CSSD2101 Fall 2026 term project, done individually with the instructor's approval.

> **Status:** complete. All ten issues are done: 107 tests, 0 failures.

---

## 1. Problem and users

A group of friends on a trip each pay for different things. Some costs are shared and should be split (gas, hotel, food); others are personal. By the end of the trip everyone owes someone, and all they have is a messy list of transactions.

The app gives one clear answer: who pays whom, and how much. Debts in both directions are netted. For example, if Brian owes Liam \$60 and Liam owes Brian \$40, the result is one payment of \$20 from Brian to Liam.

All members and transactions in this project, including the sample bank file, are fictional.

## 2. Use cases and success criteria

| # | A user can... | Done when (success criterion) |
|---|---|---|
| U1 | Create a trip and add its members | Every member is listed once; a duplicate name (any capitalization) is rejected |
| U2 | Record an expense and choose who splits it: everyone, just the payer, or selected members | The expense is stored with each person's share, and the shares add up exactly to the amount |
| U3 | Import a bank-export CSV, then review each transaction and choose who is pooling for it | Each reviewed row becomes an expense; every bad row is reported with its reason |
| U4 | Finish the trip | A full breakdown is shown, and each person is notified of every amount they owe |
| U5 | View "Owing" and "Owed" for any member | Shows who they pay and who pays them, with amounts (menu option "Who owes whom") |
| U6 | Record a settle-up payment (full or partial) | Both members' balances update; when every balance is $0 the trip becomes Settled |
| U7 | Add a late expense after finishing | The trip reopens; finishing again recalculates and re-sends notifications |

## 3. Rules (invariants)

Money is stored as whole cents in a `long`, never as a decimal.

| # | Rule (must always hold) | Checked by |
|---|---|---|
| R0 | All members' balances always add up to exactly $0 | Follows from R4; proved by tests |
| R1 | An expense amount is greater than $0 | `Expense` |
| R2 | A settle-up payment is greater than $0 and cannot exceed what is owed; partial payments are allowed | `TripLedger` |
| R3 | Every person in a split is a member of the trip, a split has at least one person, and no one appears twice | `Expense` (size, duplicates), `TripLedger` (membership) |
| R4 | Shares add up exactly to the expense, to the cent; leftover cents are given one each to the first people in the split, so shares never differ by more than 1 cent | `Expense` |
| R5 | Adding an expense to a Finished or Settled trip reopens it; finishing again recalculates and re-sends notifications | `TripLedger` |

**Members:** names are unique ignoring capitalization ("Liam" and "liam" are the same person). Surrounding spaces are removed. A name made only of digits (for example `2`) is rejected, so a name can never be confused with a menu number; names that mix letters and digits (for example `Liam2` or `Room 4`) are allowed. Members cannot be removed once added, because their past expenses and payments would no longer balance.

**Trip lifecycle:** Active → Finished (by finishing the trip) → Settled (when every balance is $0). A late expense moves a Finished or Settled trip back to Active.

## 4. Failure behaviour

Every operation validates first and changes state second, so a failure leaves the trip exactly as it was.

| # | What goes wrong | What the app does |
|---|---|---|
| F1 | The bank file cannot be read, or reading fails partway | Shows an error and imports nothing |
| F2 | Some rows are invalid (negative amount, missing date) | Lists each bad row with its reason and asks: import only the good rows, or cancel? Cancel changes nothing |
| F3 | Data names someone who is not in the trip (for example a typo in the CSV) | The core rejects it with a clear message, even though the menus only offer real members |
| F4 | Saving the trip fails (disk full, crash) | Shows an error; the previous save file stays complete (temporary file plus atomic move) |
| F5 | The user types something invalid in the menu (unknown option, bad amount, unknown name) | Shows `Error:` with the reason and returns to the menu; the trip is unchanged |

## 5. Public API: `TripLedger`

`TripLedger` is the class the user interface talks to, so its public methods are the application's API. Names are matched ignoring capitalization.

**Creating a ledger:** `new TripLedger(SettlementStrategy strategy)`. The settle-up method is passed in (Strategy pattern), so a different algorithm can be swapped in without changing `TripLedger`. The app uses `GreedySettlementStrategy`. A null strategy throws `NullPointerException`.

| Method | Use case | Accepts → result | Throws (state unchanged) |
|---|---|---|---|
| `addMember(String name)` | U1 | A non-blank name, not only digits, not already used → member added | `IllegalArgumentException` if blank, only digits, or a duplicate; `NullPointerException` if null |
| `addExpense(String payer, long cents, String description, List<String> splitAmong)` | U2, U7 | Payer and everyone in the split are members, `cents > 0`, split not empty, no duplicates, description not blank → expense recorded; a Finished or Settled trip reopens (R5) | `IllegalArgumentException` for a non-member, `cents <= 0`, an empty split, a duplicate in the split, or a blank description; `NullPointerException` for null arguments |
| `recordPayment(String from, String to, long cents)` | U6 | Trip is Finished, both are members, `0 < cents <=` the amount on the `from → to` transfer in the current settlement plan → payment recorded; when every balance reaches 0 the trip becomes Settled | `IllegalStateException` if the trip is not Finished; `IllegalArgumentException` if a name is not a member, `cents <= 0`, `from` and `to` are the same, or `cents` exceeds the planned amount |
| `balances()` | R0 | → each member's balance in cents (positive = is owed, negative = owes); always sums to 0 | none |
| `settlementPlan()` | U4, U5 | → list of transfers (who pays whom, how much) that clears every balance | none |
| `finish()` | U4 | Trip is Active → Finished (or Settled straight away if no one owes anything); then every observer is notified with the settlement plan | `IllegalStateException` if the trip is not Active |
| `addObserver(TripObserver observer)` | U4 | → the observer is notified every time the trip is finished | `NullPointerException` if null |
| `status()` | lifecycle | → `ACTIVE`, `FINISHED`, or `SETTLED` | none |
| `members()`, `expenses()`, `payments()` | display, saving | → read-only copies of the trip's data | none |

The full contracts are in the Javadoc of each class.

**About "fewest payments":** the settle-up plan matches the biggest debtor with the biggest creditor until every balance is \$0. This always uses **at most n − 1 payments** for n members with non-zero balances. It is not always the absolute minimum: finding the true minimum is a much harder problem, and this trade-off is explained in the design rationale.

## 6. Saving and loading

Trips are saved through the `TripRepository` interface (Repository pattern), so `TripLedger` never deals with files. `FileTripRepository` stores a trip as a versioned plain-text file, one record per line:

```
TRIP 1
STATUS FINISHED
MEMBER Liam
MEMBER Brian
MEMBER Sara
EXPENSE Liam 3000 Gas Liam,Brian,Sara
EXPENSE Brian 900 Snacks Brian,Sara
PAYMENT Sara Liam 500
```

- **Version header:** `TRIP 1` identifies the format, so a future format change can be detected.
- **Encoding:** every name and description is URL-encoded, so spaces, commas, and symbols (for example `Dinner, drinks & tip`) cannot break the format.
- **Safe save (F4):** the trip is written to a temporary file in the same folder and then moved over the old file in one atomic step. If anything fails, the temporary file is deleted and the previous save stays complete.
- **Checked loading:** a missing, corrupt, or inconsistent file throws `IOException`. Problems in a record name the line number; problems with the trip as a whole (for example a Settled trip with unpaid balances) are reported as invalid trip data. Every member and expense is rebuilt through the normal rules, so a hand-edited file cannot create an invalid trip.

## 7. Importing a bank file

`CsvBankImporter` reads a bank export with the header `date,description,amount`. A fictional sample is in [`sample-data/bank-export.csv`](sample-data/bank-export.csv):

```
date,description,amount
2026-11-20,THE UNIQLO SHOP MOA,40.00
2026-11-20,"Joe's Diner, NYC",62.50
2026-11-21,GAS STATION 42,55
```

- **Commas in descriptions:** the date is everything before the first comma and the amount is everything after the last comma, so a description like `"Joe's Diner, NYC"` is read correctly. Surrounding quotes are removed.
- **Exact amounts:** amounts are parsed as text into whole cents (`40` → 4000, `40.5` → 4050), never through `double`. More than two decimals, negatives, zero, and non-numbers are rejected.
- **Excel files:** a hidden byte-order mark at the start of the file is ignored, so CSV files saved from Excel still import.
- **Whole-file problems (F1):** a missing or unreadable file, or a wrong or missing header, throws `IOException` and nothing is imported.
- **Bad rows (F2):** each invalid row is collected with its line number and reason, while valid rows are still returned. The menu then asks whether to import the good rows only.
- **Read only:** the importer never changes the trip. Each reviewed row is added through `TripLedger.addExpense`, so all trip rules still apply.
- **All or nothing:** the menu checks the payer before reading the file, then asks who shares each row and only adds the rows once every answer is in. An invalid or repeated selection (for example `9`, or `2,2`) is asked again instead of stopping the import, and cancelling partway adds nothing.

## 8. Notifications and money

**Notifications (Observer pattern):** `TripLedger` keeps a list of `TripObserver`s. When the trip is finished, it updates its status first and then calls `tripFinished(plan)` on every observer. `ConsoleNotifier` is the observer the app uses; it prints one line per transfer:

```
Sara, you owe Liam $14.50
Brian, you owe Liam $5.50
```

`TripLedger` never prints anything itself, so another kind of notification (for example an email or a pop-up) can be added as a new observer without changing `TripLedger`. Observers are not saved to the file, so the menu attaches the notifier again after loading a trip.

**Money:** `Money.format` turns cents into text using whole-number math only (`1450` → `$14.50`), always with a dot, no matter the computer's language settings. `Money.parseCents` turns text into cents (`14.5` → `1450`) and is shared by the menu and the CSV importer, so every amount follows the same rules.

## 9. Build and run

Requirements: JDK 26. Maven is not needed; the project includes the Maven wrapper.

```bash
# Windows
.\mvnw.cmd clean verify javadoc:javadoc   # build, run all tests, check Javadoc
.\mvnw.cmd compile exec:java               # run the app

# macOS / Linux
./mvnw clean verify javadoc:javadoc
./mvnw compile exec:java
```

Every push is built and tested automatically by GitHub Actions (`.github/workflows/ci.yml`).

**Versions used:** JDK 26 (Eclipse Temurin 26 in CI), Maven 3.9.9 through the supplied wrapper, JUnit Jupiter 6.1.3, JaCoCo 0.8.15. The coverage report is written to `target/site/jacoco/index.html` by the build.

## 10. Using the app

The app shows a numbered menu:

```
1) Add member
2) Add expense
3) Import bank CSV
4) Show balances
5) Who owes whom
6) Finish trip
7) Record payment
8) Save
9) Load
0) Quit
```

- **Choosing who shares an expense:** the app lists the members with numbers. Type `0` for everyone, or the numbers of the people sharing it separated by commas (for example `2,3`).
- **Amounts:** type dollars, with or without cents (`20`, `14.5`, `14.50`).
- **Saving:** option 8 saves the trip to `trip.txt` in the folder the app was started from; option 9 loads it back.
- **Errors:** any invalid input shows `Error:` with the reason and returns to the menu without changing the trip.

**Example (the hand-worked example from the tests):** Liam pays \$20 for gas shared by Brian and Sara, and Brian pays \$9 for snacks shared by Brian and Sara. Option 5 then shows:

```
Settlement plan:
Sara pays Liam $14.50
Brian pays Liam $5.50
```

The app is built with dependency injection: `Main` creates the ledger, the repository, the importer, and the input and output streams, and passes them into `ConsoleApp`. This lets the tests run the whole menu with typed-in input, captured output, and an in-memory repository.

## 11. Design documents

| Document | What it contains |
|---|---|
| [UML class diagram](docs/uml.md) | Every class, its main fields and methods, and how the classes connect |
| [Design rationale](docs/design-rationale.md) | Why each pattern was chosen, the alternatives, the costs, and the known limitations |
| [Requirements-to-test map](docs/test-map.md) | Every use case, rule and failure from this README, with the tests that prove it (107 tests) |
| [AI Assistance Log](docs/ai-log.md) | What AI was used for, and how its output was checked |

## 12. Video walkthrough

[Watch the code walkthrough (19:59, York University sign-in)](<https://yuoffice-my.sharepoint.com/:v:/r/personal/ahmad43_yorku_ca/_layouts/15/stream.aspx?id=%2Fpersonal%2Fahmad43_yorku_ca%2FDocuments%2FCSSD2101%20PROJECT%20VID.mp4&share=cQrGwCDVSD00T7RSV1uilR33EgUDvU08AbpRtAidDkwFDUUZ7Q&nav=eyJyZWZlcnJhbEluZm8iOnsicmVmZXJyYWxBcHAiOiJPbmVEcml2ZUZvckJ1c2luZXNzIiwicmVmZXJyYWxBcHBQbGF0Zm9ybSI6IldlYiIsInJlZmVycmFsTW9kZSI6InZpZXciLCJyZWZlcnJhbFZpZXciOiJNeUZpbGVzTGlua0NvcHkifX0>)

| Time | Part |
| --- | --- |
| 0:00 | Scope: the problem, use cases, rules and failure behaviour |
| 2:52 | Design and code: UML, `TripLedger`, Strategy, Repository, Observer, dependency injection |
| 8:39 | Behaviour and failures: the app running, including invalid input, save and load, and a CSV with bad rows |
| 16:24 | Tests and reproducibility: versions, the full build, test examples, the test map, CI |
| 19:30 | Limitations |

## 13. Work plan and process

Each piece of work is a GitHub issue. Each issue is done on its own branch, tested, reviewed by me in a pull request, and merged into `main`.

| Issue | Work | Target | Status |
|---|---|---|---|
| #1 | Requirements and API contracts (this README) | Dec 1 | Done |
| #2 | `Member` and `Expense` with split rules (R1, R3, R4) | Dec 2 | Done |
| #3 | `BalanceCalculator`: balances (R0) | Dec 3 | Done |
| #4 | Settle-up netting (Strategy) | Dec 3 | Done |
| #5 | `TripLedger`: payments, membership, lifecycle (R2, F3, R5) | Dec 4 | Done |
| #6 | Save and load (Repository, safe save) (F4) | Dec 4 | Done |
| #7 | CSV bank import with review (F1, F2) | Dec 5 | Done |
| #8 | Notifications (Observer) and console menu (F5) | Dec 5 | Done |
| #9 | UML, design rationale, requirements-to-test map, AI log | Dec 6 | Done |
| #10 | Video and ePortfolio | Dec 8 | Done |

## 14. Contributions and sources

- **Team:** individual project (approved by the instructor). I do all planning, coding, testing, and review. Self-review through pull requests replaces peer code review, as approved.
- **Reused:** the Maven wrapper, plugin versions, and build settings come from the course's Lab 5 starter project. The safe-save idea (temporary file plus atomic move) was first used in my Lab 4; it is rewritten here for this project.
- **AI assistance:** see the [AI Assistance Log](docs/ai-log.md).
