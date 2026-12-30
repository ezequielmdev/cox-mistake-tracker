package com.coxmistaketracker;

import com.coxmistaketracker.model.CoxEncounter;
import com.coxmistaketracker.state.CoxRaidState;
import net.runelite.api.gameval.NpcID;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class CoxEncounterClassificationTest
{
	@Test
	public void classifiesOfficialGamevalNpcIdsAccurately()
	{
		assertEquals(CoxEncounter.GREAT_OLM, CoxRaidState.classifyNpc(NpcID.OLM_HEAD));
		assertEquals(CoxEncounter.GREAT_OLM, CoxRaidState.classifyNpc(NpcID.OLM_HAND_LEFT));
		assertEquals(CoxEncounter.GREAT_OLM, CoxRaidState.classifyNpc(NpcID.OLM_FIREWALL_NPC));
		assertEquals(CoxEncounter.TEKTON, CoxRaidState.classifyNpc(NpcID.RAIDS_TEKTON_FIGHTING_ENRAGED));
		assertEquals(CoxEncounter.VASA_NISTIRIO, CoxRaidState.classifyNpc(NpcID.RAIDS_VASANISTIRIO_WALKING));
		assertEquals(CoxEncounter.VESPULA, CoxRaidState.classifyNpc(NpcID.RAIDS_VESPULA_PORTAL));
		assertEquals(CoxEncounter.VANGUARDS, CoxRaidState.classifyNpc(NpcID.RAIDS_VANGUARD_MAGIC));
		assertEquals(CoxEncounter.MUTTADILES, CoxRaidState.classifyNpc(NpcID.RAIDS_DOGODILE));
		assertEquals(CoxEncounter.GUARDIANS, CoxRaidState.classifyNpc(NpcID.RAIDS_STONEGUARDIANS_LEFT));
		assertEquals(CoxEncounter.SKELETAL_MYSTICS, CoxRaidState.classifyNpc(NpcID.RAIDS_SKELETONMYSTIC_A));
		assertEquals(CoxEncounter.LIZARDMAN_SHAMANS, CoxRaidState.classifyNpc(NpcID.RAIDS_LIZARDSHAMAN_A));
		assertEquals(CoxEncounter.ICE_DEMON, CoxRaidState.classifyNpc(NpcID.RAIDS_ICEDEMON_COMBAT));
		assertEquals(CoxEncounter.TIGHTROPE, CoxRaidState.classifyNpc(NpcID.RAIDS_TIGHTROPE_RANGER));
		assertEquals(CoxEncounter.TIGHTROPE, CoxRaidState.classifyNpc(NpcID.RAIDS_TIGHTROPE_MAGE));
		assertEquals(CoxEncounter.THIEVING, CoxRaidState.classifyNpc(NpcID.RAIDS_THIEVINGCHEST_BEAST_ACTIVE));
		assertEquals(CoxEncounter.CRABS, CoxRaidState.classifyNpc(NpcID.RAIDS_LASERCRABS_CRAB_RED));
		assertEquals(CoxEncounter.SCAVENGERS, CoxRaidState.classifyNpc(NpcID.RAIDS_SCAVENGER_BEAST_A));
		assertNull(CoxRaidState.classifyNpc(0));
	}
}
