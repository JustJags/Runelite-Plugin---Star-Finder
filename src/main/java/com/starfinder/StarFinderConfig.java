package com.starfinder;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(StarFinderConfig.GROUP)
public interface StarFinderConfig extends Config
{
	String GROUP = "starfinder";

	@ConfigSection(
		name = "World map",
		description = "World map icon settings",
		position = 10
	)
	String worldMapSection = "worldMap";

	@ConfigSection(
		name = "In-game highlight",
		description = "Highlight the selected star when you're on its world",
		position = 30
	)
	String highlightSection = "highlight";

	@ConfigSection(
		name = "Minimap",
		description = "Minimap arrow pointing to the selected star",
		position = 40
	)
	String minimapSection = "minimap";

	@ConfigSection(
		name = "Info box",
		description = "Settings for the selected-star info box",
		position = 20
	)
	String overlaySection = "overlay";

	@Range(min = 5, max = 300)
	@Units(Units.SECONDS)
	@ConfigItem(
		keyName = "refreshInterval",
		name = "Refresh interval",
		description = "How often to fetch the star list from 07.gg",
		position = 1
	)
	default int refreshInterval()
	{
		return 15;
	}

	@ConfigItem(
		keyName = "showWorldMapIcons",
		name = "Show world map icons",
		description = "Place star icons on the world map",
		position = 11,
		section = worldMapSection
	)
	default boolean showWorldMapIcons()
	{
		return true;
	}

	@ConfigItem(
		keyName = "worldMapMode",
		name = "Icons to show",
		description = "Show every star that passes the panel filters, or only the selected star",
		position = 12,
		section = worldMapSection
	)
	default WorldMapMode worldMapMode()
	{
		return WorldMapMode.SELECTED_ONLY;
	}

	@ConfigItem(
		keyName = "showOverlay",
		name = "Show info box",
		description = "Show a movable info box for the selected star (Alt + drag to move it)",
		position = 21,
		section = overlaySection
	)
	default boolean showOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "overlayShowTeleports",
		name = "Show teleports",
		description = "List suggested teleports to the star in the info box",
		position = 22,
		section = overlaySection
	)
	default boolean overlayShowTeleports()
	{
		return true;
	}

	@ConfigItem(
		keyName = "overlayShowCaller",
		name = "Show caller",
		description = "Show who called the star in the info box",
		position = 23,
		section = overlaySection
	)
	default boolean overlayShowCaller()
	{
		return false;
	}

	@ConfigItem(
		keyName = "highlightStar",
		name = "Highlight star",
		description = "Outline the selected star when you're on its world and it's in view",
		position = 31,
		section = highlightSection
	)
	default boolean highlightStar()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showWorldArrow",
		name = "Arrow above star",
		description = "Show an arrow above the selected star, like Quest Helper",
		position = 32,
		section = highlightSection
	)
	default boolean showWorldArrow()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightColor",
		name = "Highlight color",
		description = "Color of the star outline and the arrow above it",
		position = 33,
		section = highlightSection
	)
	default Color highlightColor()
	{
		return Color.YELLOW;
	}

	@ConfigItem(
		keyName = "showMinimapArrow",
		name = "Minimap arrow",
		description = "Show an arrow on the minimap pointing to the selected star",
		position = 41,
		section = minimapSection
	)
	default boolean showMinimapArrow()
	{
		return true;
	}

	@ConfigItem(
		keyName = "minimapArrowColor",
		name = "Minimap arrow color",
		description = "Color of the minimap arrow",
		position = 42,
		section = minimapSection
	)
	default Color minimapArrowColor()
	{
		return Color.YELLOW;
	}

	enum WorldMapMode
	{
		ALL_FILTERED,
		SELECTED_ONLY;

		@Override
		public String toString()
		{
			return this == ALL_FILTERED ? "All filtered stars" : "Selected star only";
		}
	}
}
