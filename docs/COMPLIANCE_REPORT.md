# Jagex & RuneLite Plugin Hub Compliance Report

This report documents how **CoX Mistake Tracker** complies with:
- [Jagex's Third-Party Client Guidelines](https://secure.runescape.com/m=news/third-party-client-guidelines?oldschool=1)
- [RuneLite Rejected or Rolled-Back Features](https://github.com/runelite/runelite/wiki/Rejected-or-Rolled-Back-Features)
- Official RuneLite `example-plugin` `AGENTS.md` development standards

---

## 1. Combat & Boss Feature Compliance

| Prohibited Feature | Status in CoX Mistake Tracker |
|---|---|
| Predictive AoE Warnings / landing tile highlights | **Not implemented** — zero world overlays or tile highlights. |
| Safe tile indicators / where to stand | **Not implemented**. |
| Next-attack prediction (timing or style) | **Not implemented**. |
| Prayer switching indicators / recommendations | **Not implemented** — prayers are only checked retrospectively *after* an attack lands. |
| Attack counters / flinch timing helpers | **Not implemented**. |
| Additional visual/audio combat alerts | **Not implemented** — no sound cues, no screen flashes, no overhead combat prompts. |
| Automation / input injection / menu manipulation | **Not implemented**. |
| Packet manipulation | **Not implemented**. |

All tracking is **100% retrospective**: events are only recorded *after* a mistake, hit, or death has already occurred. Live chat notifications are **disabled by default** (`enableChatNotifications = false`), and post-raid summaries are displayed after raid completion.

---

## 2. RuneLite Technical & Security Standards (`AGENTS.md`)

| Standard | Verification |
|---|---|
| **Java 11 compatibility** | `build.gradle` sets `options.release.set(11)` and `options.encoding = 'UTF-8'`. |
| **No reflection / JNI / native access / external processes** | Verified — zero uses of `java.lang.reflect`, `ProcessBuilder`, `Unsafe`, or custom classloaders. |
| **No `Thread.sleep()` or blocking shutdown** | Verified — event-driven on client thread, UI updates via `SwingUtilities.invokeLater()`. |
| **Official `net.runelite.api.gameval` constants** | Verified — uses `NpcID`, `ObjectID`, `SpotanimID`, `AnimationID`, `VarbitID`, `VarPlayerID`. |
| **No backend / no HTTP / no crowdsourcing** | Verified — zero network calls; zero player data sent externally. |
| **Local storage via sanctioned RuneLite API** | Verified — raid history is persisted locally via `ConfigManager` + `@Inject Gson`. |
| **Logging discipline** | Uses `log.debug()` for per-event diagnostics; no `log.info()` spam. |
| **Optimized PNG assets** | `icon.png` (48×48), `panel_icon.png` (24×24), and 7 small flag PNGs — all true PNGs. |
| **Clean shutdown & side-panel toggle** | `shutDown()` unregisters all event listeners and removes the toolbar button; disabling **Show Side Panel** cleanly removes the navigation button while continuing background tracking. |
| **Permissive license** | BSD 2-Clause License (`LICENSE`). |
| **Manual in-game testing only** | No automated game interaction; developer launch scripts (`gradlew run` / `gradlew runCk8`) require manual user authentication via Jagex Account. |
