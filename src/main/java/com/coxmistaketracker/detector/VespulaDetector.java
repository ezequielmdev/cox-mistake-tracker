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
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GraphicsObjectCreated;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Text;

/**
 * Retrospective detector for Vespula:
 * - Acid/poison projectiles (RAIDS_VESPULA_POISON)
 * - Vespine soldier explosion (RAIDS_VESPULA_VESPINE_EXPLODE)
 * - Portal attack taken without Protect from Magic (RAIDS_VESPULA_PORTAL_ATTACK)
 */
@Singleton
public class VespulaDetector extends BaseCoxDetector
{
	private final Map<Integer, Set<WorldPoint>> poisonTilesByTick = new HashMap<>();
	private final Map<Integer, Set<WorldPoint>> soldierExplodeByTick = new HashMap<>();
	private final Map<Integer, Set<String>> portalTargetsByTick = new HashMap<>();

	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.VESPULA;
	}

	@Override
	public void cleanup()
	{
		poisonTilesByTick.clear();
		soldierExplodeByTick.clear();
		portalTargetsByTick.clear();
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

		if (isRaiderHitInWindow(raider, poisonTilesByTick, tick, 1) && dmg > 0)
		{
			mistakes.add(makeRecord(raider, CoxEncounter.VESPULA, CoxMistakeType.VESPULA_POISON_HIT, dmg, MistakeCertainty.CONFIRMED));
		}

		if (isRaiderHitInWindow(raider, soldierExplodeByTick, tick, 1) && dmg > 0)
		{
			mistakes.add(makeRecord(raider, CoxEncounter.VESPULA, CoxMistakeType.VESPULA_SOLDIER_EXPLOSION, dmg, MistakeCertainty.CONFIRMED));
		}

		boolean targetedByPortal = false;
		for (int t = tick - 1; t <= tick + 1; t++)
		{
			Set<String> targets = portalTargetsByTick.get(t);
			if (targets != null && targets.contains(raider.getName()))
			{
				targetedByPortal = true;
				break;
			}
		}
		if (targetedByPortal
			&& dmg > 0
			&& isMissingProtectionPrayer(raider.getPlayer(), HeadIcon.MAGIC))
		{
			mistakes.add(makeRecord(raider, CoxEncounter.VESPULA, CoxMistakeType.VESPULA_WRONG_PRAYER, dmg, MistakeCertainty.CONFIRMED));
		}

		return mistakes;
	}

	@Override
	public void afterDetect()
	{
		int minKeep = client.getTickCount() - 2;
		pruneOlderThan(poisonTilesByTick, minKeep);
		pruneOlderThan(soldierExplodeByTick, minKeep);
		pruneOlderThan(portalTargetsByTick, minKeep);
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		Projectile proj = event.getProjectile();
		if (proj == null)
		{
			return;
		}
		int hitTick = getActivationTick(proj);
		if (proj.getId() == SpotanimID.RAIDS_VESPULA_POISON)
		{
			WorldPoint target = getWorldPoint(event.getPosition());
			if (target != null)
			{
				poisonTilesByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).add(target);
			}
		}
		else if (proj.getId() == SpotanimID.RAIDS_VESPULA_PORTAL_ATTACK && proj.getInteracting() instanceof Player)
		{
			Player p = (Player) proj.getInteracting();
			if (p.getName() != null && raidState.isRaider(p))
			{
				portalTargetsByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).add(Text.sanitize(p.getName()));
			}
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
		if (go.getId() == SpotanimID.RAIDS_VESPULA_VESPINE_EXPLODE)
		{
			soldierExplodeByTick.computeIfAbsent(getActivationTick(go, 0), k -> new HashSet<>())
				.addAll(tilesInRadius(loc, 1));
		}
	}
}
