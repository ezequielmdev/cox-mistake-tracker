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
import net.runelite.api.NPC;
import net.runelite.api.Projectile;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.eventbus.Subscribe;

/**
 * Retrospective detector for Tekton:
 * - Avoidable melee swings (when Tekton attacks and a raider in melee range takes damage)
 * - Avoidable anvil sparks (projectiles launched while Tekton is hammering at the anvil)
 */
@Singleton
public class TektonDetector extends BaseCoxDetector
{
	private NPC tekton;
	private int lastTektonAttackTick = -100;
	private final Map<Integer, Set<WorldPoint>> sparkTilesByTick = new HashMap<>();

	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.TEKTON;
	}

	@Override
	protected void syncExistingNpcs()
	{
		for (NPC npc : client.getNpcs())
		{
			if (isTekton(npc))
			{
				tekton = npc;
				break;
			}
		}
	}

	@Override
	public void cleanup()
	{
		tekton = null;
		lastTektonAttackTick = -100;
		sparkTilesByTick.clear();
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

		// 1. Anvil spark hit
		if (isRaiderHitInWindow(raider, sparkTilesByTick, tick, 1) && dmg > 0)
		{
			mistakes.add(makeRecord(raider, CoxEncounter.TEKTON, CoxMistakeType.TEKTON_SPARK_HIT, dmg, MistakeCertainty.CONFIRMED));
		}

		// 2. Tekton melee swing hit
		if (tekton != null && dmg > 0 && Math.abs(tick - lastTektonAttackTick) <= 2)
		{
			WorldPoint raiderLoc = raider.getCurrentWorldLocation();
			WorldPoint tektonLoc = tekton.getWorldLocation();
			if (raiderLoc != null && tektonLoc != null && raiderLoc.distanceTo(tektonLoc) <= 5)
			{
				mistakes.add(makeRecord(raider, CoxEncounter.TEKTON, CoxMistakeType.TEKTON_MELEE_HIT, dmg, MistakeCertainty.CONFIRMED));
			}
		}

		return mistakes;
	}

	@Override
	public void afterDetect()
	{
		pruneOlderThan(sparkTilesByTick, client.getTickCount() - 2);
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		if (isTekton(event.getNpc()))
		{
			tekton = event.getNpc();
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		if (event.getNpc() == tekton)
		{
			tekton = null;
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (!(event.getActor() instanceof NPC))
		{
			return;
		}
		NPC npc = (NPC) event.getActor();
		if (!isTekton(npc))
		{
			return;
		}
		tekton = npc;
		switch (npc.getAnimation())
		{
			case AnimationID.TEKTON_ATTACK_STAB:
			case AnimationID.TEKTON_SLASH:
			case AnimationID.TEKTON_HAMMER_CRUSH:
			case AnimationID.TEKTON_ATTACK_STAB_ENRAGED:
			case AnimationID.TEKTON_SLASH_ENRAGED:
			case AnimationID.TEKTON_HAMMER_CRUSH_ENRAGED:
				lastTektonAttackTick = client.getTickCount();
				break;
			default:
				break;
		}
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		if (tekton == null || tekton.getId() != NpcID.RAIDS_TEKTON_HAMMERING)
		{
			return;
		}
		Projectile proj = event.getProjectile();
		if (proj == null || proj.getInteracting() != null)
		{
			return;
		}
		WorldPoint target = getWorldPoint(event.getPosition());
		if (target != null)
		{
			int hitTick = getActivationTick(proj);
			sparkTilesByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).add(target);
		}
	}

	private static boolean isTekton(NPC npc)
	{
		if (npc == null)
		{
			return false;
		}
		switch (npc.getId())
		{
			case NpcID.RAIDS_TEKTON_WAITING:
			case NpcID.RAIDS_TEKTON_WALKING_STANDARD:
			case NpcID.RAIDS_TEKTON_FIGHTING_STANDARD:
			case NpcID.RAIDS_TEKTON_WALKING_ENRAGED:
			case NpcID.RAIDS_TEKTON_FIGHTING_ENRAGED:
			case NpcID.RAIDS_TEKTON_HAMMERING:
				return true;
			default:
				return false;
		}
	}
}
