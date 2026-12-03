package com.starfinder;

import com.google.gson.JsonElement;
import java.util.EnumSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * A single star call, as returned by the 07.gg shooting star API.
 * The first group of fields is filled by Gson; the rest is derived by the plugin.
 */
@Getter
public class ShootingStar
{
	private long calledAt;
	private String caller;
	private int world;
	private int tier;
	/** Usually a string; 07.gg sends an empty object for sites it hasn't mapped yet. */
	@Getter(AccessLevel.NONE)
	private JsonElement locationKey;
	private String rawLocation;
	private long estimatedEnd;

	/** Known landing site, or null when 07.gg reports a site this plugin doesn't know yet. */
	@Setter
	private transient StarLocation location;

	/** Types that come from the world and location (members, PvP, wilderness, ...). */
	@Setter
	private transient Set<StarType> staticTypes = EnumSet.noneOf(StarType.class);

	public String getLocationKey()
	{
		return locationKey != null && locationKey.isJsonPrimitive() ? locationKey.getAsString() : null;
	}

	public String getLocationName()
	{
		if (location != null)
		{
			return location.getDisplayName();
		}
		return rawLocation != null && !rawLocation.isEmpty() ? rawLocation : "Unknown location";
	}

	public String getRegionName()
	{
		return location != null ? location.getRegion().getDisplayName() : "Unknown region";
	}

	public boolean isDepleted(long now)
	{
		return estimatedEnd > 0 && now >= estimatedEnd;
	}

	/** All types including time-dependent ones (depleted). */
	public Set<StarType> getTypes(long now)
	{
		EnumSet<StarType> types = staticTypes.isEmpty() ? EnumSet.noneOf(StarType.class) : EnumSet.copyOf(staticTypes);
		if (isDepleted(now))
		{
			types.add(StarType.DEPLETED);
		}
		return types;
	}

	public long getMillisRemaining(long now)
	{
		return estimatedEnd - now;
	}
}
