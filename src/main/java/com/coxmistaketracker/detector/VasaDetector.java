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
import net.runelite.api.Projectile;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GraphicsObjectCreated;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.eventbus.Subscribe;

/**
 * Retrospective detector for Vasa Nistirio:
 * - Falling rocks (RAIDS_VASANISTIRIO_RANGE_TRAVEL / IMPACT)
 * - Teleport magic blast taken without Protect from Magic (RAIDS_VASANISTIRIO_MAGIC_TRAVEL / IMPACT)
 */
@Singleton
public class VasaDetector extends BaseCoxDetector
{
	private final Map<Integer, Set<WorldPoint>> rockImpactByTick = new HashMap<>();
	private final Map<Integer, Set<WorldPoint>> magicBlastByTick = new HashMap<>();

	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.VASA_NISTIRIO;
	}

	@Override
	public void cleanup()
	{
		rockImpactByTick.clear();
		magicBlastByTick.clear();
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

		// 1. Falling rock AoE
		if (isRaiderHitInWindow(raider, rockImpactByTick, tick, 1) && dmg > 0)
		{
			mistakes.add(makeRecord(raider, CoxEncounter.VASA_NISTIRIO, CoxMistakeType.VASA_ROCK_HIT, dmg, MistakeCertainty.CONFIRMED));
		}

		// 2. Teleport blast without Protect from Magic
		if (isRaiderHitInWindow(raider, magicBlastByTick, tick, 1)
			&& dmg > 0
			&& isMissingProtectionPrayer(raider.getPlayer(), HeadIcon.MAGIC))
		{
			mistakes.add(makeRecord(
				raider,
				CoxEncounter.VASA_NISTIRIO,
				CoxMistakeType.VASA_TELEPORT_UNPROTECTED,
				dmg,
				MistakeCertainty.CONFIRMED
			));
		}

		return mistakes;
	}

	@Override
	public void afterDetect()
	{
		int minKeep = client.getTickCount() - 2;
		pruneOlderThan(rockImpactByTick, minKeep);
		pruneOlderThan(magicBlastByTick, minKeep);
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		Projectile proj = event.getProjectile();
		if (proj == null)
		{
			return;
		}
		WorldPoint target = getWorldPoint(event.getPosition());
		if (target == null)
		{
			return;
		}
		int hitTick = getActivationTick(proj);
		if (proj.getId() == SpotanimID.RAIDS_VASANISTIRIO_RANGE_TRAVEL)
		{
			rockImpactByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).addAll(tilesInRadius(target, 1));
		}
		else if (proj.getId() == SpotanimID.RAIDS_VASANISTIRIO_MAGIC_TRAVEL)
		{
			magicBlastByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).addAll(tilesInRadius(target, 1));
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
		if (go.getId() == SpotanimID.RAIDS_VASANISTIRIO_RANGE_IMPACT)
		{
			rockImpactByTick.computeIfAbsent(getActivationTick(go, 0), k -> new HashSet<>()).add(loc);
		}
		else if (go.getId() == SpotanimID.RAIDS_VASANISTIRIO_MAGIC_IMPACT)
		{
			magicBlastByTick.computeIfAbsent(getActivationTick(go, 0), k -> new HashSet<>()).add(loc);
		}
	}
}
