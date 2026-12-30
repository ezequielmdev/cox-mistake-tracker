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
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Singleton;
import lombok.NonNull;
import net.runelite.api.GraphicsObject;
import net.runelite.api.NPC;
import net.runelite.api.Projectile;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GraphicsObjectCreated;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.eventbus.Subscribe;

/**
 * Retrospective detector for Lizardman Shamans:
 * - Acid spit (LIZARDSHAMAN_SPIT_ACID / LIZARDSHAMAN_ACID_SPLASH)
 * - Purple spawn explosion (LIZARDSHAMAN_SPAWN_EXPLODE)
 * - Jump slam (Shaman landing directly onto a raider's tile with damage)
 */
@Singleton
public class ShamansDetector extends BaseCoxDetector
{
	private final Set<NPC> shamans = new HashSet<>();
	private final Map<Integer, Set<WorldPoint>> acidTilesByTick = new HashMap<>();
	private final Map<Integer, Set<WorldPoint>> spawnExplodeByTick = new HashMap<>();

	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.LIZARDMAN_SHAMANS;
	}

	@Override
	protected void syncExistingNpcs()
	{
		for (NPC npc : client.getNpcs())
		{
			if (npc != null && (npc.getId() == NpcID.RAIDS_LIZARDSHAMAN_A || npc.getId() == NpcID.RAIDS_LIZARDSHAMAN_B))
			{
				shamans.add(npc);
			}
		}
	}

	@Override
	public void cleanup()
	{
		shamans.clear();
		acidTilesByTick.clear();
		spawnExplodeByTick.clear();
	}

	@Override
	public List<MistakeRecord> detectMistakes(@NonNull CoxRaider raider)
	{
		if (raider.isDead())
		{
			return Collections.emptyList();
		}

		int tick = client.getTickCount();
		int dmg = damageTracker.getRecentDamage(raider.getName(), tick, 1);
		List<MistakeRecord> mistakes = new ArrayList<>();

		if (isRaiderHitInWindow(raider, acidTilesByTick, tick, 1) && dmg > 0)
		{
			mistakes.add(makeRecord(raider, CoxEncounter.LIZARDMAN_SHAMANS, CoxMistakeType.SHAMAN_ACID_HIT, dmg, MistakeCertainty.CONFIRMED));
		}

		if (isRaiderHitInWindow(raider, spawnExplodeByTick, tick, 1) && dmg > 0)
		{
			mistakes.add(makeRecord(raider, CoxEncounter.LIZARDMAN_SHAMANS, CoxMistakeType.SHAMAN_SPAWN_EXPLOSION, dmg, MistakeCertainty.CONFIRMED));
		}

		// Jump slam: Shaman overlapping raider's tile while dealing heavy melee slam damage
		WorldPoint loc = raider.getCurrentWorldLocation();
		if (loc != null && dmg >= 20)
		{
			for (NPC shaman : shamans)
			{
				WorldPoint sLoc = shaman.getWorldLocation();
				if (sLoc != null && sLoc.distanceTo(loc) <= 2 && shaman.getInteracting() == raider.getPlayer())
				{
					mistakes.add(makeRecord(raider, CoxEncounter.LIZARDMAN_SHAMANS, CoxMistakeType.SHAMAN_JUMP_SLAM, dmg, MistakeCertainty.CORRELATED));
					break;
				}
			}
		}

		return mistakes;
	}

	@Override
	public void afterDetect()
	{
		int minKeep = client.getTickCount() - 2;
		pruneOlderThan(acidTilesByTick, minKeep);
		pruneOlderThan(spawnExplodeByTick, minKeep);
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		NPC npc = event.getNpc();
		if (npc != null && (npc.getId() == NpcID.RAIDS_LIZARDSHAMAN_A || npc.getId() == NpcID.RAIDS_LIZARDSHAMAN_B))
		{
			shamans.add(npc);
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		shamans.remove(event.getNpc());
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		Projectile proj = event.getProjectile();
		if (proj == null || proj.getId() != SpotanimID.LIZARDSHAMAN_SPIT_ACID)
		{
			return;
		}
		WorldPoint target = getWorldPoint(event.getPosition());
		if (target != null)
		{
			int hitTick = getActivationTick(proj);
			acidTilesByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).addAll(tilesInRadius(target, 1));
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
		if (go.getId() == SpotanimID.LIZARDSHAMAN_ACID_SPLASH)
		{
			acidTilesByTick.computeIfAbsent(getActivationTick(go, 0), k -> new HashSet<>())
				.addAll(tilesInRadius(loc, 1));
		}
		else if (go.getId() == SpotanimID.LIZARDSHAMAN_SPAWN_EXPLODE)
		{
			spawnExplodeByTick.computeIfAbsent(getActivationTick(go, 0), k -> new HashSet<>())
				.addAll(tilesInRadius(loc, 1));
		}
	}
}
