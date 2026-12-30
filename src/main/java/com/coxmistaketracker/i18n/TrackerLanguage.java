package com.coxmistaketracker.i18n;

/**
 * Supported UI languages matching Ironman Helper's 7-language standard.
 */
public enum TrackerLanguage
{
	EN("English (US / UK / AU)", "/com/coxmistaketracker/flag_us.png", false),
	ES("Español", "/com/coxmistaketracker/flag_es.png", false),
	PT_BR("Português (BR)", "/com/coxmistaketracker/flag_br.png", false),
	DE("Deutsch", "/com/coxmistaketracker/flag_de.png", false),
	FR("Français", "/com/coxmistaketracker/flag_fr.png", false),
	NL("Nederlands", "/com/coxmistaketracker/flag_nl.png", false),
	JA("日本語 (Japanese)", "/com/coxmistaketracker/flag_jp.png", true);

	private final String displayName;
	private final String flagResourcePath;
	private final boolean nonLatinScript;

	TrackerLanguage(String displayName, String flagResourcePath, boolean nonLatinScript)
	{
		this.displayName = displayName;
		this.flagResourcePath = flagResourcePath;
		this.nonLatinScript = nonLatinScript;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public String getFlagResourcePath()
	{
		return flagResourcePath;
	}

	/**
	 * True for scripts (such as Japanese) whose glyphs are not in RuneLite's bitmap font
	 * and should render with Java's system SansSerif composite font instead.
	 */
	public boolean usesNonLatinScript()
	{
		return nonLatinScript;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
