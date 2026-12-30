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
 * Retrospective detector for Skeletal Mystics:
 * - Verifiable off-prayer hits when targeted by a Skeletal Mystic without Protect from Magic (or Melee if adjacent)
 */
@Singleton
public class SkeletalMysticsDetector extends BaseCoxDetector
{
	private final Set<NPC> mystics = new HashSet<>();

	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.SKELETAL_MYSTICS;
	}

	@Override
	protected void syncExistingNpcs()
	{
		for (NPC npc : client.getNpcs())
		{
			if (npc != null && isMystic(npc.getId()))
			{
				mystics.add(npc);
			}
		}
	}

	@Override
	public void cleanup()
	{
		mystics.clear();
	}

	@Override
	public List<MistakeRecord> detectMistakes(@NonNull CoxRaider raider)
	{
		if (raider.isDead() || mystics.isEmpty())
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
		for (NPC mystic : mystics)
		{
			if (mystic.getInteracting() != player)
			{
				continue;
			}
			WorldPoint mLoc = mystic.getWorldLocation();
			boolean inMelee = mLoc != null && mLoc.distanceTo(loc) <= 1;
			HeadIcon overhead = player.getOverheadIcon();
			boolean protectedCorrectly = inMelee
				? (overhead == HeadIcon.MELEE || overhead == HeadIcon.MAGIC)
				: (overhead == HeadIcon.MAGIC);

			if (!protectedCorrectly)
			{
				mistakes.add(makeRecord(
					raider,
					CoxEncounter.SKELETAL_MYSTICS,
					CoxMistakeType.MYSTIC_WRONG_PRAYER,
					dmg,
					MistakeCertainty.CONFIRMED
				));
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
		if (npc != null && isMystic(npc.getId()))
		{
			mystics.add(npc);
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		mystics.remove(event.getNpc());
	}

	private static boolean isMystic(int id)
	{
		return id == NpcID.RAIDS_SKELETONMYSTIC_A
			|| id == NpcID.RAIDS_SKELETONMYSTIC_B
			|| id == NpcID.RAIDS_SKELETONMYSTIC_C;
	}
}
