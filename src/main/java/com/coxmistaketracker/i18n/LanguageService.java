package com.coxmistaketracker.i18n;

import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.model.CoxMistakeType;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Centralized 7-language translation service (EN, ES, PT-BR, DE, FR, NL, JA).
 * Keeps official OSRS boss names recognizable while localizing all UI labels,
 * mistake descriptions, summaries, filters, and notifications.
 */
public final class LanguageService
{
	private static final Map<TrackerLanguage, Map<String, String>> STRINGS = new EnumMap<>(TrackerLanguage.class);

	static
	{
		registerEnglish();
		registerSpanish();
		registerPortuguese();
		registerGerman();
		registerFrench();
		registerDutch();
		registerJapanese();
	}

	private LanguageService()
	{
	}

	public static String t(TrackerLanguage lang, String key)
	{
		TrackerLanguage effective = lang != null ? lang : TrackerLanguage.EN;
		Map<String, String> map = STRINGS.get(effective);
		if (map != null && map.containsKey(key))
		{
			return map.get(key);
		}
		Map<String, String> en = STRINGS.get(TrackerLanguage.EN);
		if (en != null && en.containsKey(key))
		{
			return en.get(key);
		}
		return key;
	}

	public static String format(TrackerLanguage lang, String key, Object... args)
	{
		String template = t(lang, key);
		try
		{
			return String.format(template, args);
		}
		catch (Exception ignored)
		{
			return template;
		}
	}

	public static String encounterName(TrackerLanguage lang, CoxEncounter encounter)
	{
		if (encounter == null)
		{
			return t(lang, "encounter.other");
		}
		return t(lang, encounter.getI18nKey());
	}

	public static String mistakeName(TrackerLanguage lang, CoxMistakeType type)
	{
		if (type == null)
		{
			return "";
		}
		return t(lang, type.getI18nKey());
	}

	private static void registerEnglish()
	{
		Map<String, String> m = new HashMap<>();
		m.put("plugin.title", "CoX Mistake Tracker");
		m.put("status.idle", "Idle (Outside CoX)");
		m.put("status.normal", "In CoX (Normal)");
		m.put("status.cm", "In CoX (Challenge Mode)");
		m.put("status.ready", "Ready — retrospective tracking active.");
		m.put("tab.current", "Current");
		m.put("tab.stats", "Stats");
		m.put("tab.history", "History");
		m.put("tab.summary", "Summary");
		m.put("btn.clear_history", "Clear History");
		m.put("btn.reset_current", "Reset Raid");
		m.put("btn.reset_current.tip", "Reset current raid counters");
		m.put("btn.clear_history.tip", "Permanently delete saved raid history");
		m.put("confirm.clear_title", "Confirm Clear History");
		m.put("confirm.clear_body", "Permanently delete all saved Chambers of Xeric raid history?");
		m.put("confirm.yes", "Yes");
		m.put("confirm.no", "No");
		m.put("filter.player", "Player:");
		m.put("filter.boss", "Boss:");
		m.put("filter.type", "Mistake:");
		m.put("filter.all", "All");
		m.put("metric.players", "Players");
		m.put("metric.mistakes", "Mistakes");
		m.put("metric.damage", "Avoidable Dmg");
		m.put("metric.deaths", "Deaths");
		m.put("metric.raids", "Raids");
		m.put("metric.avg_raid", "Avg/Raid");
		m.put("metric.clean_rate", "Clean %");
		m.put("empty.current", "No mistakes recorded in the current raid yet.");
		m.put("empty.filtered", "No mistakes match the selected filters.");
		m.put("empty.stats", "Complete or record mistakes in a CoX raid to see player statistics and comparisons.");
		m.put("empty.history", "No saved raids yet. Completed raids are stored locally when Save Raid History is enabled.");
		m.put("empty.summary", "Finish a Chambers of Xeric raid to view the post-raid summary here.");
		m.put("stats.personal", "Personal vs Team");
		m.put("stats.team_avg", "Team Avg");
		m.put("stats.you", "You");
		m.put("stats.leaderboard", "Player Comparison");
		m.put("stats.top_bosses", "Mistakes by Boss");
		m.put("stats.top_types", "Most Common Mistakes");
		m.put("history.mode.normal", "Normal");
		m.put("history.mode.cm", "CM");
		m.put("history.view_summary", "View Summary");
		m.put("summary.title", "Raid Summary");
		m.put("summary.mvp", "Cleanest Player (MVP)");
		m.put("summary.by_player", "Player Breakdown");
		m.put("summary.by_boss", "Encounter Breakdown");
		m.put("summary.clean_raid", "Flawless raid — 0 tracked mistakes!");
		m.put("chat.mistake", "[CoX Tracker] %s: %s (%s)%s");
		m.put("chat.damage_suffix", " - %d dmg");
		m.put("chat.summary", "[CoX Tracker] Raid complete (%s) — Mistakes: %d | Avoidable Dmg: %d | Deaths: %d | MVP: %s");

		// Encounters
		m.put("encounter.great_olm", "Great Olm");
		m.put("encounter.tekton", "Tekton");
		m.put("encounter.vasa", "Vasa Nistirio");
		m.put("encounter.vespula", "Vespula");
		m.put("encounter.vanguards", "Vanguards");
		m.put("encounter.muttadiles", "Muttadiles");
		m.put("encounter.guardians", "Guardians");
		m.put("encounter.mystics", "Skeletal Mystics");
		m.put("encounter.shamans", "Lizardman Shamans");
		m.put("encounter.ice_demon", "Ice Demon");
		m.put("encounter.tightrope", "Tightrope (Deathly)");
		m.put("encounter.thieving", "Thieving Room");
		m.put("encounter.crabs", "Jewelled Crabs");
		m.put("encounter.scavengers", "Scavenger Beasts");
		m.put("encounter.other", "Other Room");

		// Mistakes
		m.put("mistake.death", "Death");
		m.put("mistake.olm.falling_crystal", "Falling Crystal");
		m.put("mistake.olm.final_crystal", "Final Phase Crystal");
		m.put("mistake.olm.crystal_bomb", "Crystal Bomb");
		m.put("mistake.olm.crystal_burst", "Crystal Burst");
		m.put("mistake.olm.fire_wall", "Fire Wall");
		m.put("mistake.olm.acid_pool", "Acid Pool");
		m.put("mistake.olm.lightning", "Lightning");
		m.put("mistake.olm.teleport_fail", "Teleport Fail");
		m.put("mistake.olm.burn_spread", "Burn With Me Spread");
		m.put("mistake.olm.healing_pool", "Healing Pool");
		m.put("mistake.olm.wrong_prayer_orb", "Wrong Prayer (Orb)");
		m.put("mistake.olm.hand_regen", "Olm Claw Regenerated");
		m.put("mistake.tekton.melee", "Tekton Melee Hit");
		m.put("mistake.tekton.spark", "Anvil Spark");
		m.put("mistake.vasa.rock", "Vasa Falling Rock");
		m.put("mistake.vasa.teleport", "Teleport Blast (Off-Prayer)");
		m.put("mistake.vespula.poison", "Vespula Acid/Poison");
		m.put("mistake.vespula.soldier", "Vespine Explosion");
		m.put("mistake.vespula.wrong_prayer", "Vespula Wrong Prayer");
		m.put("mistake.vanguard.aoe", "Vanguard Avoidable AoE");
		m.put("mistake.vanguard.wrong_prayer", "Vanguard Wrong Prayer");
		m.put("mistake.vanguard.reset", "Vanguards Reset/Heal");
		m.put("mistake.muttadile.melee", "Muttadile Melee Hit");
		m.put("mistake.muttadile.wrong_prayer", "Muttadile Wrong Prayer");
		m.put("mistake.guardian.boulder", "Falling Boulder");
		m.put("mistake.guardian.melee", "Guardian Melee Hit");
		m.put("mistake.mystic.wrong_prayer", "Mystic Wrong Prayer");
		m.put("mistake.shaman.acid", "Shaman Acid Spit");
		m.put("mistake.shaman.spawn", "Shaman Spawn Explosion");
		m.put("mistake.shaman.jump", "Shaman Jump Slam");
		m.put("mistake.icedemon.iceball", "Ice Demon Snowball/Barrage");
		m.put("mistake.icedemon.wrong_prayer", "Ice Demon Wrong Prayer");
		m.put("mistake.tightrope.wrong_prayer", "Deathly Ranger/Mage Off-Prayer");
		m.put("mistake.thieving.trap", "Thieving Poison Trap");
		m.put("mistake.crabs.damage", "Jewelled Crab Avoidable Hit");

		STRINGS.put(TrackerLanguage.EN, m);
	}

