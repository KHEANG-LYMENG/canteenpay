# Lab-02 analysis: what testing revealed, what analysis revealed

Pair: KHEANG Lymeng, NAT Chamnan. Numbers from our runs on the Lab-02 build, then after the fixes.

## Numbers

| Measure | Lab-02 build | After our fixes |
|---------|--------------|-----------------|
| SpotBugs warnings (High / Medium / Low / total) | 1 / 3 / 2 / 6 | 0 / 2 / 1 / 3 |
| Tests run / failures / errors (`mvn test`) | 34 / 1 / 2 | 34 / 0 / 0 |

Failing tests on the Lab-02 build (name: first line of the message):
- `PurchaseServiceTest.insufficientBalanceIsRejectedAndNothingIsCharged`: `java.lang.AssertionError: Expecting code to raise a throwable.`
- `PurchaseServiceTest.basketWithoutMealGetsNoSubsidy`: `java.lang.NullPointerException: Cannot invoke "edu.itc.canteen.core.Item.price()" because "meal" is null`
- `SubsidyPolicyTest.aBasketWithoutAMealGetsNothing`: `java.lang.NullPointerException: Cannot invoke "edu.itc.canteen.core.Item.price()" because "meal" is null`

Summary after fixes (`mvn verify`):
```text
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.082 s -- in edu.itc.canteen.core.CardTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in edu.itc.canteen.core.ProjectSmokeTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.029 s -- in edu.itc.canteen.core.SettlementImpactTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in edu.itc.canteen.core.PurchaseServiceTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in edu.itc.canteen.core.TopUpPolicyTest
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in edu.itc.canteen.core.SubsidyPolicyTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in edu.itc.canteen.core.WalletTest
[INFO] Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
[INFO] --- spotbugs:4.9.8.5:check (spotbugs-check) @ canteen-core ---
[INFO] BugInstance size is 3
[INFO] Total bugs: 3
[ERROR] Low: Card.pin not initialized in constructor and dereferenced in edu.itc.canteen.core.Card.verifyPin(String, LocalDate) [edu.itc.canteen.core.Card] At Card.java:[line 60] UWF_FIELD_NOT_INITIALIZED_IN_CONSTRUCTOR
[ERROR] Medium: edu.itc.canteen.core.Settlement$Report.stalls() may expose internal representation by returning Settlement$Report.stalls [edu.itc.canteen.core.Settlement$Report] At Settlement.java:[line 18] EI_EXPOSE_REP
[ERROR] Medium: new edu.itc.canteen.core.Settlement$Report(List, long, long, long, long, long, long, long) may expose internal representation by storing an externally mutable object into Settlement$Report.stalls [edu.itc.canteen.core.Settlement$Report] At Settlement.java:[line 1] EI_EXPOSE_REP2
```

## What found what

| Seeded fault or smell (class:line, one line) | Found by a test? (which) | Found by SpotBugs? (pattern) | Found by both / one / neither |
|----------------------------------------------|--------------------------|------------------------------|-------------------------------|
| `PurchaseService.java:39` — ignored `false` from `wallet.charge(charged)` (fault) | Yes (`PurchaseServiceTest.insufficientBalanceIsRejectedAndNothingIsCharged`) | No (silent) | One (test only) |
| `SubsidyPolicy.java:38` — `meal.price()` dereferenced when no `MEAL` in basket (fault) | Yes (`PurchaseServiceTest.basketWithoutMealGetsNoSubsidy`, `SubsidyPolicyTest.aBasketWithoutAMealGetsNothing`) | Yes (`NP_NULL_ON_SOME_PATH`) | Both |
| `Wallet.java:20` — `balance()` missing `synchronized` while writers lock `this` (fault) | No (`WalletTest` runs single-threaded) | Yes (`IS2_INCONSISTENT_SYNC`) | One (SpotBugs only) |
| `RefundPolicy.java:17` — `LATE_FEE` missing `final` (smell) | No (no test mutates `LATE_FEE`) | Yes (`MS_SHOULD_BE_FINAL`) | One (SpotBugs only) |
| `PurchaseService.java:31-42` — non-atomic check-charge-record race across `DailyLedger`/`Wallet` & untested `RefundPolicy` boundaries | No (single-threaded suite; 0 `RefundPolicy` tests) | No (single-field lock checks only) | Neither |

## Argument

