package com.coxmistaketracker.state;

import java.util.HashMap;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Hitsplat;
import net.runelite.api.HitsplatID;
import net.runelite.api.Player;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Text;

/**
 * Retrospectively records per-player damage hitsplats by game tick so detectors
 * can attach verified damage values to confirmed mistakes without flagging chip damage.
 */
@Singleton
public class DamageTracker
{
	private final Client client;
	private final Map<String, Map<Integer, Integer>> playerTickDamage = new HashMap<>();
	private final Map<String, Map<Integer, Integer>> playerTickPoisonDamage = new HashMap<>();

	@Inject
	public DamageTracker(Client client)
	{
		this.client = client;
	}

	public void clear()
	{
		playerTickDamage.clear();
		playerTickPoisonDamage.clear();
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (!(event.getActor() instanceof Player))
		{
			return;
		}
		Player player = (Player) event.getActor();
		if (player.getName() == null)
		{
			return;
		}

		Hitsplat hitsplat = event.getHitsplat();
		int amount = hitsplat.getAmount();
		if (amount <= 0)
		{
			return;
		}

		int type = hitsplat.getHitsplatType();
		if (type == HitsplatID.HEAL)
		{
			return;
		}

		String name = Text.sanitize(player.getName());
		int tick = client.getTickCount();

		if (type == HitsplatID.POISON || type == HitsplatID.VENOM)
		{
			playerTickPoisonDamage
				.computeIfAbsent(name, k -> new HashMap<>())
				.merge(tick, amount, Integer::sum);
		}

		playerTickDamage
			.computeIfAbsent(name, k -> new HashMap<>())
			.merge(tick, amount, Integer::sum);
	}

	/**
	 * Returns total damage taken by the player in [tick - lookbackTicks, tick].
	 */
	public int getRecentDamage(String playerName, int currentTick, int lookbackTicks)
	{
		Map<Integer, Integer> ticks = playerTickDamage.get(playerName);
		if (ticks == null || ticks.isEmpty())
		{
			return 0;
		}
		int sum = 0;
		int minTick = currentTick - Math.max(0, lookbackTicks);
		for (Map.Entry<Integer, Integer> e : ticks.entrySet())
		{
			if (e.getKey() >= minTick && e.getKey() <= currentTick)
			{
				sum += e.getValue();
			}
		}
		return sum;
	}

	public int getRecentPoisonDamage(String playerName, int currentTick, int lookbackTicks)
	{
		Map<Integer, Integer> ticks = playerTickPoisonDamage.get(playerName);
		if (ticks == null || ticks.isEmpty())
		{
			return 0;
		}
		int sum = 0;
		int minTick = currentTick - Math.max(0, lookbackTicks);
		for (Map.Entry<Integer, Integer> e : ticks.entrySet())
		{
			if (e.getKey() >= minTick && e.getKey() <= currentTick)
			{
				sum += e.getValue();
			}
		}
		return sum;
	}

	/**
	 * Prunes old tick entries to keep memory bounded.
	 */
	public void pruneOlderThan(int minTickToKeep)
	{
		pruneMap(playerTickDamage, minTickToKeep);
		pruneMap(playerTickPoisonDamage, minTickToKeep);
	}

	private static void pruneMap(Map<String, Map<Integer, Integer>> map, int minTick)
	{
		for (Map<Integer, Integer> ticks : map.values())
		{
			ticks.entrySet().removeIf(e -> e.getKey() < minTick);
		}
	}
}
