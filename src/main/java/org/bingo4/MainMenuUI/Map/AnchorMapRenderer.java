package org.bingo4.MainMenuUI.Map;

import org.bingo4.Bingo4;
import org.bingo4.Teams.Team;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapCursor;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import org.jetbrains.annotations.NotNull;

/** Renders global objectives and the owning team's AnchorPoints on an AnchorBox map. */
public final class AnchorMapRenderer extends MapRenderer {

    private final Bingo4 plugin = Bingo4.getInstance();
    private final Team team;

    public AnchorMapRenderer(Team team) {
        this.team = team;
    }

    @Override
    public void render(@NotNull MapView map, @NotNull MapCanvas canvas, @NotNull Player player) {
        if (map.getWorld() == null || !map.getWorld().equals(player.getWorld())) return;

        clearCursors(canvas);

        if (plugin.getSettingsUI() != null
                && plugin.getSettingsUI().getSettings() != null
                && plugin.getSettingsUI().getSettings().getTimeline() != null) {
            MapItems globalItems = plugin.getSettingsUI().getSettings().getTimeline().getMapItems();
            if (globalItems != null) {
                renderMapItems(map, canvas, globalItems);
            }
        }

        if (team != null && team.getTeamAnchors() != null) {
            renderMapItems(map, canvas, team.getTeamAnchors().getMapItems());
        }
    }

    /**
     * Marker locations are always stored in overworld coordinates. Their original World is
     * deliberately ignored because this MapView physically belongs to AnchorWorld.
     */
    private void renderMapItems(MapView map, MapCanvas canvas, MapItems mapItems) {
        int blocksPerPixel = switch (map.getScale()) {
            case CLOSEST -> 1;
            case CLOSE -> 2;
            case NORMAL -> 4;
            case FAR -> 8;
            case FARTHEST -> 16;
        };
        int centerX = map.getCenterX();
        int centerZ = map.getCenterZ();

        for (MapItem marker : mapItems.getMapItems()) {
            Location location = marker.getLocation();
            int cursorX = (int) Math.round((location.getX() - centerX) * 2.0 / blocksPerPixel);
            int cursorY = (int) Math.round((location.getZ() - centerZ) * 2.0 / blocksPerPixel);

            if (cursorX < -128 || cursorX > 127 || cursorY < -128 || cursorY > 127) continue;

            canvas.getCursors().addCursor(new MapCursor(
                    (byte) cursorX,
                    (byte) cursorY,
                    (byte) 0,
                    marker.getCursorType(),
                    true
            ));
        }
    }

    private void clearCursors(MapCanvas canvas) {
        while (canvas.getCursors().size() > 0) {
            canvas.getCursors().removeCursor(canvas.getCursors().getCursor(0));
        }
    }
}
