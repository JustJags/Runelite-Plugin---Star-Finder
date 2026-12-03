package com.starfinder;

import com.google.common.collect.ImmutableSet;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Provides;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.chat.ChatColorType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.WorldService;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;
import net.runelite.client.util.WorldUtil;
import net.runelite.http.api.worlds.World;
import net.runelite.http.api.worlds.WorldResult;
import net.runelite.http.api.worlds.WorldType;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

@Slf4j
@PluginDescriptor(
	name = "Star Finder",
	description = "Lists active shooting stars from 07.gg with filters, an info box and world map icons",
	tags = {"star", "shooting", "mining", "tracker", "07.gg", "world map"}
)
public class StarFinderPlugin extends Plugin
{
	static final HttpUrl API_URL = HttpUrl.get("https://old.07.gg/shooting-stars/api/calls");
	private static final Type STAR_LIST_TYPE = new TypeToken<List<ShootingStar>>()
	{
	}.getType();
	private static final int DISPLAY_SWITCHER_MAX_ATTEMPTS = 3;

	/** Crashed star objects, sizes 1 to 9 (net.runelite.api.ObjectID.CRASHED_STAR*). */
	private static final Set<Integer> STAR_OBJECT_IDS = ImmutableSet.of(
		41020, 41021, 41223, 41224, 41225, 41226, 41227, 41228, 41229);
	/** Ignore a loaded star object further than this from the reported landing site. */
	private static final int MAX_OBJECT_DISTANCE = 64;

	// Filter state keys (not shown in the config panel; edited from the sidebar).
	private static final String KEY_MIN_TIER = "filterMinTier";
	private static final String KEY_MAX_TIER = "filterMaxTier";
	private static final String KEY_HIDDEN_TYPES = "filterHiddenTypes";
	private static final String KEY_REGION = "filterRegion";
	private static final String KEY_SORT = "filterSort";
	private static final String KEY_REVERSED = "filterReversed";

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private WorldMapPointManager worldMapPointManager;

	@Inject
	private OkHttpClient okHttpClient;

	@Inject
	private Gson gson;

	@Inject
	private WorldService worldService;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ChatMessageManager chatMessageManager;

	@Inject
	private ScheduledExecutorService executor;

	@Inject
	private StarFinderConfig config;

	@Inject
	private StarInfoOverlay overlay;

	@Inject
	private StarHighlightOverlay highlightOverlay;

	@Inject
	private MinimapArrowOverlay minimapArrowOverlay;

	/** Crashed star objects currently loaded in the scene. Client thread only. */
	private final List<GameObject> starObjects = new ArrayList<>();

	private StarFinderPanel panel;
	private NavigationButton navButton;
	private ScheduledFuture<?> fetchTask;
	private final AtomicBoolean fetchInFlight = new AtomicBoolean();

	@Getter
	private volatile List<ShootingStar> stars = Collections.emptyList();

	@Getter
	private volatile long lastUpdated;

	@Getter
	private volatile String lastError;

	@Getter
	private final StarFilter filter = new StarFilter();

	/** Selected star. Kept even if it drops off the feed, so the info box doesn't vanish mid-trip. */
	@Getter
	private volatile ShootingStar selectedStar;

	private net.runelite.api.World quickHopTarget;
	private int displaySwitcherAttempts;

