# Requirements-to-Test Map

Every use case (U), rule (R) and failure (F) from the README, with the tests that prove it. Test names are `TestClass.method`. All 107 tests run on every push through GitHub Actions.

## Use cases

| # | Requirement | Tests |
|---|---|---|
| U1 | Add members; duplicate names (any capitalization) rejected | `TripLedgerTest.addsMembers`, `TripLedgerTest.rejectsDuplicateMembersWithoutChangingList`, `MemberTest.namesThatDifferOnlyInCapitalsAreTheSameMember`, `MemberTest.surroundingSpacesAreIgnored`, `MemberTest.blankOrNullNamesAreRejected`, `MemberTest.namesContainingOnlyDigitsAreRejected`, `MemberTest.namesContainingLettersAndDigitsAreAllowed` |
| U2 | Record an expense split among everyone, just the payer, or selected members | `TripLedgerTest.addsExpensesAndUpdatesBalances`, `ExpenseTest.evenSplitGivesEqualShares`, `ExpenseTest.smallestAmountAndSinglePersonSplit`, `ConsoleAppTest.addsMembersAndExpense` |
| U3 | Import a bank CSV and choose who shares each row | `CsvBankImporterTest.readsValidRowsCorrectly`, `CsvBankImporterTest.handlesCommasInsideDescriptions`, `CsvBankImporterTest.parsesDifferentAmountFormats`, `CsvBankImporterTest.handlesUtf8BomInHeader`, `CsvBankImporterTest.skipsBlankLines`, `ConsoleAppTest.importsValidCsvRowsWhenConfirmed`, `ConsoleAppTest.invalidCsvSplitSelectionIsAskedAgain`, `ConsoleAppTest.duplicateCsvSplitSelectionIsAskedAgain` |
| U4 | Finish the trip; everyone is notified of what they owe | `TripLedgerTest.finishChangesStatus`, `TripLedgerTest.observerIsNotifiedWhenTripFinishes`, `TripLedgerTest.observerReceivesEmptyPlanWhenTripSettlesImmediately`, `ConsoleNotifierTest.printsSettlementNotifications`, `ConsoleNotifierTest.emptyPlanPrintsNothing`, `ConsoleAppTest.finishingTripPrintsNotifications` |
| U5 | See who pays whom | `GreedySettlementStrategyTest.settlesHandExample`, `GreedySettlementStrategyTest.netsOpposingBalancesIntoOneTransfer`, `TripLedgerTest.createsCorrectSettlementPlan`, `ConsoleAppTest.handExampleDisplaysCorrectSettlementPlan` |
| U6 | Record full or partial payments; trip becomes Settled at \$0 | `TripLedgerTest.acceptsPartialPayment`, `TripLedgerTest.acceptsExactPayment`, `TripLedgerTest.payingEverythingChangesStatusToSettled`, `BalanceCalculatorTest.paymentsUpdateBalancesCorrectly`, `ConsoleAppTest.recordsPaymentsAndDisplaysZeroBalancesThroughMenu` |
| U7 | A late expense reopens the trip; finishing again re-notifies | `TripLedgerTest.addingExpenseAfterFinishingReopensTrip`, `TripLedgerTest.addingExpenseAfterSettlementReopensTrip`, `TripLedgerTest.observerIsNotifiedAgainWithNewPlanAfterReopening` |

## Rules

| # | Rule | Tests |
|---|---|---|
| R0 | Balances always add up to \$0 | `BalanceCalculatorTest.balancesFromExpensesSumToZero`, `BalanceCalculatorTest.memberWithNoExpensesHasZeroBalance`, `TripLedgerTest.balancesAlwaysSumToZero`, `GreedySettlementStrategyTest.rejectsBalancesThatDoNotSumToZero`, `GreedySettlementStrategyTest.applyingTransfersClearsAllBalances` |
| R1 | An expense amount is greater than \$0 | `ExpenseTest.zeroOrNegativeAmountIsRejected`, `BankRowTest.rejectsZeroAmount`, `BankRowTest.rejectsNegativeAmount`, `MoneyTest.rejectsInvalidAmounts` |
| R2 | A payment is greater than \$0 and cannot exceed what is owed | `TripLedgerTest.rejectsPaymentOneCentOverAmountOwed`, `TripLedgerTest.rejectsPaymentToSomeoneNotOwedWithoutChangingState`, `TripLedgerTest.rejectsPaymentWhileTripIsActive`, `TransferTest.rejectsZeroOrNegativeAmount`, `TransferTest.rejectsSamePerson`, `TransferTest.rejectsSamePersonWithDifferentCapitalization`, `TransferTest.createsValidTransfer` |
| R3 | Split members are trip members, the split is not empty, no duplicates | `ExpenseTest.emptySplitIsRejected`, `ExpenseTest.duplicateMemberInSplitIsRejected`, `TripLedgerTest.rejectsUnknownSplitMemberWithoutChangingExpensesOrBalances`, `BalanceCalculatorTest.expenseWithUnknownMemberIsRejected` |
| R4 | Shares add up exactly; leftover cents go one each to the first people | `ExpenseTest.evenSplitGivesEqualShares`, `ExpenseTest.leftoverCentsGoOneEachToTheFirstPeople`, `ExpenseTest.smallestAmountAndSinglePersonSplit` |
| R5 | A late expense reopens a Finished or Settled trip | `TripLedgerTest.addingExpenseAfterFinishingReopensTrip`, `TripLedgerTest.addingExpenseAfterSettlementReopensTrip`, `TripLedgerTest.finishingTwiceIsRejected`, `TripLedgerTest.failedSecondFinishDoesNotNotifyAgain` |

