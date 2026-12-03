package com.starfinder;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Star categories, matching the "Show star types" filter on 07.gg.
 * A star is hidden if any of its types is switched off.
 */
@Getter
@RequiredArgsConstructor
public enum StarType
{
	WILDERNESS("Wilderness", true),
	PVP("PvP world", true),
	HIGH_TOTAL("High total world", true),
	MEMBERS("Members world", true),
	FREE_TO_PLAY("Free-to-play world", true),
	DEADMAN("Deadman world", true),
	DEPLETED("Depleted", false),
	UNCATEGORIZED("Uncategorized", true);

	private final String displayName;
	private final boolean enabledByDefault;

	@Override
	public String toString()
	{
		return displayName;
	}
}
