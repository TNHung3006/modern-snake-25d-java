package com.snake25d.map;

import com.snake25d.model.Direction;
import com.snake25d.model.GridPoint;
import com.snake25d.model.TileType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class GameMap {
    public static final int GRID_WIDTH = 22;
    public static final int GRID_HEIGHT = 16;

    public static final double ICE_SPEED_MULTIPLIER = 1.45;
    public static final double SAND_SPEED_MULTIPLIER = 0.65;

    private final String id;
    private final String name;
    private final String mechanicLabel;
    private final String description;
    private final int width;
    private final int height;
    private final boolean wrapAround;
    private final MapTheme theme;
    private final TileType[][] grid;
    private final List<GridPoint> spawnSegments;
    private final Direction spawnDirection;
    private final List<PortalPair> portals;
    private final List<GridPoint> walkableTiles;

    private GameMap(
            String id,
            String name,
            String mechanicLabel,
            String description,
            int width,
            int height,
            boolean wrapAround,
            MapTheme theme,
            TileType[][] grid,
            List<GridPoint> spawnSegments,
            Direction spawnDirection,
            List<PortalPair> portals
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.mechanicLabel = Objects.requireNonNull(mechanicLabel, "mechanicLabel");
        this.description = Objects.requireNonNull(description, "description");
        this.width = width;
        this.height = height;
        this.wrapAround = wrapAround;
        this.theme = Objects.requireNonNull(theme, "theme");
        this.grid = grid;
        this.spawnSegments = List.copyOf(spawnSegments);
        this.spawnDirection = Objects.requireNonNull(spawnDirection, "spawnDirection");
        this.portals = List.copyOf(portals);

        List<GridPoint> walkable = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (grid[y][x] != TileType.WALL) {
                    walkable.add(new GridPoint(x, y));
                }
            }
        }
        this.walkableTiles = Collections.unmodifiableList(walkable);
    }

    public static GameMap fromAscii(
            String id,
            String name,
            String mechanicLabel,
            String description,
            boolean wrapAround,
            MapTheme theme,
            List<GridPoint> spawnSegments,
            Direction spawnDirection,
            String[] rows
    ) {
        if (rows == null || rows.length == 0) {
            throw new IllegalArgumentException("rows must not be empty");
        }
        int height = rows.length;
        int width = rows[0].length();
        TileType[][] grid = new TileType[height][width];
        GridPoint portalA = null;
        GridPoint portalB = null;

        for (int y = 0; y < height; y++) {
            String row = rows[y];
            if (row.length() != width) {
                throw new IllegalArgumentException("Inconsistent row width at y=" + y + " in map " + id);
            }
            for (int x = 0; x < width; x++) {
                char c = row.charAt(x);
                switch (c) {
                    case '.' -> grid[y][x] = TileType.FLOOR;
                    case '#' -> grid[y][x] = TileType.WALL;
                    case 'I' -> grid[y][x] = TileType.ICE;
                    case 'S' -> grid[y][x] = TileType.SAND;
                    case 'A' -> {
                        grid[y][x] = TileType.PORTAL;
                        portalA = new GridPoint(x, y);
                    }
                    case 'B' -> {
                        grid[y][x] = TileType.PORTAL;
                        portalB = new GridPoint(x, y);
                    }
                    default -> throw new IllegalArgumentException("Unknown tile char '" + c + "' in map " + id);
                }
            }
        }

        List<PortalPair> portalPairs = new ArrayList<>();
        if (portalA != null || portalB != null) {
            if (portalA == null || portalB == null) {
                throw new IllegalArgumentException("Portal pair incomplete in map " + id);
            }
            portalPairs.add(new PortalPair(portalA, portalB));
        }

        return new GameMap(
                id, name, mechanicLabel, description,
                width, height, wrapAround, theme, grid,
                spawnSegments, spawnDirection, portalPairs
        );
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String mechanicLabel() {
        return mechanicLabel;
    }

    public String description() {
        return description;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public boolean wrapAround() {
        return wrapAround;
    }

    public MapTheme theme() {
        return theme;
    }

    public List<GridPoint> spawnSegments() {
        return spawnSegments;
    }

    public Direction spawnDirection() {
        return spawnDirection;
    }

    public List<PortalPair> portals() {
        return portals;
    }

    public boolean isInside(GridPoint point) {
        return point != null
                && point.x() >= 0 && point.x() < width
                && point.y() >= 0 && point.y() < height;
    }

    public TileType tileAt(GridPoint point) {
        if (!isInside(point)) {
            return TileType.WALL;
        }
        return grid[point.y()][point.x()];
    }

    public boolean isWalkable(GridPoint point) {
        return isInside(point) && tileAt(point) != TileType.WALL;
    }

    public double speedMultiplierAt(GridPoint point) {
        TileType tile = tileAt(point);
        if (tile == TileType.ICE) {
            return ICE_SPEED_MULTIPLIER;
        }
        if (tile == TileType.SAND) {
            return SAND_SPEED_MULTIPLIER;
        }
        return 1.0;
    }

    public Optional<GridPoint> findPortalDestination(GridPoint point) {
        for (PortalPair pair : portals) {
            Optional<GridPoint> dest = pair.destinationFor(point);
            if (dest.isPresent()) {
                return dest;
            }
        }
        return Optional.empty();
    }

    public List<GridPoint> allWalkableTiles() {
        return walkableTiles;
    }
}