	private static void registerPortuguese()
	{
		Map<String, String> m = new HashMap<>();
		m.put("plugin.title", "CoX Mistake Tracker");
		m.put("status.idle", "Inativo (Fora de CoX)");
		m.put("status.normal", "Em CoX (Normal)");
		m.put("status.cm", "Em CoX (Challenge Mode)");
		m.put("status.ready", "Pronto — rastreamento retrospectivo ativo.");
		m.put("tab.current", "Atual");
		m.put("tab.stats", "Estat.");
		m.put("tab.history", "Histórico");
		m.put("tab.summary", "Resumo");
		m.put("btn.clear_history", "Limpar Histórico");
		m.put("btn.reset_current", "Resetar Raid");
		m.put("btn.reset_current.tip", "Zerar contadores da raid atual");
		m.put("btn.clear_history.tip", "Apagar permanentemente o histórico salvo");
		m.put("confirm.clear_title", "Confirmar Limpeza");
		m.put("confirm.clear_body", "Apagar permanentemente todo o histórico salvo de Chambers of Xeric?");
		m.put("confirm.yes", "Sim");
		m.put("confirm.no", "Não");
		m.put("filter.player", "Jogador:");
		m.put("filter.boss", "Boss:");
		m.put("filter.type", "Erro:");
		m.put("filter.all", "Todos");
		m.put("metric.players", "Jogadores");
		m.put("metric.mistakes", "Erros");
		m.put("metric.damage", "Dano Evitável");
		m.put("metric.deaths", "Mortes");
		m.put("metric.raids", "Raids");
		m.put("metric.avg_raid", "Média/Raid");
		m.put("metric.clean_rate", "Limpa %");
		m.put("empty.current", "Nenhum erro registrado na raid atual ainda.");
		m.put("empty.filtered", "Nenhum erro corresponde aos filtros selecionados.");
		m.put("empty.stats", "Conclua ou registre erros em uma raid CoX para ver estatísticas e comparações.");
		m.put("empty.history", "Nenhuma raid salva ainda. Raids concluídas são salvas localmente quando ativado.");
		m.put("empty.summary", "Conclua uma raid em Chambers of Xeric para ver o resumo pós-raid aqui.");
		m.put("stats.personal", "Individual vs Equipe");
		m.put("stats.team_avg", "Média Equipe");
		m.put("stats.you", "Você");
		m.put("stats.leaderboard", "Comparação de Jogadores");
		m.put("stats.top_bosses", "Erros por Boss");
		m.put("stats.top_types", "Erros Mais Comuns");
		m.put("history.mode.normal", "Normal");
		m.put("history.mode.cm", "CM");
		m.put("history.view_summary", "Ver Resumo");
		m.put("summary.title", "Resumo da Raid");
		m.put("summary.mvp", "Destaque (Menos Erros)");
		m.put("summary.by_player", "Detalhes por Jogador");
		m.put("summary.by_boss", "Detalhes por Encontro");
		m.put("summary.clean_raid", "Raid impecável — 0 erros registrados!");
		m.put("chat.mistake", "[CoX Tracker] %s: %s (%s)%s");
		m.put("chat.damage_suffix", " - %d dano");
		m.put("chat.summary", "[CoX Tracker] Raid concluída (%s) — Erros: %d | Dano Evitável: %d | Mortes: %d | MVP: %s");

		m.put("encounter.great_olm", "Great Olm");
		m.put("encounter.tekton", "Tekton");
		m.put("encounter.vasa", "Vasa Nistirio");
		m.put("encounter.vespula", "Vespula");
		m.put("encounter.vanguards", "Vanguards");
		m.put("encounter.muttadiles", "Muttadiles");
		m.put("encounter.guardians", "Guardians");
		m.put("encounter.mystics", "Skeletal Mystics");
		m.put("encounter.shamans", "Lizardman Shamans");
		m.put("encounter.ice_demon", "Ice Demon");
		m.put("encounter.tightrope", "Tightrope (Deathly)");
		m.put("encounter.thieving", "Sala de Thieving");
		m.put("encounter.crabs", "Jewelled Crabs");
		m.put("encounter.scavengers", "Scavenger Beasts");
		m.put("encounter.other", "Outra Sala");

		m.put("mistake.death", "Morte");
		m.put("mistake.olm.falling_crystal", "Cristal Caindo");
		m.put("mistake.olm.final_crystal", "Cristal (Fase Final)");
		m.put("mistake.olm.crystal_bomb", "Bomba de Cristal");
		m.put("mistake.olm.crystal_burst", "Crystal Burst");
		m.put("mistake.olm.fire_wall", "Parede de Fogo");
		m.put("mistake.olm.acid_pool", "Poça de Ácido");
		m.put("mistake.olm.lightning", "Relâmpago (Lightning)");
		m.put("mistake.olm.teleport_fail", "Falha no Teleporte");
		m.put("mistake.olm.burn_spread", "Espalhou Burn With Me");
		m.put("mistake.olm.healing_pool", "Poça de Cura do Olm");
		m.put("mistake.olm.wrong_prayer_orb", "Oração Incorreta (Orbe)");
		m.put("mistake.olm.hand_regen", "Garra do Olm Regenerada");
		m.put("mistake.tekton.melee", "Golpe Melee do Tekton");
		m.put("mistake.tekton.spark", "Faísca da Bigorna");
		m.put("mistake.vasa.rock", "Rocha do Vasa");
		m.put("mistake.vasa.teleport", "Explosão de Teleporte (Sem Pray Magic)");
		m.put("mistake.vespula.poison", "Ácido/Veneno da Vespula");
		m.put("mistake.vespula.soldier", "Explosão de Vespine Soldier");
		m.put("mistake.vespula.wrong_prayer", "Oração Incorreta (Vespula)");
		m.put("mistake.vanguard.aoe", "AoE Evitável (Vanguards)");
		m.put("mistake.vanguard.wrong_prayer", "Oração Incorreta (Vanguards)");
		m.put("mistake.vanguard.reset", "Reset/Cura dos Vanguards");
		m.put("mistake.muttadile.melee", "Mordida Melee (Muttadile)");
		m.put("mistake.muttadile.wrong_prayer", "Oração Incorreta (Muttadile)");
		m.put("mistake.guardian.boulder", "Rocha Caindo (Guardians)");
		m.put("mistake.guardian.melee", "Golpe Melee (Guardians)");
		m.put("mistake.mystic.wrong_prayer", "Oração Incorreta (Mystics)");
		m.put("mistake.shaman.acid", "Ácido de Shaman");
		m.put("mistake.shaman.spawn", "Explosão de Spawn (Shaman)");
		m.put("mistake.shaman.jump", "Salto do Shaman");
		m.put("mistake.icedemon.iceball", "Bola de Gelo (Ice Demon)");
		m.put("mistake.icedemon.wrong_prayer", "Oração Incorreta (Ice Demon)");
		m.put("mistake.tightrope.wrong_prayer", "Oração Incorreta (Deathly)");
		m.put("mistake.thieving.trap", "Armadilha de Veneno (Thieving)");
		m.put("mistake.crabs.damage", "Dano Evitável (Crabs)");

		STRINGS.put(TrackerLanguage.PT_BR, m);
	}

