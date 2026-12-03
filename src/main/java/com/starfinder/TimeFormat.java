package com.starfinder;

final class TimeFormat
{
	private TimeFormat()
	{
	}

	/** "42m", "1h 05m", or "Depleted". */
	static String remaining(long millis)
	{
		if (millis <= 0)
		{
			return "Depleted";
		}
		long minutes = (millis + 59_999) / 60_000;
		if (minutes >= 60)
		{
			return String.format("%dh %02dm", minutes / 60, minutes % 60);
		}
		return minutes + "m";
	}

	/** "just now", "3m ago", "1h ago". */
	static String ago(long millis)
	{
		long seconds = Math.max(0, millis / 1000);
		if (seconds < 60)
		{
			return seconds < 5 ? "just now" : seconds + "s ago";
		}
		long minutes = seconds / 60;
		if (minutes < 60)
		{
			return minutes + "m ago";
		}
		return (minutes / 60) + "h ago";
	}
}
