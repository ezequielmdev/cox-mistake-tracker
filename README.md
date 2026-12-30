# CoX Mistake Tracker

A **RuneLite Plugin Hub** plugin for **Old School RuneScape** that **retrospectively** identifies, logs, and analyzes avoidable raid mistakes, avoidable damage, and deaths across **Chambers of Xeric (Normal & Challenge Mode)** — inspired by the quality and architecture of [ToA Mistake Tracker](https://github.com/QuestingPet/ToaMistakeTracker) and [ToB Mistake Tracker](https://github.com/QuestingPet/TobMistakeTracker).

> **100% Jagex & RuneLite Compliant:** Strictly retrospective post-event analytics. Zero predictive AoE overlays, zero safe-tile indicators, zero prayer-switch prompts, zero attack counters, zero automation, and zero external servers.

---

## Features

- **Full Chambers of Xeric & Challenge Mode Support:** Works in Solo, Duo, Trio, and larger teams, automatically detecting Normal vs. Challenge Mode via official RuneLite `VarbitID` constants.
- **Modular Encounter Detectors:** Independent detectors for **Great Olm**, **Tekton**, **Vasa Nistirio**, **Vespula**, **Vanguards**, **Muttadiles**, **Guardians**, **Skeletal Mystics**, **Lizardman Shamans**, **Ice Demon**, **Tightrope (Deathly Rangers & Mages)**, **Thieving Room**, **Jewelled Crabs**, plus universal **Death** tracking.
- **Smart Differentiation:** Distinguishes confirmed avoidable mechanics and verifiable off-prayer hits from unavoidable chip damage — never blindly flags every hitsplat as a mistake.
- **Deduplication Engine:** Per-player, per-mechanic tick cooldowns prevent duplicate mistake logs.
- **Modern RuneLite Side Panel:**
  - **Current Raid Tab:** Live KPI summary, filters by **Player**, **Boss**, and **Mistake Type**, and per-player breakdown cards.
  - **Stats & Compare Tab:** Individual vs. Team average comparison, player leaderboard (Mistakes/Raid, Clean Raid %, Damage), top bosses, and most common mistakes.
  - **History Tab:** Local raid history persisted via RuneLite `ConfigManager` + `@Inject Gson` (up to 50 raids, zero external servers).
  - **Summary Tab:** Post-raid summary with MVP (fewest mistakes), team totals, player breakdown, and encounter breakdown.
- **7 Languages (matching Ironman Helper):**
  - English (`EN`), Español (`ES`), Português BR (`PT_BR`), Deutsch (`DE`), Français (`FR`), Nederlands (`NL`), 日本語 (`JA`) with flag selector buttons and dynamic live UI switching.

---

## Configuration Options

| Setting | Description |
|---|---|
| **Show Mistakes In Chat** | Log retrospective mistake messages to the local chat box after a mistake occurs. |
| **Show Mistakes On Overhead Text** | Show retrospective mistake text above the player's head after a mistake occurs. |
| **Show Side Panel** | Shows or hides the sidebar icon and panel. Mistake tracking continues normally while hidden. |

---

## Building & Local Testing

### Build & Run Unit Tests
```bash
./gradlew test build
```

### Launch RuneLite in Developer Mode (Jagex Account / CK8)
Per RuneLite's official `AGENTS.md` and Jagex's Third-Party Client Guidelines, in-game testing must be performed manually by the user:

```bash
./gradlew run
# or for CK8 profile:
./gradlew runCk8
# or on Windows:
scripts\launch-ck8.bat
```

Authenticate using RuneLite's official Jagex Account flow: https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts

---

## Documentation

- [Detected Mechanics & Verified IDs](docs/MECHANICS_DETECTED.md)
- [Jagex & RuneLite Compliance Report](docs/COMPLIANCE_REPORT.md)

---

## License & Acknowledgments

Licensed under the **BSD 2-Clause License** (see [LICENSE](LICENSE)).

Architectural inspiration from [ToA Mistake Tracker](https://github.com/QuestingPet/ToaMistakeTracker) (BSD-2) and [ToB Mistake Tracker](https://github.com/QuestingPet/TobMistakeTracker) (BSD-2) by Questing Pet, and 7-language UI pattern from [Ironman Helper](https://github.com/ezequielmdev/ironman-helper).
