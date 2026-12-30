# Chambers of Xeric — Detected Mechanics & Verified IDs

All NPC IDs, Object IDs, Spotanim/Projectile IDs, Animation IDs, and Varbits in **CoX Mistake Tracker** come directly from RuneLite's official `net.runelite.api.gameval` package. No magic numbers are guessed or invented.

## Damage Attribution Policy

The plugin **never** marks all damage taken as a mistake:
1. **Unavoidable chip damage** (e.g., Great Olm auto-attacks through protection prayers, normal combat chip damage) is **ignored**.
2. **Confirmed mistakes (`CONFIRMED`)** require a verified avoidable hazard tile/object/projectile/animation or a verifiable missing protection prayer on an attack with a single unambiguous prayer style.
3. **Correlated mistakes (`CORRELATED`)** require both the active mechanic condition (e.g., enclosed by Olm Fire Wall NPCs, or overlapping a jumping Shaman) **and** a correlated damage hitsplat on the same tick window.
4. **Deduplication:** Every `(playerName, mistakeType, encounter)` tuple enforces a per-mechanic tick cooldown to prevent double-counting.

---

## Raid State & Mode Detection

| Constant (`net.runelite.api.gameval`) | Purpose |
|---|---|
| `VarbitID.RAIDS_CLIENT_INDUNGEON` | Detects whether the player is inside Chambers of Xeric (`== 1`). |
| `VarbitID.RAIDS_CHALLENGE_MODE` | Distinguishes Normal Mode (`0`) vs. Challenge Mode (`1`). |
| `VarbitID.RAIDS_CLIENT_PARTYSIZE` | Tracks party size (Solo, Duo, Trio, larger teams). |
| `VarPlayerID.RAIDS_PARTY_GROUPHOLDER` | Detects raid party dissolution (`== -1`). |
| `FRIENDSCHATNOTIFICATION` messages | `"The raid has begun!"` starts a fresh session; `"Congratulations - your raid is complete!"` finalizes & saves history + summary. |

---

## Encounter Detectors

### 1. Great Olm (`GreatOlmDetector`)
- **NPCs:** `NpcID.OLM_HEAD`, `OLM_HAND_LEFT`, `OLM_HAND_RIGHT`, `OLM_FIREWALL_NPC`
- **Falling Crystals & Final Phase Crystals:** `SpotanimID.OLM_CRYSTALROCK_FALLING`, `OLM_CRYSTAL_EXPLODE` — separated into `OLM_FALLING_CRYSTAL` vs. `OLM_FINAL_PHASE_CRYSTAL` when both hands are down.
- **Crystal Bomb:** `ObjectID.OLM_CRYSTAL_BOMB`, `SpotanimID.OLM_CRYSTAL_BOMB_EXPLODE` (3×3 blast radius on detonation tick).
- **Crystal Burst:** `ObjectID.OLM_CRYSTAL_ATTACK_LARGE`, `SpotanimID.OLM_CRYSTALWAVE_SHATTER`.
- **Acid Pools:** `ObjectID.OLM_ACID_POOL` (1-tick spawn delay so initial placement does not false-positive).
- **Lightning:** `SpotanimID.OLM_SHOCKWAVE`.
- **Fire Wall:** `NpcID.OLM_FIREWALL_NPC` + correlated damage while enclosed/standing on the fire wall line.
- **Healing Pool:** `SpotanimID.OLM_HEALME_SPOTANIM`.
- **Teleport Fail:** `SpotanimID.OLM_PLAYERSWAP_0..3` + correlated portal damage on activation tick.
- **Burn With Me Spread:** Overhead `"Burn with me!"` spreading to an adjacent teammate.
- **Prayer Orbs (Wrong Prayer):** `SpotanimID.OLM_WEAK_MAGE_PROJ` (`HeadIcon.MAGIC`), `OLM_WEAK_RANGE_PROJ` (`HeadIcon.RANGED`), `OLM_WEAK_MELEE_PROJ` (`HeadIcon.MELEE`) checked retrospectively on impact tick.

### 2. Tekton (`TektonDetector`)
- **NPCs:** `NpcID.RAIDS_TEKTON_WAITING` .. `RAIDS_TEKTON_HAMMERING`
- **Melee Hit:** `AnimationID.TEKTON_ATTACK_STAB`, `TEKTON_SLASH`, `TEKTON_HAMMER_CRUSH` (+ `_ENRAGED` variants) correlated with melee damage.
- **Anvil Sparks:** Ground-targeted projectiles while `NpcID.RAIDS_TEKTON_HAMMERING` is active.

