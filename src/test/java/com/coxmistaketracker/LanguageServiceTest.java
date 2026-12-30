package com.coxmistaketracker;

import com.coxmistaketracker.i18n.LanguageService;
import com.coxmistaketracker.i18n.TrackerLanguage;
import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.model.CoxMistakeType;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class LanguageServiceTest
{
	@Test
	public void supportsAllSevenIronmanHelperLanguages()
	{
		assertEquals(7, TrackerLanguage.values().length);
		assertTrue(TrackerLanguage.JA.usesNonLatinScript());
		assertFalse(TrackerLanguage.EN.usesNonLatinScript());
		assertFalse(TrackerLanguage.PT_BR.usesNonLatinScript());
	}

	@Test
	public void everyEncounterAndMistakeHasTranslationsInAllLanguages()
	{
		for (TrackerLanguage lang : TrackerLanguage.values())
		{
			assertNotNull(lang.getFlagResourcePath());
			for (CoxEncounter enc : CoxEncounter.values())
			{
				String name = LanguageService.encounterName(lang, enc);
				assertNotNull(name);
				assertFalse(name.isEmpty());
				assertNotEquals(enc.getI18nKey(), name);
			}
			for (CoxMistakeType type : CoxMistakeType.values())
			{
				String name = LanguageService.mistakeName(lang, type);
				assertNotNull(name);
				assertFalse(name.isEmpty());
				assertNotEquals(type.getI18nKey(), name);
			}
		}
	}
}