Testing and static analysis caught disjoint fault classes on `canteen-core`. **Tests** should verify domain specifications (`PurchaseService` rejection rules, `Card` PIN/expiry lifecycle, `Wallet` arithmetic boundaries, `SubsidyPolicy` and `RefundPolicy` partitions), because SpotBugs cannot infer business rules and completely missed the dropped `INSUFFICIENT_BALANCE` guard at `PurchaseService.java:39`. **SpotBugs** should check structural safety, path-sensitive nullness, and single-field lock discipline, because it caught both `Wallet.balance()` (`IS2_INCONSISTENT_SYNC`) and `RefundPolicy.LATE_FEE` (`MS_SHOULD_BE_FINAL`) when all single-threaded unit tests were blind to them, and also flagged `SubsidyPolicy:38` (`NP_NULL_ON_SOME_PATH`) without executing code.

Each clean run still carries inaccuracy. Passing `34/34` tests is **optimistically inaccurate**: tests sample only finite values and single-threaded executions, proving nothing about untested rules (`RefundPolicy` has zero tests yet) or concurrent races (`Wallet.balance()` before the fix). Likewise, SpotBugs leaving only the 3 baseline warnings (`UWF_FIELD_NOT_INITIALIZED_IN_CONSTRUCTOR` at `Card:60` and the two `Settlement$Report` exposure smells) mixes **pessimistic inaccuracy** (the false alarm on `Card.pin`) with **optimistic inaccuracy** (no checks for unannotated boolean returns or cross-class invariants). Finding what **neither** caught requires adding boundary tests for `RefundPolicy`/`RefundService`, code review or `@CheckReturnValue` checks for state-changing returns, and protocol model checking plus concurrency stress tests for cross-class `PurchaseService` races.

## Challenge

- **Teaching SpotBugs `@CheckReturnValue` (`Wallet.charge`):** Adding `spotbugs-annotations:4.9.8` (`provided`) to `pom.xml` and `@CheckReturnValue` to `Wallet.charge(long)` on a scratch Lab-02 (`5d6d818`) copy increased warnings from `6` to **`7`**, adding `Medium: Return value of Wallet.charge(long) ignored in edu.itc.canteen.core.PurchaseService.purchase(...) At PurchaseService.java:[line 39] RV_RETURN_VALUE_IGNORED`. It did not appear in Task 3 because without `@CheckReturnValue` SpotBugs cannot know that a user method's `boolean` return is an obligatory refusal signal (an undeclared contract). Annotating `charge` eliminates that **optimistic inaccuracy** by moving the missed fault out of the silent cell into SpotBugs's checked contract.
- **Zero-warning gate (`failOnError = true`):** Suppressing `Card.verifyPin` (`@SuppressFBWarnings("UWF_FIELD_NOT_INITIALIZED_IN_CONSTRUCTOR")` with the `ACTIVE`-state invariant justification), adding `stalls = List.copyOf(stalls);` in `Settlement.Report`'s compact constructor, and enabling `<failOnError>true</failOnError>` gave `Tests run: 234, Failures: 0, Errors: 0, Skipped: 0`, `BugInstance size is 0`, `No errors/warnings found`, and `BUILD SUCCESS`. In a scratch copy where `Demo.payAtKiosk(Wallet)` called `w.charge(5_000)` without checking the return, `mvn verify` failed with `Total bugs: 1`, `RV_RETURN_VALUE_IGNORED` at `Demo.java:[line 4]`, and `BUILD FAILURE`.
- **Visibility experiment (`WalletVisibilityTest`):** On the synchronized `Wallet`, `WalletVisibilityTest` ran `200` repetitions (`0.130 s`; `234/234` total) with `BugInstance size is 0` (`BUILD SUCCESS`). On the scratch copy without `synchronized` on `balance()`, `WalletVisibilityTest` still passed all **`200/200` runs** (`0.124 s`; `234/234` total), while SpotBugs reported **`Total bugs: 1`** — `Low: Inconsistent synchronization of edu.itc.canteen.core.Wallet.balance; locked 88% of time ... Unsynchronized access at Wallet.java:[line 22] ... IS2_INCONSISTENT_SYNC` — and failed (`BUILD FAILURE`). Two hundred green runs do not establish the property because dynamic sampling on 64-bit hardware masks stale reads and missing JMM happens-before edges (**optimistic inaccuracy**), whereas one static SpotBugs line checks all bytecode lock coverage on `balance` at once and exposes the broken protocol.