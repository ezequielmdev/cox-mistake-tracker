package com.coxmistaketracker.state;

import com.coxmistaketracker.CoxMistakeTrackerPlugin;
import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.model.CoxMistakeType;
import com.coxmistaketracker.model.MistakeRecord;
import com.coxmistaketracker.model.PlayerRaidStats;
import com.coxmistaketracker.model.RaidSession;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;

/**
 * Centralized mistake registry with deduplication, config-based filtering,
 * team/individual analytics, and local persistence via RuneLite's ConfigManager + Gson.
 */
@Slf4j
@Singleton
public class CoxMistakeRegistry
{
	public static final String HISTORY_CONFIG_KEY = "raidHistoryJson";
	public static final String TEST_PLAYER_NAME = "Test Player";
	public static final int MAX_SAVED_RAIDS = 50;

	private static final Type HISTORY_LIST_TYPE = new TypeToken<List<RaidSession>>()
	{
	}.getType();

	private final ConfigManager configManager;
	private final Gson gson;

	@Getter
	private RaidSession currentSession;

	@Getter
	private RaidSession lastCompletedSession;

	private final List<RaidSession> raidHistory = new ArrayList<>();
	private final Map<String, Integer> dedupLastTick = new HashMap<>();

	@Inject
	public CoxMistakeRegistry(ConfigManager configManager, Gson gson)
	{
		this.configManager = configManager;
		this.gson = gson;
		this.currentSession = createEmptySession(false, 1, Collections.emptySet());
		loadHistory();
	}

	public synchronized void startNewSession(boolean challengeMode, int partySize, Set<String> participants)
	{
		clearTestPlayer();
		dedupLastTick.clear();
		this.currentSession = createEmptySession(challengeMode, partySize, participants);
	}

	public synchronized void updateCurrentParticipants(Set<String> participants, boolean challengeMode, int partySize)
	{
		if (currentSession == null)
		{
			currentSession = createEmptySession(challengeMode, partySize, participants);
			return;
		}
		currentSession.setChallengeMode(challengeMode);
		currentSession.setPartySize(Math.max(partySize, participants.size()));
		currentSession.getParticipants().addAll(participants);
	}

	/**
	 * Attempts to record a mistake after checking tick deduplication.
	 *
	 * @return true if the mistake was accepted and recorded, false if duplicate
	 */
	public synchronized boolean recordMistake(MistakeRecord record, String localPlayerName)
	{
		if (record == null || record.getPlayerName() == null || record.getMistakeType() == null)
		{
			return false;
		}

		String dedupKey = record.getPlayerName().toLowerCase()
			+ "|" + record.getMistakeType().name()
			+ "|" + (record.getEncounter() != null ? record.getEncounter().name() : CoxEncounter.OTHER.name());

		Integer lastTick = dedupLastTick.get(dedupKey);
		int minGap = Math.max(1, record.getMistakeType().getDeduplicationTicks());
		if (lastTick != null && (record.getGameTick() - lastTick) < minGap)
		{
			return false;
		}

		dedupLastTick.put(dedupKey, record.getGameTick());

		if (currentSession == null)
		{
			currentSession = createEmptySession(record.isChallengeMode(), 1, Collections.singleton(record.getPlayerName()));
		}
		currentSession.getParticipants().add(record.getPlayerName());
		currentSession.getMistakes().add(record);
		return true;
	}

	public synchronized RaidSession completeCurrentSession()
	{
		if (currentSession == null)
		{
			return null;
		}
		// Never persist developer-mode Test Player entries into saved raid history
		currentSession.getMistakes().removeIf(m -> TEST_PLAYER_NAME.equals(m.getPlayerName()));
		currentSession.getParticipants().remove(TEST_PLAYER_NAME);

		currentSession.setCompleted(true);
		currentSession.setEndedAtMs(System.currentTimeMillis());
		this.lastCompletedSession = currentSession;

		raidHistory.add(0, currentSession);
		while (raidHistory.size() > MAX_SAVED_RAIDS)
		{
			raidHistory.remove(raidHistory.size() - 1);
		}
		saveHistory();
		return currentSession;
	}

