package com.snake25d.map;

import com.snake25d.TestRunner;
import com.snake25d.model.Direction;
import com.snake25d.model.GridPoint;
import com.snake25d.model.TileType;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;

public final class MapMechanicsTest {
    private MapMechanicsTest() {
    }

    public static void runAll() {
        TestRunner.test("testRegistryContainsFiveMapsWithUnifiedGrid", MapMechanicsTest::testRegistryContainsFiveMapsWithUnifiedGrid);
        TestRunner.test("testEveryMapSatisfiesPlayabilityInvariants", MapMechanicsTest::testEveryMapSatisfiesPlayabilityInvariants);
        TestRunner.test("testTerrainSpeedMultipliersAndFlags", MapMechanicsTest::testTerrainSpeedMultipliersAndFlags);
    }

    private static void testRegistryContainsFiveMapsWithUnifiedGrid() {
        List<GameMap> maps = MapRegistry.allMaps();
        TestRunner.assertEquals(5, maps.size(), "must have 5 maps");

        List<String> expectedIds = List.of(
                "classic_meadow",
                "ancient_ruins",
                "frost_glacier",
                "amber_desert",
                "portal_temple"
        );
        for (int i = 0; i < expectedIds.size(); i++) {
            GameMap map = maps.get(i);
            TestRunner.assertEquals(expectedIds.get(i), map.id(), "map id at index " + i);
            TestRunner.assertEquals(GameMap.GRID_WIDTH, map.width(), "map width for " + map.id());
            TestRunner.assertEquals(GameMap.GRID_HEIGHT, map.height(), "map height for " + map.id());
            TestRunner.assertEquals(map, MapRegistry.byId(map.id()), "byId lookup for " + map.id());
            TestRunner.assertNotNull(map.theme(), "theme present for " + map.id());
        }
        TestRunner.assertEquals("classic_meadow", MapRegistry.defaultMap().id(), "defaultMap");
    }

    private static void testEveryMapSatisfiesPlayabilityInvariants() {
        for (GameMap map : MapRegistry.allMaps()) {
            List<GridPoint> spawn = map.spawnSegments();
            TestRunner.assertEquals(3, spawn.size(), "spawn length 3 for " + map.id());
            for (GridPoint p : spawn) {
                TestRunner.assertEquals(TileType.FLOOR, map.tileAt(p), "spawn tile must be FLOOR in " + map.id());
            }

            GridPoint cursor = spawn.get(0);
            for (int step = 1; step <= 5; step++) {
                cursor = cursor.translate(map.spawnDirection());
                if (map.wrapAround()) {
                    cursor = new GridPoint(
                            Math.floorMod(cursor.x(), map.width()),
                            Math.floorMod(cursor.y(), map.height())
                    );
                }
                TestRunner.assertTrue(map.isInside(cursor), "runway step " + step + " inside " + map.id());
                TestRunner.assertTrue(map.isWalkable(cursor), "runway step " + step + " walkable in " + map.id());
            }

            for (PortalPair pair : map.portals()) {
                for (GridPoint portal : List.of(pair.portalA(), pair.portalB())) {
                    TestRunner.assertEquals(TileType.PORTAL, map.tileAt(portal), "portal tile type in " + map.id());
                    for (Direction d : Direction.values()) {
                        GridPoint neighbor = portal.translate(d);
                        TestRunner.assertTrue(map.isInside(neighbor), "portal neighbor inside " + map.id());
                        TestRunner.assertTrue(map.isWalkable(neighbor), "portal neighbor walkable in " + map.id());
                        TestRunner.assertTrue(map.tileAt(neighbor) != TileType.PORTAL,
                                "portal neighbor must not be portal in " + map.id());
                    }
                }
            }

            // BFS reachability of 100% walkable tiles from spawn head
            Set<GridPoint> walkable = new HashSet<>(map.allWalkableTiles());
            Set<GridPoint> visited = new HashSet<>();
            Queue<GridPoint> queue = new ArrayDeque<>();
            GridPoint start = spawn.get(0);
            visited.add(start);
            queue.add(start);

            while (!queue.isEmpty()) {
                GridPoint current = queue.poll();
                for (Direction d : Direction.values()) {
                    GridPoint next = current.translate(d);
                    if (map.wrapAround()) {
                        next = new GridPoint(
                                Math.floorMod(next.x(), map.width()),
                                Math.floorMod(next.y(), map.height())
                        );
                    }
                    if (map.isInside(next) && map.isWalkable(next) && visited.add(next)) {
                        queue.add(next);
                    }
                }
                Optional<GridPoint> portalDest = map.findPortalDestination(current);
                if (portalDest.isPresent() && visited.add(portalDest.get())) {
                    queue.add(portalDest.get());
                }
            }

            TestRunner.assertEquals(walkable.size(), visited.size(),
                    "all walkable tiles reachable in " + map.id());
        }
    }

    private static void testTerrainSpeedMultipliersAndFlags() {
        GameMap classic = MapRegistry.byId("classic_meadow");
        TestRunner.assertTrue(classic.wrapAround(), "classic wrapAround");

        GameMap ruins = MapRegistry.byId("ancient_ruins");
        TestRunner.assertFalse(ruins.wrapAround(), "ruins closed border");

        GameMap frost = MapRegistry.byId("frost_glacier");
        TestRunner.assertFalse(frost.wrapAround(), "frost closed border");
        GridPoint iceTile = frost.allWalkableTiles().stream()
                .filter(p -> frost.tileAt(p) == TileType.ICE)
                .findFirst()
                .orElse(null);
        TestRunner.assertNotNull(iceTile, "frost must contain ICE tiles");
        TestRunner.assertNear(1.45, frost.speedMultiplierAt(iceTile), 1e-6, "ICE multiplier 1.45");

        GameMap desert = MapRegistry.byId("amber_desert");
        TestRunner.assertFalse(desert.wrapAround(), "desert closed border");
        GridPoint sandTile = desert.allWalkableTiles().stream()
                .filter(p -> desert.tileAt(p) == TileType.SAND)
                .findFirst()
                .orElse(null);
        TestRunner.assertNotNull(sandTile, "desert must contain SAND tiles");
        TestRunner.assertNear(0.65, desert.speedMultiplierAt(sandTile), 1e-6, "SAND multiplier 0.65");

        GameMap portalMap = MapRegistry.byId("portal_temple");
        TestRunner.assertFalse(portalMap.wrapAround(), "portalMap closed border");
        TestRunner.assertEquals(1, portalMap.portals().size(), "portalMap has 1 portal pair");
        PortalPair pair = portalMap.portals().get(0);
        TestRunner.assertEquals(Optional.of(pair.portalB()), portalMap.findPortalDestination(pair.portalA()), "A -> B");
        TestRunner.assertEquals(Optional.of(pair.portalA()), portalMap.findPortalDestination(pair.portalB()), "B -> A");
    }
}
