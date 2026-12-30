package com.coxmistaketracker.panel;

import com.coxmistaketracker.CoxMistakeTrackerPlugin;
import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.model.CoxMistakeType;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import net.runelite.client.util.ImageUtil;

/**
 * Loads and caches lightweight 32x32 PNG icons for every CoX mistake type and room death.
 */
public final class CoxMistakeIconProvider
{
	private static final String BASE = "/com/coxmistaketracker/icons/";

	private static final Map<CoxMistakeType, BufferedImage> MISTAKE_ICONS = new EnumMap<>(CoxMistakeType.class);
	private static final Map<CoxEncounter, BufferedImage> ROOM_DEATH_ICONS = new EnumMap<>(CoxEncounter.class);

	private static final BufferedImage OVERALL_ICON = load("olm_overall.png");
	private static final BufferedImage RAID_DEATHS_ICON = load("raid_deaths.png");
	private static final BufferedImage ROOM_DEATHS_ICON = load("room_deaths.png");
	private static final BufferedImage DEFAULT_DEATH_ICON = load("death.png");

	static
	{
		MISTAKE_ICONS.put(CoxMistakeType.DEATH, DEFAULT_DEATH_ICON);
		MISTAKE_ICONS.put(CoxMistakeType.OLM_FALLING_CRYSTAL, load("olm_falling_crystal.png"));
		MISTAKE_ICONS.put(CoxMistakeType.OLM_CRYSTAL_BOMB, load("olm_crystal_bomb.png"));
		MISTAKE_ICONS.put(CoxMistakeType.OLM_CRYSTAL_BURST, load("olm_crystal_burst.png"));
		MISTAKE_ICONS.put(CoxMistakeType.OLM_FIRE_WALL, load("olm_fire_wall.png"));
		MISTAKE_ICONS.put(CoxMistakeType.OLM_ACID_POOL, load("olm_acid_pool.png"));
		MISTAKE_ICONS.put(CoxMistakeType.OLM_LIGHTNING, load("olm_lightning.png"));
		MISTAKE_ICONS.put(CoxMistakeType.OLM_TELEPORT_FAIL, load("olm_teleport.png"));
		MISTAKE_ICONS.put(CoxMistakeType.OLM_BURN_WITH_ME, load("olm_burn.png"));
		MISTAKE_ICONS.put(CoxMistakeType.OLM_HEALING_POOL, load("olm_heal_pool.png"));
		MISTAKE_ICONS.put(CoxMistakeType.OLM_WRONG_PRAYER_ORB, load("olm_prayer_orb.png"));
		MISTAKE_ICONS.put(CoxMistakeType.OLM_HAND_REGENERATION, load("olm_hand_regen.png"));

		MISTAKE_ICONS.put(CoxMistakeType.TEKTON_MELEE_HIT, load("tekton_melee.png"));
		MISTAKE_ICONS.put(CoxMistakeType.TEKTON_SPARK_HIT, load("tekton_spark.png"));
		MISTAKE_ICONS.put(CoxMistakeType.VASA_ROCK_HIT, load("vasa_rock.png"));
		MISTAKE_ICONS.put(CoxMistakeType.VASA_TELEPORT_UNPROTECTED, load("vasa_teleport.png"));
		MISTAKE_ICONS.put(CoxMistakeType.VESPULA_POISON_HIT, load("vespula_poison.png"));
		MISTAKE_ICONS.put(CoxMistakeType.VESPULA_SOLDIER_EXPLOSION, load("vespula_soldier.png"));
		MISTAKE_ICONS.put(CoxMistakeType.VESPULA_WRONG_PRAYER, load("vespula_prayer.png"));
		MISTAKE_ICONS.put(CoxMistakeType.VANGUARD_AOE_HIT, load("vanguard_aoe.png"));
		MISTAKE_ICONS.put(CoxMistakeType.VANGUARD_WRONG_PRAYER, load("vanguard_prayer.png"));
		MISTAKE_ICONS.put(CoxMistakeType.VANGUARD_RESET, load("vanguard_reset.png"));
		MISTAKE_ICONS.put(CoxMistakeType.MUTTADILE_MELEE_HIT, load("muttadile_melee.png"));
		MISTAKE_ICONS.put(CoxMistakeType.MUTTADILE_WRONG_PRAYER, load("muttadile_prayer.png"));
		MISTAKE_ICONS.put(CoxMistakeType.GUARDIAN_FALLING_BOULDER, load("guardian_boulder.png"));
		MISTAKE_ICONS.put(CoxMistakeType.GUARDIAN_MELEE_HIT, load("guardian_melee.png"));
		MISTAKE_ICONS.put(CoxMistakeType.MYSTIC_WRONG_PRAYER, load("mystic_prayer.png"));
		MISTAKE_ICONS.put(CoxMistakeType.SHAMAN_ACID_HIT, load("shaman_acid.png"));
		MISTAKE_ICONS.put(CoxMistakeType.SHAMAN_SPAWN_EXPLOSION, load("shaman_spawn.png"));
		MISTAKE_ICONS.put(CoxMistakeType.SHAMAN_JUMP_SLAM, load("shaman_jump.png"));
		MISTAKE_ICONS.put(CoxMistakeType.ICE_DEMON_ICEBALL, load("icedemon_ice.png"));
		MISTAKE_ICONS.put(CoxMistakeType.ICE_DEMON_WRONG_PRAYER, load("icedemon_prayer.png"));
		MISTAKE_ICONS.put(CoxMistakeType.TIGHTROPE_WRONG_PRAYER, load("tightrope_prayer.png"));
		MISTAKE_ICONS.put(CoxMistakeType.THIEVING_POISON_TRAP, load("thieving_trap.png"));
		MISTAKE_ICONS.put(CoxMistakeType.CRABS_AVOIDABLE_DAMAGE, load("crabs_damage.png"));

		ROOM_DEATH_ICONS.put(CoxEncounter.GREAT_OLM, load("death_olm.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.TEKTON, load("death_tekton.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.VASA_NISTIRIO, load("death_vasa.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.VESPULA, load("death_vespula.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.VANGUARDS, load("death_vanguards.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.MUTTADILES, load("death_muttadiles.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.GUARDIANS, load("death_guardians.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.SKELETAL_MYSTICS, load("death_mystics.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.LIZARDMAN_SHAMANS, load("death_shamans.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.ICE_DEMON, load("death_icedemon.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.TIGHTROPE, load("death_tightrope.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.THIEVING, load("death_thieving.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.CRABS, load("death_crabs.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.SCAVENGERS, load("death_scavengers.png"));
		ROOM_DEATH_ICONS.put(CoxEncounter.OTHER, DEFAULT_DEATH_ICON);
	}

	private CoxMistakeIconProvider()
	{
	}

	public static BufferedImage getOverallIcon()
	{
		return OVERALL_ICON;
	}

	public static BufferedImage getRaidDeathsIcon()
	{
		return RAID_DEATHS_ICON;
	}

	public static BufferedImage getRoomDeathsIcon()
	{
		return ROOM_DEATHS_ICON;
	}

	public static BufferedImage getIcon(CoxMistakeType type, CoxEncounter encounter, boolean groupRaidDeaths)
	{
		if (type == CoxMistakeType.DEATH)
		{
			if (groupRaidDeaths || encounter == null)
			{
				return DEFAULT_DEATH_ICON;
			}
			return ROOM_DEATH_ICONS.getOrDefault(encounter, DEFAULT_DEATH_ICON);
		}
		return MISTAKE_ICONS.getOrDefault(type, DEFAULT_DEATH_ICON);
	}

	private static BufferedImage load(String fileName)
	{
		return ImageUtil.loadImageResource(CoxMistakeTrackerPlugin.class, BASE + fileName);
	}
}
