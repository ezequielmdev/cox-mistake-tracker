package com.coxmistaketracker.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Immutable-style data record for a single retrospective mistake or death in CoX.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MistakeRecord
{
	private long timestampMs;
	private int gameTick;
	private String playerName;
	private CoxEncounter encounter;
	private CoxMistakeType mistakeType;
	private int damageTaken;
	private MistakeCertainty certainty;
	private boolean death;
	private boolean challengeMode;
}
