package com.coxmistaketracker.detector;

import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.model.CoxMistakeType;
import com.coxmistaketracker.model.CoxRaider;
import com.coxmistaketracker.model.MistakeCertainty;
import com.coxmistaketracker.model.MistakeRecord;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.inject.Singleton;
import lombok.NonNull;
import net.runelite.api.HeadIcon;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.eventbus.Subscribe;

/**
 * Retrospective detector for the Jewelled Crabs puzzle room:
 * - Avoidable crab melee damage taken while unprotected.
 */
@Singleton
public class CrabsDetector extends BaseCoxDetector
{
	private final Set<NPC> crabs = new HashSet<>();

	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.CRABS;
	}

	@Override
	protected void syncExistingNpcs()
	{
		for (NPC npc : client.getNpcs())
		{
			if (npc != null && isCrab(npc.getId()))
			{
				crabs.add(npc);
			}
		}
	}

	@Override
	public void cleanup()
	{
		crabs.clear();
	}

	@Override
	public List<MistakeRecord> detectMistakes(@NonNull CoxRaider raider)
	{
		if (raider.isDead() || crabs.isEmpty())
		{
			return Collections.emptyList();
		}

		int tick = client.getTickCount();
		int dmg = damageTracker.getRecentDamage(raider.getName(), tick, 0);
		if (dmg <= 0)
		{
			return Collections.emptyList();
		}

		Player player = raider.getPlayer();
		if (player != null && isMissingProtectionPrayer(player, HeadIcon.MELEE))
		{
			boolean attackedByCrab = crabs.stream().anyMatch(c -> c.getInteracting() == player);
			if (attackedByCrab)
			{
				List<MistakeRecord> out = new ArrayList<>(1);
				out.add(makeRecord(
					raider,
					CoxEncounter.CRABS,
					CoxMistakeType.CRABS_AVOIDABLE_DAMAGE,
					dmg,
					MistakeCertainty.CORRELATED
				));
				return out;
			}
		}

		return Collections.emptyList();
	}

	@Override
	public void afterDetect()
	{
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		NPC npc = event.getNpc();
		if (npc != null && isCrab(npc.getId()))
		{
			crabs.add(npc);
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		crabs.remove(event.getNpc());
	}

	private static boolean isCrab(int id)
	{
		return id == NpcID.RAIDS_LASERCRABS_CRAB_GREY
			|| id == NpcID.RAIDS_LASERCRABS_CRAB_RED
			|| id == NpcID.RAIDS_LASERCRABS_CRAB_GREEN
			|| id == NpcID.RAIDS_LASERCRABS_CRAB_BLUE;
	}
}
