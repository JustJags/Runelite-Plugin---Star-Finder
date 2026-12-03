package com.starfinder;

import java.util.Comparator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Sort options. Each comparator puts the "most useful" star first; the panel's
 * reverse toggle flips it.
 */
@Getter
@RequiredArgsConstructor
public enum StarSort
{
	ENDS("Ends", Comparator.comparingLong(ShootingStar::getEstimatedEnd).reversed()),
	TIER("Tier", Comparator.comparingInt(ShootingStar::getTier).reversed()
		.thenComparing(Comparator.comparingLong(ShootingStar::getEstimatedEnd).reversed())),
	WORLD("World", Comparator.comparingInt(ShootingStar::getWorld)),
	CALLED("Recently called", Comparator.comparingLong(ShootingStar::getCalledAt).reversed()),
	LOCATION("Location", Comparator.comparing(ShootingStar::getLocationName, String.CASE_INSENSITIVE_ORDER)),
	REGION("Region", Comparator.comparing(ShootingStar::getRegionName, String.CASE_INSENSITIVE_ORDER)
		.thenComparing(ShootingStar::getLocationName, String.CASE_INSENSITIVE_ORDER));

	private final String displayName;
	private final Comparator<ShootingStar> comparator;

	@Override
	public String toString()
	{
		return displayName;
	}
}
