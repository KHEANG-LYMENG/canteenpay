# Lab-02: Verification, testing, and static analysis

Pair: KHEANG Lymeng (KHEANG-LYMENG), NAT Chamnan (NatChamnan)

## Files changed in this lab

| File                                                                         | New or changed | What and why                                                                                                                |
| ---------------------------------------------------------------------------- | -------------- | --------------------------------------------------------------------------------------------------------------------------- |
| `canteen-core/pom.xml`                                                     | changed        | Added `spotbugs-maven-plugin` 4.9.8.5 (SpotBugs 4.9.8, effort `Max`, threshold `Low`, phase `verify`) (`5a96265`) |
| `canteen-core/src/main/java/edu/itc/canteen/core/Wallet.java`              | changed        | Installed Lab-02 build (`5d6d818`); fixed `IS2_INCONSISTENT_SYNC` by restoring `synchronized` on `balance()`        |
| `canteen-core/src/main/java/edu/itc/canteen/core/PurchaseService.java`     | changed        | Installed Lab-02 build (`5d6d818`); restored `if (!wallet.charge(charged))` guard throwing `INSUFFICIENT_BALANCE`     |
| `canteen-core/src/main/java/edu/itc/canteen/core/SubsidyPolicy.java`       | changed        | Installed Lab-02 build (`5d6d818`); fixed `NP_NULL_ON_SOME_PATH` with `if (meal == null) return 0;`                   |
| `canteen-core/src/main/java/edu/itc/canteen/core/RefundPolicy.java`        | changed        | Installed Lab-02 build (`5d6d818`); fixed `MS_SHOULD_BE_FINAL` by restoring `final` on `LATE_FEE`                   |
| `canteen-core/src/test/java/edu/itc/canteen/core/WalletTest.java`          | changed        | Replaced with the 4 Lab-02 boundary and validation tests for `Wallet`                                                     |
| `canteen-core/src/test/java/edu/itc/canteen/core/CardTest.java`            | new            | Added 4 state-lifecycle, PIN-lockout, and expiry tests for `Card`                                                         |
| `canteen-core/src/test/java/edu/itc/canteen/core/PurchaseServiceTest.java` | new            | Added 4 purchase-rejection, subsidy-basket, and daily-limit tests for `PurchaseService`                                   |
| `lab02/vv-classification.md`                                               | new            | Task 1: validation vs. verification classification of 12 checks and 2 border cases (`5a96265`, `ba1b9ce`)               |
| `lab02/testing-vs-analysis.md`                                             | new            | Task 2: testing vs. analysis flowchart decisions on 4 CanteenPay properties (`ed09ffb`)                                   |
| `lab02/spotbugs-findings.md`                                               | new            | Task 3: SpotBugs Lab-01 baseline and Lab-02 findings table (2 faults, 3 smells, 1 false alarm) (`5d6d818`)                |
| `lab02/principles.md`                                                      | new            | Task 4: Pezzè & Young's six principles mapped to 6 distinct classes (`1faa4f2`)                                          |
| `lab02/analysis.md`                                                        | new            | Task 5: before/after numbers, "what found what" matrix, and testing vs. analysis argument                                   |
| `lab02/README.md`                                                          | new            | Task 5: record of files changed, reused Lab-01 code, change log, and attribution                                            |

## Reused from earlier labs

- **Production classes unchanged from Lab-01 (`f0920d8`, 17 classes):** `AcademicCalendar.java`, `Card.java`, `CardNumber.java`, `CardState.java`, `CardType.java`, `Category.java`, `Channel.java`, `DailyLedger.java`, `DailyLimitPolicy.java`, `Item.java`, `Menu.java`, `PurchaseRejectedException.java`, `Receipt.java`, `RefundService.java`, `Settlement.java`, `TopUpPolicy.java`, and `Transaction.java` (`Card.java` and `Settlement.java` retain the 3 baseline SpotBugs warnings until the Challenge).
- **Test classes unchanged from Lab-01 (4 classes, 22 tests):** `ProjectSmokeTest.java` (`f0920d8`, 1 test), `TopUpPolicyTest.java` (`440a2da`, 7 tests), `SubsidyPolicyTest.java` (`37d20af`, 12 tests), and `SettlementImpactTest.java` (`d3f73aa`, 2 tests).

## Change log

| Lab    | Date       | Change                                                                                                                                  |
| ------ | ---------- | --------------------------------------------------------------------------------------------------------------------------------------- |
| lab-02 | 2026-12-17 | SpotBugs 4.9.8.5 added, 3 faults and 1 smell fixed, 12 tests added (`mvn verify`: 34 tests, 0 failures, 3 baseline SpotBugs warnings) |

## Who did what

| Task                                  | Student       | Commit(s)                                                       |
| ------------------------------------- | ------------- | --------------------------------------------------------------- |
| Setup, Task 1, Task 3, Task 4, Task 5 | KHEANG Lymeng | `5a96265`, `ba1b9ce`, `5d6d818`, `1faa4f2`, `fd16f8d` |
| Task 2, Task 5                        | NAT Chamnan   | `ed09ffb`                                                     |
