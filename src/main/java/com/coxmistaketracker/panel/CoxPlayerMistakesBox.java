package com.coxmistaketracker.panel;

import com.coxmistaketracker.i18n.LanguageService;
import com.coxmistaketracker.i18n.TrackerLanguage;
import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.model.CoxMistakeType;
import com.coxmistaketracker.model.MistakeRecord;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import lombok.Getter;
import lombok.NonNull;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;

/**
 * Per-player mistake card matching the ToA/ToB Mistake Tracker 5-column icon grid layout.
 */
public class CoxPlayerMistakesBox extends JPanel
{
	private static final int ITEMS_PER_ROW = 5;

	@NonNull
	@Getter
	private final String playerName;

	private final JPanel mistakesContainer = new JPanel();
	private final JLabel playerNameLabel;
	private final JLabel mistakeCountLabel;
	private final JLabel raidCountLabel;

	private static final class GroupedMistakeEntry
	{
		final CoxMistakeType type;
		final CoxEncounter encounter;
		int count;
		int totalDamage;

		GroupedMistakeEntry(CoxMistakeType type, CoxEncounter encounter)
		{
			this.type = type;
			this.encounter = encounter;
		}
	}

	public CoxPlayerMistakesBox(@NonNull String playerName)
	{
		this.playerName = playerName;

		setLayout(new BorderLayout(0, 1));
		setBorder(new EmptyBorder(5, 0, 0, 0));
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		final JPanel titleBar = new JPanel(new BorderLayout(5, 0));
		titleBar.setBorder(new EmptyBorder(7, 7, 7, 7));
		titleBar.setBackground(ColorScheme.DARKER_GRAY_COLOR.darker());

		playerNameLabel = new JLabel(playerName);
		playerNameLabel.setFont(FontManager.getRunescapeSmallFont());
		playerNameLabel.setForeground(Color.WHITE);
		titleBar.add(playerNameLabel, BorderLayout.WEST);

		mistakeCountLabel = new JLabel();
		mistakeCountLabel.setFont(FontManager.getRunescapeSmallFont());
		mistakeCountLabel.setForeground(Color.LIGHT_GRAY);
		mistakeCountLabel.setHorizontalAlignment(SwingConstants.RIGHT);
		titleBar.add(mistakeCountLabel, BorderLayout.CENTER);

		raidCountLabel = new JLabel();
		raidCountLabel.setFont(FontManager.getRunescapeSmallFont());
		raidCountLabel.setForeground(Color.GRAY);
		titleBar.add(raidCountLabel, BorderLayout.EAST);

		add(titleBar, BorderLayout.NORTH);
		add(mistakesContainer, BorderLayout.CENTER);

		final JPopupMenu popupMenu = new JPopupMenu();
		popupMenu.setBorder(new EmptyBorder(5, 5, 5, 5));
		setComponentPopupMenu(popupMenu);
	}

