package com.starfinder;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.IconTextField;
import net.runelite.client.util.LinkBrowser;

/**
 * Sidebar panel: status line, search, collapsible filters, sort controls and the star list.
 */
class StarFinderPanel extends PluginPanel
{
	private static final String ALL_REGIONS = "All regions";
	private static final Color SELECTED_BG = new Color(0x3A, 0x34, 0x22);
	private static final String SOURCE_URL = "https://07.gg/trackers/shooting-star";
	private static final Integer[] TIERS = {1, 2, 3, 4, 5, 6, 7, 8, 9};

	private final StarFinderPlugin plugin;
	private final StarFilter filter;

	private final JLabel statusLabel = new JLabel();
	private final JPanel filterPanel = new JPanel();
	private final JButton filterToggle = new JButton();
	private final JButton sortDirection = new JButton();
	private final JPanel listPanel = new JPanel();
	private final List<StarRow> rows = new ArrayList<>();
	private final Timer ticker;

	StarFinderPanel(StarFinderPlugin plugin)
	{
		super(true);
		this.plugin = plugin;
		this.filter = plugin.getFilter();

		setBorder(new EmptyBorder(8, 8, 8, 8));
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setLayout(new BorderLayout(0, 6));

		JPanel top = new JPanel();
		top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
		top.setBackground(ColorScheme.DARK_GRAY_COLOR);

		top.add(buildHeader());
		top.add(buildAttribution());
		top.add(Box.createVerticalStrut(4));
		top.add(statusLabel);
		top.add(Box.createVerticalStrut(6));
		top.add(buildSearch());
		top.add(Box.createVerticalStrut(6));
		top.add(buildFilterBar());
		top.add(buildFilterPanel());
		top.add(Box.createVerticalStrut(6));
		top.add(buildHopHint());

		listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
		listPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);

		add(top, BorderLayout.NORTH);
		add(listPanel, BorderLayout.CENTER);

		statusLabel.setFont(FontManager.getRunescapeSmallFont());
		statusLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		statusLabel.setAlignmentX(LEFT_ALIGNMENT);

