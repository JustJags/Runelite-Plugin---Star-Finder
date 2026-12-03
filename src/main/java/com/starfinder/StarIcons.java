package com.starfinder;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.Point;
import net.runelite.client.util.ImageUtil;

/**
 * Star icons drawn at runtime, so the plugin ships no image resources.
 */
final class StarIcons
{
	private static final Map<String, BufferedImage> CACHE = new HashMap<>();

	private StarIcons()
	{
	}

	static Color tierColor(int tier)
	{
		switch (tier)
		{
			case 1:
			case 2:
				return new Color(0xB4, 0xB4, 0xB4);
			case 3:
			case 4:
				return new Color(0x6F, 0xD0, 0x6F);
			case 5:
			case 6:
				return new Color(0x5A, 0xA8, 0xFF);
			case 7:
			case 8:
				return new Color(0xC8, 0x82, 0xFF);
			default:
				return new Color(0xFF, 0xB4, 0x3C);
		}
	}

	/** Sidebar navigation icon: the Crashed Star image bundled with the plugin. */
	static synchronized BufferedImage navIcon()
	{
		return CACHE.computeIfAbsent("nav", k ->
		{
			try
			{
				BufferedImage img = ImageUtil.loadImageResource(StarIcons.class, "nav_icon.png");
				if (img != null)
				{
					return img;
				}
			}
			catch (RuntimeException e)
			{
				// fall through to the drawn icon
			}
			return star(16, new Color(0xFF, 0xD2, 0x3C), null, false);
		});
	}

	/** Width/height of the world map pin, and the pixel (its tip) that sits on the star's location. */
	static final int PIN_WIDTH = 32;
	static final int PIN_HEIGHT = 39;
	static final Point PIN_TIP = new Point(PIN_WIDTH / 2, PIN_HEIGHT - 1);

	private static final Color PIN_FILL = new Color(0x3A, 0x3A, 0x3A, 240);
	private static final Color PIN_BORDER = new Color(0xB4, 0xB4, 0xB4);
	private static final Color PIN_BORDER_SELECTED = new Color(0xFF, 0xD7, 0x00);

	/**
	 * World map pin in the style of Quest Helper's markers: a dark rounded box with a light border and a
	 * pointer underneath, holding the tier-coloured star.
	 */
	static synchronized BufferedImage mapIcon(int tier, boolean selected)
	{
		String key = "pin-" + tier + "-" + selected;
		return CACHE.computeIfAbsent(key, k ->
		{
			BufferedImage img = new BufferedImage(PIN_WIDTH, PIN_HEIGHT, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = img.createGraphics();
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			int box = PIN_WIDTH - 2;
			Polygon pointer = new Polygon(
				new int[]{PIN_WIDTH / 2 - 6, PIN_WIDTH / 2 + 6, PIN_WIDTH / 2},
				new int[]{box - 1, box - 1, PIN_HEIGHT - 1}, 3);
			RoundRectangle2D body = new RoundRectangle2D.Double(1, 1, box - 1, box - 1, 9, 9);
			Area shape = new Area(body);
			shape.add(new Area(pointer));

			g.setColor(PIN_FILL);
			g.fill(shape);
			g.setStroke(new BasicStroke(2f));
			g.setColor(selected ? PIN_BORDER_SELECTED : PIN_BORDER);
			g.draw(shape);

			BufferedImage starImg = star(22, tierColor(tier), String.valueOf(tier), false);
			g.drawImage(starImg, (PIN_WIDTH - 22) / 2, (box - 22) / 2 + 1, null);
			g.dispose();
			return img;
		});
	}

	/**
	 * Draws a filled arrow with a black outline. The arrow's tip is at (tipX, tipY) and it points in the
	 * direction of {@code angle} (radians, 0 = right, PI/2 = down in screen space).
	 */
	static void drawArrow(Graphics2D g, double tipX, double tipY, double angle, int length, int width, Color fill)
	{
		double half = width / 2.0;
		double headLen = length * 0.55;
		double shaft = half * 0.45;
		// Arrow pointing right with tip at origin.
		double[][] pts = {
			{0, 0},
			{-headLen, -half},
			{-headLen, -shaft},
			{-length, -shaft},
			{-length, shaft},
			{-headLen, shaft},
			{-headLen, half}
		};
		Path2D path = new Path2D.Double();
		double cos = Math.cos(angle);
		double sin = Math.sin(angle);
		for (int i = 0; i < pts.length; i++)
		{
			double x = tipX + pts[i][0] * cos - pts[i][1] * sin;
			double y = tipY + pts[i][0] * sin + pts[i][1] * cos;
			if (i == 0)
			{
				path.moveTo(x, y);
			}
			else
			{
				path.lineTo(x, y);
			}
		}
		path.closePath();

		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		java.awt.Stroke oldStroke = g.getStroke();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(fill);
		g.fill(path);
		g.setColor(Color.BLACK);
		g.setStroke(new BasicStroke(1.5f));
		g.draw(path);
		g.setStroke(oldStroke);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa);
	}

	private static BufferedImage star(int size, Color fill, String label, boolean ring)
	{
		BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		double cx = size / 2.0;
		double cy = size / 2.0 + size * 0.04;
		double outer = size / 2.0 - (ring ? 3 : 1);
		double inner = outer * 0.47;

		if (ring)
		{
			g.setColor(new Color(255, 255, 255, 200));
			g.setStroke(new BasicStroke(2f));
			g.drawOval(1, 1, size - 3, size - 3);
		}

		Polygon p = new Polygon();
		for (int i = 0; i < 10; i++)
		{
			double r = i % 2 == 0 ? outer : inner;
			double a = -Math.PI / 2 + i * Math.PI / 5;
			p.addPoint((int) Math.round(cx + r * Math.cos(a)), (int) Math.round(cy + r * Math.sin(a)));
		}
		g.setColor(fill);
		g.fillPolygon(p);
		g.setColor(Color.BLACK);
		g.setStroke(new BasicStroke(1.2f));
		g.drawPolygon(p);

		if (label != null)
		{
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(8, size / 2 - 1)));
			FontMetrics fm = g.getFontMetrics();
			int tx = (int) Math.round(cx - fm.stringWidth(label) / 2.0);
			int ty = (int) Math.round(cy + (fm.getAscent() - fm.getDescent()) / 2.0);
			g.setColor(Color.BLACK);
			g.drawString(label, tx, ty);
		}

		g.dispose();
		return img;
	}
}
