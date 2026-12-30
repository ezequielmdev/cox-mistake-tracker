package com.coxmistaketracker;

import com.coxmistaketracker.detector.CoxDetectorManager;
import com.coxmistaketracker.i18n.LanguageService;
import com.coxmistaketracker.i18n.TrackerLanguage;
import com.coxmistaketracker.model.CoxRaider;
import com.coxmistaketracker.model.MistakeRecord;
import com.coxmistaketracker.model.RaidSession;
import com.coxmistaketracker.panel.CoxMistakeTrackerPanel;
import com.coxmistaketracker.state.CoxMistakeRegistry;
import com.coxmistaketracker.state.CoxRaidState;
import com.coxmistaketracker.state.DamageTracker;
import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.Constants;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.PlayerDespawned;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.chat.ChatColorType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
	name = "CoX Mistake Tracker",
	description = "Retrospectively tracks avoidable mistakes, deaths, and avoidable damage in Chambers of Xeric (Normal & Challenge Mode).",
	tags = {"cox", "chambers of xeric", "olm", "raid", "mistakes", "tracker", "challenge mode", "pvm"},
	internalName = "cox-mistake-tracker"
)
public class CoxMistakeTrackerPlugin extends Plugin
{
	public static final String CONFIG_GROUP = "coxMistakeTracker";
	public static final String SHOW_SIDE_PANEL_KEY = "showSidePanel";

	private static final int OVERHEAD_TEXT_TICK_TIMEOUT = 5;
	private static final int CYCLES_PER_GAME_TICK = Constants.GAME_TICK_LENGTH / Constants.CLIENT_TICK_LENGTH;
	private static final int CYCLES_FOR_OVERHEAD_TEXT = OVERHEAD_TEXT_TICK_TIMEOUT * CYCLES_PER_GAME_TICK;

	private static final String RAID_START_MESSAGE = "The raid has begun!";
	private static final String RAID_COMPLETE_MESSAGE = "Congratulations - your raid is complete!";

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ConfigManager configManager;

	@Inject
	private CoxMistakeTrackerConfig config;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ChatMessageManager chatMessageManager;

	@Inject
	private EventBus eventBus;

	@Inject
	private CoxRaidState raidState;

	@Inject
	private DamageTracker damageTracker;

	@Inject
	private CoxDetectorManager detectorManager;

	@Inject
	private CoxMistakeRegistry registry;

	@Inject
	@Named("developerMode")
	private boolean developerMode;

	private CoxMistakeTrackerPanel panel;
	private NavigationButton navButton;
	private boolean navButtonAdded;
	private boolean raidActiveSessionStarted;

