package com.coxmistaketracker.detector;

import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.model.CoxMistakeType;
import com.coxmistaketracker.model.CoxRaider;
import com.coxmistaketracker.model.MistakeCertainty;
import com.coxmistaketracker.model.MistakeRecord;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Singleton;
import lombok.NonNull;
import net.runelite.api.ChatMessageType;
import net.runelite.api.GraphicsObject;
import net.runelite.api.HeadIcon;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GraphicsObjectCreated;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.OverheadTextChanged;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Text;

/**
 * Strictly retrospective detector for Great Olm mechanics:
 * - Falling crystals (Crystal phase & Final/Head phase)
 * - Crystal bombs
 * - Crystal burst
 * - Fire walls
 * - Acid pools
 * - Lightning (shockwave)
 * - Teleport portal failures
 * - Burn With Me spread
 * - Healing pools
 * - Prayer orbs (verifiable wrong protection prayer)
 */
@Singleton
public class GreatOlmDetector extends BaseCoxDetector
{
	private final Set<WorldPoint> activeAcidPools = new HashSet<>();
	private final Set<WorldPoint> pendingAcidPools = new HashSet<>();

	private final Map<Integer, Set<WorldPoint>> fallingCrystalCenterByTick = new HashMap<>();
	private final Map<Integer, Set<WorldPoint>> fallingCrystalSplashByTick = new HashMap<>();
	private final Map<Integer, Set<WorldPoint>> crystalBurstByTick = new HashMap<>();
	private final Map<Integer, Set<WorldPoint>> crystalBombByTick = new HashMap<>();
	private final Map<Integer, Set<WorldPoint>> lightningByTick = new HashMap<>();
	private final Map<Integer, Set<WorldPoint>> healingPoolByTick = new HashMap<>();
	private final Map<Integer, Set<WorldPoint>> teleportPortalByTick = new HashMap<>();

	private final Set<WorldPoint> activeFireWallTiles = new HashSet<>();
	private final Set<String> burningPlayers = new HashSet<>();
	private final Set<String> newlyBurnedFromSpread = new HashSet<>();

	private final List<PendingPrayerOrb> pendingPrayerOrbs = new ArrayList<>();

	private boolean leftHandAlive;
	private boolean rightHandAlive;
	private boolean olmHeadPresent;
	private boolean clawRegeneratedThisTick;

	private static final class PendingPrayerOrb
	{
		final String playerName;
		final HeadIcon requiredPrayer;
		final int impactTick;

