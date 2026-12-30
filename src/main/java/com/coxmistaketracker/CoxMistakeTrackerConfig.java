package com.coxmistaketracker;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(CoxMistakeTrackerPlugin.CONFIG_GROUP)
public interface CoxMistakeTrackerConfig extends Config
{
	@ConfigItem(
		keyName = "showMistakesInChat",
		name = "Show Mistakes In Chat",
		description = "When a player makes a mistake in CoX, log the retrospective mistake message to chat.",
		position = 0
	)
	default boolean showMistakesInChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showMistakesOnOverheadText",
		name = "Show Mistakes On Overhead Text",
		description = "When a player makes a mistake in CoX, show the retrospective mistake message above their head.",
		position = 1
	)
	default boolean showMistakesOnOverheadText()
	{
		return true;
	}

	@ConfigItem(
		keyName = CoxMistakeTrackerPlugin.SHOW_SIDE_PANEL_KEY,
		name = "Show Side Panel",
		description = "Whether or not to show the CoX Mistake Tracker side panel. Mistakes are still tracked while the side panel is hidden.",
		position = 2
	)
	default boolean showSidePanel()
	{
		return true;
	}
}
