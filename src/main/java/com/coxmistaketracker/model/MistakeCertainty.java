package com.coxmistaketracker.model;

/**
 * Distinguishes confirmed avoidable mistakes from high-confidence correlated events.
 * Unavoidable chip damage or ambiguous damage is intentionally never recorded.
 */
public enum MistakeCertainty
{
	CONFIRMED,
	CORRELATED
}