	public synchronized void clearTestPlayer()
	{
		removeAllMistakesForPlayer(TEST_PLAYER_NAME);
		dedupLastTick.keySet().removeIf(k -> k.startsWith(TEST_PLAYER_NAME.toLowerCase() + "|"));
	}

	public synchronized void resetCurrentSession()
	{
		dedupLastTick.clear();
		boolean cm = currentSession != null && currentSession.isChallengeMode();
		int size = currentSession != null ? currentSession.getPartySize() : 1;
		Set<String> players = currentSession != null
			? new LinkedHashSet<>(currentSession.getParticipants())
			: Collections.emptySet();
		currentSession = createEmptySession(cm, size, players);
	}

	public synchronized List<RaidSession> getRaidHistory()
	{
		return new ArrayList<>(raidHistory);
	}

	public synchronized void clearHistory()
	{
		raidHistory.clear();
		lastCompletedSession = null;
		saveHistory();
	}

	public synchronized void resetAll()
	{
		dedupLastTick.clear();
		raidHistory.clear();
		lastCompletedSession = null;
		currentSession = createEmptySession(
			currentSession != null && currentSession.isChallengeMode(),
			1,
			Collections.emptySet()
		);
		saveHistory();
	}

	public synchronized void removeAllMistakesForPlayer(String playerName)
	{
		if (playerName == null)
		{
			return;
		}
		if (currentSession != null)
		{
			currentSession.getMistakes().removeIf(m -> playerName.equals(m.getPlayerName()));
			currentSession.getParticipants().remove(playerName);
		}
		for (RaidSession session : raidHistory)
		{
			session.getMistakes().removeIf(m -> playerName.equals(m.getPlayerName()));
			session.getParticipants().remove(playerName);
		}
		saveHistory();
	}

	public synchronized List<RaidSession> getSessionsForView(boolean showAllRaids)
	{
		if (!showAllRaids)
		{
			return currentSession != null
				? Collections.singletonList(currentSession)
				: Collections.emptyList();
		}
		List<RaidSession> all = new ArrayList<>(raidHistory);
		if (currentSession != null && !currentSession.isCompleted()
			&& (!currentSession.getMistakes().isEmpty() || !currentSession.getParticipants().isEmpty()))
		{
			all.add(0, currentSession);
		}
		return all;
	}

	public synchronized int getTrackedRaidsCount(boolean showAllRaids)
	{
		if (!showAllRaids)
		{
			return 1;
		}
		return Math.max(1, getSessionsForView(true).size());
	}

	public synchronized List<PlayerRaidStats> computeAllTimePlayerStats()
	{
		List<RaidSession> allSessions = new ArrayList<>(raidHistory);
		if (currentSession != null && !currentSession.isCompleted()
			&& (!currentSession.getMistakes().isEmpty() || !currentSession.getParticipants().isEmpty()))
		{
			allSessions.add(currentSession);
		}
		return aggregatePlayerStats(allSessions);
	}

