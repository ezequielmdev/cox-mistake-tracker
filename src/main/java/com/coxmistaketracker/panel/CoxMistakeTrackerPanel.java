package com.coxmistaketracker.panel;

import com.coxmistaketracker.CoxMistakeTrackerConfig;
import com.coxmistaketracker.i18n.LanguageService;
import com.coxmistaketracker.i18n.TrackerLanguage;
import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.model.CoxMistakeType;
import com.coxmistaketracker.model.MistakeCertainty;
import com.coxmistaketracker.model.MistakeRecord;
import com.coxmistaketracker.model.RaidSession;
import com.coxmistaketracker.state.CoxMistakeRegistry;
import com.coxmistaketracker.state.CoxRaidState;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.PluginErrorPanel;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.QuantityFormatter;
import net.runelite.client.util.SwingUtil;

/**
 * RuneLite side panel modeled directly after ToB / ToA Mistake Tracker:
 * - Compact Current Raid / Show All header with Raid Deaths vs Room Deaths skull toggle
 * - Overall summary card (Total players / Total mistakes / Tracked raids) with right-click Reset All
 * - Stacked per-player 5-column icon-grid cards with yellow stack counts
 */
public class CoxMistakeTrackerPanel extends PluginPanel
{
	private static final String HTML_LABEL_TEMPLATE =
		"<html><body style='color:%s'>%s<span style='color:white'>%s</span></body></html>";

	private static final ImageIcon RAID_DEATHS_ICON;
	private static final ImageIcon RAID_DEATHS_ICON_FADED;
	private static final ImageIcon RAID_DEATHS_ICON_HOVER;

	private static final ImageIcon ROOM_DEATHS_ICON;
	private static final ImageIcon ROOM_DEATHS_ICON_FADED;
	private static final ImageIcon ROOM_DEATHS_ICON_HOVER;

	static
	{
		BufferedImage raidDeathsImg = CoxMistakeIconProvider.getRaidDeathsIcon();
		BufferedImage roomDeathsImg = CoxMistakeIconProvider.getRoomDeathsIcon();

		RAID_DEATHS_ICON = new ImageIcon(raidDeathsImg);
		RAID_DEATHS_ICON_FADED = new ImageIcon(ImageUtil.alphaOffset(raidDeathsImg, -180));
		RAID_DEATHS_ICON_HOVER = new ImageIcon(ImageUtil.alphaOffset(raidDeathsImg, -220));

		ROOM_DEATHS_ICON = new ImageIcon(roomDeathsImg);
		ROOM_DEATHS_ICON_FADED = new ImageIcon(ImageUtil.alphaOffset(roomDeathsImg, -180));
		ROOM_DEATHS_ICON_HOVER = new ImageIcon(ImageUtil.alphaOffset(roomDeathsImg, -220));
	}

	private final CoxMistakeRegistry registry;
	private final CoxRaidState raidState;
	private final CoxMistakeTrackerConfig config;

	private final JLabel currentViewTitle = new JLabel();
	private final JButton switchMistakesViewBtn = new JButton();

	private final JRadioButton raidDeathsBtn = new JRadioButton();
	private final JRadioButton roomDeathsBtn = new JRadioButton();

	private final JPanel overallPanel = new JPanel();
	private final JLabel overallPlayersLabel = new JLabel();
	private final JLabel overallMistakesLabel = new JLabel();
	private final JLabel overallRaidsLabel = new JLabel();
	private final JLabel overallIcon = new JLabel();

	private final JPanel mistakesContainer = new JPanel();
	private final PluginErrorPanel errorPanel = new PluginErrorPanel();

	private static final int TEST_PLAYER_TTL_MS = 5 * 60 * 1000;

	private boolean isRaidDeaths = false;
	private boolean isShowingAll = false;
	private int sampleTickCounter = 1000;
	private TrackerLanguage currentLanguage;
	private final Timer testPlayerClearTimer;