### 3. Vasa Nistirio (`VasaDetector`)
- **Falling Rock:** `SpotanimID.RAIDS_VASANISTIRIO_RANGE_TRAVEL` / `IMPACT`.
- **Teleport Blast (Off-Prayer):** `SpotanimID.RAIDS_VASANISTIRIO_MAGIC_TRAVEL` / `IMPACT` taken without `HeadIcon.MAGIC`.

### 4. Vespula (`VespulaDetector`)
- **Acid/Poison:** `SpotanimID.RAIDS_VESPULA_POISON`.
- **Vespine Soldier Explosion:** `SpotanimID.RAIDS_VESPULA_VESPINE_EXPLODE`.
- **Portal Wrong Prayer:** `SpotanimID.RAIDS_VESPULA_PORTAL_ATTACK` taken without `HeadIcon.MAGIC`.

### 5. Vanguards (`VanguardsDetector`)
- **Avoidable AoE & Wrong Prayer:** `SpotanimID.RAIDS_VANGUARD_MAGIC`, `RAIDS_VANGUARD_RANGE_0..2`.
- **Vanguards Reset/Heal:** `AnimationID.VANGUARD_HEAL` on any active Vanguard (`RAIDS_VANGUARD_MELEE/RANGED/MAGIC`).

### 6. Muttadiles (`MuttadilesDetector`)
- **NPCs:** `NpcID.RAIDS_DOGODILE`, `RAIDS_DOGODILE_JUNIOR`.
- **Unprotected Melee / Off-Prayer:** Damage taken in melee range without `HeadIcon.MELEE`, or targeted at range with no overhead protection prayer.

### 7. Guardians (`GuardiansDetector`)
- **NPCs:** `NpcID.RAIDS_STONEGUARDIANS_LEFT`, `RAIDS_STONEGUARDIANS_RIGHT`.
- **Falling Boulders:** Ground-targeted boulder projectiles.
- **Unprotected Melee:** Adjacent melee damage without `HeadIcon.MELEE`.

### 8. Skeletal Mystics (`SkeletalMysticsDetector`)
- **NPCs:** `NpcID.RAIDS_SKELETONMYSTIC_A/B/C`.
- **Wrong Prayer:** Damage taken while targeted without `HeadIcon.MAGIC` (or `HeadIcon.MELEE` when adjacent).

### 9. Lizardman Shamans (`ShamansDetector`)
- **NPCs:** `NpcID.RAIDS_LIZARDSHAMAN_A/B`.
- **Acid Spit:** `SpotanimID.LIZARDSHAMAN_SPIT_ACID` / `LIZARDSHAMAN_ACID_SPLASH`.
- **Spawn Explosion:** `SpotanimID.LIZARDSHAMAN_SPAWN_EXPLODE`.
- **Jump Slam:** Heavy melee slam damage (`>= 20`) while overlapping a targeting Shaman.

### 10. Ice Demon (`IceDemonDetector`)
- **NPC:** `NpcID.RAIDS_ICEDEMON_COMBAT`.
- **Iceball / Barrage:** `SpotanimID.RAIDS_ICEDEMON_ICEBALL_TRAVEL` / `HIT`.
- **Wrong Prayer:** Damage taken while targeted without `HeadIcon.RANGED` or `HeadIcon.MAGIC`.

### 11. Tightrope — Deathly Rangers & Mages (`TightropeDetector`)
- **NPCs:** `NpcID.RAIDS_TIGHTROPE_RANGER`, `NpcID.RAIDS_TIGHTROPE_MAGE`.
- **Wrong Prayer:** Verifiable missing `HeadIcon.RANGED` (against Ranger) or `HeadIcon.MAGIC` (against Mage).

### 12. Thieving Room (`ThievingDetector`)
- **Poison Trap:** Poison hitsplats (`HitsplatID.POISON`) taken inside the Thieving encounter.

### 13. Jewelled Crabs (`CrabsDetector`)
- **NPCs:** `NpcID.RAIDS_LASERCRABS_CRAB_GREY/RED/GREEN/BLUE`.
- **Avoidable Damage:** Unprotected melee hits from crabs while missing `HeadIcon.MELEE`.

### 14. Universal Deaths (`DeathDetector`)
- **`ActorDeath`:** Tracks every raider death across all rooms, attributed to the active `CoxEncounter`.