	private static void registerSpanish()
	{
		Map<String, String> m = new HashMap<>();
		m.put("plugin.title", "CoX Mistake Tracker");
		m.put("status.idle", "Inactivo (Fuera de CoX)");
		m.put("status.normal", "En CoX (Normal)");
		m.put("status.cm", "En CoX (Challenge Mode)");
		m.put("status.ready", "Listo — rastreo retrospectivo activo.");
		m.put("tab.current", "Actual");
		m.put("tab.stats", "Estad.");
		m.put("tab.history", "Historial");
		m.put("tab.summary", "Resumen");
		m.put("btn.clear_history", "Borrar Historial");
		m.put("btn.reset_current", "Reiniciar Raid");
		m.put("btn.reset_current.tip", "Reiniciar contadores de la raid actual");
		m.put("btn.clear_history.tip", "Eliminar permanentemente el historial guardado");
		m.put("confirm.clear_title", "Confirmar Borrado");
		m.put("confirm.clear_body", "¿Eliminar permanentemente todo el historial guardado de Chambers of Xeric?");
		m.put("confirm.yes", "Sí");
		m.put("confirm.no", "No");
		m.put("filter.player", "Jugador:");
		m.put("filter.boss", "Jefe:");
		m.put("filter.type", "Error:");
		m.put("filter.all", "Todos");
		m.put("metric.players", "Jugadores");
		m.put("metric.mistakes", "Errores");
		m.put("metric.damage", "Daño Evitable");
		m.put("metric.deaths", "Muertes");
		m.put("metric.raids", "Raids");
		m.put("metric.avg_raid", "Prom/Raid");
		m.put("metric.clean_rate", "Limpia %");
		m.put("empty.current", "Aún no hay errores registrados en esta raid.");
		m.put("empty.filtered", "Ningún error coincide con los filtros.");
		m.put("empty.stats", "Completa o registra errores en una raid de CoX para ver estadísticas.");
		m.put("empty.history", "Sin raids guardadas aún.");
		m.put("empty.summary", "Completa una raid de Chambers of Xeric para ver el resumen aquí.");
		m.put("stats.personal", "Individual vs Equipo");
		m.put("stats.team_avg", "Prom. Equipo");
		m.put("stats.you", "Tú");
		m.put("stats.leaderboard", "Comparación de Jugadores");
		m.put("stats.top_bosses", "Errores por Jefe");
		m.put("stats.top_types", "Errores Más Comunes");
		m.put("history.mode.normal", "Normal");
		m.put("history.mode.cm", "CM");
		m.put("history.view_summary", "Ver Resumen");
		m.put("summary.title", "Resumen de Raid");
		m.put("summary.mvp", "Mejor Jugador (MVP)");
		m.put("summary.by_player", "Desglose por Jugador");
		m.put("summary.by_boss", "Desglose por Encuentro");
		m.put("summary.clean_raid", "¡Raid perfecta — 0 errores registrados!");
		m.put("chat.mistake", "[CoX Tracker] %s: %s (%s)%s");
		m.put("chat.damage_suffix", " - %d daño");
		m.put("chat.summary", "[CoX Tracker] Raid completada (%s) — Errores: %d | Daño Evitable: %d | Muertes: %d | MVP: %s");

		m.put("encounter.great_olm", "Great Olm");
		m.put("encounter.tekton", "Tekton");
		m.put("encounter.vasa", "Vasa Nistirio");
		m.put("encounter.vespula", "Vespula");
		m.put("encounter.vanguards", "Vanguards");
		m.put("encounter.muttadiles", "Muttadiles");
		m.put("encounter.guardians", "Guardians");
		m.put("encounter.mystics", "Skeletal Mystics");
		m.put("encounter.shamans", "Lizardman Shamans");
		m.put("encounter.ice_demon", "Ice Demon");
		m.put("encounter.tightrope", "Tightrope (Deathly)");
		m.put("encounter.thieving", "Sala de Thieving");
		m.put("encounter.crabs", "Jewelled Crabs");
		m.put("encounter.scavengers", "Scavenger Beasts");
		m.put("encounter.other", "Otra Sala");

		m.put("mistake.death", "Muerte");
		m.put("mistake.olm.falling_crystal", "Cristal Cayendo");
		m.put("mistake.olm.final_crystal", "Cristal (Fase Final)");
		m.put("mistake.olm.crystal_bomb", "Bomba de Cristal");
		m.put("mistake.olm.crystal_burst", "Crystal Burst");
		m.put("mistake.olm.fire_wall", "Muro de Fuego");
		m.put("mistake.olm.acid_pool", "Charco de Ácido");
		m.put("mistake.olm.lightning", "Relámpago");
		m.put("mistake.olm.teleport_fail", "Fallo de Teletransporte");
		m.put("mistake.olm.burn_spread", "Propagó Burn With Me");
		m.put("mistake.olm.healing_pool", "Charco Curativo");
		m.put("mistake.olm.wrong_prayer_orb", "Oración Incorrecta (Orbe)");
		m.put("mistake.olm.hand_regen", "Garra de Olm Regenerada");
		m.put("mistake.tekton.melee", "Golpe Melee de Tekton");
		m.put("mistake.tekton.spark", "Chispa de Yunque");
		m.put("mistake.vasa.rock", "Roca de Vasa");
		m.put("mistake.vasa.teleport", "Explosión Teletransporte (Sin Pray)");
		m.put("mistake.vespula.poison", "Ácido/Veneno de Vespula");
		m.put("mistake.vespula.soldier", "Explosión de Vespine");
		m.put("mistake.vespula.wrong_prayer", "Oración Incorrecta (Vespula)");
		m.put("mistake.vanguard.aoe", "AoE Evitable (Vanguards)");
		m.put("mistake.vanguard.wrong_prayer", "Oración Incorrecta (Vanguards)");
		m.put("mistake.vanguard.reset", "Reinicio/Cura de Vanguards");
		m.put("mistake.muttadile.melee", "Golpe Melee (Muttadile)");
		m.put("mistake.muttadile.wrong_prayer", "Oración Incorrecta (Muttadile)");
		m.put("mistake.guardian.boulder", "Roca Cayendo (Guardians)");
		m.put("mistake.guardian.melee", "Golpe Melee (Guardians)");
		m.put("mistake.mystic.wrong_prayer", "Oración Incorrecta (Mystics)");
		m.put("mistake.shaman.acid", "Ácido de Shaman");
		m.put("mistake.shaman.spawn", "Explosión de Spawn (Shaman)");
		m.put("mistake.shaman.jump", "Salto de Shaman");
		m.put("mistake.icedemon.iceball", "Bola de Hielo (Ice Demon)");
		m.put("mistake.icedemon.wrong_prayer", "Oración Incorrecta (Ice Demon)");
		m.put("mistake.tightrope.wrong_prayer", "Oración Incorrecta (Deathly)");
		m.put("mistake.thieving.trap", "Trampa de Veneno (Thieving)");
		m.put("mistake.crabs.damage", "Daño Evitable (Crabs)");

		STRINGS.put(TrackerLanguage.ES, m);
	}

