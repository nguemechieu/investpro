# JavaFX Phase 1 — first measured CI baseline

Exact draft head `a24387465e58f9002bf05ee0fd19777fa4c1801a`.
Evidence: [Java CI job](https://github.com/nguemechieu/investpro/actions/runs/51370700677/jobs/158714486923),
[Docker job](https://github.com/nguemechieu/investpro/actions/runs/51370700768/jobs/158714486632),
[coverage artifact](https://github.com/nguemechieu/investpro/actions/runs/51370700677).

- Clean Docker build succeeded, correcting missing local inputs.
- Java compilation and test discovery succeeded. 855 tests ran (1 assertion
  failure, 3 errors, 1 skipped). This is not a passing suite.
- JaCoCo aggregate: 22,454 covered / 104,041 application lines =
  **21.5819%**. Mandatory minimum remains 80%.
- Actual gap is 60,779 additional covered lines at unchanged denominator.
  This is the JavaFX repository's own baseline, not another desktop client's
  coverage. Failed tests were included in this first real measurement.

## Corrective change

The three AssistantTelegramSettings errors were caused by a mismatch
between the preference keys written by SettingsPanel and those read during
assistant startup. Use the current saved keys, null-safe fallback for
historical keys, and explicitly honor disabled notification settings.
A configured chat ID must not become an observed notification destination:
selection now requires an authorized private-chat update, preserves sender
identity for revalidation, and clears that evidence on reconfiguration.
Invalid nonempty chat restrictions fail closed. A preferred destination is
not an authorization grant. Retain explicit legacy restrictions and avoid
new provider calls or token storage.

The correction adds tests for configuration precedence, absent settings,
unchanged user/chat allow-lists, disabled settings, unauthorized updates,
authorized discovery, and revocation. Ten standalone Java 27 preference assertions passed locally using isolated
Preferences (no actual provider calls). Full follow-up CI must verify all
tests, including the original four failures; no gate changes or test
exclusions are made.

## Coverage improvement order

Measured aggregate per-package LINE counters, sorted here by focused risk
and high missed-line counts. Generated gRPC sources remain included in the measured denominator; do not remove
source or alter the required gate to obtain a passing number.

| Existing package | Covered | Missed | Coverage |
| --- | ---: | ---: | ---: |
| ui | 701 | 12,033 | 5.50% |
| ui/panels | 815 | 9,194 | 8.14% |
| ui/charts | 165 | 3,622 | 4.36% |
| exchange/oanda | 234 | 2,367 | 9.00% |
| exchange/coinbase | 1,808 | 2,094 | 46.34% |
| exchange/stellar | 372 | 1,493 | 19.95% |
| exchange/ibkr | 1,412 | 2,499 | 36.10% |
| core | 481 | 1,855 | 20.59% |
| transfer | 87 | 1,026 | 7.82% |
| risk | 98 | 992 | 8.99% |
| strategy/lab | 766 | 1,375 | 35.78% |
| ai/local/grpc/generated | 115 | 8,320 | 1.36% |

The largest missed source unit is TradingDesk.java (10,111 missed lines;
75 covered). CandleStickChart.java has 2,850 missed lines. A professional
native shell cannot be stabilized by padding tests for unimportant getters.
Keep behavior while extracting testable workspace/controller modules;
cover real order-ticket validation, session authority, state transitions,
cancel/reconcile without replay, provider failure, chart rendering and
native UI responsiveness. Add deterministic provider contract tests with
mock HTTP/WebSocket servers for OANDA, Coinbase, Stellar and IBKR.
Test risk and transfer workflows before any migration to live execution.
Exercise generated gRPC contracts through real isolated client/server
integration, rather than fabricating coverage or excluding them.

Continue incremental, measured improvement. Phase 1 is incomplete until
actual Java coverage and functional tests pass; native launch/performance,
installer verification, shared identity and cloud execution must be verified
independently. No production transaction, provider permission, or release
is authorized by these test results.
