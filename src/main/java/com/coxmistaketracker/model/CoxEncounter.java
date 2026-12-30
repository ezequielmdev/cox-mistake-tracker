package com.coxmistaketracker.model;

import lombok.Getter;

/**
 * Supported Chambers of Xeric (Normal & Challenge Mode) encounters and rooms.
 */
@Getter
public enum CoxEncounter
{
	GREAT_OLM("Great Olm", "encounter.great_olm", true),
	TEKTON("Tekton", "encounter.tekton", true),
	VASA_NISTIRIO("Vasa Nistirio", "encounter.vasa", true),
	VESPULA("Vespula", "encounter.vespula", true),
	VANGUARDS("Vanguards", "encounter.vanguards", true),
	MUTTADILES("Muttadiles", "encounter.muttadiles", true),
	GUARDIANS("Guardians", "encounter.guardians", true),
	SKELETAL_MYSTICS("Skeletal Mystics", "encounter.mystics", true),
	LIZARDMAN_SHAMANS("Lizardman Shamans", "encounter.shamans", true),
	ICE_DEMON("Ice Demon", "encounter.ice_demon", true),
	TIGHTROPE("Tightrope", "encounter.tightrope", false),
	THIEVING("Thieving Room", "encounter.thieving", false),
	CRABS("Jewelled Crabs", "encounter.crabs", false),
	SCAVENGERS("Scavenger Beasts", "encounter.scavengers", false),
	OTHER("Other Raid Room", "encounter.other", false);

	private final String defaultName;
	private final String i18nKey;
	private final boolean combatBoss;

	CoxEncounter(String defaultName, String i18nKey, boolean combatBoss)
	{
		this.defaultName = defaultName;
		this.i18nKey = i18nKey;
		this.combatBoss = combatBoss;
	}
}