## Failures (each test also checks that nothing changed)

| # | Failure | Tests |
|---|---|---|
| F1 | Bank file missing, unreadable, or wrong header → error, nothing imported | `CsvBankImporterTest.missingFileThrowsIOException`, `CsvBankImporterTest.wrongHeaderThrowsIOException`, `CsvBankImporterTest.emptyFileThrowsIOException` |
| F2 | Bad rows are listed with reasons; the user imports good rows or cancels | `CsvBankImporterTest.collectsInvalidAmountsWithLineNumbers`, `CsvBankImporterTest.collectsInvalidDates`, `CsvBankImporterTest.keepsGoodRowsAndCollectsBadRowsInMixedFile`, `CsvBankImporterTest.collectsRowWithOneCommaAsBadRow`, `ConsoleAppTest.cancelsCsvImportWhenInvalidRowsAreRejected`, `ConsoleAppTest.importsValidCsvRowsWhenConfirmed` |
| F3 | Someone not in the trip is rejected | `TripLedgerTest.rejectsUnknownPayerWithoutChangingExpensesOrBalances`, `TripLedgerTest.rejectsUnknownSplitMemberWithoutChangingExpensesOrBalances`, `TripLedgerTest.restoreRejectsExpenseWithUnknownMember`, `BalanceCalculatorTest.paymentWithUnknownMemberIsRejected` |
| F4 | A failed save keeps the previous file; a bad file fails to load with a clear error | `FileTripRepositoryTest.failedSavePreservesPreviousFileAndDeletesTemporaryFile`, `FileTripRepositoryTest.loadingMissingFileThrowsIOException`, `FileTripRepositoryTest.badHeaderThrowsIOException`, `FileTripRepositoryTest.corruptRecordReportsLineNumber`, `FileTripRepositoryTest.invalidAmountReportsLineNumber`, `FileTripRepositoryTest.inconsistentSettledTripThrowsIOException` |
| F5 | Invalid menu input shows an error and changes nothing | `ConsoleAppTest.invalidAmountDoesNotAddExpense`, `ConsoleAppTest.invalidCsvSplitSelectionIsAskedAgain`, `ConsoleAppTest.duplicateCsvSplitSelectionIsAskedAgain`, `ConsoleAppTest.menuIsShownBeforeAnyInput` |

## Design features

| Feature | Tests |
|---|---|
| Saving and loading (Repository) | `FileTripRepositoryTest.savesAndLoadsTripCorrectly`, `FileTripRepositoryTest.savesAndLoadsTripWithNoExpenses`, `FileTripRepositoryTest.preservesNamesAndDescriptionsWithSpecialCharacters`, `ConsoleAppTest.saveLoadAndFinishKeepsNotificationsWorking` |
| Settle-up algorithm (Strategy) | `TripLedgerTest.usesInjectedSettlementStrategy`, `GreedySettlementStrategyTest.usesAtMostNMinusOneTransfers`, `GreedySettlementStrategyTest.resolvesTiesByMapOrder`, `GreedySettlementStrategyTest.returnsEmptyListWhenEveryoneIsSettled` |
| Notifications (Observer) | `TripLedgerTest.rejectsNullObserver`, `ConsoleNotifierTest.rejectsNullPrintStream` (plus the U4 and U7 tests) |
| Read-only copies | `ExpenseTest.changingTheOriginalListDoesNotChangeTheExpense`, `TripLedgerTest.paymentsReturnsReadOnlyCopy`, `GreedySettlementStrategyTest.doesNotChangeCallersMap` |
| Null arguments rejected | `ExpenseTest.nullArgumentsAreRejected`, `BalanceCalculatorTest.nullArgumentsAreRejected`, `GreedySettlementStrategyTest.rejectsNullBalances`, `TransferTest.rejectsNullArguments`, `BankRowTest.rejectsNullDate`, `BankRowTest.rejectsNullDescription`, `BankRowTest.rejectsBlankDescription` |
| Exact money handling | `MoneyTest.formatsCents`, `MoneyTest.parsesAmounts`, `MoneyTest.rejectsNegativeFormattingAmount`, `MoneyTest.formatsCorrectlyRegardlessOfLocale` |
| App starts and quits | `MainTest.mainPrintsTheApplicationTitle`, `ConsoleAppTest.quitsWhenZeroIsEntered` |

## Not covered by an automated test

- **F1, reading fails partway through the file.** This is hard to simulate in a unit test. It is handled by design: the importer only returns a result after the whole file is read, and it never changes the trip, so an `IOException` partway through means nothing is imported.
- **U5, "for any member".** The app shows the full settlement plan, which lists every member's payments in and out, rather than a separate view per member.
