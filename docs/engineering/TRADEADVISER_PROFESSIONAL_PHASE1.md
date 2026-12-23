# TradeAdviser Professional — Phase 1 audit and first stabilization change

Pinned JavaFX source: `cf0ef7c70caaf2a2e4e8685d67add08b45ce1cee`.
Product: TradeAdviser Professional, Multi-Asset Financial Workstation.
Corporate entity: SOPOTEK, INC. The existing internal Java package, artifact
coordinates, storage identifiers and entry points remain stable.

## Repository evidence

The existing Maven application uses Java 27 and JavaFX 27; it is not a web
wrapper. There are 1,178 main Java source files, 177 test source files,
seven message bundles, and no FXML files. Layouts are predominantly
programmatic JavaFX. The large repository also tracks 125,528 entries under
`output/`; plan artifact cleanup separately to preserve historical records.

| Area | Existing source / status | Next action |
| --- | --- | --- |
| Application | InvestProLauncher, InvestPro and OnboardingDesk; TradingDesk orchestrates many panels | Reuse native shell, incrementally extract modules |
| Charting | CandleStickChart, ChartContainer, DockableChartPanel, chart Canvas and overlays | Measure viewport rendering and synchronized layouts; retain native charts |
| Concurrency | AppExecutors, startup tasks, WebSocketOrchestrator | Probe lifecycle, reconnect, cancellation, latency and shutdown |
| Market data and providers | ExchangeFactory, ProviderCapabilities, AssetCatalogService, InstrumentMasterService | Consume shared canonical identifiers; distinguish provider/market/permission |
| Trading | ManualTradeController, ExecutionGuard, RiskEngine, provider adapters | Existing local direct-provider paths are not proof of shared financial authorization |
| Strategy / research | BacktestingService, BacktestDataValidation, strategy lifecycle and UI | Keep reproducible local research and isolate arbitrary code; shared research jobs later |
| Automation | BotRuntimeController, SmartBot, activity/recovery services | Migrate production lifecycle to authorized cloud workers; local runtime is not cloud durability |
| Identity / licensing | UserAuthService uses Java preferences and local password hashes; local licensing and FeatureGateService | Local login is not TradeAdviser identity, MFA, or TA Shield authority; replace production authorization with server contracts |
| Credentials / persistence | ExchangeCredentialResolver, SQLite Db1, local repositories | Keep only approved local cache/preferences; credentials and authoritative balances/execution stay server-side |
| Wallet, transfers and risk | Existing transfer/funding/portfolio/risk packages | Integrate shared authorized financial services; do not advertise unverified execution |
| UI / localization | Existing ThemeManager, message bundles, native navigation/workspace layout | Preserve and extend, no competing JavaFX shell |
| Distribution | Maven jar, Docker local demo, jpackage profile | Signed native installers and independent OS tests remain separate work |

No claim is made that these existing classes implement the entire target
product. This is a pinned inventory and stabilization slice, not a full
line-by-line security certification. In particular the existing local login,
direct adapter execution, local bot lifecycle, and local credential storage
cannot establish shared production eligibility. The program must keep one
authoritative backend and no automatic live orders. Do not attach actual
customer credentials to tests or demo containers. Review and rotate any
real historical credentials separately; never publish credential values.

## Verified baseline from GitHub

- [Java CI](https://github.com/nguemechieu/investpro/actions/runs/43751871333)
  packaged successfully but explicitly skipped tests.
- [Docker build](https://github.com/nguemechieu/investpro/actions/runs/43751871341)
  failed for missing local `lib/` and local SQLite seed files.
- [Coverage uploader](https://github.com/nguemechieu/investpro/actions/runs/43751871369)
  reported no coverage files. Baseline Java coverage is **unknown**, not zero
  and not 80%. Do not confuse a different desktop client's coverage with this one.

Retain the existing JDK 27 and JavaFX 27 initially. Java 25 LTS migration
requires compatibility testing, including JavaFX, dependency versions and
installers; no language downgrade or platform claim is made here. JaCoCo
0.8.16 supports Java 27 according to its [official release history](https://www.jacoco.org/jacoco/trunk/doc/changes.html).

## Implemented

1. Native startup/window, onboarding, trading desk, About and relevant
   translation labels now use the central ProductIdentity. The public
   TradeAdviser brand vector is reused and rasterized for JavaFX icon and
   splash use. Package names and existing file formats are preserved.
2. Build context no longer requires local SDK/SQLite seed files. SQLite
   creates its database on first launch; durable existing files are retained.
   Optional independently installed IBKR SDK remains optional and is not
   bundled by implication.
3. The local Docker viewer requires an explicit eight-character VNC password
   instead of an implicit default, uses a protected temporary password file
   rather than a command-line password, and binds VNC internally to loopback.
   Compose publishes the local browser viewer only on the host loopback.
   This is local development infrastructure, not a secure internet-facing
   financial terminal. Do not publish noVNC or use production credentials.
4. Maven verification runs all tests, including existing JavaFX tests under
   Xvfb in Linux CI. JaCoCo reports real application-wide LINE coverage;
   80% is a hard minimum, without excluding untested production packages.
   A separate fail-closed XML check rejects missing/empty/insufficient
   evidence. Test and coverage reports are retained even on failure.
5. Docker and Maven publication now depend on verification of the exact
   revision. Codecov consumes only a report generated by a successful
   trusted main-branch test run. Local runtime config is excluded from
   fresh test setup and future untracked environment files are ignored.

## Local validation

- Checked out exact main commit and installed checksum-verified Temurin
  27.0.1.1 and Maven 3.8.5, matching the declared Java release and wrapper.
- Three JUnit identity/asset tests compiled and executed with Java 27 and
  JUnit Platform 1.12.1 (the existing JUnit 5.12.1 family).
- Four SQLite initialization scenarios passed, including preservation of
  existing data, restrictive initialization permissions, and rejection of
  non-regular paths.
- Eight Python contract regressions passed: exact coverage arithmetic,
  missing/invalid/duplicate counters, clean build-context and password/seed
  checks. These fixtures do not represent actual application coverage.
- Shell syntax, YAML, Maven XML and Git whitespace checks passed. The
  official icon was inspected as an image.
- Full Maven baseline could not resolve dependencies from this isolated
  computer's Java network route. Docker executable and Xvfb are unavailable
  locally. Full build, UI startup/screenshots, coverage, performance and
  Docker runtime await GitHub/target-machine evidence. No transactions,
  provider authentication or financial actions were performed.

## Phase gate

Phase 1 remains in progress until full tests, coverage and clean image CI
are observed. Correct real test failures and close coverage deficit without
lowering 80%. Obtain native launch and performance baseline; complete
security review. Phase 2 professional shell follows. Phase 3 replaces local
authoritative login/execution with shared authentication and TA CORE
connections before a production live workflow may be enabled. Preserve
existing user files, account IDs and independently approved provider
constraints during migration. Subsequent phases remain as requested:
professional terminal, quant, cloud bots, ecosystem, security, signed
distribution. Do not activate new paid editions or release live functionality
without review.
