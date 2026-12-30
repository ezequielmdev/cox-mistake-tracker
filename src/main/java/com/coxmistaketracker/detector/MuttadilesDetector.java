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
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.eventbus.Subscribe;

/**
 * Retrospective detector for Muttadiles (Big & Small):
 * - Unprotected melee bites when standing in melee range without Protect from Melee
 * - Off-prayer ranged/magic hits when targeted by a Muttadile with no protection prayer
 */
@Singleton
public class MuttadilesDetector extends BaseCoxDetector
{
	private final Set<NPC> muttadiles = new HashSet<>();

	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.MUTTADILES;
	}

	@Override
	protected void syncExistingNpcs()
	{
		for (NPC npc : client.getNpcs())
		{
			if (npc != null && (npc.getId() == NpcID.RAIDS_DOGODILE || npc.getId() == NpcID.RAIDS_DOGODILE_JUNIOR))
			{
				muttadiles.add(npc);
			}
		}
	}

	@Override
	public void cleanup()
	{
		muttadiles.clear();
	}

	@Override
	public List<MistakeRecord> detectMistakes(@NonNull CoxRaider raider)
	{
		if (raider.isDead() || muttadiles.isEmpty())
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
		WorldPoint loc = raider.getCurrentWorldLocation();
		if (player == null || loc == null)
		{
			return Collections.emptyList();
		}

		List<MistakeRecord> mistakes = new ArrayList<>();
		for (NPC mutt : muttadiles)
		{
			if (mutt.getInteracting() != player)
			{
				continue;
			}
			WorldPoint muttLoc = mutt.getWorldLocation();
			if (muttLoc != null && muttLoc.distanceTo(loc) <= 4)
			{
				if (isMissingProtectionPrayer(player, HeadIcon.MELEE))
				{
					mistakes.add(makeRecord(raider, CoxEncounter.MUTTADILES, CoxMistakeType.MUTTADILE_MELEE_HIT, dmg, MistakeCertainty.CORRELATED));
					break;
				}
			}
			else if (player.getOverheadIcon() == null)
			{
				mistakes.add(makeRecord(raider, CoxEncounter.MUTTADILES, CoxMistakeType.MUTTADILE_WRONG_PRAYER, dmg, MistakeCertainty.CORRELATED));
				break;
			}
		}

		return mistakes;
	}

	@Override
	public void afterDetect()
	{
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		NPC npc = event.getNpc();
		if (npc != null && (npc.getId() == NpcID.RAIDS_DOGODILE || npc.getId() == NpcID.RAIDS_DOGODILE_JUNIOR))
		{
			muttadiles.add(npc);
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		muttadiles.remove(event.getNpc());
	}
}
