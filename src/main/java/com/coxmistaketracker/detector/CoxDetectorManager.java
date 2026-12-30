package com.coxmistaketracker.detector;

import com.coxmistaketracker.model.CoxRaider;
import com.coxmistaketracker.model.MistakeRecord;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.NonNull;

/**
 * Coordinates lifecycle and per-tick execution of all independent Chambers of Xeric detectors.
 */
@Singleton
public class CoxDetectorManager
{
	@Getter
	private final List<BaseCoxDetector> detectors;

	@Getter
	private boolean started;

	@Inject
	public CoxDetectorManager(
		GreatOlmDetector greatOlmDetector,
		TektonDetector tektonDetector,
		VasaDetector vasaDetector,
		VespulaDetector vespulaDetector,
		VanguardsDetector vanguardsDetector,
		MuttadilesDetector muttadilesDetector,
		GuardiansDetector guardiansDetector,
		SkeletalMysticsDetector skeletalMysticsDetector,
		ShamansDetector shamansDetector,
		IceDemonDetector iceDemonDetector,
		TightropeDetector tightropeDetector,
		ThievingDetector thievingDetector,
		CrabsDetector crabsDetector,
		DeathDetector deathDetector)
	{
		this.detectors = Collections.unmodifiableList(Arrays.asList(
			greatOlmDetector,
			tektonDetector,
			vasaDetector,
			vespulaDetector,
			vanguardsDetector,
			muttadilesDetector,
			guardiansDetector,
			skeletalMysticsDetector,
			shamansDetector,
			iceDemonDetector,
			tightropeDetector,
			thievingDetector,
			crabsDetector,
			deathDetector
		));
	}

	public void startup()
	{
		if (started)
		{
			return;
		}
		for (BaseCoxDetector detector : detectors)
		{
			detector.startup();
		}
		started = true;
	}

	public void shutdown()
	{
		if (!started)
		{
			return;
		}
		for (BaseCoxDetector detector : detectors)
		{
			detector.shutdown();
		}
		started = false;
	}

	public void cleanupAll()
	{
		for (BaseCoxDetector detector : detectors)
		{
			detector.cleanup();
		}
	}

	public List<MistakeRecord> detectMistakes(@NonNull CoxRaider raider)
	{
		if (!started)
		{
			return Collections.emptyList();
		}
		List<MistakeRecord> results = new ArrayList<>();
		for (BaseCoxDetector detector : detectors)
		{
			if (detector.isActive())
			{
				results.addAll(detector.detectMistakes(raider));
			}
		}
		return results;
	}

	public void afterDetect()
	{
		if (!started)
		{
			return;
		}
		for (BaseCoxDetector detector : detectors)
		{
			if (detector.isActive())
			{
				detector.afterDetect();
			}
		}
	}
}
