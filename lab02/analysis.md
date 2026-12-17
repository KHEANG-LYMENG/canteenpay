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