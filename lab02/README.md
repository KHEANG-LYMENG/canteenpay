# Lab-02: Verification, testing, and static analysis

Pair: KHEANG Lymeng (KHEANG-LYMENG), NAT Chamnan (NatChamnan)

## Files changed in this lab

| File                                                                          | New or changed | What and why                                                                                                                                                                |
| ----------------------------------------------------------------------------- | -------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `canteen-core/pom.xml`                                                      | changed        | Added `spotbugs-maven-plugin` 4.9.8.5 (`5a96265`); Challenge: added `spotbugs-annotations` 4.9.8 (`provided`) and `<failOnError>true</failOnError>` (`7e85c3a`) |
| `canteen-core/src/main/java/edu/itc/canteen/core/Wallet.java`               | changed        | Installed Lab-02 build (`5d6d818`); fixed `IS2_INCONSISTENT_SYNC` (`fd16f8d`); Challenge: annotated `charge()` with `@CheckReturnValue` (`7e85c3a`)             |
| `canteen-core/src/main/java/edu/itc/canteen/core/PurchaseService.java`      | changed        | Installed Lab-02 build (`5d6d818`); restored `if (!wallet.charge(charged))` guard throwing `INSUFFICIENT_BALANCE` (`fd16f8d`)                                       |
| `canteen-core/src/main/java/edu/itc/canteen/core/SubsidyPolicy.java`        | changed        | Installed Lab-02 build (`5d6d818`); fixed `NP_NULL_ON_SOME_PATH` with `if (meal == null) return 0;` (`fd16f8d`)                                                     |
| `canteen-core/src/main/java/edu/itc/canteen/core/RefundPolicy.java`         | changed        | Installed Lab-02 build (`5d6d818`); fixed `MS_SHOULD_BE_FINAL` by restoring `final` on `LATE_FEE` (`fd16f8d`)                                                     |
| `canteen-core/src/main/java/edu/itc/canteen/core/Card.java`                 | changed        | Challenge: suppressed `UWF_FIELD_NOT_INITIALIZED_IN_CONSTRUCTOR` on `verifyPin` with checkable `ACTIVE`-state justification (`7e85c3a`)                             |
| `canteen-core/src/main/java/edu/itc/canteen/core/Settlement.java`           | changed        | Challenge: added `stalls = List.copyOf(stalls);` compact constructor on `Settlement.Report` to eliminate `EI_EXPOSE_REP` / `EI_EXPOSE_REP2` (`7e85c3a`)           |
| `canteen-core/src/test/java/edu/itc/canteen/core/WalletTest.java`           | changed        | Replaced with the 4 Lab-02 boundary and validation tests for `Wallet` (`fd16f8d`)                                                                                       |
| `canteen-core/src/test/java/edu/itc/canteen/core/CardTest.java`             | new            | Added 4 state-lifecycle, PIN-lockout, and expiry tests for `Card` (`fd16f8d`)                                                                                           |
| `canteen-core/src/test/java/edu/itc/canteen/core/PurchaseServiceTest.java`  | new            | Added 4 purchase-rejection, subsidy-basket, and daily-limit tests for `PurchaseService` (`fd16f8d`)                                                                     |
| `canteen-core/src/test/java/edu/itc/canteen/core/WalletVisibilityTest.java` | new            | Challenge: added 200-run 3-thread visibility test on `Wallet` (`7e85c3a`)                                                                                               |
| `lab02/vv-classification.md`                                                | new            | Task 1: validation vs. verification classification of 12 checks and 2 border cases (`5a96265`, `ba1b9ce`)                                                               |
| `lab02/testing-vs-analysis.md`                                              | new            | Task 2: testing vs. analysis flowchart decisions on 4 CanteenPay properties (`ed09ffb`)                                                                                   |
| `lab02/spotbugs-findings.md`                                                | new            | Task 3: SpotBugs Lab-01 baseline and Lab-02 findings table (2 faults, 3 smells, 1 false alarm) (`5d6d818`, `7e85c3a`)                                                   |
| `lab02/principles.md`                                                       | new            | Task 4: Pezzè & Young's six principles mapped to 6 distinct classes (`1faa4f2`)                                                                                          |
| `lab02/analysis.md`                                                         | new            | Task 5 & Challenge: before/after numbers, "what found what" matrix, testing vs. analysis argument, and Challenge experiments (`0b60ffe`, `7e85c3a`)                     |
| `lab02/README.md`                                                           | new            | Task 5 & Challenge: record of files changed, reused Lab-01 code, change log, and attribution (`6089bfc`, `7e85c3a`)                                                     |

## Reused from earlier labs

- **Production classes unchanged from Lab-01 (`f0920d8`, 15 classes):** `AcademicCalendar.java`, `CardNumber.java`, `CardState.java`, `CardType.java`, `Category.java`, `Channel.java`, `DailyLedger.java`, `DailyLimitPolicy.java`, `Item.java`, `Menu.java`, `PurchaseRejectedException.java`, `Receipt.java`, `RefundService.java`, `TopUpPolicy.java`, and `Transaction.java` (`Card.java` and `Settlement.java` were reused unchanged through Task 5 and updated only in the Challenge).
- **Test classes unchanged from Lab-01 (4 classes, 22 tests):** `ProjectSmokeTest.java` (`f0920d8`, 1 test), `TopUpPolicyTest.java` (`440a2da`, 7 tests), `SubsidyPolicyTest.java` (`37d20af`, 12 tests), and `SettlementImpactTest.java` (`d3f73aa`, 2 tests).

## Change log

| Lab    | Date       | Change                                                                                                                                                                                                                                                        |
| ------ | ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| lab-02 | 2026-12-17 | SpotBugs 4.9.8.5 added, 3 faults and 1 smell fixed, 12 tests added (`fd16f8d`); Challenge (`7e85c3a`): `@CheckReturnValue`, suppression & `List.copyOf` (`BugInstance size is 0`, `failOnError=true`), `WalletVisibilityTest` (234 tests green) |

## Who did what

| Task                                  | Student                    | Commit(s)                                                                                 |
| ------------------------------------- | -------------------------- | ----------------------------------------------------------------------------------------- |
| Setup, Task 1, Task 3, Task 4, Task 5 | KHEANG Lymeng              | `5a96265`, `ba1b9ce`, `5d6d818`, `1faa4f2`, `fd16f8d`, `0b60ffe`, `6089bfc` |
| Task 2                                | NAT Chamnan                | `ed09ffb`                                                                               |
| Challenge                             | KHEANG Lymeng, NAT Chamnan | `7e85c3a`                                                                               |
