package com.coxmistaketracker.state;

import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.model.CoxRaider;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.util.Text;

/**
 * Tracks Chambers of Xeric raid membership, Challenge Mode state, active encounter,
 * and live raider references across solo, duo, trio, and larger teams.
 */
@Slf4j
@Singleton
public class CoxRaidState
{
	private final Client client;

	@Getter
	private boolean inRaid;

	@Getter
	private boolean challengeMode;

	@Getter
	private int partySize;

	@Getter
	@Setter
	private CoxEncounter currentEncounter = CoxEncounter.OTHER;

	private final Map<String, CoxRaider> raiders = new HashMap<>();
	private final Set<String> knownParticipants = new LinkedHashSet<>();

	@Inject
	public CoxRaidState(Client client)
	{
		this.client = client;
	}

	/**
	 * Refreshes raid membership and Challenge Mode status from official RuneLite varbits.
	 *
	 * @return true if inRaid status changed
	 */
	public boolean refreshFromVarbits()
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return false;
		}

		boolean nowInRaid = client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) == 1;
		boolean nowCm = client.getVarbitValue(VarbitID.RAIDS_CHALLENGE_MODE) == 1;
		int scaledSize = client.getVarbitValue(VarbitID.RAIDS_CLIENT_PARTYSIZE);

		boolean changed = (nowInRaid != this.inRaid);
		this.inRaid = nowInRaid;
		this.challengeMode = nowCm;
		this.partySize = Math.max(1, scaledSize);

		if (nowInRaid)
		{
			refreshRaiders();
		}
		return changed;
	}

	public boolean isPartyDissolved()
	{
		return client.getGameState() == GameState.LOGGED_IN
			&& client.getVarpValue(VarPlayerID.RAIDS_PARTY_GROUPHOLDER) == -1
			&& !inRaid;
	}

	public void refreshRaiders()
	{
		if (!inRaid || client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		for (Player p : client.getPlayers())
		{
			if (p == null || p.getName() == null)
			{
				continue;
			}
			String name = Text.sanitize(p.getName());
			if (name.isEmpty())
			{
				continue;
			}
			knownParticipants.add(name);
			CoxRaider existing = raiders.get(name);
			if (existing == null)
			{
				raiders.put(name, new CoxRaider(p, name));
			}
			else
			{
				existing.setPlayer(p);
			}
		}

		if (knownParticipants.size() > partySize)
		{
			partySize = knownParticipants.size();
		}
	}

	public void onPlayerDespawned(Player player)
	{
		if (player == null || player.getName() == null)
		{
			return;
		}
		String name = Text.sanitize(player.getName());
		CoxRaider raider = raiders.get(name);
		if (raider != null)
		{
			raider.setPlayer(null);
		}
	}

	public void updateEncounterFromNpc(NPC npc)
	{
		if (npc == null)
		{
			return;
		}
		CoxEncounter detected = classifyNpc(npc.getId());
		if (detected != null)
		{
			this.currentEncounter = detected;
		}
	}

	public static CoxEncounter classifyNpc(int npcId)
	{
		switch (npcId)
		{
			case NpcID.OLM_HEAD:
			case NpcID.OLM_HEAD_SPAWNING:
			case NpcID.OLM_HAND_LEFT:
			case NpcID.OLM_HAND_LEFT_SPAWNING:
			case NpcID.OLM_HAND_RIGHT:
			case NpcID.OLM_HAND_RIGHT_SPAWNING:
			case NpcID.OLM_FIREWALL_NPC:
				return CoxEncounter.GREAT_OLM;

			case NpcID.RAIDS_TEKTON_WAITING:
			case NpcID.RAIDS_TEKTON_WALKING_STANDARD:
			case NpcID.RAIDS_TEKTON_FIGHTING_STANDARD:
			case NpcID.RAIDS_TEKTON_WALKING_ENRAGED:
			case NpcID.RAIDS_TEKTON_FIGHTING_ENRAGED:
			case NpcID.RAIDS_TEKTON_HAMMERING:
				return CoxEncounter.TEKTON;

			case NpcID.RAIDS_VASANISTIRIO_DORMANT:
			case NpcID.RAIDS_VASANISTIRIO_WALKING:
			case NpcID.RAIDS_VASANISTIRIO_HEALING:
			case NpcID.RAIDS_VASANISTIRIO_CRYSTAL:
				return CoxEncounter.VASA_NISTIRIO;

			case NpcID.RAIDS_VESPULA_FLYING:
			case NpcID.RAIDS_VESPULA_ENRAGED:
			case NpcID.RAIDS_VESPULA_WALKING:
			case NpcID.RAIDS_VESPULA_PORTAL:
			case NpcID.RAIDS_VESPULA_VESPINE_FLYING:
			case NpcID.RAIDS_VESPULA_VESPINE_WALKING:
				return CoxEncounter.VESPULA;

			case NpcID.RAIDS_VANGUARD_DORMANT:
			case NpcID.RAIDS_VANGUARD_WALKING:
			case NpcID.RAIDS_VANGUARD_MELEE:
			case NpcID.RAIDS_VANGUARD_RANGED:
			case NpcID.RAIDS_VANGUARD_MAGIC:
				return CoxEncounter.VANGUARDS;

			case NpcID.RAIDS_DOGODILE_SUBMERGED:
			case NpcID.RAIDS_DOGODILE_JUNIOR:
			case NpcID.RAIDS_DOGODILE:
			case NpcID.RAIDS_DOGODILE_MEAT_TREE:
				return CoxEncounter.MUTTADILES;

			case NpcID.RAIDS_STONEGUARDIANS_LEFT:
			case NpcID.RAIDS_STONEGUARDIANS_RIGHT:
				return CoxEncounter.GUARDIANS;

			case NpcID.RAIDS_SKELETONMYSTIC_A:
			case NpcID.RAIDS_SKELETONMYSTIC_B:
			case NpcID.RAIDS_SKELETONMYSTIC_C:
				return CoxEncounter.SKELETAL_MYSTICS;

			case NpcID.RAIDS_LIZARDSHAMAN_A:
			case NpcID.RAIDS_LIZARDSHAMAN_B:
				return CoxEncounter.LIZARDMAN_SHAMANS;

			case NpcID.RAIDS_ICEDEMON_NONCOMBAT:
			case NpcID.RAIDS_ICEDEMON_COMBAT:
			case NpcID.RAIDS_ICEFIEND:
				return CoxEncounter.ICE_DEMON;

			case NpcID.RAIDS_TIGHTROPE_RANGER:
			case NpcID.RAIDS_TIGHTROPE_MAGE:
				return CoxEncounter.TIGHTROPE;

			case NpcID.RAIDS_THIEVINGCHEST_BEAST_ACTIVE:
			case NpcID.RAIDS_THIEVINGCHEST_BEAST_SLEEPING:
				return CoxEncounter.THIEVING;

			case NpcID.RAIDS_LASERCRABS_CRAB_GREY:
			case NpcID.RAIDS_LASERCRABS_CRAB_RED:
			case NpcID.RAIDS_LASERCRABS_CRAB_GREEN:
			case NpcID.RAIDS_LASERCRABS_CRAB_BLUE:
				return CoxEncounter.CRABS;

			case NpcID.RAIDS_SCAVENGER_BEAST_A:
			case NpcID.RAIDS_SCAVENGER_BEAST_B:
				return CoxEncounter.SCAVENGERS;

			default:
				return null;
		}
	}

	/**
	 * Resolves the exact CoX encounter for a given player location by checking nearby classified NPCs.
	 * Prevents misattribution when multiple CoX rooms are loaded in the same floor scene simultaneously.
	 */
	public CoxEncounter resolveEncounterNear(WorldPoint location)
	{
		if (location == null || client.getGameState() != GameState.LOGGED_IN)
		{
			return currentEncounter;
		}

		CoxEncounter closestEncounter = null;
		int closestDist = Integer.MAX_VALUE;

		for (NPC npc : client.getNpcs())
		{
			if (npc == null || npc.getWorldLocation() == null)
			{
				continue;
			}
			CoxEncounter enc = classifyNpc(npc.getId());
			if (enc == null)
			{
				continue;
			}
			if (enc == CoxEncounter.GREAT_OLM)
			{
				// Great Olm occupies its own dedicated final floor
				return CoxEncounter.GREAT_OLM;
			}
			int dist = npc.getWorldLocation().distanceTo(location);
			if (dist <= 24 && dist < closestDist)
			{
				closestDist = dist;
				closestEncounter = enc;
			}
		}

		return closestEncounter != null ? closestEncounter : currentEncounter;
	}

	public boolean isRaider(Actor actor)
	{
		if (!(actor instanceof Player) || actor.getName() == null)
		{
			return false;
		}
		String name = Text.sanitize(actor.getName());
		return raiders.containsKey(name) || knownParticipants.contains(name);
	}

	public String getLocalPlayerName()
	{
		Player local = client.getLocalPlayer();
		if (local == null || local.getName() == null)
		{
			return "";
		}
		return Text.sanitize(local.getName());
	}

	public Collection<CoxRaider> getActiveRaiders()
	{
		return Collections.unmodifiableCollection(raiders.values());
	}

	public Set<String> getKnownParticipants()
	{
		return Collections.unmodifiableSet(knownParticipants);
	}

	public void resetForNewRaid()
	{
		raiders.clear();
		knownParticipants.clear();
		currentEncounter = CoxEncounter.OTHER;
		refreshRaiders();
	}

	public void clearAll()
	{
		inRaid = false;
		challengeMode = false;
		partySize = 1;
		currentEncounter = CoxEncounter.OTHER;
		raiders.clear();
		knownParticipants.clear();
	}
}
