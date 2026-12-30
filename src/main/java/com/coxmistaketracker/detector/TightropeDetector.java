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
 * Retrospective detector for Tightrope (Deathly Rangers & Deathly Mages):
 * - Verifiable off-prayer hits when targeted by a Deathly Ranger (requires Protect from Missiles)
 *   or Deathly Mage (requires Protect from Magic).
 */
@Singleton
public class TightropeDetector extends BaseCoxDetector
{
	private final Set<NPC> rangers = new HashSet<>();
	private final Set<NPC> mages = new HashSet<>();

	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.TIGHTROPE;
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
			if (npc.getId() == NpcID.RAIDS_TIGHTROPE_RANGER)
			{
				rangers.add(npc);
			}
			else if (npc.getId() == NpcID.RAIDS_TIGHTROPE_MAGE)
			{
				mages.add(npc);
			}
		}
	}

	@Override
	public void cleanup()
	{
		rangers.clear();
		mages.clear();
	}

	@Override
	public List<MistakeRecord> detectMistakes(@NonNull CoxRaider raider)
	{
		if (raider.isDead() || (rangers.isEmpty() && mages.isEmpty()))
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
		if (player == null)
		{
			return Collections.emptyList();
		}

		boolean targetedByRanger = rangers.stream().anyMatch(n -> n.getInteracting() == player);
		boolean targetedByMage = mages.stream().anyMatch(n -> n.getInteracting() == player);

		HeadIcon overhead = player.getOverheadIcon();
		boolean wrongPrayer = false;
		if (targetedByRanger && !targetedByMage && overhead != HeadIcon.RANGED)
		{
			wrongPrayer = true;
		}
		else if (targetedByMage && !targetedByRanger && overhead != HeadIcon.MAGIC)
		{
			wrongPrayer = true;
		}
		else if (targetedByRanger && targetedByMage && overhead != HeadIcon.RANGED && overhead != HeadIcon.MAGIC)
		{
			wrongPrayer = true;
		}

		if (wrongPrayer)
		{
			List<MistakeRecord> out = new ArrayList<>(1);
			out.add(makeRecord(
				raider,
				CoxEncounter.TIGHTROPE,
				CoxMistakeType.TIGHTROPE_WRONG_PRAYER,
				dmg,
				MistakeCertainty.CONFIRMED
			));
			return out;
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
		if (npc == null)
		{
			return;
		}
		if (npc.getId() == NpcID.RAIDS_TIGHTROPE_RANGER)
		{
			rangers.add(npc);
		}
		else if (npc.getId() == NpcID.RAIDS_TIGHTROPE_MAGE)
		{
			mages.add(npc);
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		rangers.remove(event.getNpc());
		mages.remove(event.getNpc());
	}
}
