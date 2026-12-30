package com.coxmistaketracker.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a single Chambers of Xeric raid session (in-progress or completed).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RaidSession
{
	private String raidId;
	private long startedAtMs;
	private long endedAtMs;
	private boolean challengeMode;
	private boolean completed;
	private int partySize;
	@Builder.Default
	private Set<String> participants = new LinkedHashSet<>();
	@Builder.Default
	private List<MistakeRecord> mistakes = new ArrayList<>();

	public int getTotalMistakes()
	{
		return mistakes != null ? mistakes.size() : 0;
	}

	public int getTotalDeaths()
	{
		if (mistakes == null)
		{
			return 0;
		}
		int count = 0;
		for (MistakeRecord r : mistakes)
		{
			if (r.isDeath())
			{
				count++;
			}
		}
		return count;
	}

	public int getTotalDamageTaken()
	{
		if (mistakes == null)
		{
			return 0;
		}
		int sum = 0;
		for (MistakeRecord r : mistakes)
		{
			sum += Math.max(0, r.getDamageTaken());
		}
		return sum;
	}
}
