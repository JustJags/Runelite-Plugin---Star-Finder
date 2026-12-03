package com.starfinder;

import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.GameObject;
import net.runelite.api.Point;
import net.runelite.api.Renderable;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

/**
 * Outlines the selected star in the game world and floats a bobbing arrow above it, in the style of
 * Quest Helper. Only draws when you're on the star's world and the star object is loaded.
 */
class StarHighlightOverlay extends Overlay
{
	private static final int DEFAULT_MODEL_HEIGHT = 220;
	private static final int ARROW_GAP = 50;
	private static final int ARROW_LENGTH = 28;
	private static final int ARROW_WIDTH = 24;
	private static final int BOB_PIXELS = 5;

	private final StarFinderPlugin plugin;
	private final StarFinderConfig config;
	private final ModelOutlineRenderer outlineRenderer;

	@Inject
	StarHighlightOverlay(StarFinderPlugin plugin, StarFinderConfig config, ModelOutlineRenderer outlineRenderer)
	{
		this.plugin = plugin;
		this.config = config;
		this.outlineRenderer = outlineRenderer;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.highlightStar() && !config.showWorldArrow())
		{
			return null;
		}

		GameObject star = plugin.getTargetStarObject();
		if (star == null)
		{
			return null;
		}

		if (config.highlightStar())
		{
			outlineRenderer.drawOutline(star, 2, config.highlightColor(), 4);
		}

		if (config.showWorldArrow())
		{
			Renderable renderable = star.getRenderable();
			int height = renderable != null && renderable.getModelHeight() > 0
				? renderable.getModelHeight() : DEFAULT_MODEL_HEIGHT;
			Point p = star.getCanvasLocation(height + ARROW_GAP);
			if (p != null)
			{
				double bob = Math.sin(System.currentTimeMillis() / 220.0) * BOB_PIXELS;
				StarIcons.drawArrow(graphics, p.getX(), p.getY() + bob, Math.PI / 2,
					ARROW_LENGTH, ARROW_WIDTH, config.highlightColor());
			}
		}

		return null;
	}
}
