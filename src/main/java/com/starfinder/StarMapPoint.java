package com.starfinder;

import net.runelite.client.ui.overlay.worldmap.WorldMapPoint;

/**
 * World map marker for a shooting star. The selected star snaps to the map edge
 * when it is off-screen, and clicking its edge marker jumps the map to it.
 */
class StarMapPoint extends WorldMapPoint
{
	StarMapPoint(ShootingStar star, boolean selected, long now)
	{
		super(star.getLocation().getWorldPoint(), StarIcons.mapIcon(star.getTier(), selected));
		setName("Shooting star");
		setTooltip(buildTooltip(star, now));
		setImagePoint(StarIcons.PIN_TIP);
		setSnapToEdge(selected);
		setJumpOnClick(selected);
	}

	private static String buildTooltip(ShootingStar star, long now)
	{
		return "T" + star.getTier() + " W" + star.getWorld() + " - " + star.getLocationName()
			+ " (" + TimeFormat.remaining(star.getMillisRemaining(now)) + ")";
	}
}