	private static void registerGerman()
	{
		Map<String, String> m = new HashMap<>();
		m.put("plugin.title", "CoX Mistake Tracker");
		m.put("status.idle", "Inaktiv (Außerhalb CoX)");
		m.put("status.normal", "In CoX (Normal)");
		m.put("status.cm", "In CoX (Challenge Mode)");
		m.put("status.ready", "Bereit — retrospektives Tracking aktiv.");
		m.put("tab.current", "Aktuell");
		m.put("tab.stats", "Statistik");
		m.put("tab.history", "Verlauf");
		m.put("tab.summary", "Fazit");
		m.put("btn.clear_history", "Verlauf löschen");
		m.put("btn.reset_current", "Raid zurücksetzen");
		m.put("btn.reset_current.tip", "Aktuelle Raid-Zähler zurücksetzen");
		m.put("btn.clear_history.tip", "Gespeicherten Raid-Verlauf dauerhaft löschen");
		m.put("confirm.clear_title", "Löschen bestätigen");
		m.put("confirm.clear_body", "Gesamten gespeicherten CoX-Raid-Verlauf dauerhaft löschen?");
		m.put("confirm.yes", "Ja");
		m.put("confirm.no", "Nein");
		m.put("filter.player", "Spieler:");
		m.put("filter.boss", "Boss:");
		m.put("filter.type", "Fehler:");
		m.put("filter.all", "Alle");
		m.put("metric.players", "Spieler");
		m.put("metric.mistakes", "Fehler");
		m.put("metric.damage", "Vermeidb. Sch.");
		m.put("metric.deaths", "Tode");
		m.put("metric.raids", "Raids");
		m.put("metric.avg_raid", "Ø/Raid");
		m.put("metric.clean_rate", "Fehlerfrei %");
		m.put("empty.current", "Noch keine Fehler in diesem Raid erfasst.");
		m.put("empty.filtered", "Keine Fehler entsprechen den Filtern.");
		m.put("empty.stats", "Schließe einen CoX-Raid ab, um Statistiken zu sehen.");
		m.put("empty.history", "Noch keine gespeicherten Raids.");
		m.put("empty.summary", "Schließe einen CoX-Raid ab, um die Zusammenfassung zu sehen.");
		m.put("stats.personal", "Persönlich vs Team");
		m.put("stats.team_avg", "Team-Ø");
		m.put("stats.you", "Du");
		m.put("stats.leaderboard", "Spielervergleich");
		m.put("stats.top_bosses", "Fehler nach Boss");
		m.put("stats.top_types", "Häufigste Fehler");
		m.put("history.mode.normal", "Normal");
		m.put("history.mode.cm", "CM");
		m.put("history.view_summary", "Details");
		m.put("summary.title", "Raid-Zusammenfassung");
		m.put("summary.mvp", "Sauberster Spieler (MVP)");
		m.put("summary.by_player", "Nach Spieler");
		m.put("summary.by_boss", "Nach Begegnung");
		m.put("summary.clean_raid", "Fehlerfreier Raid — 0 erfasste Fehler!");
		m.put("chat.mistake", "[CoX Tracker] %s: %s (%s)%s");
		m.put("chat.damage_suffix", " - %d Schaden");
		m.put("chat.summary", "[CoX Tracker] Raid beendet (%s) — Fehler: %d | Schaden: %d | Tode: %d | MVP: %s");

		m.put("encounter.great_olm", "Great Olm");
		m.put("encounter.tekton", "Tekton");
		m.put("encounter.vasa", "Vasa Nistirio");
		m.put("encounter.vespula", "Vespula");
		m.put("encounter.vanguards", "Vanguards");
		m.put("encounter.muttadiles", "Muttadiles");
		m.put("encounter.guardians", "Guardians");
		m.put("encounter.mystics", "Skeletal Mystics");
		m.put("encounter.shamans", "Lizardman Shamans");
		m.put("encounter.ice_demon", "Ice Demon");
		m.put("encounter.tightrope", "Tightrope (Deathly)");
		m.put("encounter.thieving", "Thieving-Raum");
		m.put("encounter.crabs", "Jewelled Crabs");
		m.put("encounter.scavengers", "Scavenger Beasts");
		m.put("encounter.other", "Anderer Raum");

		m.put("mistake.death", "Tod");
		m.put("mistake.olm.falling_crystal", "Fallender Kristall");
		m.put("mistake.olm.final_crystal", "Endphasen-Kristall");
		m.put("mistake.olm.crystal_bomb", "Kristallbombe");
		m.put("mistake.olm.crystal_burst", "Crystal Burst");
		m.put("mistake.olm.fire_wall", "Feuerwand");
		m.put("mistake.olm.acid_pool", "Säurepfütze");
		m.put("mistake.olm.lightning", "Blitz");
		m.put("mistake.olm.teleport_fail", "Teleport-Fehler");
		m.put("mistake.olm.burn_spread", "Burn With Me verbreitet");
		m.put("mistake.olm.healing_pool", "Heilpfütze");
		m.put("mistake.olm.wrong_prayer_orb", "Falsches Gebet (Orb)");
		m.put("mistake.olm.hand_regen", "Olm-Klaue regeneriert");
		m.put("mistake.tekton.melee", "Tekton Nahkampf-Treffer");
		m.put("mistake.tekton.spark", "Amboss-Funke");
		m.put("mistake.vasa.rock", "Vasa Felsbrocken");
		m.put("mistake.vasa.teleport", "Teleport-Explosion (Falsches Gebet)");
		m.put("mistake.vespula.poison", "Vespula Säure/Gift");
		m.put("mistake.vespula.soldier", "Vespine-Explosion");
		m.put("mistake.vespula.wrong_prayer", "Vespula Falsches Gebet");
		m.put("mistake.vanguard.aoe", "Vanguard Vermeidb. AoE");
		m.put("mistake.vanguard.wrong_prayer", "Vanguard Falsches Gebet");
		m.put("mistake.vanguard.reset", "Vanguards Reset/Heilung");
		m.put("mistake.muttadile.melee", "Muttadile Nahkampf");
		m.put("mistake.muttadile.wrong_prayer", "Muttadile Falsches Gebet");
		m.put("mistake.guardian.boulder", "Fallender Fels");
		m.put("mistake.guardian.melee", "Guardian Nahkampf");
		m.put("mistake.mystic.wrong_prayer", "Mystic Falsches Gebet");
		m.put("mistake.shaman.acid", "Shaman Säure");
		m.put("mistake.shaman.spawn", "Shaman Spawn-Explosion");
		m.put("mistake.shaman.jump", "Shaman Sprung");
		m.put("mistake.icedemon.iceball", "Ice Demon Schneeball");
		m.put("mistake.icedemon.wrong_prayer", "Ice Demon Falsches Gebet");
		m.put("mistake.tightrope.wrong_prayer", "Deathly Falsches Gebet");
		m.put("mistake.thieving.trap", "Thieving Giftfalle");
		m.put("mistake.crabs.damage", "Jewelled Crab Vermeidb. Treffer");

		STRINGS.put(TrackerLanguage.DE, m);
	}