	public CoxMistakeTrackerPanel(
		CoxMistakeRegistry registry,
		CoxRaidState raidState,
		CoxMistakeTrackerConfig config,
		boolean developerMode)
	{
		this.registry = registry;
		this.raidState = raidState;
		this.config = config;
		this.currentLanguage = TrackerLanguage.EN;
		this.testPlayerClearTimer = new Timer(TEST_PLAYER_TTL_MS, e -> {
			registry.clearTestPlayer();
			rebuildPanel();
		});
		this.testPlayerClearTimer.setRepeats(false);

		setBorder(new EmptyBorder(6, 6, 6, 6));
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setLayout(new BorderLayout());

		final JPanel layoutPanel = new JPanel();
		layoutPanel.setLayout(new BoxLayout(layoutPanel, BoxLayout.Y_AXIS));
		layoutPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		add(layoutPanel, BorderLayout.NORTH);

		// Header container (2 rows: Current Raid + Show All button; Raid/Room death skull toggles)
		JPanel headerContainer = new JPanel(new GridLayout(2, 1, 0, 0));
		headerContainer.setBackground(ColorScheme.DARKER_GRAY_COLOR);

		final JPanel viewContainer = new JPanel(new BorderLayout());
		viewContainer.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		viewContainer.setPreferredSize(new Dimension(0, 30));
		viewContainer.setBorder(new EmptyBorder(5, 8, 5, 8));

		currentViewTitle.setForeground(Color.WHITE);
		viewContainer.add(currentViewTitle, BorderLayout.WEST);

		switchMistakesViewBtn.setBackground(Color.DARK_GRAY);
		switchMistakesViewBtn.setForeground(Color.WHITE);
		switchMistakesViewBtn.setFocusPainted(false);
		switchMistakesViewBtn.setBorder(new EmptyBorder(4, 10, 4, 10));
		switchMistakesViewBtn.setBorderPainted(true);
		switchMistakesViewBtn.setPreferredSize(new Dimension(100, 22));
		switchMistakesViewBtn.addActionListener(e -> switchMistakesView());
		switchMistakesViewBtn.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseEntered(MouseEvent e)
			{
				switchMistakesViewBtn.setBackground(Color.GRAY);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				switchMistakesViewBtn.setBackground(Color.DARK_GRAY);
			}
		});
		viewContainer.add(switchMistakesViewBtn, BorderLayout.EAST);
		headerContainer.add(viewContainer);

		// Skull death-grouping toggle row
		final JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
		actionButtons.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		actionButtons.setPreferredSize(new Dimension(0, 28));
		actionButtons.setBorder(new EmptyBorder(4, 5, 4, 8));

		SwingUtil.removeButtonDecorations(raidDeathsBtn);
		raidDeathsBtn.setIcon(RAID_DEATHS_ICON_FADED);
		raidDeathsBtn.setRolloverIcon(RAID_DEATHS_ICON_HOVER);
		raidDeathsBtn.setSelectedIcon(RAID_DEATHS_ICON);
		raidDeathsBtn.setToolTipText("Group all raid deaths into a single icon");
		raidDeathsBtn.addActionListener(e -> changeDeathGrouping(true));

		SwingUtil.removeButtonDecorations(roomDeathsBtn);
		roomDeathsBtn.setIcon(ROOM_DEATHS_ICON_FADED);
		roomDeathsBtn.setRolloverIcon(ROOM_DEATHS_ICON_HOVER);
		roomDeathsBtn.setSelectedIcon(ROOM_DEATHS_ICON);
		roomDeathsBtn.setToolTipText("Show each room's deaths separately");
		roomDeathsBtn.addActionListener(e -> changeDeathGrouping(false));

		ButtonGroup deathGroup = new ButtonGroup();
		deathGroup.add(raidDeathsBtn);
		deathGroup.add(roomDeathsBtn);
		roomDeathsBtn.setSelected(true);

		actionButtons.add(raidDeathsBtn);
		actionButtons.add(roomDeathsBtn);
		headerContainer.add(actionButtons);

		// Overall summary panel
		overallPanel.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder(5, 0, 0, 0, ColorScheme.DARK_GRAY_COLOR),
			BorderFactory.createEmptyBorder(8, 10, 8, 10)
		));
		overallPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		overallPanel.setLayout(new BorderLayout());

		overallIcon.setIcon(new ImageIcon(CoxMistakeIconProvider.getOverallIcon()));

		final JPanel overallInfo = new JPanel(new GridLayout(3, 1));
		overallInfo.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		overallInfo.setBorder(new EmptyBorder(2, 10, 2, 0));
		overallPlayersLabel.setFont(FontManager.getRunescapeSmallFont());
		overallMistakesLabel.setFont(FontManager.getRunescapeSmallFont());
		overallRaidsLabel.setFont(FontManager.getRunescapeSmallFont());
		overallInfo.add(overallPlayersLabel);
		overallInfo.add(overallMistakesLabel);
		overallInfo.add(overallRaidsLabel);

		overallPanel.add(overallIcon, BorderLayout.WEST);
		overallPanel.add(overallInfo, BorderLayout.CENTER);

		// Right-click Reset All menu on overall panel
		final JPopupMenu resetAllMenu = new JPopupMenu();
		resetAllMenu.setBorder(new EmptyBorder(5, 5, 5, 5));
		final JMenuItem resetAllItem = new JMenuItem("Reset All");
		resetAllItem.addActionListener(e -> {
			final int result = JOptionPane.showOptionDialog(
				overallPanel,
				t("confirm.clear_body"),
				t("confirm.clear_title"),
				JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE,
				null,
				new String[]{t("confirm.yes"), t("confirm.no")},
				t("confirm.no")
			);
			if (result == JOptionPane.YES_OPTION)
			{
				registry.resetAll();
				refreshAll();
			}
		});
		resetAllMenu.add(resetAllItem);
		overallPanel.setComponentPopupMenu(resetAllMenu);

		mistakesContainer.setLayout(new BoxLayout(mistakesContainer, BoxLayout.Y_AXIS));
		mistakesContainer.setBackground(ColorScheme.DARK_GRAY_COLOR);

		layoutPanel.add(headerContainer);
		layoutPanel.add(overallPanel);
		layoutPanel.add(mistakesContainer);

		if (developerMode)
		{
			JButton testButton = new JButton("Test Mistakes");
			testButton.addActionListener(e -> populateSampleMistakes());
			layoutPanel.add(testButton);
		}

		updateStaticLabels();
		refreshAll();
	}

	public void shutDown()
	{
		testPlayerClearTimer.stop();
	}

	public void setLanguage(TrackerLanguage lang)
	{
		if (lang == null)
		{
			return;
		}
		SwingUtilities.invokeLater(() -> {
			this.currentLanguage = lang;
			updateStaticLabels();
			refreshAll();
		});
	}

	public void refreshAll()
	{
		SwingUtilities.invokeLater(this::rebuildPanel);
	}

	private void rebuildPanel()
	{
		List<RaidSession> sessions = registry.getSessionsForView(isShowingAll);
		Map<String, List<MistakeRecord>> mistakesByPlayer = new LinkedHashMap<>();
		Map<String, Integer> raidsByPlayer = new LinkedHashMap<>();

		int totalMistakes = 0;
		for (RaidSession session : sessions)
		{
			Map<String, Boolean> seenInSession = new LinkedHashMap<>();
			for (MistakeRecord m : session.getMistakes())
			{
				// Hide Test Player automatically while actively inside a real CoX raid (Current Raid view)
				if (!isShowingAll && raidState.isInRaid()
					&& CoxMistakeRegistry.TEST_PLAYER_NAME.equals(m.getPlayerName()))
				{
					continue;
				}
				mistakesByPlayer.computeIfAbsent(m.getPlayerName(), k -> new ArrayList<>()).add(m);
				seenInSession.put(m.getPlayerName(), Boolean.TRUE);
				totalMistakes++;
			}
			if (isShowingAll)
			{
				for (String p : seenInSession.keySet())
				{
					raidsByPlayer.merge(p, 1, Integer::sum);
				}
			}
		}

		SwingUtil.fastRemoveAll(mistakesContainer);

		// Order players: local player first, then remaining players
		List<String> orderedPlayers = new ArrayList<>(mistakesByPlayer.keySet());
		String localPlayer = raidState.getLocalPlayerName();
		if (localPlayer != null && !localPlayer.isEmpty())
		{
			orderedPlayers.sort((a, b) -> {
				boolean aLocal = localPlayer.equalsIgnoreCase(a);
				boolean bLocal = localPlayer.equalsIgnoreCase(b);
				if (aLocal != bLocal)
				{
					return aLocal ? -1 : 1;
				}
				return 0;
			});
		}

		for (String playerName : orderedPlayers)
		{
			CoxPlayerMistakesBox box = new CoxPlayerMistakesBox(playerName);
			box.rebuild(
				mistakesByPlayer.get(playerName),
				isShowingAll ? raidsByPlayer.getOrDefault(playerName, 0) : 0,
				isRaidDeaths,
				true,
				true,
				currentLanguage
			);

			JPopupMenu menu = box.getComponentPopupMenu();
			if (menu != null)
			{
				JMenuItem resetPlayer = new JMenuItem("Reset ALL Mistakes for " + playerName);
				resetPlayer.addActionListener(e -> {
					registry.removeAllMistakesForPlayer(playerName);
					refreshAll();
				});
				menu.add(resetPlayer);
			}

			mistakesContainer.add(box);
		}

		overallPlayersLabel.setText(htmlLabel("Total players: ", orderedPlayers.size()));
		overallMistakesLabel.setText(htmlLabel("Total mistakes: ", totalMistakes));
		overallRaidsLabel.setText(htmlLabel("Tracked raids: ", registry.getTrackedRaidsCount(isShowingAll)));

		boolean isEmpty = orderedPlayers.isEmpty();
		if (isEmpty)
		{
			errorPanel.setContent(t("plugin.title"), t("empty.current"));
			add(errorPanel, BorderLayout.CENTER);
			overallPanel.setVisible(false);
			mistakesContainer.setVisible(false);
		}
		else
		{
			remove(errorPanel);
			overallPanel.setVisible(true);
			mistakesContainer.setVisible(true);
		}

		revalidate();
		repaint();
	}

	private void updateStaticLabels()
	{
		Font font = getUiFont();
		currentViewTitle.setFont(font);
		switchMistakesViewBtn.setFont(font);
		overallPlayersLabel.setFont(font);
		overallMistakesLabel.setFont(font);
		overallRaidsLabel.setFont(font);

		currentViewTitle.setText(isShowingAll ? "All Raids" : "Current Raid");
		switchMistakesViewBtn.setText(isShowingAll ? "Show Current" : "Show All");
	}

	private void switchMistakesView()
	{
		isShowingAll = !isShowingAll;
		updateStaticLabels();
		rebuildPanel();
	}

	private void changeDeathGrouping(boolean raidDeaths)
	{
		this.isRaidDeaths = raidDeaths;
		(raidDeaths ? raidDeathsBtn : roomDeathsBtn).setSelected(true);
		rebuildPanel();
	}

	private void populateSampleMistakes()
	{
		String local = raidState.getLocalPlayerName();
		String testPlayer = "Test Player";
		sampleTickCounter += 100;
		int tick = sampleTickCounter;

		// Add one death per CoX boss/room (all 14 encounters)
		for (CoxEncounter encounter : CoxEncounter.values())
		{
			if (encounter == CoxEncounter.OTHER)
			{
				continue;
			}
			registry.recordMistake(sample(testPlayer, encounter, CoxMistakeType.DEATH, tick, 40), local);
		}

		// Add one of every CoX mistake type
		for (CoxMistakeType type : CoxMistakeType.values())
		{
			if (type == CoxMistakeType.DEATH)
			{
				continue;
			}
			registry.recordMistake(sample(testPlayer, type.getDefaultEncounter(), type, tick, 25), local);
		}

		// Auto-clear Test Player after 5 minutes so it never spams the history
		testPlayerClearTimer.restart();
		refreshAll();
	}

	private static MistakeRecord sample(String player, CoxEncounter enc, CoxMistakeType type, int tick, int dmg)
	{
		return MistakeRecord.builder()
			.timestampMs(System.currentTimeMillis())
			.gameTick(tick)
			.playerName(player)
			.encounter(enc)
			.mistakeType(type)
			.damageTaken(dmg)
			.certainty(MistakeCertainty.CONFIRMED)
			.death(type.isDeath())
			.challengeMode(false)
			.build();
	}

	private Font getUiFont()
	{
		if (currentLanguage != null && currentLanguage.usesNonLatinScript())
		{
			return new Font(Font.SANS_SERIF, Font.PLAIN, 11);
		}
		return FontManager.getRunescapeSmallFont();
	}

	private static String htmlLabel(String key, long value)
	{
		final String valueStr = QuantityFormatter.quantityToStackSize(value);
		return String.format(HTML_LABEL_TEMPLATE, ColorUtil.toHexColor(ColorScheme.LIGHT_GRAY_COLOR), key, valueStr);
	}

	private String t(String key)
	{
		return LanguageService.t(currentLanguage, key);
	}
}
