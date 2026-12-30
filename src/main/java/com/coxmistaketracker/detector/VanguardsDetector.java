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
import net.runelite.api.HeadIcon;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Text;

/**
 * Retrospective detector for Vanguards:
 * - Avoidable AoE projectiles (RAIDS_VANGUARD_MAGIC / RANGE_0..2)
 * - Wrong protection prayer on targeted Vanguard attack
 * - Vanguard reset/heal due to HP imbalance (AnimationID.VANGUARD_HEAL)
 */
@Singleton
public class VanguardsDetector extends BaseCoxDetector
{
	private final Map<Integer, Set<WorldPoint>> aoeTilesByTick = new HashMap<>();
	private final Map<Integer, Map<String, HeadIcon>> requiredPrayersByTick = new HashMap<>();
	private boolean resetOccurredThisTick;

	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.VANGUARDS;
	}

	@Override
	public void cleanup()
	{
		aoeTilesByTick.clear();
		requiredPrayersByTick.clear();
		resetOccurredThisTick = false;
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

		if (isRaiderHitInWindow(raider, aoeTilesByTick, tick, 1) && dmg > 0)
		{
			mistakes.add(makeRecord(raider, CoxEncounter.VANGUARDS, CoxMistakeType.VANGUARD_AOE_HIT, dmg, MistakeCertainty.CONFIRMED));
		}

		if (dmg > 0)
		{
			for (int t = tick - 1; t <= tick + 1; t++)
			{
				Map<String, HeadIcon> reqs = requiredPrayersByTick.get(t);
				if (reqs != null && reqs.containsKey(raider.getName()))
				{
					HeadIcon required = reqs.get(raider.getName());
					if (isMissingProtectionPrayer(raider.getPlayer(), required))
					{
						mistakes.add(makeRecord(raider, CoxEncounter.VANGUARDS, CoxMistakeType.VANGUARD_WRONG_PRAYER, dmg, MistakeCertainty.CONFIRMED));
					}
					break;
				}
			}
		}

		if (resetOccurredThisTick)
		{
			// Attributed to local player (or first active raider) as a team mechanic reset
			String local = raidState.getLocalPlayerName();
			if (local.equalsIgnoreCase(raider.getName()))
			{
				mistakes.add(makeRecord(raider, CoxEncounter.VANGUARDS, CoxMistakeType.VANGUARD_RESET, 0, MistakeCertainty.CONFIRMED));
			}
		}

		return mistakes;
	}

	@Override
	public void afterDetect()
	{
		int minKeep = client.getTickCount() - 2;
		pruneOlderThan(aoeTilesByTick, minKeep);
		pruneOlderThan(requiredPrayersByTick, minKeep);
		resetOccurredThisTick = false;
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		Projectile proj = event.getProjectile();
		if (proj == null)
		{
			return;
		}
		int id = proj.getId();
		HeadIcon style = null;
		if (id == SpotanimID.RAIDS_VANGUARD_MAGIC)
		{
			style = HeadIcon.MAGIC;
		}
		else if (id == SpotanimID.RAIDS_VANGUARD_RANGE_0
			|| id == SpotanimID.RAIDS_VANGUARD_RANGE_1
			|| id == SpotanimID.RAIDS_VANGUARD_RANGE_2)
		{
			style = HeadIcon.RANGED;
		}
		else
		{
			return;
		}

		int hitTick = getActivationTick(proj);
		if (proj.getInteracting() instanceof Player)
		{
			Player p = (Player) proj.getInteracting();
			if (p.getName() != null && raidState.isRaider(p))
			{
				requiredPrayersByTick.computeIfAbsent(hitTick, k -> new HashMap<>())
					.put(Text.sanitize(p.getName()), style);
			}
		}
		else
		{
			WorldPoint target = getWorldPoint(event.getPosition());
			if (target != null)
			{
				aoeTilesByTick.computeIfAbsent(hitTick, k -> new HashSet<>()).add(target);
			}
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
		int id = npc.getId();
		if ((id == NpcID.RAIDS_VANGUARD_MELEE || id == NpcID.RAIDS_VANGUARD_RANGED || id == NpcID.RAIDS_VANGUARD_MAGIC)
			&& npc.getAnimation() == AnimationID.VANGUARD_HEAL)
		{
			resetOccurredThisTick = true;
		}
	}
}