	@Provides
	CoxMistakeTrackerConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(CoxMistakeTrackerConfig.class);
	}

	@Override
	protected void startUp() throws Exception
	{
		BufferedImage icon = ImageUtil.loadImageResource(CoxMistakeTrackerPlugin.class, "panel_icon.png");
		panel = new CoxMistakeTrackerPanel(registry, raidState, config, developerMode);

		navButton = NavigationButton.builder()
			.tooltip("CoX Mistake Tracker")
			.icon(icon)
			.priority(6)
			.panel(panel)
			.build();

		updateSidePanelVisibility();
		registry.clearTestPlayer();
		eventBus.register(damageTracker);

		clientThread.invokeLater(() -> {
			raidState.refreshFromVarbits();
			if (raidState.isInRaid())
			{
				onEnteredRaid(false);
			}
			panel.refreshAll();
		});
	}

	@Override
	protected void shutDown() throws Exception
	{
		eventBus.unregister(damageTracker);
		detectorManager.shutdown();
		damageTracker.clear();
		raidState.clearAll();
		raidActiveSessionStarted = false;

		if (navButton != null && navButtonAdded)
		{
			clientToolbar.removeNavigation(navButton);
			navButtonAdded = false;
		}
		if (panel != null)
		{
			panel.shutDown();
		}
		panel = null;
		navButton = null;
	}

	private void updateSidePanelVisibility()
	{
		if (navButton == null)
		{
			return;
		}
		if (config.showSidePanel() && !navButtonAdded)
		{
			clientToolbar.addNavigation(navButton);
			navButtonAdded = true;
		}
		else if (!config.showSidePanel() && navButtonAdded)
		{
			clientToolbar.removeNavigation(navButton);
			navButtonAdded = false;
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!CONFIG_GROUP.equals(event.getGroup()))
		{
			return;
		}

		if (SHOW_SIDE_PANEL_KEY.equals(event.getKey()))
		{
			updateSidePanelVisibility();
		}
		else if (panel != null)
		{
			panel.refreshAll();
		}
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		int varbitId = event.getVarbitId();
		int varpId = event.getVarpId();

		if (varbitId == VarbitID.RAIDS_CLIENT_INDUNGEON
			|| varbitId == VarbitID.RAIDS_CHALLENGE_MODE
			|| varbitId == VarbitID.RAIDS_CLIENT_PARTYSIZE
			|| varpId == VarPlayerID.RAIDS_PARTY_GROUPHOLDER)
		{
			boolean wasInRaid = raidState.isInRaid();
			raidState.refreshFromVarbits();
			boolean nowInRaid = raidState.isInRaid();

			if (!wasInRaid && nowInRaid)
			{
				onEnteredRaid(false);
			}
			else if (wasInRaid && !nowInRaid)
			{
				onLeftRaid();
			}
			else if (raidState.isPartyDissolved())
			{
				raidActiveSessionStarted = false;
			}

			if (panel != null)
			{
				panel.refreshAll();
			}
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOADING)
		{
			// Players respawn / change rooms cleanly
			for (CoxRaider raider : raidState.getActiveRaiders())
			{
				raider.setDead(false);
			}
		}
		else if (event.getGameState() == GameState.LOGGED_IN)
		{
			raidState.refreshFromVarbits();
			if (raidState.isInRaid() && !detectorManager.isStarted())
			{
				detectorManager.startup();
			}
			if (panel != null)
			{
				panel.refreshAll();
			}
		}
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		if (raidState.isInRaid())
		{
			raidState.updateEncounterFromNpc(event.getNpc());
		}
	}

	@Subscribe
	public void onPlayerDespawned(PlayerDespawned event)
	{
		if (raidState.isInRaid())
		{
			raidState.onPlayerDespawned(event.getPlayer());
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (!raidState.isInRaid() || event.getType() != ChatMessageType.FRIENDSCHATNOTIFICATION)
		{
			return;
		}
		String msg = Text.removeTags(event.getMessage());
		if (msg == null)
		{
			return;
		}

		if (msg.startsWith(RAID_START_MESSAGE))
		{
			onEnteredRaid(true);
		}
		else if (msg.startsWith(RAID_COMPLETE_MESSAGE))
		{
			onRaidCompleted();
		}
	}

	// Run after all individual detectors have processed GameTick events
	@Subscribe(priority = -1)
	public void onGameTick(GameTick event)
	{
		if (!raidState.isInRaid())
		{
			return;
		}

		raidState.refreshRaiders();
		registry.updateCurrentParticipants(
			raidState.getKnownParticipants(),
			raidState.isChallengeMode(),
			raidState.getPartySize()
		);

		String localPlayerName = raidState.getLocalPlayerName();
		boolean anyRecorded = false;

		for (CoxRaider raider : raidState.getActiveRaiders())
		{
			if (raider == null)
			{
				continue;
			}
			List<MistakeRecord> detected = detectorManager.detectMistakes(raider);
			for (MistakeRecord record : detected)
			{
				if (registry.recordMistake(record, localPlayerName))
				{
					anyRecorded = true;
					log.debug("Recorded CoX mistake: {} - {} ({} dmg)",
						record.getPlayerName(), record.getMistakeType(), record.getDamageTaken());
					handleRetrospectiveNotifications(raider, record);
				}
			}
			raider.setPreviousWorldLocation(raider.getCurrentWorldLocation());
		}

		detectorManager.afterDetect();
		damageTracker.pruneOlderThan(client.getTickCount() - 10);

		if (anyRecorded && panel != null)
		{
			panel.refreshAll();
		}
	}

	private void onEnteredRaid(boolean forceNewSession)
	{
		raidState.refreshRaiders();
		detectorManager.startup();
		if (forceNewSession || !raidActiveSessionStarted)
		{
			raidState.resetForNewRaid();
			registry.startNewSession(
				raidState.isChallengeMode(),
				raidState.getPartySize(),
				raidState.getKnownParticipants()
			);
			raidActiveSessionStarted = true;
		}
		if (panel != null)
		{
			panel.refreshAll();
		}
	}

	private void onLeftRaid()
	{
		detectorManager.shutdown();
		damageTracker.clear();
	}

	private void onRaidCompleted()
	{
		RaidSession completed = registry.completeCurrentSession();
		raidActiveSessionStarted = false;
		if (completed == null)
		{
			return;
		}

		if (config.showMistakesInChat())
		{
			postRaidSummaryChat(completed);
		}
		if (panel != null)
		{
			panel.refreshAll();
		}
	}

	private void handleRetrospectiveNotifications(CoxRaider raider, MistakeRecord record)
	{
		TrackerLanguage lang = TrackerLanguage.EN;
		String encName = LanguageService.encounterName(lang, record.getEncounter());
		String mistakeName = LanguageService.mistakeName(lang, record.getMistakeType());

		if (config.showMistakesOnOverheadText())
		{
			Player player = raider.getPlayer();
			if (player != null)
			{
				player.setOverheadText(mistakeName + "!");
				player.setOverheadCycle(CYCLES_FOR_OVERHEAD_TEXT);
			}
		}

		if (config.showMistakesInChat())
		{
			String dmgSuffix = record.getDamageTaken() > 0
				? LanguageService.format(lang, "chat.damage_suffix", record.getDamageTaken())
				: "";

			String formatted = LanguageService.format(
				lang,
				"chat.mistake",
				record.getPlayerName(),
				mistakeName,
				encName,
				dmgSuffix
			);

			String built = new ChatMessageBuilder()
				.append(ChatColorType.HIGHLIGHT)
				.append(formatted)
				.build();

			chatMessageManager.queue(QueuedMessage.builder()
				.type(ChatMessageType.GAMEMESSAGE)
				.runeLiteFormattedMessage(built)
				.build());
		}
	}

	private void postRaidSummaryChat(RaidSession session)
	{
		TrackerLanguage lang = TrackerLanguage.EN;
		String mode = session.isChallengeMode()
			? LanguageService.t(lang, "history.mode.cm")
			: LanguageService.t(lang, "history.mode.normal");
		String mvp = CoxMistakeRegistry.findMvpPlayer(session);

		String summary = LanguageService.format(
			lang,
			"chat.summary",
			mode,
			session.getTotalMistakes(),
			session.getTotalDamageTaken(),
			session.getTotalDeaths(),
			mvp
		);

		String built = new ChatMessageBuilder()
			.append(ChatColorType.NORMAL)
			.append(summary)
			.build();

		chatMessageManager.queue(QueuedMessage.builder()
			.type(ChatMessageType.FRIENDSCHATNOTIFICATION)
			.runeLiteFormattedMessage(built)
			.build());
	}
}