	public void rebuild(
		List<MistakeRecord> records,
		int trackedRaidsForPlayer,
		boolean isRaidDeaths,
		boolean showDamageTaken,
		boolean showDeaths,
		TrackerLanguage language)
	{
		Font smallFont = getSmallFont(language);
		playerNameLabel.setFont(smallFont);
		mistakeCountLabel.setFont(smallFont);
		raidCountLabel.setFont(smallFont);

		Map<String, GroupedMistakeEntry> grouped = new LinkedHashMap<>();
		int totalMistakes = 0;

		for (MistakeRecord r : records)
		{
			if (r.isDeath() && !showDeaths)
			{
				continue;
			}
			totalMistakes++;

			String key;
			CoxEncounter encForIcon;
			if (r.getMistakeType() == CoxMistakeType.DEATH)
			{
				if (isRaidDeaths)
				{
					key = "DEATH_ALL";
					encForIcon = null;
				}
				else
				{
					encForIcon = r.getEncounter() != null ? r.getEncounter() : CoxEncounter.OTHER;
					key = "DEATH_" + encForIcon.name();
				}
			}
			else
			{
				encForIcon = r.getEncounter() != null ? r.getEncounter() : r.getMistakeType().getDefaultEncounter();
				key = r.getMistakeType().name();
			}

			GroupedMistakeEntry entry = grouped.computeIfAbsent(key, k -> new GroupedMistakeEntry(r.getMistakeType(), encForIcon));
			entry.count++;
			entry.totalDamage += Math.max(0, r.getDamageTaken());
		}

		// Sort deaths first (matches ToB/ToA visual ordering), then by count descending
		List<GroupedMistakeEntry> items = new ArrayList<>(grouped.values());
		items.sort((a, b) -> {
			boolean aDeath = a.type == CoxMistakeType.DEATH;
			boolean bDeath = b.type == CoxMistakeType.DEATH;
			if (aDeath != bDeath)
			{
				return aDeath ? -1 : 1;
			}
			return Integer.compare(b.count, a.count);
		});

		int numRows = Math.max(1, (int) Math.ceil((double) items.size() / ITEMS_PER_ROW));
		mistakesContainer.removeAll();
		mistakesContainer.setLayout(new GridLayout(numRows, ITEMS_PER_ROW, 1, 1));
		mistakesContainer.setBackground(ColorScheme.DARK_GRAY_COLOR);

		for (int i = 0; i < numRows * ITEMS_PER_ROW; i++)
		{
			final JPanel slot = new JPanel(new BorderLayout(0, 0));
			slot.setPreferredSize(new Dimension(36, 36));
			slot.setMaximumSize(new Dimension(36, 36));
			slot.setBackground(ColorScheme.DARKER_GRAY_COLOR);

			if (i < items.size())
			{
				GroupedMistakeEntry entry = items.get(i);
				BufferedImage img = CoxMistakeIconProvider.getIcon(entry.type, entry.encounter, isRaidDeaths);

				final JLabel imageLabel = new JLabel();
				imageLabel.setLayout(new BorderLayout(0, 0));
				imageLabel.setVerticalAlignment(SwingConstants.CENTER);
				imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
				if (img != null)
				{
					imageLabel.setIcon(new ImageIcon(img));
				}
				imageLabel.setToolTipText(buildTooltip(entry, isRaidDeaths, showDamageTaken, language));

				final JLabel quantityLabel = new JLabel(String.valueOf(entry.count));
				quantityLabel.setFont(FontManager.getRunescapeSmallFont());
				quantityLabel.setForeground(Color.YELLOW);
				quantityLabel.setBorder(new EmptyBorder(1, 2, 0, 0));
				quantityLabel.setVerticalAlignment(SwingConstants.TOP);
				quantityLabel.setHorizontalAlignment(SwingConstants.LEFT);

				imageLabel.add(quantityLabel, BorderLayout.NORTH);
				slot.add(imageLabel, BorderLayout.CENTER);
			}

			mistakesContainer.add(slot);
		}

		String mistakeWord = LanguageService.t(language, "metric.mistakes");
		mistakeCountLabel.setText(String.format("%d %s", totalMistakes, mistakeWord));

		if (trackedRaidsForPlayer > 0)
		{
			String raidWord = LanguageService.t(language, "metric.raids");
			raidCountLabel.setText(String.format("(%d %s)", trackedRaidsForPlayer, raidWord));
		}
		else
		{
			raidCountLabel.setText("");
		}

		setVisible(totalMistakes > 0);
		mistakesContainer.revalidate();
		mistakesContainer.repaint();
		revalidate();
		repaint();
	}

	private static String buildTooltip(
		GroupedMistakeEntry entry,
		boolean isRaidDeaths,
		boolean showDamageTaken,
		TrackerLanguage lang)
	{
		String name;
		if (entry.type == CoxMistakeType.DEATH)
		{
			String deathStr = LanguageService.mistakeName(lang, CoxMistakeType.DEATH);
			if (!isRaidDeaths && entry.encounter != null)
			{
				name = deathStr + " (" + LanguageService.encounterName(lang, entry.encounter) + ")";
			}
			else
			{
				name = deathStr;
			}
		}
		else
		{
			name = LanguageService.mistakeName(lang, entry.type)
				+ " (" + LanguageService.encounterName(lang, entry.encounter) + ")";
		}

		StringBuilder sb = new StringBuilder();
		sb.append(name).append(" x ").append(entry.count);
		if (showDamageTaken && entry.totalDamage > 0)
		{
			sb.append(" — ").append(entry.totalDamage).append(" dmg");
		}
		return sb.toString();
	}

	private static Font getSmallFont(TrackerLanguage lang)
	{
		if (lang != null && lang.usesNonLatinScript())
		{
			return new Font(Font.SANS_SERIF, Font.PLAIN, 11);
		}
		return FontManager.getRunescapeSmallFont();
	}
}
