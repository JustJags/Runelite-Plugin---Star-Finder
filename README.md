# Star Finder

A RuneLite plugin that shows active Old School RuneScape shooting stars from the
[07.gg Shooting Star Tracker](https://07.gg/trackers/shooting-star) right inside the client.

## Features

- **Sidebar list.** Every active star with its tier, world, location, region and a live "ends in" countdown, refreshed every 15 seconds by default (configurable).
- **Filter and sort like 07.gg.** Min and max tier, region, the same "Show star types" toggles as 07.gg (Wilderness, PvP, High total, Members, F2P, Deadman, Depleted, Uncategorized), plus a search box for location, region or world number. Sort by Ends, Tier, World, Recently called, Location or Region, and reverse the order with the arrow button. Your filters are saved between sessions.
- **Selected-star info box.** Click a star to select it. An info box shows the tier, world, location, region, time left and suggested teleports. Hold **Alt** and drag it to move it anywhere. Click the star again, or right-click the box and choose "Clear", to deselect.
- **World map icons.** Tier-coloured star icons on the world map. Hover one for its details. The selected star gets a ringed icon that sticks to the edge of the map when it's off-screen; click that edge icon to jump the map to the star.
- **Right-click a star** in the list to hop to its world (this uses the same method as RuneLite's built-in World Hopper) or to copy `W### T# Location` to the clipboard.

## Notes

- The data comes from `https://old.07.gg/shooting-stars/api/calls`, which is the same feed the 07.gg page uses. Your client makes these requests directly, so 07.gg can see your IP address.
- Sometimes 07.gg reports a landing site it hasn't mapped yet (for example "Custodia Mountains mine"). These stars still appear in the list under their reported name, but they get no world map icon, just like on the website.
- This tracks normal worlds only. 07.gg's Leagues tab is not included.


## License

BSD 2-Clause (from the RuneLite example-plugin template).