	public static List<PlayerRaidStats> aggregatePlayerStats(List<RaidSession> sessions)
	{
		Map<String, PlayerRaidStats> byPlayer = new LinkedHashMap<>();

		for (RaidSession session : sessions)
		{
			Set<String> sessionPlayers = new LinkedHashSet<>(session.getParticipants());
			Map<String, Integer> sessionMistakesByPlayer = new HashMap<>();
			Map<String, Integer> sessionDeathsByPlayer = new HashMap<>();
			Map<String, Integer> sessionDamageByPlayer = new HashMap<>();

			for (MistakeRecord m : session.getMistakes())
			{
				sessionPlayers.add(m.getPlayerName());
				sessionMistakesByPlayer.merge(m.getPlayerName(), 1, Integer::sum);
				if (m.isDeath())
				{
					sessionDeathsByPlayer.merge(m.getPlayerName(), 1, Integer::sum);
				}
				sessionDamageByPlayer.merge(m.getPlayerName(), Math.max(0, m.getDamageTaken()), Integer::sum);
			}

			for (String player : sessionPlayers)
			{
				PlayerRaidStats stats = byPlayer.computeIfAbsent(player, p -> PlayerRaidStats.builder()
					.playerName(p)
					.build());
				stats.setRaidsParticipated(stats.getRaidsParticipated() + 1);
				int mCount = sessionMistakesByPlayer.getOrDefault(player, 0);
				stats.setTotalMistakes(stats.getTotalMistakes() + mCount);
				stats.setTotalDeaths(stats.getTotalDeaths() + sessionDeathsByPlayer.getOrDefault(player, 0));
				stats.setTotalDamageTaken(stats.getTotalDamageTaken() + sessionDamageByPlayer.getOrDefault(player, 0));
				if (mCount == 0)
				{
					stats.setCleanRaids(stats.getCleanRaids() + 1);
				}
			}
		}

		List<PlayerRaidStats> result = new ArrayList<>(byPlayer.values());
		result.sort(Comparator.comparingDouble(PlayerRaidStats::getMistakesPerRaid)
			.thenComparingInt(PlayerRaidStats::getTotalMistakes)
			.thenComparing(PlayerRaidStats::getPlayerName));
		return result;
	}

	public static String findMvpPlayer(RaidSession session)
	{
		if (session == null || session.getParticipants().isEmpty())
		{
			return "-";
		}
		Map<String, Integer> mistakes = new HashMap<>();
		Map<String, Integer> damage = new HashMap<>();
		for (String p : session.getParticipants())
		{
			mistakes.put(p, 0);
			damage.put(p, 0);
		}
		for (MistakeRecord m : session.getMistakes())
		{
			mistakes.merge(m.getPlayerName(), 1, Integer::sum);
			damage.merge(m.getPlayerName(), Math.max(0, m.getDamageTaken()), Integer::sum);
		}
		return mistakes.keySet().stream()
			.min(Comparator.comparingInt((String p) -> mistakes.getOrDefault(p, 0))
				.thenComparingInt(p -> damage.getOrDefault(p, 0))
				.thenComparing(String::compareToIgnoreCase))
			.orElse("-");
	}

	private void loadHistory()
	{
		try
		{
			String json = configManager.getConfiguration(CoxMistakeTrackerPlugin.CONFIG_GROUP, HISTORY_CONFIG_KEY);
			if (json == null || json.isEmpty())
			{
				return;
			}
			List<RaidSession> loaded = gson.fromJson(json, HISTORY_LIST_TYPE);
			if (loaded != null)
			{
				raidHistory.clear();
				for (RaidSession s : loaded)
				{
					s.getMistakes().removeIf(m -> TEST_PLAYER_NAME.equals(m.getPlayerName()));
					s.getParticipants().remove(TEST_PLAYER_NAME);
					raidHistory.add(s);
				}
				if (!raidHistory.isEmpty())
				{
					lastCompletedSession = raidHistory.get(0);
				}
			}
		}
		catch (Exception ex)
		{
			log.debug("Could not parse saved CoX raid history, starting fresh", ex);
		}
	}

	private void saveHistory()
	{
		try
		{
			String json = gson.toJson(raidHistory, HISTORY_LIST_TYPE);
			configManager.setConfiguration(CoxMistakeTrackerPlugin.CONFIG_GROUP, HISTORY_CONFIG_KEY, json);
		}
		catch (Exception ex)
		{
			log.debug("Failed to persist CoX raid history", ex);
		}
	}

	private static RaidSession createEmptySession(boolean challengeMode, int partySize, Set<String> participants)
	{
		return RaidSession.builder()
			.raidId(UUID.randomUUID().toString())
			.startedAtMs(System.currentTimeMillis())
			.challengeMode(challengeMode)
			.completed(false)
			.partySize(Math.max(1, partySize))
			.participants(new LinkedHashSet<>(participants))
			.mistakes(new ArrayList<>())
			.build();
	}
}
