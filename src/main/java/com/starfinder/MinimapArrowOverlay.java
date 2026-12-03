package com.starfinder;

import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Minimap arrow for the selected star, like Quest Helper's. When the star is within minimap range the
 * arrow points down at it; otherwise it sits at the minimap's edge pointing toward the star.
 */
class MinimapArrowOverlay extends Overlay
{
	/** Distance from the minimap centre to the arrow tip when the star is off the minimap. */
	private static final int EDGE_RADIUS = 64;
	private static final int EDGE_ARROW_LENGTH = 22;
	private static final int EDGE_ARROW_WIDTH = 18;
	private static final int ON_MAP_ARROW_LENGTH = 14;
	private static final int ON_MAP_ARROW_WIDTH = 12;
	/** Tiles from the player used to sample the minimap's rotation. */
	private static final int PROBE_TILES = 6;

	private final StarFinderPlugin plugin;
	private final StarFinderConfig config;
	private final Client client;

	@Inject
	MinimapArrowOverlay(StarFinderPlugin plugin, StarFinderConfig config, Client client)
	{
		this.plugin = plugin;
		this.config = config;
		this.client = client;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showMinimapArrow() || client.getGameState() != GameState.LOGGED_IN)
		{
			return null;
		}

		WorldPoint target = plugin.getSelectedTargetPoint();
		Player player = client.getLocalPlayer();
		if (target == null || player == null)
		{
			return null;
		}

		LocalPoint playerLocal = player.getLocalLocation();
		Point center = playerLocal == null ? null : Perspective.localToMinimap(client, playerLocal);
		if (center == null)
		{
			// Minimap hidden or not drawn.
			return null;
		}

		WorldPoint me = player.getWorldLocation();

		// Star close enough to be on the minimap: point straight down at it.
		LocalPoint targetLocal = LocalPoint.fromWorld(client.getTopLevelWorldView(), target);
		if (targetLocal != null && target.getPlane() == me.getPlane())
		{
			Point onMap = Perspective.localToMinimap(client, targetLocal);
			if (onMap != null)
			{
				StarIcons.drawArrow(graphics, onMap.getX(), onMap.getY(), Math.PI / 2,
					ON_MAP_ARROW_LENGTH, ON_MAP_ARROW_WIDTH, config.minimapArrowColor());
				return null;
			}
		}

		int dx = target.getX() - me.getX();
		int dy = target.getY() - me.getY();
		if (dx == 0 && dy == 0)
		{
			return null;
		}

		// Map a nearby point in the star's direction onto the minimap, so the minimap's rotation is
		// handled by the client's own projection.
		double len = Math.hypot(dx, dy);
		WorldPoint probe = me.dx((int) Math.round(dx / len * PROBE_TILES)).dy((int) Math.round(dy / len * PROBE_TILES));
		LocalPoint probeLocal = LocalPoint.fromWorld(client.getTopLevelWorldView(), probe);
		Point probeOnMap = probeLocal == null ? null : Perspective.localToMinimap(client, probeLocal);

		double vx;
		double vy;
		if (probeOnMap != null && (probeOnMap.getX() != center.getX() || probeOnMap.getY() != center.getY()))
		{
			vx = probeOnMap.getX() - center.getX();
			vy = probeOnMap.getY() - center.getY();
		}
		else
		{
			// Fallback: assume a north-up minimap.
			vx = dx;
			vy = -dy;
		}

		double angle = Math.atan2(vy, vx);
		double tipX = center.getX() + Math.cos(angle) * EDGE_RADIUS;
		double tipY = center.getY() + Math.sin(angle) * EDGE_RADIUS;
		StarIcons.drawArrow(graphics, tipX, tipY, angle, EDGE_ARROW_LENGTH, EDGE_ARROW_WIDTH, config.minimapArrowColor());
		return null;
	}
}
