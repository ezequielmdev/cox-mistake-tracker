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
 * Retrospective detector for Ice Demon:
 * - Iceball / snow barrage AoE (RAIDS_ICEDEMON_ICEBALL_TRAVEL / HIT)
 * - Unprotected hits while targeted by Ice Demon without Protect from Ranged/Magic
 */
@Singleton
public class IceDemonDetector extends BaseCoxDetector
{
	private NPC iceDemon;
	private final Map<Integer, Set<WorldPoint>> iceballTilesByTick = new HashMap<>();

	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.ICE_DEMON;
	}

	@Override
	protected void syncExistingNpcs()
	{
		for (NPC npc : client.getNpcs())
		{
			if (npc != null && npc.getId() == NpcID.RAIDS_ICEDEMON_COMBAT)
			{
				iceDemon = npc;
				break;
			}
		}
	}

	@Override
	public void cleanup()
	{
		iceDemon = null;
		iceballTilesByTick.clear();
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
		if (dmg <= 0)
		{
			return Collections.emptyList();
		}

		List<MistakeRecord> mistakes = new ArrayList<>();

		if (isRaiderHitInWindow(raider, iceballTilesByTick, tick, 1))
		{
			mistakes.add(makeRecord(raider, CoxEncounter.ICE_DEMON, CoxMistakeType.ICE_DEMON_ICEBALL, dmg, MistakeCertainty.CONFIRMED));
			return mistakes;
		}

		Player player = raider.getPlayer();
		if (iceDemon != null && player != null && iceDemon.getInteracting() == player)
		{
			HeadIcon icon = player.getOverheadIcon();
			if (icon != HeadIcon.RANGED && icon != HeadIcon.MAGIC)
			{
				mistakes.add(makeRecord(raider, CoxEncounter.ICE_DEMON, CoxMistakeType.ICE_DEMON_WRONG_PRAYER, dmg, MistakeCertainty.CONFIRMED));
			}
		}

		return mistakes;
	}

	@Override
	public void afterDetect()
	{
		pruneOlderThan(iceballTilesByTick, client.getTickCount() - 2);
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		NPC npc = event.getNpc();
		if (npc != null && npc.getId() == NpcID.RAIDS_ICEDEMON_COMBAT)
		{
			iceDemon = npc;
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		if (event.getNpc() == iceDemon)
		{
			iceDemon = null;
		}
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		Projectile proj = event.getProjectile();
		if (proj == null || proj.getId() != SpotanimID.RAIDS_ICEDEMON_ICEBALL_TRAVEL)
		{
			return;
		}
		WorldPoint target = getWorldPoint(event.getPosition());
		if (target != null)
		{
			iceballTilesByTick.computeIfAbsent(getActivationTick(proj), k -> new HashSet<>())
				.addAll(tilesInRadius(target, 1));
		}
	}

	@Subscribe
	public void onGraphicsObjectCreated(GraphicsObjectCreated event)
	{
		GraphicsObject go = event.getGraphicsObject();
		WorldPoint loc = getWorldPoint(go);
		if (loc != null && go.getId() == SpotanimID.RAIDS_ICEDEMON_ICEBALL_HIT)
		{
			iceballTilesByTick.computeIfAbsent(getActivationTick(go, 0), k -> new HashSet<>())
				.addAll(tilesInRadius(loc, 1));
		}
	}
}
