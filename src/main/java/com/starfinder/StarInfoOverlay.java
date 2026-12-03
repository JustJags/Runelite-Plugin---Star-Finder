package com.starfinder;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.MenuAction;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/**
 * Info box for the selected star. Like every RuneLite overlay it can be moved with Alt + drag.
 */
class StarInfoOverlay extends OverlayPanel
{
	private static final int WIDTH = 210;
	private static final Color LABEL = new Color(0xC8, 0xC8, 0xC8);

	private final StarFinderPlugin plugin;
	private final StarFinderConfig config;
	private final Client client;

	@Inject
	StarInfoOverlay(StarFinderPlugin plugin, StarFinderConfig config, Client client)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		this.client = client;
		setPosition(OverlayPosition.TOP_LEFT);
		setMovable(true);
		addMenuEntry(MenuAction.RUNELITE_OVERLAY, "Clear", "Shooting star", e -> plugin.clearSelection());
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		ShootingStar star = plugin.getSelectedStar();
		if (star == null || !config.showOverlay())
		{
			return null;
		}

		long now = System.currentTimeMillis();
		Color tierColor = StarIcons.tierColor(star.getTier());

		panelComponent.setPreferredSize(new Dimension(WIDTH, 0));
		panelComponent.getChildren().add(TitleComponent.builder()
			.text("Shooting Star")
			.color(tierColor)
			.build());

		panelComponent.getChildren().add(line("Tier", String.valueOf(star.getTier()), tierColor));

		boolean onWorld = client.getWorld() == star.getWorld();
		panelComponent.getChildren().add(line("World",
			star.getWorld() + (onWorld ? " (current)" : ""),
			onWorld ? Color.GREEN : Color.WHITE));

		panelComponent.getChildren().add(line("Location", star.getLocationName(), Color.WHITE));
		if (star.getLocation() != null)
		{
			panelComponent.getChildren().add(line("Region", star.getRegionName(), Color.WHITE));
		}

		long remaining = star.getMillisRemaining(now);
		panelComponent.getChildren().add(line("Ends in", TimeFormat.remaining(remaining),
			remaining <= 0 ? Color.RED : remaining < 10 * 60_000 ? Color.ORANGE : Color.WHITE));

		if (config.overlayShowCaller() && star.getCaller() != null)
		{
			panelComponent.getChildren().add(line("Called by", star.getCaller(), Color.WHITE));
		}

		if (config.overlayShowTeleports() && star.getLocation() != null && !star.getLocation().getTeleports().isEmpty())
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Teleports:")
				.leftColor(LABEL)
				.build());
			for (String teleport : star.getLocation().getTeleports())
			{
				panelComponent.getChildren().add(LineComponent.builder()
					.left("• " + teleport)
					.leftColor(Color.LIGHT_GRAY)
					.build());
			}
		}

		return super.render(graphics);
	}

	private static LineComponent line(String label, String value, Color valueColor)
	{
		return LineComponent.builder()
			.left(label + ":")
			.leftColor(LABEL)
			.right(value)
			.rightColor(valueColor)
			.build();
	}
}