		PendingPrayerOrb(String playerName, HeadIcon requiredPrayer, int impactTick)
		{
			this.playerName = playerName;
			this.requiredPrayer = requiredPrayer;
			this.impactTick = impactTick;
		}
	}

	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.GREAT_OLM;
	}

	@Override
	protected void syncExistingNpcs()
	{
		for (NPC npc : client.getNpcs())
		{
			if (npc == null)
			{
				continue;
			}
			switch (npc.getId())
			{
				case NpcID.OLM_HEAD:
				case NpcID.OLM_HEAD_SPAWNING:
					olmHeadPresent = true;
					break;
				case NpcID.OLM_HAND_LEFT:
				case NpcID.OLM_HAND_LEFT_SPAWNING:
					leftHandAlive = true;
					break;
				case NpcID.OLM_HAND_RIGHT:
				case NpcID.OLM_HAND_RIGHT_SPAWNING:
					rightHandAlive = true;
					break;
				case NpcID.OLM_FIREWALL_NPC:
					if (npc.getWorldLocation() != null)
					{
						activeFireWallTiles.add(npc.getWorldLocation());
					}
					break;
				default:
					break;
			}
		}
	}

	@Override
	public void cleanup()
	{
		activeAcidPools.clear();
		pendingAcidPools.clear();
		fallingCrystalCenterByTick.clear();
		fallingCrystalSplashByTick.clear();
		crystalBurstByTick.clear();
		crystalBombByTick.clear();
		lightningByTick.clear();
		healingPoolByTick.clear();
		teleportPortalByTick.clear();
		activeFireWallTiles.clear();
		burningPlayers.clear();
		newlyBurnedFromSpread.clear();
		pendingPrayerOrbs.clear();
		leftHandAlive = false;
		rightHandAlive = false;
		olmHeadPresent = false;
		clawRegeneratedThisTick = false;
	}

	private boolean isFinalHeadPhase()
	{
		return olmHeadPresent && !leftHandAlive && !rightHandAlive;
	}

	@Override
	public List<MistakeRecord> detectMistakes(@NonNull CoxRaider raider)
	{
		if (raider.isDead())
		{
			return Collections.emptyList();
		}

		int tick = client.getTickCount();
		int recentDmg = damageTracker.getRecentDamage(raider.getName(), tick, 1);
		List<MistakeRecord> mistakes = new ArrayList<>();

		// 1. Falling Crystals (all Olm phases — direct hit OR 3x3 splash with damage)
		boolean hitFallingCrystal = isRaiderHitInWindow(raider, fallingCrystalCenterByTick, tick, 1)
			|| (recentDmg > 0 && isRaiderHitInWindow(raider, fallingCrystalSplashByTick, tick, 1));
		if (hitFallingCrystal)
		{
			mistakes.add(makeRecord(raider, CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_FALLING_CRYSTAL, recentDmg, MistakeCertainty.CONFIRMED));
		}

		// 2. Crystal Burst
		if (isRaiderHitInWindow(raider, crystalBurstByTick, tick, 1))
		{
			mistakes.add(makeRecord(raider, CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_CRYSTAL_BURST, recentDmg, MistakeCertainty.CONFIRMED));
		}

		// 3. Crystal Bomb (3x3 blast zone)
		if (isRaiderHitInWindow(raider, crystalBombByTick, tick, 1))
		{
			mistakes.add(makeRecord(raider, CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_CRYSTAL_BOMB, recentDmg, MistakeCertainty.CONFIRMED));
		}

		// 4. Acid Pools (delayed by 1 tick after spawn so initial placement doesn't false-positive)
		WorldPoint prevLoc = raider.getPreviousWorldLocation();
		if (prevLoc != null && activeAcidPools.contains(prevLoc))
		{
			int poisonDmg = Math.max(recentDmg, damageTracker.getRecentPoisonDamage(raider.getName(), tick, 1));
			mistakes.add(makeRecord(raider, CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_ACID_POOL, poisonDmg, MistakeCertainty.CONFIRMED));
		}

		// 5. Lightning (Shockwave)
		if (isRaiderHitInWindow(raider, lightningByTick, tick, 1))
		{
			mistakes.add(makeRecord(raider, CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_LIGHTNING, recentDmg, MistakeCertainty.CONFIRMED));
		}

		// 6. Fire Wall (raider took damage while enclosed/standing on fire wall line)
		if (!activeFireWallTiles.isEmpty() && recentDmg > 0 && isInFireWallZone(raider))
		{
			mistakes.add(makeRecord(raider, CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_FIRE_WALL, recentDmg, MistakeCertainty.CORRELATED));
		}

		// 7. Healing Pool
		if (isRaiderHitInWindow(raider, healingPoolByTick, tick, 1))
		{
			mistakes.add(makeRecord(raider, CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_HEALING_POOL, recentDmg, MistakeCertainty.CONFIRMED));
		}

		// 8. Teleport Portal Failure (portal detonated with damage on raider)
		if (recentDmg > 0 && isRaiderHitInWindow(raider, teleportPortalByTick, tick, 1))
		{
			mistakes.add(makeRecord(raider, CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_TELEPORT_FAIL, recentDmg, MistakeCertainty.CORRELATED));
		}

		// 9. Burn With Me spread
		if (newlyBurnedFromSpread.contains(raider.getName()))
		{
			mistakes.add(makeRecord(raider, CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_BURN_WITH_ME, recentDmg, MistakeCertainty.CONFIRMED));
		}

		// 10. Prayer Orbs (verifiable wrong protection prayer on impact tick ±1)
		Player player = raider.getPlayer();
		if (player != null)
		{
			for (PendingPrayerOrb orb : pendingPrayerOrbs)
			{
				if (Math.abs(orb.impactTick - tick) <= 1
					&& orb.playerName.equals(raider.getName())
					&& isMissingProtectionPrayer(player, orb.requiredPrayer))
				{
					mistakes.add(makeRecord(
						raider,
						CoxEncounter.GREAT_OLM,
						CoxMistakeType.OLM_WRONG_PRAYER_ORB,
						recentDmg,
						MistakeCertainty.CONFIRMED
					));
				}
			}
		}

		// 11. Claw Regeneration (Perfect Olm CA failure)
		if (clawRegeneratedThisTick && raidState.getLocalPlayerName().equalsIgnoreCase(raider.getName()))
		{
			mistakes.add(makeRecord(
				raider,
				CoxEncounter.GREAT_OLM,
				CoxMistakeType.OLM_HAND_REGENERATION,
				0,
				MistakeCertainty.CONFIRMED
			));
		}

		return mistakes;
	}

	private boolean isInFireWallZone(CoxRaider raider)
	{
		WorldPoint loc = raider.getCurrentWorldLocation();
		if (loc == null)
		{
			return false;
		}
		if (activeFireWallTiles.contains(loc))
		{
			return true;
		}
		// Fire walls form two horizontal lines separated by 2 tiles (player trapped in the middle row)
		boolean northWall = activeFireWallTiles.contains(loc.dy(1));
		boolean southWall = activeFireWallTiles.contains(loc.dy(-1));
		return northWall && southWall;
	}

	@Override
	public void afterDetect()
	{
		int minKeep = client.getTickCount() - 2;
		activeAcidPools.addAll(pendingAcidPools);
		pendingAcidPools.clear();

		pruneOlderThan(fallingCrystalCenterByTick, minKeep);
		pruneOlderThan(fallingCrystalSplashByTick, minKeep);
		pruneOlderThan(crystalBurstByTick, minKeep);
		pruneOlderThan(crystalBombByTick, minKeep);
		pruneOlderThan(lightningByTick, minKeep);
		pruneOlderThan(healingPoolByTick, minKeep);
		pruneOlderThan(teleportPortalByTick, minKeep);
		newlyBurnedFromSpread.clear();
		clawRegeneratedThisTick = false;

		Iterator<PendingPrayerOrb> it = pendingPrayerOrbs.iterator();
		while (it.hasNext())
		{
			if (it.next().impactTick < minKeep)
			{
				it.remove();
			}
		}
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		NPC npc = event.getNpc();
		if (npc == null)
		{
			return;
		}
		switch (npc.getId())
		{
			case NpcID.OLM_HEAD:
			case NpcID.OLM_HEAD_SPAWNING:
				olmHeadPresent = true;
				break;
			case NpcID.OLM_HAND_LEFT:
			case NpcID.OLM_HAND_LEFT_SPAWNING:
				leftHandAlive = true;
				break;
			case NpcID.OLM_HAND_RIGHT:
			case NpcID.OLM_HAND_RIGHT_SPAWNING:
				rightHandAlive = true;
				break;
			case NpcID.OLM_FIREWALL_NPC:
				if (npc.getWorldLocation() != null)
				{
					activeFireWallTiles.add(npc.getWorldLocation());
				}
				break;
			default:
				break;
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		NPC npc = event.getNpc();
		if (npc == null)
		{
			return;
		}
		switch (npc.getId())
		{
			case NpcID.OLM_HAND_LEFT:
			case NpcID.OLM_HAND_LEFT_DYING:
				leftHandAlive = false;
				break;
			case NpcID.OLM_HAND_RIGHT:
			case NpcID.OLM_HAND_RIGHT_DYING:
				rightHandAlive = false;
				break;
			case NpcID.OLM_FIREWALL_NPC:
				if (npc.getWorldLocation() != null)
				{
					activeFireWallTiles.remove(npc.getWorldLocation());
				}
				break;
			default:
				break;
		}
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		int id = event.getGameObject().getId();
		WorldPoint loc = event.getGameObject().getWorldLocation();
		if (loc == null)
		{
			return;
		}
		if (id == ObjectID.OLM_ACID_POOL)
		{
			pendingAcidPools.add(loc);
		}
		else if (id == ObjectID.OLM_CRYSTAL_ATTACK_LARGE)
		{
			crystalBurstByTick.computeIfAbsent(client.getTickCount(), k -> new HashSet<>()).add(loc);
		}
		else if (id == ObjectID.OLM_CRYSTAL_BOMB)
		{
			// Crystal bomb explodes after 6 ticks in a 3x3 radius
			crystalBombByTick.computeIfAbsent(client.getTickCount() + 6, k -> new HashSet<>())
				.addAll(tilesInRadius(loc, 1));
		}
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		int id = event.getGameObject().getId();
		WorldPoint loc = event.getGameObject().getWorldLocation();
		if (id == ObjectID.OLM_ACID_POOL && loc != null)
		{
			pendingAcidPools.remove(loc);
			activeAcidPools.remove(loc);
		}
	}

	@Subscribe
	public void onGraphicsObjectCreated(GraphicsObjectCreated event)
	{
		GraphicsObject go = event.getGraphicsObject();
		WorldPoint loc = getWorldPoint(go);
		if (loc == null)
		{
			return;
		}

		switch (go.getId())
		{
			case SpotanimID.OLM_CRYSTALROCK_FALLING:
			{
				// Falling crystal shadow + rock impacts 3 ticks after startCycle
				int hitTick = getActivationTick(go, 3);
				fallingCrystalCenterByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).add(loc);
				fallingCrystalSplashByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).addAll(tilesInRadius(loc, 1));
				break;
			}
			case SpotanimID.OLM_CRYSTAL_EXPLODE:
			{
				// Crystal explosion graphic spawns on the exact impact tick (0 tick delay)
				int hitTick = getActivationTick(go, 0);
				fallingCrystalCenterByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).add(loc);
				fallingCrystalSplashByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).addAll(tilesInRadius(loc, 1));
				break;
			}
			case SpotanimID.OLM_CRYSTALWAVE_SHATTER:
			{
				int hitTick = getActivationTick(go, 0);
				crystalBurstByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).add(loc);
				break;
			}
			case SpotanimID.OLM_CRYSTAL_BOMB_EXPLODE:
			{
				int hitTick = getActivationTick(go, 0);
				crystalBombByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).addAll(tilesInRadius(loc, 1));
				break;
			}
			case SpotanimID.OLM_SHOCKWAVE:
			{
				int hitTick = getActivationTick(go, 0);
				lightningByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).add(loc);
				break;
			}
			case SpotanimID.OLM_HEALME_SPOTANIM:
			{
				int hitTick = getActivationTick(go, 1);
				healingPoolByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).add(loc);
				break;
			}
			case SpotanimID.OLM_PLAYERSWAP_0:
			case SpotanimID.OLM_PLAYERSWAP_1:
			case SpotanimID.OLM_PLAYERSWAP_2:
			case SpotanimID.OLM_PLAYERSWAP_3:
			{
				int hitTick = getActivationTick(go, 4);
				teleportPortalByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).add(loc);
				break;
			}
			default:
				break;
		}
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		Projectile proj = event.getProjectile();
		if (proj == null || !(proj.getInteracting() instanceof Player))
		{
			return;
		}
		Player target = (Player) proj.getInteracting();
		if (target.getName() == null || !raidState.isRaider(target))
		{
			return;
		}

		HeadIcon required = null;
		switch (proj.getId())
		{
			case SpotanimID.OLM_WEAK_MAGE_PROJ:
				required = HeadIcon.MAGIC;
				break;
			case SpotanimID.OLM_WEAK_RANGE_PROJ:
				required = HeadIcon.RANGED;
				break;
			case SpotanimID.OLM_WEAK_MELEE_PROJ:
				required = HeadIcon.MELEE;
				break;
			default:
				return;
		}

		String name = Text.sanitize(target.getName());
		int impactTick = getActivationTick(proj);
		boolean alreadyTracked = pendingPrayerOrbs.stream()
			.anyMatch(o -> o.playerName.equals(name) && Math.abs(o.impactTick - impactTick) <= 1);
		if (!alreadyTracked)
		{
			pendingPrayerOrbs.add(new PendingPrayerOrb(name, required, impactTick));
		}
	}

	@Subscribe
	public void onOverheadTextChanged(OverheadTextChanged event)
	{
		if (!(event.getActor() instanceof Player))
		{
			return;
		}
		Player player = (Player) event.getActor();
		if (player.getName() == null || !raidState.isRaider(player))
		{
			return;
		}
		String text = event.getOverheadText();
		if ("Burn with me!".equalsIgnoreCase(text))
		{
			String name = Text.sanitize(player.getName());
			WorldPoint loc = player.getWorldLocation();
			if (loc != null && !burningPlayers.contains(name))
			{
				// Check if another burning player was adjacent -> spread mistake
				for (CoxRaider other : raidState.getActiveRaiders())
				{
					if (!other.getName().equals(name)
						&& burningPlayers.contains(other.getName())
						&& other.getCurrentWorldLocation() != null
						&& other.getCurrentWorldLocation().distanceTo(loc) <= 1)
					{
						newlyBurnedFromSpread.add(other.getName());
					}
				}
				burningPlayers.add(name);
			}
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}
		String msg = Text.removeTags(event.getMessage());
		if (msg == null)
		{
			return;
		}
		if (msg.contains("The Great Olm's burn has worn off") || msg.contains("The Great Olm is defeated"))
		{
			burningPlayers.clear();
		}
		if (msg.contains("regenerated") && msg.contains("Olm"))
		{
			clawRegeneratedThisTick = true;
		}
	}
}
