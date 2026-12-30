package com.coxmistaketracker.model;

import lombok.Getter;

/**
 * Retrospective mistake categories detected across Chambers of Xeric encounters.
 * Every type corresponds to a verifiable avoidable mechanic, verifiable wrong protection prayer,
 * or player death — never unavoidable chip damage.
 */
@Getter
public enum CoxMistakeType
{
	// Universal
	DEATH(CoxEncounter.OTHER, "mistake.death", "Death", true, 10),

	// Great Olm
	OLM_FALLING_CRYSTAL(CoxEncounter.GREAT_OLM, "mistake.olm.falling_crystal", "Olm Falling Crystal", false, 2),
	OLM_CRYSTAL_BOMB(CoxEncounter.GREAT_OLM, "mistake.olm.crystal_bomb", "Olm Crystal Bomb", false, 3),
	OLM_CRYSTAL_BURST(CoxEncounter.GREAT_OLM, "mistake.olm.crystal_burst", "Olm Crystal Burst", false, 2),
	OLM_FIRE_WALL(CoxEncounter.GREAT_OLM, "mistake.olm.fire_wall", "Olm Fire Wall", false, 4),
	OLM_ACID_POOL(CoxEncounter.GREAT_OLM, "mistake.olm.acid_pool", "Olm Acid Pool", false, 2),
	OLM_LIGHTNING(CoxEncounter.GREAT_OLM, "mistake.olm.lightning", "Olm Lightning", false, 3),
	OLM_TELEPORT_FAIL(CoxEncounter.GREAT_OLM, "mistake.olm.teleport_fail", "Olm Teleport Fail", false, 5),
	OLM_BURN_WITH_ME(CoxEncounter.GREAT_OLM, "mistake.olm.burn_spread", "Olm Burn Spread", false, 4),
	OLM_HEALING_POOL(CoxEncounter.GREAT_OLM, "mistake.olm.healing_pool", "Olm Healing Pool", false, 2),
	OLM_WRONG_PRAYER_ORB(CoxEncounter.GREAT_OLM, "mistake.olm.wrong_prayer_orb", "Olm Prayer Orb (Wrong Prayer)", false, 3),
	OLM_HAND_REGENERATION(CoxEncounter.GREAT_OLM, "mistake.olm.hand_regen", "Olm Claw Regenerated", false, 10),

	// Tekton
	TEKTON_MELEE_HIT(CoxEncounter.TEKTON, "mistake.tekton.melee", "Tekton Melee Hit", false, 3),
	TEKTON_SPARK_HIT(CoxEncounter.TEKTON, "mistake.tekton.spark", "Tekton Anvil Spark", false, 2),

	// Vasa Nistirio
	VASA_ROCK_HIT(CoxEncounter.VASA_NISTIRIO, "mistake.vasa.rock", "Vasa Falling Rock", false, 2),
	VASA_TELEPORT_UNPROTECTED(CoxEncounter.VASA_NISTIRIO, "mistake.vasa.teleport", "Vasa Teleport Blast (No Protect Magic)", false, 4),

	// Vespula
	VESPULA_POISON_HIT(CoxEncounter.VESPULA, "mistake.vespula.poison", "Vespula Acid/Poison", false, 2),
	VESPULA_SOLDIER_EXPLOSION(CoxEncounter.VESPULA, "mistake.vespula.soldier", "Vespine Soldier Explosion", false, 3),
	VESPULA_WRONG_PRAYER(CoxEncounter.VESPULA, "mistake.vespula.wrong_prayer", "Vespula Wrong Prayer", false, 3),

	// Vanguards
	VANGUARD_AOE_HIT(CoxEncounter.VANGUARDS, "mistake.vanguard.aoe", "Vanguard Avoidable AoE", false, 2),
	VANGUARD_WRONG_PRAYER(CoxEncounter.VANGUARDS, "mistake.vanguard.wrong_prayer", "Vanguard Wrong Prayer", false, 3),
	VANGUARD_RESET(CoxEncounter.VANGUARDS, "mistake.vanguard.reset", "Vanguards Reset/Heal", false, 10),

	// Muttadiles
	MUTTADILE_MELEE_HIT(CoxEncounter.MUTTADILES, "mistake.muttadile.melee", "Muttadile Unprotected Melee", false, 3),
	MUTTADILE_WRONG_PRAYER(CoxEncounter.MUTTADILES, "mistake.muttadile.wrong_prayer", "Muttadile Wrong Prayer", false, 3),

	// Guardians
	GUARDIAN_FALLING_BOULDER(CoxEncounter.GUARDIANS, "mistake.guardian.boulder", "Guardian Falling Boulder", false, 2),
	GUARDIAN_MELEE_HIT(CoxEncounter.GUARDIANS, "mistake.guardian.melee", "Guardian Unprotected Melee", false, 3),

	// Skeletal Mystics
	MYSTIC_WRONG_PRAYER(CoxEncounter.SKELETAL_MYSTICS, "mistake.mystic.wrong_prayer", "Skeletal Mystic Wrong Prayer", false, 3),

	// Lizardman Shamans
	SHAMAN_ACID_HIT(CoxEncounter.LIZARDMAN_SHAMANS, "mistake.shaman.acid", "Shaman Acid Spit", false, 2),
	SHAMAN_SPAWN_EXPLOSION(CoxEncounter.LIZARDMAN_SHAMANS, "mistake.shaman.spawn", "Shaman Spawn Explosion", false, 3),
	SHAMAN_JUMP_SLAM(CoxEncounter.LIZARDMAN_SHAMANS, "mistake.shaman.jump", "Shaman Jump Slam", false, 3),

	// Ice Demon
	ICE_DEMON_ICEBALL(CoxEncounter.ICE_DEMON, "mistake.icedemon.iceball", "Ice Demon Ice Barrage/Boulder", false, 2),
	ICE_DEMON_WRONG_PRAYER(CoxEncounter.ICE_DEMON, "mistake.icedemon.wrong_prayer", "Ice Demon Wrong Prayer", false, 3),

	// Tightrope (Deathly Rangers & Mages)
	TIGHTROPE_WRONG_PRAYER(CoxEncounter.TIGHTROPE, "mistake.tightrope.wrong_prayer", "Deathly Ranger/Mage Wrong Prayer", false, 3),

	// Thieving Room
	THIEVING_POISON_TRAP(CoxEncounter.THIEVING, "mistake.thieving.trap", "Thieving Poison Trap", false, 3),

	// Jewelled Crabs
	CRABS_AVOIDABLE_DAMAGE(CoxEncounter.CRABS, "mistake.crabs.damage", "Jewelled Crab Avoidable Hit", false, 3);

	private final CoxEncounter defaultEncounter;
	private final String i18nKey;
	private final String defaultName;
	private final boolean death;
	/**
	 * Minimum game ticks before the same (player, mistakeType) can be logged again.
	 */
	private final int deduplicationTicks;

	CoxMistakeType(
		CoxEncounter defaultEncounter,
		String i18nKey,
		String defaultName,
		boolean death,
		int deduplicationTicks)
	{
		this.defaultEncounter = defaultEncounter;
		this.i18nKey = i18nKey;
		this.defaultName = defaultName;
		this.death = death;
		this.deduplicationTicks = deduplicationTicks;
	}
}