	@Provides
	StarFinderConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(StarFinderConfig.class);
	}

	@Override
	protected void startUp()
	{
		loadFilter();

		panel = new StarFinderPanel(this);
		navButton = NavigationButton.builder()
			.tooltip("Star Finder")
			.icon(StarIcons.navIcon())
			.priority(7)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);

		overlayManager.add(overlay);
		overlayManager.add(highlightOverlay);
		overlayManager.add(minimapArrowOverlay);
		clientThread.invokeLater(this::scanSceneForStars);
		scheduleFetch();
	}

	@Override
	protected void shutDown()
	{
		if (fetchTask != null)
		{
			fetchTask.cancel(false);
			fetchTask = null;
		}
		overlayManager.remove(overlay);
		overlayManager.remove(highlightOverlay);
		overlayManager.remove(minimapArrowOverlay);
		starObjects.clear();
		clientToolbar.removeNavigation(navButton);
		worldMapPointManager.removeIf(StarMapPoint.class::isInstance);
		if (panel != null)
		{
			panel.shutDown();
		}
		panel = null;
		navButton = null;
		stars = Collections.emptyList();
		selectedStar = null;
		quickHopTarget = null;
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!StarFinderConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}

		switch (event.getKey())
		{
			case "refreshInterval":
				scheduleFetch();
				break;
			case "showWorldMapIcons":
			case "worldMapMode":
				updateMapPoints();
				break;
			default:
				break;
		}
	}

	// ---------------------------------------------------------------- fetching

	private void scheduleFetch()
	{
		if (fetchTask != null)
		{
			fetchTask.cancel(false);
		}
		fetchTask = executor.scheduleWithFixedDelay(this::fetchStars, 0, config.refreshInterval(), TimeUnit.SECONDS);
	}

	/** Fetch the star list now. Safe to call from any thread. */
	void fetchStars()
	{
		if (!fetchInFlight.compareAndSet(false, true))
		{
			return;
		}

		Request request = new Request.Builder().url(API_URL).build();
		okHttpClient.newCall(request).enqueue(new Callback()
		{
			@Override
			public void onFailure(Call call, IOException e)
			{
				log.debug("Failed to fetch shooting stars", e);
				lastError = "Couldn't reach 07.gg";
				fetchInFlight.set(false);
				refreshPanel();
			}

			@Override
			public void onResponse(Call call, Response response)
			{
				try (ResponseBody body = response.body())
				{
					if (!response.isSuccessful() || body == null)
					{
						lastError = "07.gg returned HTTP " + response.code();
						return;
					}

					List<ShootingStar> parsed = gson.fromJson(body.charStream(), STAR_LIST_TYPE);
					onStarsFetched(parsed == null ? Collections.emptyList() : parsed);
				}
				catch (JsonParseException e)
				{
					log.debug("Failed to parse shooting stars", e);
					lastError = "Unexpected response from 07.gg";
				}
				finally
				{
					fetchInFlight.set(false);
					refreshPanel();
				}
			}
		});
	}

	private void onStarsFetched(List<ShootingStar> fetched)
	{
		WorldResult worlds = worldService.getWorlds();
		List<ShootingStar> enriched = new ArrayList<>(fetched.size());
		for (ShootingStar star : fetched)
		{
			if (star == null || star.getWorld() <= 0)
			{
				continue;
			}
			star.setLocation(StarLocation.fromKey(star.getLocationKey()));
			star.setStaticTypes(classify(star, worlds == null ? null : worlds.findWorld(star.getWorld())));
			enriched.add(star);
		}

		stars = Collections.unmodifiableList(enriched);
		lastUpdated = System.currentTimeMillis();
		lastError = null;

		// Swap the selected star for its fresh copy (same world = same star) so tier/time stay current.
		ShootingStar selected = selectedStar;
		if (selected != null)
		{
			for (ShootingStar star : enriched)
			{
				if (star.getWorld() == selected.getWorld() && star.getCalledAt() >= selected.getCalledAt())
				{
					selectedStar = star;
					break;
				}
			}
		}

		updateMapPoints();
	}

	private static Set<StarType> classify(ShootingStar star, World world)
	{
		EnumSet<StarType> types = EnumSet.noneOf(StarType.class);
		if (star.getLocation() != null && star.getLocation().getRegion() == StarRegion.WILDERNESS)
		{
			types.add(StarType.WILDERNESS);
		}

		if (world == null)
		{
			types.add(StarType.UNCATEGORIZED);
			return types;
		}

		EnumSet<WorldType> worldTypes = world.getTypes();
		types.add(worldTypes.contains(WorldType.MEMBERS) ? StarType.MEMBERS : StarType.FREE_TO_PLAY);
		if (worldTypes.contains(WorldType.PVP) || worldTypes.contains(WorldType.HIGH_RISK))
		{
			types.add(StarType.PVP);
		}
		if (worldTypes.contains(WorldType.SKILL_TOTAL))
		{
			types.add(StarType.HIGH_TOTAL);
		}
		if (worldTypes.contains(WorldType.DEADMAN))
		{
			types.add(StarType.DEADMAN);
		}
		return types;
	}

	// ---------------------------------------------------------------- filtering & selection

	List<ShootingStar> getFilteredStars()
	{
		return filter.apply(stars, System.currentTimeMillis());
	}

	/** Called by the panel whenever a filter or sort control changes. */
	void onFilterChanged()
	{
		saveFilter();
		updateMapPoints();
		refreshPanel();
	}

	void toggleSelection(ShootingStar star)
	{
		ShootingStar current = selectedStar;
		setSelected(current != null && current.getWorld() == star.getWorld() ? null : star);
	}

	void select(ShootingStar star)
	{
		setSelected(star);
	}

	void clearSelection()
	{
		setSelected(null);
	}

	private void setSelected(ShootingStar star)
	{
		selectedStar = star;
		updateMapPoints();
		// Update the highlight in place rather than rebuilding the list, so double-clicks register.
		StarFinderPanel p = panel;
		if (p != null)
		{
			SwingUtilities.invokeLater(p::updateSelection);
		}
	}

	// ---------------------------------------------------------------- star objects in the scene

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		GameObject object = event.getGameObject();
		if (STAR_OBJECT_IDS.contains(object.getId()))
		{
			starObjects.add(object);
		}
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		starObjects.remove(event.getGameObject());
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOADING || state == GameState.LOGIN_SCREEN || state == GameState.HOPPING)
		{
			starObjects.clear();
		}
	}

	/** Picks up a star that was already loaded when the plugin started. */
	private void scanSceneForStars()
	{
		starObjects.clear();
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		Scene scene = client.getTopLevelWorldView().getScene();
		for (Tile[][] plane : scene.getTiles())
		{
			for (Tile[] column : plane)
			{
				for (Tile tile : column)
				{
					if (tile == null || tile.getGameObjects() == null)
					{
						continue;
					}
					for (GameObject object : tile.getGameObjects())
					{
						if (object != null && STAR_OBJECT_IDS.contains(object.getId()) && !starObjects.contains(object))
						{
							starObjects.add(object);
						}
					}
				}
			}
		}
	}

	/**
	 * The selected star's object in the scene, if you're on its world and it's loaded. Client thread only.
	 */
	GameObject getTargetStarObject()
	{
		ShootingStar selected = selectedStar;
		if (selected == null || starObjects.isEmpty() || client.getWorld() != selected.getWorld())
		{
			return null;
		}

		WorldPoint reported = selected.getLocation() == null ? null : selected.getLocation().getWorldPoint();
		GameObject best = null;
		int bestDistance = Integer.MAX_VALUE;
		for (GameObject object : starObjects)
		{
			int distance = reported == null ? 0 : object.getWorldLocation().distanceTo2D(reported);
			if (distance < bestDistance)
			{
				best = object;
				bestDistance = distance;
			}
		}
		return reported != null && bestDistance > MAX_OBJECT_DISTANCE ? null : best;
	}

	/** Where the minimap arrow should point: the star object if loaded, otherwise the landing site. */
	WorldPoint getSelectedTargetPoint()
	{
		GameObject object = getTargetStarObject();
		if (object != null)
		{
			return object.getWorldLocation();
		}
		ShootingStar selected = selectedStar;
		return selected == null || selected.getLocation() == null ? null : selected.getLocation().getWorldPoint();
	}

	private void refreshPanel()
	{
		StarFinderPanel p = panel;
		if (p != null)
		{
			SwingUtilities.invokeLater(p::rebuild);
		}
	}

	// ---------------------------------------------------------------- world map

	void updateMapPoints()
	{
		clientThread.invokeLater(() ->
		{
			worldMapPointManager.removeIf(StarMapPoint.class::isInstance);
			if (panel == null || !config.showWorldMapIcons())
			{
				return;
			}

			long now = System.currentTimeMillis();
			ShootingStar selected = selectedStar;

			if (config.worldMapMode() == StarFinderConfig.WorldMapMode.ALL_FILTERED)
			{
				for (ShootingStar star : getFilteredStars())
				{
					boolean isSelected = selected != null && star.getWorld() == selected.getWorld();
					if (star.getLocation() != null && !isSelected)
					{
						worldMapPointManager.add(new StarMapPoint(star, false, now));
					}
				}
			}

			// Added last so it draws on top of the others.
			if (selected != null && selected.getLocation() != null)
			{
				worldMapPointManager.add(new StarMapPoint(selected, true, now));
			}
		});
	}

	// ---------------------------------------------------------------- world hopping

	/** Hop to the star's world, the same way the built-in World Hopper does it. */
	void hopTo(int worldId)
	{
		clientThread.invoke(() ->
		{
			WorldResult worldResult = worldService.getWorlds();
			World world = worldResult == null ? null : worldResult.findWorld(worldId);
			if (world == null)
			{
				sendChat("Couldn't find world " + worldId + " in the world list.");
				return;
			}

			net.runelite.api.World rsWorld = client.createWorld();
			rsWorld.setActivity(world.getActivity());
			rsWorld.setAddress(world.getAddress());
			rsWorld.setId(world.getId());
			rsWorld.setPlayerCount(world.getPlayers());
			rsWorld.setLocation(world.getRegion() == null ? 0 : world.getRegion().getId());
			rsWorld.setTypes(WorldUtil.toWorldTypes(world.getTypes()));

			if (client.getGameState() == GameState.LOGIN_SCREEN)
			{
				client.changeWorld(rsWorld);
				return;
			}
			if (client.getGameState() != GameState.LOGGED_IN || client.getWorld() == worldId)
			{
				return;
			}

			sendChat("Hopping to world " + worldId + " for a shooting star...");
			quickHopTarget = rsWorld;
			displaySwitcherAttempts = 0;
		});
	}

	@Subscribe
	public void onGameTick(GameTick tick)
	{
		if (quickHopTarget == null)
		{
			return;
		}

		if (client.getWidget(InterfaceID.Worldswitcher.BUTTONS) == null)
		{
			client.openWorldHopper();
			if (++displaySwitcherAttempts >= DISPLAY_SWITCHER_MAX_ATTEMPTS)
			{
				sendChat("Couldn't open the world switcher. You may be in combat.");
				quickHopTarget = null;
				displaySwitcherAttempts = 0;
			}
		}
		else
		{
			client.hopToWorld(quickHopTarget);
			quickHopTarget = null;
			displaySwitcherAttempts = 0;
		}
	}

	private void sendChat(String message)
	{
		chatMessageManager.queue(QueuedMessage.builder()
			.type(ChatMessageType.CONSOLE)
			.runeLiteFormattedMessage(new ChatMessageBuilder()
				.append(ChatColorType.HIGHLIGHT)
				.append(message)
				.build())
			.build());
	}

	boolean isOnWorld(int worldId)
	{
		return client.getGameState() == GameState.LOGGED_IN && client.getWorld() == worldId;
	}

	// ---------------------------------------------------------------- filter persistence

	private void loadFilter()
	{
		Integer min = configManager.getConfiguration(StarFinderConfig.GROUP, KEY_MIN_TIER, Integer.class);
		Integer max = configManager.getConfiguration(StarFinderConfig.GROUP, KEY_MAX_TIER, Integer.class);
		filter.setMinTier(min == null ? 1 : Math.max(1, Math.min(9, min)));
		filter.setMaxTier(max == null ? 9 : Math.max(1, Math.min(9, max)));

		// Hidden (not enabled) types are stored, so types added in later versions start switched on.
		String hidden = configManager.getConfiguration(StarFinderConfig.GROUP, KEY_HIDDEN_TYPES);
		if (hidden != null)
		{
			EnumSet<StarType> enabled = EnumSet.allOf(StarType.class);
			for (String name : hidden.split(","))
			{
				StarType type = parseEnum(StarType.class, name.trim());
				if (type != null)
				{
					enabled.remove(type);
				}
			}
			filter.setEnabledTypes(enabled);
		}

		filter.setRegion(parseEnum(StarRegion.class,
			configManager.getConfiguration(StarFinderConfig.GROUP, KEY_REGION)));

		StarSort sort = parseEnum(StarSort.class, configManager.getConfiguration(StarFinderConfig.GROUP, KEY_SORT));
		filter.setSort(sort == null ? StarSort.ENDS : sort);

		Boolean reversed = configManager.getConfiguration(StarFinderConfig.GROUP, KEY_REVERSED, Boolean.class);
		filter.setReversed(reversed != null && reversed);
	}

	private void saveFilter()
	{
		String group = StarFinderConfig.GROUP;
		configManager.setConfiguration(group, KEY_MIN_TIER, filter.getMinTier());
		configManager.setConfiguration(group, KEY_MAX_TIER, filter.getMaxTier());
		StringBuilder hidden = new StringBuilder();
		for (StarType type : EnumSet.complementOf(filter.getEnabledTypes()))
		{
			if (hidden.length() > 0)
			{
				hidden.append(',');
			}
			hidden.append(type.name());
		}
		configManager.setConfiguration(group, KEY_HIDDEN_TYPES, hidden.toString());
		if (filter.getRegion() == null)
		{
			configManager.unsetConfiguration(group, KEY_REGION);
		}
		else
		{
			configManager.setConfiguration(group, KEY_REGION, filter.getRegion().name());
		}
		configManager.setConfiguration(group, KEY_SORT, filter.getSort().name());
		configManager.setConfiguration(group, KEY_REVERSED, filter.isReversed());
	}

	private static <E extends Enum<E>> E parseEnum(Class<E> type, String name)
	{
		if (name == null || name.isEmpty())
		{
			return null;
		}
		try
		{
			return Enum.valueOf(type, name);
		}
		catch (IllegalArgumentException e)
		{
			return null;
		}
	}
}
