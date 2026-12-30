package com.coxmistaketracker.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Aggregated statistics for a single player across one raid or all tracked raids.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerRaidStats
{
	private String playerName;
	private int raidsParticipated;
	private int totalMistakes;
	private int totalDeaths;
	private int totalDamageTaken;
	private int cleanRaids;

	public double getMistakesPerRaid()
	{
		return raidsParticipated > 0 ? (double) totalMistakes / raidsParticipated : 0.0;
	}

	public double getDamagePerRaid()
	{
		return raidsParticipated > 0 ? (double) totalDamageTaken / raidsParticipated : 0.0;
	}

	public double getCleanRaidRatePercent()
	{
		return raidsParticipated > 0 ? (cleanRaids * 100.0) / raidsParticipated : 0.0;
	}
}
