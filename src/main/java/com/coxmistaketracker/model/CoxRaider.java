package com.coxmistaketracker.model;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;

/**
 * Live raider state during an active Chambers of Xeric raid.
 */
@Getter
public class CoxRaider
{
	private final String name;
	@Setter
	private Player player;
	@Setter
	private WorldPoint previousWorldLocation;
	@Setter
	private boolean dead;
	@Setter
	private int lastDeathTick = -100;

	public CoxRaider(@NonNull Player player, @NonNull String sanitizedName)
	{
		this.name = sanitizedName;
		this.player = player;
		this.previousWorldLocation = player.getWorldLocation();
	}

	public WorldPoint getCurrentWorldLocation()
	{
		return player != null ? player.getWorldLocation() : previousWorldLocation;
	}
}
