package com.coxmistaketracker;

import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.model.CoxMistakeType;
import com.coxmistaketracker.model.MistakeCertainty;
import com.coxmistaketracker.model.MistakeRecord;
import com.coxmistaketracker.model.PlayerRaidStats;
import com.coxmistaketracker.model.RaidSession;
import com.coxmistaketracker.state.CoxMistakeRegistry;
import com.google.gson.Gson;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import net.runelite.client.config.ConfigManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CoxMistakeRegistryTest
{
	private ConfigManager configManager;
	private CoxMistakeRegistry registry;

	@Before
	public void setUp()
	{
		configManager = Mockito.mock(ConfigManager.class);
		registry = new CoxMistakeRegistry(configManager, new Gson());
		registry.startNewSession(true, 2, new LinkedHashSet<>(Arrays.asList("CK8", "Teammate")));
	}

	@Test
	public void preventsDuplicateMistakesWithinCooldownWindow()
	{
		MistakeRecord first = buildRecord("CK8", CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_LIGHTNING, 100, 32);
		MistakeRecord duplicate = buildRecord("CK8", CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_LIGHTNING, 101, 32);
		MistakeRecord afterCooldown = buildRecord("CK8", CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_LIGHTNING, 105, 28);

		assertTrue(registry.recordMistake(first, "CK8"));
		assertFalse(registry.recordMistake(duplicate, "CK8"));
		assertTrue(registry.recordMistake(afterCooldown, "CK8"));

		assertEquals(2, registry.getCurrentSession().getTotalMistakes());
		assertEquals(60, registry.getCurrentSession().getTotalDamageTaken());
	}

	@Test
	public void completesSessionSavesHistoryAndComputesStatsAndMvp()
	{
		registry.recordMistake(buildRecord("Teammate", CoxEncounter.GREAT_OLM, CoxMistakeType.OLM_ACID_POOL, 300, 10), "CK8");
		registry.recordMistake(buildRecord("Teammate", CoxEncounter.GREAT_OLM, CoxMistakeType.DEATH, 310, 45), "CK8");

		RaidSession completed = registry.completeCurrentSession();
		assertTrue(completed.isCompleted());
		assertTrue(completed.isChallengeMode());
		assertEquals(1, registry.getRaidHistory().size());
		assertEquals("CK8", CoxMistakeRegistry.findMvpPlayer(completed));

		List<PlayerRaidStats> stats = registry.computeAllTimePlayerStats();
		assertEquals(2, stats.size());
		assertEquals("CK8", stats.get(0).getPlayerName());
		assertEquals(100.0, stats.get(0).getCleanRaidRatePercent(), 0.01);
		assertEquals("Teammate", stats.get(1).getPlayerName());
		assertEquals(2, stats.get(1).getTotalMistakes());
		assertEquals(1, stats.get(1).getTotalDeaths());

		registry.clearHistory();
		assertTrue(registry.getRaidHistory().isEmpty());
	}

	private static MistakeRecord buildRecord(
		String player,
		CoxEncounter encounter,
		CoxMistakeType type,
		int tick,
		int dmg)
	{
		return MistakeRecord.builder()
			.timestampMs(System.currentTimeMillis())
			.gameTick(tick)
			.playerName(player)
			.encounter(encounter)
			.mistakeType(type)
			.damageTaken(dmg)
			.certainty(MistakeCertainty.CONFIRMED)
			.death(type.isDeath())
			.challengeMode(true)
			.build();
	}
}