		ticker = new Timer(1000, e -> tick());
		ticker.start();
		rebuild();
	}

	void shutDown()
	{
		ticker.stop();
	}

	// ---------------------------------------------------------------- layout

	private JPanel buildHeader()
	{
		JPanel header = new JPanel(new BorderLayout());
		header.setBackground(ColorScheme.DARK_GRAY_COLOR);
		header.setAlignmentX(LEFT_ALIGNMENT);

		JLabel title = new JLabel("Star Finder");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);
		header.add(title, BorderLayout.WEST);

		JButton refresh = smallButton("Refresh");
		refresh.setToolTipText("Fetch the latest stars from 07.gg now");
		refresh.addActionListener(e -> plugin.fetchStars());
		header.add(refresh, BorderLayout.EAST);
		return header;
	}

	/** Small credit line linking to the 07.gg tracker, where the star data comes from. */
	private JLabel buildAttribution()
	{
		JLabel link = new JLabel("<html>Star data from<br>" + SOURCE_URL + "</html>");
		link.setFont(FontManager.getRunescapeSmallFont());
		link.setForeground(ColorScheme.MEDIUM_GRAY_COLOR);
		link.setAlignmentX(LEFT_ALIGNMENT);
		link.setToolTipText(SOURCE_URL);
		link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		link.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e)
			{
				LinkBrowser.browse(SOURCE_URL);
			}

			@Override
			public void mouseEntered(MouseEvent e)
			{
				link.setForeground(ColorScheme.BRAND_ORANGE);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				link.setForeground(ColorScheme.MEDIUM_GRAY_COLOR);
			}
		});
		return link;
	}

	private JLabel buildHopHint()
	{
		JLabel hint = new JLabel("Tip: double-click to quick-hop worlds");
		hint.setToolTipText("Double-click any star in the list to select it and hop to its world");
		hint.setFont(FontManager.getRunescapeSmallFont());
		hint.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		hint.setAlignmentX(LEFT_ALIGNMENT);
		return hint;
	}

	private IconTextField buildSearch()
	{
		IconTextField search = new IconTextField();
		search.setIcon(IconTextField.Icon.SEARCH);
		search.setPreferredSize(new Dimension(PANEL_WIDTH - 16, 30));
		search.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		search.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		search.setHoverBackgroundColor(ColorScheme.DARK_GRAY_HOVER_COLOR);
		search.setAlignmentX(LEFT_ALIGNMENT);
		search.setToolTipText("Search by location, region or world");
		search.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				onSearch(search.getText());
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				onSearch(search.getText());
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				onSearch(search.getText());
			}
		});
		search.addClearListener(() -> onSearch(""));
		return search;
	}

	private void onSearch(String text)
	{
		filter.setSearch(text);
		plugin.onFilterChanged();
	}

	private JPanel buildFilterBar()
	{
		JPanel bar = new JPanel(new BorderLayout(6, 0));
		bar.setBackground(ColorScheme.DARK_GRAY_COLOR);
		bar.setAlignmentX(LEFT_ALIGNMENT);
		bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

		filterToggle.setText("Filters ▸");
		styleButton(filterToggle);
		filterToggle.addActionListener(e ->
		{
			filterPanel.setVisible(!filterPanel.isVisible());
			filterToggle.setText(filterPanel.isVisible() ? "Filters ▾" : "Filters ▸");
			revalidate();
		});
		bar.add(filterToggle, BorderLayout.WEST);

		JPanel sortBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
		sortBox.setBackground(ColorScheme.DARK_GRAY_COLOR);
		JComboBox<StarSort> sortCombo = new JComboBox<>(StarSort.values());
		sortCombo.setSelectedItem(filter.getSort());
		sortCombo.setFocusable(false);
		sortCombo.setToolTipText("Sort by");
		sortCombo.setPreferredSize(new Dimension(118, 24));
		sortCombo.addActionListener(e ->
		{
			filter.setSort((StarSort) sortCombo.getSelectedItem());
			plugin.onFilterChanged();
		});
		sortBox.add(sortCombo);

		styleButton(sortDirection);
		sortDirection.setPreferredSize(new Dimension(26, 24));
		updateSortDirection();
		sortDirection.addActionListener(e ->
		{
			filter.setReversed(!filter.isReversed());
			updateSortDirection();
			plugin.onFilterChanged();
		});
		sortBox.add(sortDirection);

		bar.add(sortBox, BorderLayout.EAST);
		return bar;
	}

	private void updateSortDirection()
	{
		sortDirection.setText(filter.isReversed() ? "↑" : "↓");
		sortDirection.setToolTipText(filter.isReversed() ? "Reversed order" : "Default order");
	}

	private JPanel buildFilterPanel()
	{
		filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.Y_AXIS));
		filterPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		filterPanel.setBorder(new EmptyBorder(6, 6, 6, 6));
		filterPanel.setAlignmentX(LEFT_ALIGNMENT);
		filterPanel.setVisible(false);

		// Tier range
		JPanel tiers = new JPanel(new GridLayout(2, 2, 4, 4));
		tiers.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		JComboBox<Integer> minTier = new JComboBox<>(TIERS);
		JComboBox<Integer> maxTier = new JComboBox<>(TIERS);
		minTier.setSelectedItem(filter.getMinTier());
		maxTier.setSelectedItem(filter.getMaxTier());
		minTier.setFocusable(false);
		maxTier.setFocusable(false);
		minTier.addActionListener(e ->
		{
			int v = (Integer) minTier.getSelectedItem();
			filter.setMinTier(v);
			if (filter.getMaxTier() < v)
			{
				maxTier.setSelectedItem(v);
			}
			plugin.onFilterChanged();
		});
		maxTier.addActionListener(e ->
		{
			int v = (Integer) maxTier.getSelectedItem();
			filter.setMaxTier(v);
			if (filter.getMinTier() > v)
			{
				minTier.setSelectedItem(v);
			}
			plugin.onFilterChanged();
		});
		tiers.add(label("Min tier"));
		tiers.add(label("Max tier"));
		tiers.add(minTier);
		tiers.add(maxTier);
		addFilterRow(tiers);

		// Region
		filterPanel.add(Box.createVerticalStrut(6));
		JComboBox<Object> region = new JComboBox<>();
		region.addItem(ALL_REGIONS);
		for (StarRegion r : StarRegion.values())
		{
			region.addItem(r);
		}
		region.setSelectedItem(filter.getRegion() == null ? ALL_REGIONS : filter.getRegion());
		region.setFocusable(false);
		region.addActionListener(e ->
		{
			Object sel = region.getSelectedItem();
			filter.setRegion(sel instanceof StarRegion ? (StarRegion) sel : null);
			plugin.onFilterChanged();
		});
		addFilterRow(label("Region"));
		addFilterRow(region);

		// Star types
		filterPanel.add(Box.createVerticalStrut(6));
		addFilterRow(label("Show star types"));
		JPanel types = new JPanel(new GridLayout(0, 1, 0, 0));
		types.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		for (StarType type : StarType.values())
		{
			JCheckBox box = new JCheckBox(type.getDisplayName(), filter.getEnabledTypes().contains(type));
			box.setBackground(ColorScheme.DARKER_GRAY_COLOR);
			box.setFocusable(false);
			box.addActionListener(e ->
			{
				if (box.isSelected())
				{
					filter.getEnabledTypes().add(type);
				}
				else
				{
					filter.getEnabledTypes().remove(type);
				}
				plugin.onFilterChanged();
			});
			types.add(box);
		}
		addFilterRow(types);
		return filterPanel;
	}

	private void addFilterRow(javax.swing.JComponent c)
	{
		c.setAlignmentX(LEFT_ALIGNMENT);
		c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
		filterPanel.add(c);
	}

	// ---------------------------------------------------------------- list

	/** Rebuild the list from the plugin's current data. Must run on the EDT. */
	void rebuild()
	{
		long now = System.currentTimeMillis();
		List<ShootingStar> visible = plugin.getFilteredStars();
		ShootingStar selected = plugin.getSelectedStar();

		listPanel.removeAll();
		rows.clear();

		if (visible.isEmpty())
		{
			JLabel empty = new JLabel(plugin.getStars().isEmpty()
				? (plugin.getLastError() != null ? plugin.getLastError() : "Loading stars...")
				: "No stars match your filters.");
			empty.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
			empty.setBorder(new EmptyBorder(10, 2, 0, 0));
			empty.setAlignmentX(LEFT_ALIGNMENT);
			listPanel.add(empty);
		}

		for (ShootingStar star : visible)
		{
			boolean isSelected = selected != null && selected.getWorld() == star.getWorld();
			StarRow row = new StarRow(star, isSelected);
			row.updateTime(now);
			rows.add(row);
			listPanel.add(row);
			listPanel.add(Box.createVerticalStrut(4));
		}

		updateStatus(now, visible.size());
		listPanel.revalidate();
		listPanel.repaint();
	}

	/** Re-colour rows after the selection changes, without rebuilding the list. Must run on the EDT. */
	void updateSelection()
	{
		ShootingStar selected = plugin.getSelectedStar();
		for (StarRow row : rows)
		{
			row.setSelected(selected != null && selected.getWorld() == row.star.getWorld());
		}
	}

	private void tick()
	{
		long now = System.currentTimeMillis();
		for (StarRow row : rows)
		{
			row.updateTime(now);
		}
		updateStatus(now, rows.size());
	}

	private void updateStatus(long now, int shown)
	{
		int total = plugin.getStars().size();
		long updated = plugin.getLastUpdated();
		String text = shown + " of " + total + " stars";
		if (updated > 0)
		{
			text += " · updated " + TimeFormat.ago(now - updated);
		}
		if (plugin.getLastError() != null && total > 0)
		{
			text += " · " + plugin.getLastError();
		}
		statusLabel.setText(text);
	}

	// ---------------------------------------------------------------- helpers

	private static JLabel label(String text)
	{
		JLabel l = new JLabel(text);
		l.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		l.setFont(FontManager.getRunescapeSmallFont());
		return l;
	}

	private static JButton smallButton(String text)
	{
		JButton b = new JButton(text);
		styleButton(b);
		return b;
	}

	private static void styleButton(JButton b)
	{
		b.setFocusable(false);
		b.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		b.setForeground(Color.WHITE);
		b.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
	}

	/**
	 * One star in the list: tier badge, location / world line, and time left.
	 * Left-click selects, right-click opens a menu.
	 */
	private class StarRow extends JPanel
	{
		private final ShootingStar star;
		private final JLabel timeLabel = new JLabel();
		private Color baseBg;

		StarRow(ShootingStar star, boolean selected)
		{
			this.star = star;
			this.baseBg = selected ? SELECTED_BG : ColorScheme.DARKER_GRAY_COLOR;

			setLayout(new BorderLayout(6, 0));
			setBackground(baseBg);
			setAlignmentX(LEFT_ALIGNMENT);
			setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 3, 0, 0, StarIcons.tierColor(star.getTier())),
				new EmptyBorder(5, 6, 5, 6)));
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

			JLabel tier = new JLabel("T" + star.getTier(), SwingConstants.CENTER);
			tier.setFont(FontManager.getRunescapeBoldFont());
			tier.setForeground(StarIcons.tierColor(star.getTier()));
			tier.setPreferredSize(new Dimension(22, 0));
			add(tier, BorderLayout.WEST);

			JPanel text = new JPanel(new GridLayout(2, 1));
			text.setOpaque(false);
			JLabel name = new JLabel(star.getLocationName());
			name.setForeground(Color.WHITE);
			name.setFont(FontManager.getRunescapeSmallFont());
			JLabel sub = new JLabel(subtitle());
			sub.setForeground(plugin.isOnWorld(star.getWorld()) ? Color.GREEN : ColorScheme.LIGHT_GRAY_COLOR);
			sub.setFont(FontManager.getRunescapeSmallFont());
			text.add(name);
			text.add(sub);
			add(text, BorderLayout.CENTER);

			timeLabel.setFont(FontManager.getRunescapeSmallFont());
			timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
			add(timeLabel, BorderLayout.EAST);

			setToolTipText("<html><b>" + escape(star.getLocationName()) + "</b><br>"
				+ escape(star.getRegionName()) + "<br>World " + star.getWorld() + " · Tier " + star.getTier()
				+ (star.getCaller() != null ? "<br>Called by " + escape(star.getCaller()) : "")
				+ "<br><i>Click to select · Double-click to hop · Right-click for more</i></html>");

			setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));

			MouseAdapter mouse = new MouseAdapter()
			{
				@Override
				public void mousePressed(MouseEvent e)
				{
					if (e.isPopupTrigger())
					{
						showMenu(e);
					}
				}

				@Override
				public void mouseReleased(MouseEvent e)
				{
					if (e.isPopupTrigger())
					{
						showMenu(e);
					}
					else if (e.getButton() == MouseEvent.BUTTON1 && contains(e.getPoint()))
					{
						if (e.getClickCount() >= 2)
						{
							// The first click of the double-click already toggled selection; make sure it's selected.
							plugin.select(star);
							plugin.hopTo(star.getWorld());
						}
						else
						{
							plugin.toggleSelection(star);
						}
					}
				}

				@Override
				public void mouseEntered(MouseEvent e)
				{
					setBackground(ColorScheme.DARKER_GRAY_HOVER_COLOR);
				}

				@Override
				public void mouseExited(MouseEvent e)
				{
					setBackground(baseBg);
				}
			};
			addMouseListener(mouse);
		}

		void setSelected(boolean selected)
		{
			baseBg = selected ? SELECTED_BG : ColorScheme.DARKER_GRAY_COLOR;
			setBackground(getMousePosition() != null ? ColorScheme.DARKER_GRAY_HOVER_COLOR : baseBg);
		}

		private String subtitle()
		{
			StringBuilder sb = new StringBuilder("W").append(star.getWorld());
			if (star.getLocation() != null)
			{
				sb.append(" · ").append(star.getRegionName());
			}
			if (star.getStaticTypes().contains(StarType.FREE_TO_PLAY))
			{
				sb.append(" · F2P");
			}
			return sb.toString();
		}

		void updateTime(long now)
		{
			long remaining = star.getMillisRemaining(now);
			timeLabel.setText(TimeFormat.remaining(remaining));
			timeLabel.setForeground(remaining <= 0 ? Color.RED
				: remaining < 10 * 60_000 ? Color.ORANGE : ColorScheme.LIGHT_GRAY_COLOR);
		}

		private void showMenu(MouseEvent e)
		{
			JPopupMenu menu = new JPopupMenu();
			ShootingStar selected = plugin.getSelectedStar();
			boolean isSelected = selected != null && selected.getWorld() == star.getWorld();

			JMenuItem select = new JMenuItem(isSelected ? "Deselect" : "Select");
			select.addActionListener(a -> plugin.toggleSelection(star));
			menu.add(select);

			JMenuItem hop = new JMenuItem("Hop to world " + star.getWorld());
			hop.setEnabled(!plugin.isOnWorld(star.getWorld()));
			hop.addActionListener(a -> plugin.hopTo(star.getWorld()));
			menu.add(hop);

			JMenuItem copy = new JMenuItem("Copy star info");
			copy.addActionListener(a -> Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
				new StringSelection("W" + star.getWorld() + " T" + star.getTier() + " " + star.getLocationName()), null));
			menu.add(copy);

			menu.show(e.getComponent(), e.getX(), e.getY());
		}
	}

	private static String escape(String s)
	{
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}
