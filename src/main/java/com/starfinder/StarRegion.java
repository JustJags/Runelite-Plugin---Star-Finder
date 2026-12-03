package com.starfinder;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StarRegion
{
	ASGARNIA("Asgarnia"),
	CRANDOR_KARAMJA("Crandor and Karamja"),
	FELDIP_HILLS_THE_ISLE_OF_SOULS("Feldip Hills and the Isle of Souls"),
	FOSSIL_ISLAND_MOS_LEHARMLESS("Fossil Island and Mos Le'Harmless"),
	FREMENNIK_LANDS_LUNAR_ISLE("Fremennik Lands and Lunar Isle"),
	GREAT_KOUREND("Great Kourend"),
	KANDARIN("Kandarin"),
	KEBOS_LOWLANDS("Kebos Lowlands"),
	KHARIDIAN_DESERT("Kharidian Desert"),
	MISTHALIN("Misthalin"),
	MORYTANIA("Morytania"),
	PISCATORIS_THE_GNOME_STRONGHOLD("Piscatoris and the Gnome Stronghold"),
	TIRANNWN("Tirannwn"),
	VARLAMORE("Varlamore"),
	WILDERNESS("Wilderness");

	private final String displayName;

	@Override
	public String toString()
	{
		return displayName;
	}
}