	private static void registerFrench()
	{
		Map<String, String> m = new HashMap<>();
		m.put("plugin.title", "CoX Mistake Tracker");
		m.put("status.idle", "Inactif (Hors CoX)");
		m.put("status.normal", "En CoX (Normal)");
		m.put("status.cm", "En CoX (Challenge Mode)");
		m.put("status.ready", "Prêt — suivi rétrospectif actif.");
		m.put("tab.current", "Actuel");
		m.put("tab.stats", "Stats");
		m.put("tab.history", "Historique");
		m.put("tab.summary", "Résumé");
		m.put("btn.clear_history", "Effacer l'historique");
		m.put("btn.reset_current", "Réinit. Raid");
		m.put("btn.reset_current.tip", "Réinitialiser les compteurs du raid actuel");
		m.put("btn.clear_history.tip", "Supprimer définitivement l'historique sauvegardé");
		m.put("confirm.clear_title", "Confirmer la suppression");
		m.put("confirm.clear_body", "Supprimer définitivement tout l'historique sauvegardé de Chambers of Xeric ?");
		m.put("confirm.yes", "Oui");
		m.put("confirm.no", "Non");
		m.put("filter.player", "Joueur :");
		m.put("filter.boss", "Boss :");
		m.put("filter.type", "Erreur :");
		m.put("filter.all", "Tous");
		m.put("metric.players", "Joueurs");
		m.put("metric.mistakes", "Erreurs");
		m.put("metric.damage", "Dégâts Évit.");
		m.put("metric.deaths", "Morts");
		m.put("metric.raids", "Raids");
		m.put("metric.avg_raid", "Moy/Raid");
		m.put("metric.clean_rate", "Propre %");
		m.put("empty.current", "Aucune erreur enregistrée dans ce raid.");
		m.put("empty.filtered", "Aucune erreur ne correspond aux filtres.");
		m.put("empty.stats", "Terminez un raid CoX pour consulter les statistiques.");
		m.put("empty.history", "Aucun raid sauvegardé pour l'instant.");
		m.put("empty.summary", "Terminez un raid CoX pour afficher le résumé ici.");
		m.put("stats.personal", "Individuel vs Équipe");
		m.put("stats.team_avg", "Moy. Équipe");
		m.put("stats.you", "Vous");
		m.put("stats.leaderboard", "Comparaison des Joueurs");
		m.put("stats.top_bosses", "Erreurs par Boss");
		m.put("stats.top_types", "Erreurs Fréquentes");
		m.put("history.mode.normal", "Normal");
		m.put("history.mode.cm", "CM");
		m.put("history.view_summary", "Voir Résumé");
		m.put("summary.title", "Résumé du Raid");
		m.put("summary.mvp", "Meilleur Joueur (MVP)");
		m.put("summary.by_player", "Par Joueur");
		m.put("summary.by_boss", "Par Rencontre");
		m.put("summary.clean_raid", "Raid parfait — 0 erreur détectée !");
		m.put("chat.mistake", "[CoX Tracker] %s : %s (%s)%s");
		m.put("chat.damage_suffix", " - %d dégâts");
		m.put("chat.summary", "[CoX Tracker] Raid terminé (%s) — Erreurs : %d | Dégâts Évit. : %d | Morts : %d | MVP : %s");

		m.put("encounter.great_olm", "Great Olm");
		m.put("encounter.tekton", "Tekton");
		m.put("encounter.vasa", "Vasa Nistirio");
		m.put("encounter.vespula", "Vespula");
		m.put("encounter.vanguards", "Vanguards");
		m.put("encounter.muttadiles", "Muttadiles");
		m.put("encounter.guardians", "Guardians");
		m.put("encounter.mystics", "Skeletal Mystics");
		m.put("encounter.shamans", "Lizardman Shamans");
		m.put("encounter.ice_demon", "Ice Demon");
		m.put("encounter.tightrope", "Tightrope (Deathly)");
		m.put("encounter.thieving", "Salle Thieving");
		m.put("encounter.crabs", "Jewelled Crabs");
		m.put("encounter.scavengers", "Scavenger Beasts");
		m.put("encounter.other", "Autre Salle");

		m.put("mistake.death", "Mort");
		m.put("mistake.olm.falling_crystal", "Cristal Tombant");
		m.put("mistake.olm.final_crystal", "Cristal (Phase Finale)");
		m.put("mistake.olm.crystal_bomb", "Bombe de Cristal");
		m.put("mistake.olm.crystal_burst", "Crystal Burst");
		m.put("mistake.olm.fire_wall", "Mur de Feu");
		m.put("mistake.olm.acid_pool", "Flaque d'Acide");
		m.put("mistake.olm.lightning", "Éclair");
		m.put("mistake.olm.teleport_fail", "Échec Téléportation");
		m.put("mistake.olm.burn_spread", "Propagation Burn With Me");
		m.put("mistake.olm.healing_pool", "Flaque de Soin");
		m.put("mistake.olm.wrong_prayer_orb", "Mauvaise Prière (Orbe)");
		m.put("mistake.olm.hand_regen", "Griffe d'Olm Régénérée");
		m.put("mistake.tekton.melee", "Coup Mêlée Tekton");
		m.put("mistake.tekton.spark", "Étincelle d'Enclume");
		m.put("mistake.vasa.rock", "Rocher de Vasa");
		m.put("mistake.vasa.teleport", "Explosion Téléport (Sans Prière)");
		m.put("mistake.vespula.poison", "Acide/Poison Vespula");
		m.put("mistake.vespula.soldier", "Explosion Vespine");
		m.put("mistake.vespula.wrong_prayer", "Mauvaise Prière (Vespula)");
		m.put("mistake.vanguard.aoe", "AoE Évitable (Vanguards)");
		m.put("mistake.vanguard.wrong_prayer", "Mauvaise Prière (Vanguards)");
		m.put("mistake.vanguard.reset", "Reset/Soin Vanguards");
		m.put("mistake.muttadile.melee", "Coup Mêlée (Muttadile)");
		m.put("mistake.muttadile.wrong_prayer", "Mauvaise Prière (Muttadile)");
		m.put("mistake.guardian.boulder", "Rocher Tombant");
		m.put("mistake.guardian.melee", "Coup Mêlée (Guardians)");
		m.put("mistake.mystic.wrong_prayer", "Mauvaise Prière (Mystics)");
		m.put("mistake.shaman.acid", "Acide de Shaman");
		m.put("mistake.shaman.spawn", "Explosion Spawn (Shaman)");
		m.put("mistake.shaman.jump", "Saut du Shaman");
		m.put("mistake.icedemon.iceball", "Boule de Glace (Ice Demon)");
		m.put("mistake.icedemon.wrong_prayer", "Mauvaise Prière (Ice Demon)");
		m.put("mistake.tightrope.wrong_prayer", "Mauvaise Prière (Deathly)");
		m.put("mistake.thieving.trap", "Piège Empoisonné (Thieving)");
		m.put("mistake.crabs.damage", "Dégâts Évitables (Crabs)");

		STRINGS.put(TrackerLanguage.FR, m);
	}

