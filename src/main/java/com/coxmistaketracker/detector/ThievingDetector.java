package com.coxmistaketracker.detector;

import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.model.CoxMistakeType;
import com.coxmistaketracker.model.CoxRaider;
import com.coxmistaketracker.model.MistakeCertainty;
import com.coxmistaketracker.model.MistakeRecord;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.inject.Singleton;
import lombok.NonNull;

/**
 * Retrospective detector for the Thieving Room:
 * - Poison gas trap damage from trapped scavenger chests.
 */
@Singleton
public class ThievingDetector extends BaseCoxDetector
{
	@Override
	public CoxEncounter getEncounter()
	{
		return CoxEncounter.THIEVING;
	}

	@Override
	public void cleanup()
	{
	}

	@Override
	public List<MistakeRecord> detectMistakes(@NonNull CoxRaider raider)
	{
		if (raider.isDead())
		{
			return Collections.emptyList();
		}

		int tick = client.getTickCount();
		int poisonDmg = damageTracker.getRecentPoisonDamage(raider.getName(), tick, 0);
		if (poisonDmg > 0
			&& raidState.resolveEncounterNear(raider.getCurrentWorldLocation()) == CoxEncounter.THIEVING)
		{
			List<MistakeRecord> out = new ArrayList<>(1);
			out.add(makeRecord(
				raider,
				CoxEncounter.THIEVING,
				CoxMistakeType.THIEVING_POISON_TRAP,
				poisonDmg,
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
}
