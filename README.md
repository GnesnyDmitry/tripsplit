# TripSplit

[![CI](https://github.com/GnesnyDmitry/tripsplit/actions/workflows/ci.yml/badge.svg)](https://github.com/GnesnyDmitry/tripsplit/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.11-4285F4?logo=jetpackcompose&logoColor=white)
![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20iOS-0B6B60)

**Split shared trip expenses with friends: offline-first, multi-currency, settled in as few transfers as possible.**

TripSplit is a small but complete Kotlin Multiplatform app: the domain and data layers and the whole
Compose UI are shared, and Android is the shipping target. It was built as a portfolio project to show how I
structure a production-style KMP codebase.

<p align="center"><img src="docs/demo.gif" width="260" alt="Demo: create a trip, add expenses in EUR and USD, settle up"/></p>

| Trips | Trip expenses | Add expense | Settle up |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/1_trips.png" width="200"/> | <img src="docs/screenshots/2_trip_detail.png" width="200"/> | <img src="docs/screenshots/3_add_expense.png" width="200"/> | <img src="docs/screenshots/4_settle_up.png" width="200"/> |

## Features

- **Trips and people**: create a trip with a base currency and a group of friends.
- **Expenses in any currency**: log who paid and who shares it; it is split equally, down to the cent.
- **Live exchange rates, offline-first**: ECB reference rates from [Frankfurter](https://frankfurter.dev)
  (free, no API key) are cached in SQLite. The app works without a network connection and refreshes the rates in the background.
- **Settle up**: net balances per person and a short list of suggested transfers (at most `n − 1`).
- **Exact money math**: amounts are stored as `Long` minor units, never `Double`. Leftover cents are spread
  deterministically, so balances always sum to exactly zero.

## Architecture

Clean Architecture with MVI and one-way data flow. The UI sends `Intent`s to a `ViewModel`, renders a single
immutable `State` and handles one-off `Effect`s (navigation, snackbars). The database is the single source of truth.

```mermaid
graph TD
    androidApp[":androidApp<br/>Application, MainActivity,<br/>screenshot tests"] --> shared
    iosApp["iOS app (framework)"] -.-> shared
    shared[":shared<br/>App(), NavHost, Koin graph"] --> trips & expenses & settle
    trips[":feature:trips"] --> designsystem & mvi & domain
    expenses[":feature:expenses"] --> designsystem & mvi & domain
    settle[":feature:settle-up"] --> designsystem & mvi & domain
    shared --> data
    data[":core:data<br/>SQLDelight, Ktor"] --> domain
    designsystem[":core:designsystem<br/>theme, components"] --> domain
    mvi[":core:mvi<br/>MviViewModel"]
    domain[":core:domain<br/>models, use cases,<br/>settle-up algorithm"]
    testing[":core:testing<br/>fakes"] -.->|tests| domain
```

| Module | Responsibility |
| --- | --- |
| `core:domain` | Pure Kotlin: `Money`, `CurrencyConverter`, `BalanceCalculator`, `SettleUpPlanner`, repository contracts, use cases |
| `core:data` | SQLDelight schema and repositories, Frankfurter client on Ktor, offline-first rates cache, platform drivers and engines |
| `core:designsystem` | Material 3 theme (custom palette, Plus Jakarta Sans), reusable components, money and date formatting |
| `core:mvi` | `MviViewModel<State, Intent, Effect>` base class and the effect collector |
| `core:testing` | In-memory fakes and the Main-dispatcher test base, shared by all test suites |
| `feature:*` | Screen contracts (sealed intents and effects), ViewModels, stateless Compose screens, Koin modules |
| `shared` | App entry composable, type-safe navigation, DI graph, iOS `MainViewController` |
| `build-logic` | Convention plugins (`tripsplit.kmp.library`, `.kmp.compose`, `.kmp.feature`, `.detekt`) |

### How settle-up works

1. `BalanceCalculator` converts each expense to the trip currency, credits the payer and debits every participant
   an equal share (remainder cents go to participants in a stable order).
2. `SettleUpPlanner` first pairs debtors and creditors with **exactly matching** amounts, because one transfer then
   settles two people. It then repeatedly matches the **largest debtor with the largest creditor**.
   Finding the true minimum is NP-hard; this heuristic keeps the list short and never exceeds `n − 1` transfers.
   A property-style test checks that 500 random groups always settle completely within that bound.

## Tech stack

| Area | Choice |
| --- | --- |
| Language | Kotlin 2.3, Coroutines and Flow, kotlinx.serialization, kotlinx-datetime |
| UI | Compose Multiplatform 1.11, Material 3, Navigation Compose (type-safe routes) |
| Architecture | MVI, Clean Architecture, multi-module, Gradle convention plugins |
| DI | Koin 4 (`koin-compose-viewmodel`) |
| Network | Ktor 3 client (OkHttp on Android, Darwin on iOS) |
| Persistence | SQLDelight 2 |
| Testing | kotlin-test, kotlinx-coroutines-test, Turbine, Ktor MockEngine, in-memory SQLite, Robolectric and Roborazzi |
| Quality | Detekt with ktlint formatting and Compose rules, GitHub Actions CI |

## Testing

- **Domain**: money parsing, currency conversion and rounding, balance calculation, the settle-up planner
  (including a randomized invariant test), use cases.
- **Data**: SQL repositories against in-memory SQLite, and the rates repository against a mocked HTTP engine
  (success, HTTP error, network error, malformed payload).
- **ViewModels**: every screen, tested with Turbine against fakes (state transitions, validation, effects).
- **Screenshots**: Roborazzi renders every screen on the JVM. The images above are produced by these tests.

## Run it

Requirements: JDK 17 and the Android SDK (API 36).

```bash
./gradlew :androidApp:installDebug                # build and install on a device or emulator
./gradlew detekt allTests :androidApp:testDebugUnitTest   # static analysis and all tests
./gradlew :androidApp:recordRoborazziDebug        # regenerate docs/screenshots
```

iOS: the shared module exports the `TripSplitShared` framework with `MainViewController()` on macOS hosts.

## Roadmap

- [ ] Custom splits (shares, percentages, exact amounts)
- [ ] Edit expenses and mark transfers as paid
- [ ] Xcode project for the iOS app and an iOS CI job
- [ ] Export a trip summary (PDF or share sheet)
- [ ] Sync between friends' devices

---

Font: [Plus Jakarta Sans](https://fonts.google.com/specimen/Plus+Jakarta+Sans), SIL Open Font License 1.1.