	private static void registerDutch()
	{
		Map<String, String> m = new HashMap<>();
		m.put("plugin.title", "CoX Mistake Tracker");
		m.put("status.idle", "Inactief (Buiten CoX)");
		m.put("status.normal", "In CoX (Normal)");
		m.put("status.cm", "In CoX (Challenge Mode)");
		m.put("status.ready", "Klaar — retrospectieve tracking actief.");
		m.put("tab.current", "Huidig");
		m.put("tab.stats", "Stats");
		m.put("tab.history", "Historie");
		m.put("tab.summary", "Overzicht");
		m.put("btn.clear_history", "Historie Wissen");
		m.put("btn.reset_current", "Reset Raid");
		m.put("btn.reset_current.tip", "Huidige raid-tellers resetten");
		m.put("btn.clear_history.tip", "Opgeslagen raid-historie permanent verwijderen");
		m.put("confirm.clear_title", "Wissen Bevestigen");
		m.put("confirm.clear_body", "Alle opgeslagen Chambers of Xeric raid-historie permanent verwijderen?");
		m.put("confirm.yes", "Ja");
		m.put("confirm.no", "Nee");
		m.put("filter.player", "Speler:");
		m.put("filter.boss", "Boss:");
		m.put("filter.type", "Fout:");
		m.put("filter.all", "Alle");
		m.put("metric.players", "Spelers");
		m.put("metric.mistakes", "Fouten");
		m.put("metric.damage", "Vermijdb. Schade");
		m.put("metric.deaths", "Doden");
		m.put("metric.raids", "Raids");
		m.put("metric.avg_raid", "Gem/Raid");
		m.put("metric.clean_rate", "Schoon %");
		m.put("empty.current", "Nog geen fouten geregistreerd in deze raid.");
		m.put("empty.filtered", "Geen fouten voor deze filters.");
		m.put("empty.stats", "Voltooi een CoX-raid om statistieken en vergelijkingen te zien.");
		m.put("empty.history", "Nog geen opgeslagen raids.");
		m.put("empty.summary", "Voltooi een CoX-raid om het overzicht hier te bekijken.");
		m.put("stats.personal", "Persoonlijk vs Team");
		m.put("stats.team_avg", "Team Gem.");
		m.put("stats.you", "Jij");
		m.put("stats.leaderboard", "Spelervergelijking");
		m.put("stats.top_bosses", "Fouten per Boss");
		m.put("stats.top_types", "Meest Voorkomende Fouten");
		m.put("history.mode.normal", "Normal");
		m.put("history.mode.cm", "CM");
		m.put("history.view_summary", "Bekijk Overzicht");
		m.put("summary.title", "Raid Overzicht");
		m.put("summary.mvp", "Beste Speler (MVP)");
		m.put("summary.by_player", "Per Speler");
		m.put("summary.by_boss", "Per Boss");
		m.put("summary.clean_raid", "Foutloze raid — 0 geregistreerde fouten!");
		m.put("chat.mistake", "[CoX Tracker] %s: %s (%s)%s");
		m.put("chat.damage_suffix", " - %d schade");
		m.put("chat.summary", "[CoX Tracker] Raid voltooid (%s) — Fouten: %d | Schade: %d | Doden: %d | MVP: %s");

		m.put("encounter.great_olm", "Great Olm");
		m.put("encounter.tekton", "Tekton");
		m.put("encounter.vasa", "Vasa Nistirio");
		m.put("encounter.vespula", "Vespula");
		m.put("encounter.vanguards", "Vanguards");
		m.put("encounter.muttadiles", "Muttadiles");
		m.put("encounter.guardians", "Guardians");
		m.put("encounter.mystics", "Skeletal Mystics");
		m.put("encounter.shamans", "Lizardman Shamans");
		m.put("encounter.ice_demon", "Ice Demon");
		m.put("encounter.tightrope", "Tightrope (Deathly)");
		m.put("encounter.thieving", "Thieving Kamer");
		m.put("encounter.crabs", "Jewelled Crabs");
		m.put("encounter.scavengers", "Scavenger Beasts");
		m.put("encounter.other", "Andere Kamer");

		m.put("mistake.death", "Dood");
		m.put("mistake.olm.falling_crystal", "Vallend Kristal");
		m.put("mistake.olm.final_crystal", "Eindfase Kristal");
		m.put("mistake.olm.crystal_bomb", "Kristalbom");
		m.put("mistake.olm.crystal_burst", "Crystal Burst");
		m.put("mistake.olm.fire_wall", "Vuurmuur");
		m.put("mistake.olm.acid_pool", "Zuurplas");
		m.put("mistake.olm.lightning", "Bliksem");
		m.put("mistake.olm.teleport_fail", "Teleport Fout");
		m.put("mistake.olm.burn_spread", "Burn With Me Verspreid");
		m.put("mistake.olm.healing_pool", "Helende Plas");
		m.put("mistake.olm.wrong_prayer_orb", "Verkeerd Gebed (Orb)");
		m.put("mistake.olm.hand_regen", "Olm Klauw Geregenereerd");
		m.put("mistake.tekton.melee", "Tekton Melee Treffer");
		m.put("mistake.tekton.spark", "Aambeeld Vonk");
		m.put("mistake.vasa.rock", "Vasa Vallende Rots");
		m.put("mistake.vasa.teleport", "Teleport Explosie (Geen Pray)");
		m.put("mistake.vespula.poison", "Vespula Zuur/Gif");
		m.put("mistake.vespula.soldier", "Vespine Explosie");
		m.put("mistake.vespula.wrong_prayer", "Vespula Verkeerd Gebed");
		m.put("mistake.vanguard.aoe", "Vanguard Vermijdb. AoE");
		m.put("mistake.vanguard.wrong_prayer", "Vanguard Verkeerd Gebed");
		m.put("mistake.vanguard.reset", "Vanguards Reset/Genezing");
		m.put("mistake.muttadile.melee", "Muttadile Melee Treffer");
		m.put("mistake.muttadile.wrong_prayer", "Muttadile Verkeerd Gebed");
		m.put("mistake.guardian.boulder", "Vallende Rots");
		m.put("mistake.guardian.melee", "Guardian Melee Treffer");
		m.put("mistake.mystic.wrong_prayer", "Mystic Verkeerd Gebed");
		m.put("mistake.shaman.acid", "Shaman Zuur");
		m.put("mistake.shaman.spawn", "Shaman Spawn Explosie");
		m.put("mistake.shaman.jump", "Shaman Sprong");
		m.put("mistake.icedemon.iceball", "Ice Demon Sneeuwbal");
		m.put("mistake.icedemon.wrong_prayer", "Ice Demon Verkeerd Gebed");
		m.put("mistake.tightrope.wrong_prayer", "Deathly Verkeerd Gebed");
		m.put("mistake.thieving.trap", "Thieving Gifval");
		m.put("mistake.crabs.damage", "Jewelled Crab Vermijdb. Treffer");

		STRINGS.put(TrackerLanguage.NL, m);
	}

