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
import net.runelite.api.Player;
import net.runelite.api.events.ActorDeath;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Text;

/**
 * Tracks player deaths across all Chambers of Xeric encounters.
 */
@Singleton
public class DeathDetector extends BaseCoxDetector
{
	private final Set<String> diedThisTick = new HashSet<>();

	@Override
	public CoxEncounter getEncounter()
	{
		return null; // Active in all CoX rooms
	}

	@Override
	public void cleanup()
	{
		diedThisTick.clear();
	}

	@Override
	public List<MistakeRecord> detectMistakes(@NonNull CoxRaider raider)
	{
		if (!diedThisTick.contains(raider.getName()))
		{
			return Collections.emptyList();
		}

		int now = client.getTickCount();
		if (now - raider.getLastDeathTick() < CoxMistakeType.DEATH.getDeduplicationTicks())
		{
			return Collections.emptyList();
		}

		raider.setDead(true);
		raider.setLastDeathTick(now);
		int dmg = damageTracker.getRecentDamage(raider.getName(), now, 1);

		CoxEncounter exactEncounter = raidState.resolveEncounterNear(raider.getCurrentWorldLocation());
		List<MistakeRecord> out = new ArrayList<>(1);
		out.add(makeRecord(
			raider,
			exactEncounter,
			CoxMistakeType.DEATH,
			dmg,
			MistakeCertainty.CONFIRMED
		));
		return out;
	}

	@Override
	public void afterDetect()
	{
		diedThisTick.clear();
	}

	@Subscribe
	public void onActorDeath(ActorDeath event)
	{
		if (!(event.getActor() instanceof Player))
		{
			return;
		}
		Player player = (Player) event.getActor();
		if (player.getName() == null || !raidState.isRaider(player))
		{
			return;
		}
		diedThisTick.add(Text.sanitize(player.getName()));
	}
}
