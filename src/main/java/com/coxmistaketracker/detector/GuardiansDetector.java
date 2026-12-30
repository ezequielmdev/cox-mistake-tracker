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
import net.runelite.api.GameState;
import net.runelite.api.GraphicsObject;
import net.runelite.api.HeadIcon;
import net.runelite.api.NPC;
import net.runelite.api.Player;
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
 * Retrospective detector for Stone Guardians:
 * - Falling boulders (tracked via both falling rock GraphicsObjects and ground-targeted projectiles)
 * - Unprotected melee slams while adjacent without Protect from Melee
 */
@Singleton
public class GuardiansDetector extends BaseCoxDetector
{
	private final Set<NPC> guardians = new HashSet<>();
	private final Map<Integer, Set<WorldPoint>> boulderTilesByTick = new HashMap<>();

	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.GUARDIANS;
	}

	@Override
	protected void syncExistingNpcs()
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		for (NPC npc : client.getNpcs())
		{
			if (isGuardian(npc))
			{
				guardians.add(npc);
			}
		}
	}

	@Override
	public void cleanup()
	{
		guardians.clear();
		boulderTilesByTick.clear();
	}

	@Override
	public List<MistakeRecord> detectMistakes(@NonNull CoxRaider raider)
	{
		if (raider.isDead())
		{
			return Collections.emptyList();
		}

		if (guardians.isEmpty())
		{
			syncExistingNpcs();
			if (guardians.isEmpty())
			{
				return Collections.emptyList();
			}
		}

		int tick = client.getTickCount();
		int dmg = damageTracker.getRecentDamage(raider.getName(), tick, 1);
		List<MistakeRecord> mistakes = new ArrayList<>();

		// 1. Falling boulder hit (supports ±1 tick offset between impact & hitsplat, accumulates every hit!)
		if (isRaiderHitInWindow(raider, boulderTilesByTick, tick, 1) && dmg > 0)
		{
			mistakes.add(makeRecord(raider, CoxEncounter.GUARDIANS, CoxMistakeType.GUARDIAN_FALLING_BOULDER, dmg, MistakeCertainty.CONFIRMED));
			return mistakes;
		}

		// 2. Unprotected melee slam
		if (dmg <= 0)
		{
			return mistakes;
		}

		Player player = raider.getPlayer();
		WorldPoint loc = raider.getCurrentWorldLocation();
		if (player != null && loc != null && isMissingProtectionPrayer(player, HeadIcon.MELEE))
		{
			for (NPC g : guardians)
			{
				if (g.getInteracting() == player && g.getWorldLocation() != null && g.getWorldLocation().distanceTo(loc) <= 3)
				{
					mistakes.add(makeRecord(raider, CoxEncounter.GUARDIANS, CoxMistakeType.GUARDIAN_MELEE_HIT, dmg, MistakeCertainty.CORRELATED));
					break;
				}
			}
		}

		return mistakes;
	}

	@Override
	public void afterDetect()
	{
		pruneOlderThan(boulderTilesByTick, client.getTickCount() - 2);
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		if (isGuardian(event.getNpc()))
		{
			guardians.add(event.getNpc());
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		guardians.remove(event.getNpc());
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		if (guardians.isEmpty())
		{
			syncExistingNpcs();
			if (guardians.isEmpty())
			{
				return;
			}
		}
		Projectile proj = event.getProjectile();
		if (proj == null || proj.getInteracting() != null)
		{
			return;
		}
		WorldPoint target = getWorldPoint(event.getPosition());
		if (target != null && isNearAnyGuardian(target))
		{
			int hitTick = getActivationTick(proj);
			boulderTilesByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).add(target);
		}
	}

	@Subscribe
	public void onGraphicsObjectCreated(GraphicsObjectCreated event)
	{
		if (guardians.isEmpty())
		{
			syncExistingNpcs();
			if (guardians.isEmpty())
			{
				return;
			}
		}
		GraphicsObject go = event.getGraphicsObject();
		if (go == null)
		{
			return;
		}
		int id = go.getId();
		if (id == SpotanimID.ROCKFALL || id == SpotanimID.GARGOYLE_ROCK_TRAVEL)
		{
			WorldPoint loc = getWorldPoint(go);
			if (loc != null && isNearAnyGuardian(loc))
			{
				int hitTick = getActivationTick(go, 2);
				boulderTilesByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).add(loc);
			}
		}
	}

	private boolean isNearAnyGuardian(WorldPoint pt)
	{
		for (NPC g : guardians)
		{
			if (g.getWorldLocation() != null && g.getWorldLocation().distanceTo(pt) <= 20)
			{
				return true;
			}
		}
		return false;
	}

	private static boolean isGuardian(NPC npc)
	{
		return npc != null
			&& (npc.getId() == NpcID.RAIDS_STONEGUARDIANS_LEFT || npc.getId() == NpcID.RAIDS_STONEGUARDIANS_RIGHT);
	}
}