	private static void registerJapanese()
	{
		Map<String, String> m = new HashMap<>();
		m.put("plugin.title", "CoX Mistake Tracker");
		m.put("status.idle", "待機中 (CoX外)");
		m.put("status.normal", "CoX 進行中 (Normal)");
		m.put("status.cm", "CoX 進行中 (Challenge Mode)");
		m.put("status.ready", "準備完了 — 事後ミス記録が有効です。");
		m.put("tab.current", "現在");
		m.put("tab.stats", "統計");
		m.put("tab.history", "履歴");
		m.put("tab.summary", "要約");
		m.put("btn.clear_history", "履歴を削除");
		m.put("btn.reset_current", "リセット");
		m.put("btn.reset_current.tip", "現在のレイド記録をリセット");
		m.put("btn.clear_history.tip", "保存済みのレイド履歴をすべて削除");
		m.put("confirm.clear_title", "履歴削除の確認");
		m.put("confirm.clear_body", "保存済みの Chambers of Xeric レイド履歴をすべて削除しますか？");
		m.put("confirm.yes", "はい");
		m.put("confirm.no", "いいえ");
		m.put("filter.player", "プレイヤー:");
		m.put("filter.boss", "ボス:");
		m.put("filter.type", "ミス種別:");
		m.put("filter.all", "すべて");
		m.put("metric.players", "人数");
		m.put("metric.mistakes", "ミス数");
		m.put("metric.damage", "回避可能ダメ");
		m.put("metric.deaths", "死亡数");
		m.put("metric.raids", "レイド数");
		m.put("metric.avg_raid", "平均/回");
		m.put("metric.clean_rate", "無ミス率");
		m.put("empty.current", "現在のレイドではまだミスが記録されていません。");
		m.put("empty.filtered", "条件に一致するミスはありません。");
		m.put("empty.stats", "CoX レイドを記録すると個人・チーム統計が表示されます。");
		m.put("empty.history", "保存されたレイド履歴はまだありません。");
		m.put("empty.summary", "Chambers of Xeric をクリアするとここに結果サマリーが表示されます。");
		m.put("stats.personal", "個人 vs チーム");
		m.put("stats.team_avg", "チーム平均");
		m.put("stats.you", "自分");
		m.put("stats.leaderboard", "プレイヤー比較");
		m.put("stats.top_bosses", "ボス別ミス数");
		m.put("stats.top_types", "多いミス種別");
		m.put("history.mode.normal", "Normal");
		m.put("history.mode.cm", "CM");
		m.put("history.view_summary", "詳細を見る");
		m.put("summary.title", "レイド要約");
		m.put("summary.mvp", "最少ミス (MVP)");
		m.put("summary.by_player", "プレイヤー別内訳");
		m.put("summary.by_boss", "ボス別内訳");
		m.put("summary.clean_raid", "ノーミス達成 — ミス 0 件！");
		m.put("chat.mistake", "[CoX Tracker] %s: %s (%s)%s");
		m.put("chat.damage_suffix", " - %d ダメージ");
		m.put("chat.summary", "[CoX Tracker] レイド完了 (%s) — ミス: %d | 回避可能ダメ: %d | 死亡: %d | MVP: %s");

		m.put("encounter.great_olm", "Great Olm");
		m.put("encounter.tekton", "Tekton");
		m.put("encounter.vasa", "Vasa Nistirio");
		m.put("encounter.vespula", "Vespula");
		m.put("encounter.vanguards", "Vanguards");
		m.put("encounter.muttadiles", "Muttadiles");
		m.put("encounter.guardians", "Guardians");
		m.put("encounter.mystics", "Skeletal Mystics");
		m.put("encounter.shamans", "Lizardman Shamans");
		m.put("encounter.ice_demon", "Ice Demon");
		m.put("encounter.tightrope", "Tightrope (Deathly)");
		m.put("encounter.thieving", "Thieving 部屋");
		m.put("encounter.crabs", "Jewelled Crabs");
		m.put("encounter.scavengers", "Scavenger Beasts");
		m.put("encounter.other", "その他の部屋");

		m.put("mistake.death", "死亡");
		m.put("mistake.olm.falling_crystal", "落下クリスタル");
		m.put("mistake.olm.final_crystal", "最終フェーズ・クリスタル");
		m.put("mistake.olm.crystal_bomb", "クリスタルボム");
		m.put("mistake.olm.crystal_burst", "クリスタルバースト");
		m.put("mistake.olm.fire_wall", "炎の壁");
		m.put("mistake.olm.acid_pool", "酸の池");
		m.put("mistake.olm.lightning", "ライトニング");
		m.put("mistake.olm.teleport_fail", "テレポート失敗");
		m.put("mistake.olm.burn_spread", "Burn With Me 拡散");
		m.put("mistake.olm.healing_pool", "回復プール踏み");
		m.put("mistake.olm.wrong_prayer_orb", "祈りミス (オーブ)");
		m.put("mistake.olm.hand_regen", "Olm の手が再生");
		m.put("mistake.tekton.melee", "Tekton 近接被弾");
		m.put("mistake.tekton.spark", "金床スパーク被弾");
		m.put("mistake.vasa.rock", "Vasa 落石被弾");
		m.put("mistake.vasa.teleport", "テレポート爆発 (祈りなし)");
		m.put("mistake.vespula.poison", "Vespula 酸/毒被弾");
		m.put("mistake.vespula.soldier", "Vespine 自爆被弾");
		m.put("mistake.vespula.wrong_prayer", "Vespula 祈りミス");
		m.put("mistake.vanguard.aoe", "Vanguard 回避可能AoE");
		m.put("mistake.vanguard.wrong_prayer", "Vanguard 祈りミス");
		m.put("mistake.vanguard.reset", "Vanguards リセット/回復");
		m.put("mistake.muttadile.melee", "Muttadile 近接被弾");
		m.put("mistake.muttadile.wrong_prayer", "Muttadile 祈りミス");
		m.put("mistake.guardian.boulder", "落石被弾 (Guardians)");
		m.put("mistake.guardian.melee", "Guardian 近接被弾");
		m.put("mistake.mystic.wrong_prayer", "Mystic 祈りミス");
		m.put("mistake.shaman.acid", "Shaman 酸攻撃被弾");
		m.put("mistake.shaman.spawn", "Shaman スポーン爆発");
		m.put("mistake.shaman.jump", "Shaman ジャンプ被弾");
		m.put("mistake.icedemon.iceball", "Ice Demon 氷弾被弾");
		m.put("mistake.icedemon.wrong_prayer", "Ice Demon 祈りミス");
		m.put("mistake.tightrope.wrong_prayer", "Deathly 祈りミス");
		m.put("mistake.thieving.trap", "Thieving 毒罠");
		m.put("mistake.crabs.damage", "Jewelled Crab 回避可能被弾");

		STRINGS.put(TrackerLanguage.JA, m);
	}
}
