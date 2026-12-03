package com.starfinder;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import net.runelite.api.coords.WorldPoint;

/**
 * Known shooting star landing sites, keyed by the {@code locationKey} used by the 07.gg API.
 * Names, regions, coordinates and teleports mirror the 07.gg tracker.
 */
@Getter
public enum StarLocation
{
	DWARVEN_MINE_NORTHERN_ENTRANCE("North Dwarven Mine entrance", StarRegion.ASGARNIA, 3018, 3443, "Lassar Teleport", "Combat bracelet to Edgeville Monastery", "Skull sceptre"),
	MINING_GUILD_ENTRANCE("East Falador bank", StarRegion.ASGARNIA, 3030, 3348, "Skills necklace to Mining Guild", "Ring of wealth to Falador Park", "Falador Teleport"),
	WEST_FALADOR_MINE("West Falador mine", StarRegion.ASGARNIA, 2906, 3355, "Falador Teleport with 5 agility to use the Crumbling wall (Falador)", "Skills necklace to Crafting Guild", "Crafting Cape", "Balloon transport system"),
	TAVERLEY__WHITE_WOLF_TUNNEL_ENTRANCE("Taverley house portal", StarRegion.ASGARNIA, 2882, 3474, "Teleport to House (Taverley)", "Games Necklace to Burthorpe", "Combat Bracelet to the Warriors' Guild"),
	CRAFTING_GUILD("Crafting guild", StarRegion.ASGARNIA, 2940, 3280, "Skills necklace", "Crafting cape", "Teleport to House (Rimmington)", "Balloon transport system", "Ring of the elements to Air Altar"),
	RIMMINGTON_MINE("Rimmington mine", StarRegion.ASGARNIA, 2974, 3241, "Teleport to House (Rimmington)", "Minigame teleport to the Rat Pits of Port Sarim", "Explorer's ring", "Ring of the elements to Air Altar"),
	SOUTH_CRANDOR_MINE("South Crandor", StarRegion.CRANDOR_KARAMJA, 2822, 3238, "Achievement diary cape to TzHaar-Mej", "Fairy ring (code BLP)", "Minigame teleport to the TzHaar Fight Pit", "Amulet of glory to Karamja"),
	NORTH_CRANDOR_MINE("North Crandor", StarRegion.CRANDOR_KARAMJA, 2835, 3296, "Achievement diary cape to TzHaar-Mej", "Fairy ring (code BLP)", "Minigame teleport to the TzHaar Fight Pit", "Amulet of glory to Karamja"),
	NORTH_BRIMHAVEN_MINE("Brimhaven northwest gold mine", StarRegion.CRANDOR_KARAMJA, 2736, 3221, "BJR and a magic whistle", "Teleport to House (Brimhaven)", "Amulet of glory to Karamja"),
	SOUTH_BRIMHAVEN_MINE("Southwest of Brimhaven Poh", StarRegion.CRANDOR_KARAMJA, 2742, 3143, "Teleport to House (Brimhaven)", "Tai bwo wannai teleport"),
	KARAMJA_JUNGLE_MINE__NATURE_ALTAR("Nature Altar mine north of Shilo", StarRegion.CRANDOR_KARAMJA, 2845, 3037, "Tai bwo wannai teleport", "Fairy ring (code CKR)", "Nature Altar via Abyss"),
	SHILO_VILLAGE_MINE("Shilo Village gem mine", StarRegion.CRANDOR_KARAMJA, 2827, 2999, "Karamja gloves 3", "Achievement diary cape to Kaleb Paramaya", "Shilo Village cart system (from Brimhaven)"),
	FELDIP_HUNTER_AREA("Feldip Hills (aks fairy ring)", StarRegion.FELDIP_HILLS_THE_ISLE_OF_SOULS, 2571, 2964, "Fairy ring (code AKS)"),
	RANTZS_CAVE("Rantz's cave", StarRegion.FELDIP_HILLS_THE_ISLE_OF_SOULS, 2630, 2993, "Fairy ring (code AKS)"),
	CORSAIR_COVE("Corsair Cove bank", StarRegion.FELDIP_HILLS_THE_ISLE_OF_SOULS, 2567, 2858, "Charter ship", "Spirit Tree", "Cabin Boy Colin in Rimmington", "Hunter cape to Carnivorous chinchompas", "Mythical cape"),
	CORSAIR_COVE_RESOURCE_AREA("Corsair Resource Area", StarRegion.FELDIP_HILLS_THE_ISLE_OF_SOULS, 2483, 2886, "Spirit Tree", "Mythical cape", "Hunter cape to Carnivorous chinchompas"),
	MYTHS_GUILD("Myths' Guild", StarRegion.FELDIP_HILLS_THE_ISLE_OF_SOULS, 2468, 2842, "Mythical cape", "Spirit Tree"),
	ISLE_OF_SOULS_MINE("Soul Wars south mine", StarRegion.FELDIP_HILLS_THE_ISLE_OF_SOULS, 2200, 2792, "Amulet of glory to Edgeville", "Ring of dueling to Ferox enclave, and enter the dungeon"),
	FOSSIL_ISLAND_MINE("Fossil Island rune rocks", StarRegion.FOSSIL_ISLAND_MOS_LEHARMLESS, 3774, 3814, "Volcanic mine teleport", "Digsite pendant to Digsite, boat to Fossil Island"),
	VOLCANIC_MINE_ENTRANCE("Fossil Island Volcanic Mine entrance", StarRegion.FOSSIL_ISLAND_MOS_LEHARMLESS, 3818, 3801, "Volcanic mine teleport", "Digsite pendant to House on the Hill, Mycelium Transportation System to Verdant Valley"),
	MOS_LEHARMLESS("Mos Le'Harmless west bank", StarRegion.FOSSIL_ISLAND_MOS_LEHARMLESS, 3686, 2969, "Mos le'harmless teleport", "Charter ship", "Harmony Island Teleport", "Ectophial"),
	RELLEKKA_MINE("Rellekka mine", StarRegion.FREMENNIK_LANDS_LUNAR_ISLE, 2683, 3699, "Fremennik sea boots (any tier)", "Enchanted lyre/(i) to Rellekka", "Teleport to House (Rellekka)", "Achievement diary cape to Thorodin"),
	KELDAGRIM_ENTRANCE_MINE("Keldagrim entrance mine", StarRegion.FREMENNIK_LANDS_LUNAR_ISLE, 2727, 3683, "Fairy ring (code DKS)", "Slayer ring to Rellekka Slayer Caves"),
	MISCELLANIA_MINE("Miscellania mine (cip fairy ring)", StarRegion.FREMENNIK_LANDS_LUNAR_ISLE, 2528, 3887, "Fairy ring (code CIP)", "Ring of wealth to Miscellania", "Fremennik sea boots"),
	JATIZSO_MINE_ENTRANCE("Jatizso mine entrance", StarRegion.FREMENNIK_LANDS_LUNAR_ISLE, 2393, 3814, "Enchanted lyre/(i) to Jatizso", "Fremennik sea boots", "Enchanted lyre/(i) to Rellekka", "Teleport to House (Rellekka)"),
	CENTRAL_FREMENNIK_ISLES_MINE("Neitiznot south of rune rock", StarRegion.FREMENNIK_LANDS_LUNAR_ISLE, 2375, 3832, "Enchanted lyre/(i) to Neitiznot", "Fremennik sea boots", "Enchanted lyre/(i) to Rellekka", "Teleport to House (Rellekka)"),
	LUNAR_ISLE_MINE_ENTRANCE("Lunar Isle mine entrance", StarRegion.FREMENNIK_LANDS_LUNAR_ISLE, 2139, 3938, "Moonclan Teleport", "Lunar Home Teleport", "Lunar isle teleport"),
	HOSIDIUS_MINE("Hosidius mine", StarRegion.GREAT_KOUREND, 1778, 3493, "Teleport to House (Hosidius)", "Grouping teleport (Tithe Farm)", "Xeric's talisman (Xeric's Glade)"),
	SHAYZIEN_MINE("Shayzien mine south of Kourend Castle", StarRegion.GREAT_KOUREND, 1597, 3648, "Kourend Castle Teleport", "Xeric's talisman (Xeric's Heart)"),
	PORT_PISCARILIUS_MINE("Port Piscarilius mine in Kourend", StarRegion.GREAT_KOUREND, 1769, 3709, "Kharedst's memoirs/Book of the dead (The Fisher's Flute)", "Lovakengj Minecart Network", "Kourend Castle Teleport"),
	DENSE_ESSENCE_MINE("Arceuus dense essence mine", StarRegion.GREAT_KOUREND, 1760, 3853, "Arceuus Home Teleport", "Fairy ring (code CIS)", "Kharedst's memoirs/Book of the dead (A Dark Disposition)"),
	LOVAKITE_MINE("Lovakite mine", StarRegion.GREAT_KOUREND, 1437, 3840, "Xeric's talisman (Xeric's Inferno)"),
	LOVAKENGJ__BANK("South Lovakengj bank", StarRegion.GREAT_KOUREND, 1534, 3747, "Kharedst's memoirs/Book of the dead (Jewellery of Jubilation)", "Xeric's talisman (Xeric's Inferno)", "Lovakengj Minecart Network"),
	CATHERBY_BANK("Catherby bank", StarRegion.KANDARIN, 2804, 3434, "Catherby Teleport", "Camelot Teleport"),
	YANILLE_BANK("Yanille bank", StarRegion.KANDARIN, 2602, 3086, "Watchtower Teleport to Yanille", "Grouping teleport (Nightmare Zone)", "Teleport to House (Yanille)"),
	PORT_KHAZARD_MINE("Port Khazard mine", StarRegion.KANDARIN, 2624, 3141, "Ardougne cloak", "Grouping teleport (Nightmare Zone/Fishing Trawler)", "Watchtower Teleport"),
	LEGENDS_GUILD_MINE("South of Legends' Guild", StarRegion.KANDARIN, 2705, 3333, "Quest cape", "Ardougne Teleport", "Fairy ring (code BLR)"),
	COAL_TRUCKS("Coal Trucks west of Seers'", StarRegion.KANDARIN, 2589, 3478, "Combat bracelet to the Ranging Guild", "Fishing cape or Skills necklace to the Fishing Guild", "Fairy ring (code ALS)", "Camelot Teleport to Seers' Village"),
	SOUTH_EAST_ARDOUGNE_MINE__MONASTERY("Ardougne Monastery", StarRegion.KANDARIN, 2608, 3233, "Ardougne cloak", "Fairy ring (code DJP)"),
	KEBOS_LOWLANDS_MINE__KEBOS_SWAMP("Kebos Swamp mine", StarRegion.KEBOS_LOWLANDS, 1210, 3651, "Skills necklace or Farming cape to the Farming Guild", "Fairy ring (code CIR)"),
	MOUNT_KARUULM_MINE("Mount Karuulm mine", StarRegion.KEBOS_LOWLANDS, 1279, 3817, "Rada's blessing 3 or 4", "Fairy ring (code CIR)"),
	MOUNT_KARUULM__BANK("Mount Karuulm bank", StarRegion.KEBOS_LOWLANDS, 1322, 3816, "Rada's blessing 3 or 4", "Fairy ring (code CIR)"),
	MOUNT_QUIDAMORTEM__BANK("Chambers of Xeric bank", StarRegion.KEBOS_LOWLANDS, 1258, 3564, "Xeric's talisman (Xeric's Honour)", "Lovakengj Minecart Network", "Mountain Guide", "Fairy ring (code BLS)"),
	AL_KHARID_MINE("Al Kharid mine", StarRegion.KHARIDIAN_DESERT, 3296, 3298, "Ring of the elements to Fire Altar", "Ring of dueling to the Emir's Arena"),
	AL_KHARID__BANK("Al Kharid bank", StarRegion.KHARIDIAN_DESERT, 3276, 3164, "Amulet of glory to Al Kharid", "Gnome Glider to Kar-Hewo", "Ring of dueling to the Emir's Arena"),
	UZER_MINE("Nw of Uzer (Eagle's Eyrie)", StarRegion.KHARIDIAN_DESERT, 3424, 3160, "Necklace of passage to the Eagle's Eyrie", "Magic carpet from Shantay Pass to Uzer"),
	DESERT_QUARRY("Desert Quarry mine", StarRegion.KHARIDIAN_DESERT, 3171, 2910, "Camulet to the Mine Entrance", "Pharaoh's sceptre to Jaldraocht", "Ferry from Al Kharid to the Ruins of Unkah"),
	AGILITY_PYRAMID_MINE("Agility Pyramid mine", StarRegion.KHARIDIAN_DESERT, 3316, 2867, "Pharaoh's sceptre to Jalsavrah", "Nardah teleport", "Desert amulet 2, 3 or 4"),
	NARDAH("Nardah bank", StarRegion.KHARIDIAN_DESERT, 3434, 2889, "Nardah teleport", "Desert amulet 2, 3 or 4", "Fairy ring (code DLQ)"),
	EMIRS_ARENA("North of Al Kharid PvP Arena", StarRegion.KHARIDIAN_DESERT, 3351, 3281, "Ring of dueling to the Emir's Arena"),
	EAST_LUMBRIDGE_SWAMP_MINE("East Lumbridge Swamp mine", StarRegion.MISTHALIN, 3230, 3155, "Ring of the elements to Water Altar", "Achievement diary cape to Hatius Cosaintus", "Lumbridge Teleport", "Lumbridge home teleport"),
	WEST_LUMBRIDGE_SWAMP_MINE("West Lumbridge Swamp mine", StarRegion.MISTHALIN, 3153, 3150, "Ring of the elements to Water Altar", "Achievement diary cape to Twiggy O'Korn", "Necklace of passage to the Wizards' Tower", "Amulet of glory to Draynor Village", "Lumbridge Teleport"),
	DRAYNOR_VILLAGE("Draynor Village", StarRegion.MISTHALIN, 3094, 3235, "Achievement diary cape to Twiggy O'Korn", "Amulet of glory to Draynor Village"),
	VARROCK__EAST_BANK("Varrock east bank", StarRegion.MISTHALIN, 3258, 3408, "Achievement diary cape to Toby", "Varrock Teleport"),
	SOUTH_EAST_VARROCK_MINE("Southeast Varrock mine", StarRegion.MISTHALIN, 3290, 3353, "Senntisten Teleport", "Chronicle teleport", "Combat bracelet to the Champions' Guild"),
	SOUTH_WEST_VARROCK_MINE("Champions' Guild mine", StarRegion.MISTHALIN, 3175, 3362, "Chronicle teleport", "Combat bracelet to the Champions' Guild"),
	CANIFIS__BANK("Canifis bank", StarRegion.MORYTANIA, 3505, 3485, "Kharyrll Teleport", "Fairy ring (code CKS)", "Salve Graveyard Teleport"),
	BURGH_DE_ROTT__BANK("Burgh de Rott bank", StarRegion.MORYTANIA, 3500, 3219, "Morytania legs 3 or 4", "Mort'ton teleport", "Grouping teleport (Shades of Mort'ton)"),
	ABANDONED_MINE("Abandoned Mine west of Burgh", StarRegion.MORYTANIA, 3451, 3233, "Morytania legs 3 or 4", "Mort'ton teleport", "Grouping teleport (Shades of Mort'ton)"),
	VER_SINHAZA__BANK("Theatre of Blood bank", StarRegion.MORYTANIA, 3650, 3214, "Drakan's medallion to Ver Sinhaza", "Andras' boat"),
	DAEYALT_ESSENCE_MINE_ENTRANCE("Darkmeyer ess. mine entrance", StarRegion.MORYTANIA, 3635, 3340, "Drakan's medallion (Darkmeyer)", "Hallowed crystal shard"),
	PISCATORIS_MINE("Piscatoris (akq fairy ring)", StarRegion.PISCATORIS_THE_GNOME_STRONGHOLD, 2341, 3635, "Piscatoris teleport", "Fairy ring (code AKQ)", "Western banner 3 or 4"),
	GRAND_TREE("West of Grand Tree", StarRegion.PISCATORIS_THE_GNOME_STRONGHOLD, 2444, 3490, "Grand seed pod or Royal seed pod", "Achievement diary cape to Western Provinces", "Spirit tree to Gnome Stronghold", "Balloon transport system", "Gnome glider"),
	TREE_GNOME_STRONGHOLD_BANK("Gnome Stronghold spirit tree", StarRegion.PISCATORIS_THE_GNOME_STRONGHOLD, 2448, 3436, "Spirit tree to Gnome Stronghold", "Slayer ring to Stronghold Slayer Cave", "Achievement diary cape to Western Provinces", "Balloon transport system", "Grand seed pod or Royal seed pod"),
	ISAFDAR_MINE("Isafdar runite rocks", StarRegion.TIRANNWN, 2269, 3158, "Teleport crystal to Lletya"),
	ARANDAR_MINE("Arandar mine north of Lletya", StarRegion.TIRANNWN, 2318, 3269, "Iorwerth camp teleport", "Necklace of passage", "Teleport crystal to Prifddinas"),
	LLETYA("Lletya", StarRegion.TIRANNWN, 2329, 3163, "Teleport crystal to Lletya"),
	TRAHAEARN_MINE_ENTRANCE("Prifddinas Zalcano entrance", StarRegion.TIRANNWN, 2253, 3299, "Teleport crystal to Prifddinas", "Spirit Tree to Prifddinas", "Teleport to House (Prifddinas)"),
	MYNYDD_MINE("Mynydd northwest of Prifddinas", StarRegion.TIRANNWN, 2173, 3409, "Charter ship to Prifddinas", "Spirit Tree to Prifddinas", "Teleport to House (Prifddinas)", "Teleport crystal to Prifddinas"),
	SOUTH_WILDERNESS_MINE__MAGE_OF_ZAMORAK("Mage of Zamorak mine (lvl 7 Wildy)", StarRegion.WILDERNESS, 3108, 3569, "Achievement diary cape to the Lesser Fanatic", "Amulet of glory to Edgeville", "Ring of dueling to Ferox Enclave"),
	CIVITAS_ILLA_FORTIS__EAST_BANK("Varlamore colosseum entrance bank", StarRegion.VARLAMORE, 1771, 3102, "Ring of dueling to Fortis Colosseum", "Civitas illa Fortis Teleport"),
	STONECUTTER_OUTPOST("Varlamore South East mine", StarRegion.VARLAMORE, 1742, 2954, "Quetzal Transport System to Colossal Wyrm Remains", "Fairy ring (code AJP)"),
	RALOS_RISE_MINING_SITE("Mine north-west of hunter guild", StarRegion.VARLAMORE, 1486, 3089, "Pendant of Ates (Ralos' Rise)", "Quetzal whistle", "Hunter skillcape", "Quetzal Transport System to Cam Torum Entrance"),
	MISTROCK_MINE("Aldarin mine in Varlamore", StarRegion.VARLAMORE, 1422, 2873, "Quetzal Transport System to Aldarin", "Fairy ring (code CKQ)"),
	SALVAGER_OVERLOOK_MINE("Salvager Overlook in Varlamore", StarRegion.VARLAMORE, 1625, 3275, "Quetzal Transport System to Salvager Overlook", "Pendant of Ates (Twilight Temple)"),
	SOUTH_WEST_WILDERNESS_MINE("Skeleton mine (lvl 10 Wildy)", StarRegion.WILDERNESS, 3018, 3593, "Burning amulet to the Bandit Camp", "Mind Altar Teleport", "Dareeyak Teleport", "Combat Bracelet to the Edgeville Monastery"),
	BANDIT_CAMP_MINE__HOBGOBLINS("Hobgoblin mine (lvl 30 Wildy)", StarRegion.WILDERNESS, 3093, 3756, "Wilderness Obelisk to level 35 or 27 Wilderness", "Cemetery Teleport", "Ring of dueling to Ferox Enclave", "Burning amulet to the Lava Maze or Bandit Camp"),
	LAVA_MAZE_RUNITE_MINE("Lava maze runite mine (lvl 46 Wildy)", StarRegion.WILDERNESS, 3057, 3887, "Wilderness Obelisk to level 44 Wilderness", "Ice Plateau Teleport", "Ghorrock Teleport", "Burning amulet to the Lava Maze"),
	RESOURCE_AREA("Wilderness Resource Area", StarRegion.WILDERNESS, 3188, 3932, "Deserted Keep lever"),
	MAGE_ARENA("Mage Arena bank (lvl 56 Wildy)", StarRegion.WILDERNESS, 3091, 3962, "Deserted Keep lever"),
	PIRATES_HIDEOUT_MINE("Pirates' Hideout (lvl 53 Wildy)", StarRegion.WILDERNESS, 3049, 3940, "Deserted Keep lever", "Ice Plateau Teleport", "Ghorrock Teleport");

	private static final Map<String, StarLocation> BY_KEY = new HashMap<>();

	static
	{
		for (StarLocation location : values())
		{
			BY_KEY.put(location.name(), location);
		}
	}

	private final String displayName;
	private final StarRegion region;
	private final WorldPoint worldPoint;
	private final List<String> teleports;

	StarLocation(String displayName, StarRegion region, int x, int y, String... teleports)
	{
		this.displayName = displayName;
		this.region = region;
		this.worldPoint = new WorldPoint(x, y, 0);
		this.teleports = Collections.unmodifiableList(Arrays.asList(teleports));
	}

	public static StarLocation fromKey(String key)
	{
		return key == null ? null : BY_KEY.get(key);
	}
}
