package com.coxmistaketracker.detector;

import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.model.CoxMistakeType;
import com.coxmistaketracker.model.CoxRaider;
import com.coxmistaketracker.model.MistakeCertainty;
import com.coxmistaketracker.model.MistakeRecord;
import com.coxmistaketracker.state.CoxRaidState;
import com.coxmistaketracker.state.DamageTracker;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import lombok.NonNull;
import net.runelite.api.Client;
import net.runelite.api.Constants;
import net.runelite.api.GraphicsObject;
import net.runelite.api.HeadIcon;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.eventbus.EventBus;

/**
 * Base class for all independent, strictly retrospective Chambers of Xeric mistake detectors.
 */
public abstract class BaseCoxDetector
{
	protected static final int CYCLES_PER_GAME_TICK = Constants.GAME_TICK_LENGTH / Constants.CLIENT_TICK_LENGTH;

	@Inject
	protected Client client;

	@Inject
	protected EventBus eventBus;

	@Inject
	protected CoxRaidState raidState;

	@Inject
	protected DamageTracker damageTracker;

	private boolean started;

	public void startup()
	{
		if (started)
		{
			return;
		}
		cleanup();
		syncExistingNpcs();
		eventBus.register(this);
		started = true;
	}

	public void shutdown()
	{
		if (!started)
		{
			return;
		}
		eventBus.unregister(this);
		cleanup();
		started = false;
	}

	/**
	 * Optional hook for detectors to scan already-spawned NPCs when starting mid-raid or mid-floor.
	 */
	protected void syncExistingNpcs()
	{
	}

	public abstract CoxEncounter getEncounter();

	public abstract void cleanup();

	public abstract List<MistakeRecord> detectMistakes(@NonNull CoxRaider raider);

	public abstract void afterDetect();

	/**
	 * Active throughout the Chambers of Xeric raid. Multiple rooms share the same 104x104 floor scene,
	 * so each detector validates its own room's NPCs/mechanics rather than relying on a single global room flag.
	 */
	public boolean isActive()
	{
		return raidState.isInRaid();
	}

	protected WorldPoint getWorldPoint(GraphicsObject graphicsObject)
	{
		if (graphicsObject == null || graphicsObject.getLocation() == null)
		{
			return null;
		}
		return WorldPoint.fromLocal(client, graphicsObject.getLocation());
	}

	protected WorldPoint getWorldPoint(LocalPoint localPoint)
	{
		if (localPoint == null)
		{
			return null;
		}
		return WorldPoint.fromLocal(client, localPoint);
	}

	protected int getActivationTick(GraphicsObject graphicsObject, int hitDelayTicks)
	{
		int ticksToStart = (graphicsObject.getStartCycle() - client.getGameCycle()) / CYCLES_PER_GAME_TICK;
		return client.getTickCount() + Math.max(0, ticksToStart) + hitDelayTicks;
	}

	protected int getActivationTick(Projectile projectile)
	{
		int ticksRemaining = projectile.getRemainingCycles() / CYCLES_PER_GAME_TICK;
		return client.getTickCount() + Math.max(0, ticksRemaining);
	}

	protected Set<WorldPoint> tilesInRadius(WorldPoint center, int radius)
	{
		Set<WorldPoint> tiles = new HashSet<>();
		if (center == null)
		{
			return tiles;
		}
		for (int dx = -radius; dx <= radius; dx++)
		{
			for (int dy = -radius; dy <= radius; dy++)
			{
				tiles.add(center.dx(dx).dy(dy));
			}
		}
		return tiles;
	}

	protected boolean isRaiderAtAny(CoxRaider raider, Set<WorldPoint> tiles)
	{
		if (tiles == null || tiles.isEmpty())
		{
			return false;
		}
		WorldPoint prev = raider.getPreviousWorldLocation();
		WorldPoint curr = raider.getCurrentWorldLocation();
		return (prev != null && tiles.contains(prev)) || (curr != null && tiles.contains(curr));
	}

	/**
	 * Checks whether the raider stood on a hazard tile scheduled within [tick - window, tick + window].
	 * Prevents missed detections caused by ±1 tick rounding between projectile/graphics activation and hitsplats.
	 */
	protected boolean isRaiderHitInWindow(
		CoxRaider raider,
		Map<Integer, Set<WorldPoint>> tilesByTick,
		int tick,
		int window)
	{
		if (tilesByTick == null || tilesByTick.isEmpty())
		{
			return false;
		}
		for (int t = tick - window; t <= tick + window; t++)
		{
			if (isRaiderAtAny(raider, tilesByTick.get(t)))
			{
				return true;
			}
		}
		return false;
	}

	protected void pruneOlderThan(Map<Integer, ?> map, int minTickToKeep)
	{
		if (map != null && !map.isEmpty())
		{
			map.keySet().removeIf(t -> t < minTickToKeep);
		}
	}

	protected boolean isMissingProtectionPrayer(Player player, HeadIcon required)
	{
		if (player == null || required == null)
		{
			return false;
		}
		return player.getOverheadIcon() != required;
	}

	protected MistakeRecord makeRecord(
		CoxRaider raider,
		CoxEncounter encounter,
		CoxMistakeType type,
		int damageTaken,
		MistakeCertainty certainty)
	{
		return MistakeRecord.builder()
			.timestampMs(System.currentTimeMillis())
			.gameTick(client.getTickCount())
			.playerName(raider.getName())
			.encounter(encounter != null ? encounter : type.getDefaultEncounter())
			.mistakeType(type)
			.damageTaken(Math.max(0, damageTaken))
			.certainty(certainty)
			.death(type.isDeath())
			.challengeMode(raidState.isChallengeMode())
			.build();
	}
}
