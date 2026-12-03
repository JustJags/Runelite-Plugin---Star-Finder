package com.starfinder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.Data;

/**
 * The panel's filter and sort state. Persisted to the plugin config so it survives restarts.
 */
@Data
public class StarFilter
{
	private int minTier = 1;
	private int maxTier = 9;
	private EnumSet<StarType> enabledTypes = defaultTypes();
	/** null means all regions. */
	private StarRegion region;
	private String search = "";
	private StarSort sort = StarSort.ENDS;
	private boolean reversed;

	public static EnumSet<StarType> defaultTypes()
	{
		EnumSet<StarType> types = EnumSet.noneOf(StarType.class);
		for (StarType type : StarType.values())
		{
			if (type.isEnabledByDefault())
			{
				types.add(type);
			}
		}
		return types;
	}

	public boolean matches(ShootingStar star, long now)
	{
		if (star.getTier() < minTier || star.getTier() > maxTier)
		{
			return false;
		}

		if (region != null && (star.getLocation() == null || star.getLocation().getRegion() != region))
		{
			return false;
		}

		Set<StarType> types = star.getTypes(now);
		for (StarType type : types)
		{
			if (!enabledTypes.contains(type))
			{
				return false;
			}
		}

		if (search != null && !search.trim().isEmpty())
		{
			String q = search.trim().toLowerCase(Locale.ROOT);
			boolean hit = star.getLocationName().toLowerCase(Locale.ROOT).contains(q)
				|| star.getRegionName().toLowerCase(Locale.ROOT).contains(q)
				|| String.valueOf(star.getWorld()).contains(q)
				|| (star.getRawLocation() != null && star.getRawLocation().toLowerCase(Locale.ROOT).contains(q));
			if (!hit)
			{
				return false;
			}
		}

		return true;
	}

	public List<ShootingStar> apply(Collection<ShootingStar> stars, long now)
	{
		List<ShootingStar> out = new ArrayList<>();
		for (ShootingStar star : stars)
		{
			if (matches(star, now))
			{
				out.add(star);
			}
		}
		Comparator<ShootingStar> cmp = sort.getComparator();
		out.sort(reversed ? cmp.reversed() : cmp);
		return out;
	}
}
