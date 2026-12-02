package com.snake25d.map;

import com.snake25d.model.Direction;
import com.snake25d.model.GridPoint;

import java.awt.Color;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MapRegistry {
    private static final List<GameMap> MAPS;
    private static final Map<String, GameMap> BY_ID;

    static {
        List<GameMap> list = List.of(
                createClassicMeadow(),
                createAncientRuins(),
                createFrostGlacier(),
                createAmberDesert(),
                createPortalTemple()
        );
        MAPS = Collections.unmodifiableList(list);
        Map<String, GameMap> lookup = new LinkedHashMap<>();
        for (GameMap map : list) {
            lookup.put(map.id(), map);
        }
        BY_ID = Collections.unmodifiableMap(lookup);
    }

    private MapRegistry() {
    }

    public static List<GameMap> allMaps() {
        return MAPS;
    }

    public static GameMap byId(String id) {
        GameMap map = BY_ID.get(id);
        if (map == null) {
            throw new IllegalArgumentException("Unknown map id: " + id);
        }
        return map;
    }

    public static GameMap defaultMap() {
        return MAPS.get(0);
    }

    private static List<GridPoint> defaultSpawn() {
        return List.of(
                new GridPoint(5, 8),
                new GridPoint(4, 8),
                new GridPoint(3, 8)
        );
    }

    private static GameMap createClassicMeadow() {
        MapTheme theme = new MapTheme(
                new Color(14, 24, 34),
                new Color(5, 11, 18),
                new Color(40, 88, 68),
                new Color(34, 86, 62),
                new Color(28, 74, 53),
                new Color(90, 128, 108),
                new Color(52, 82, 68),
                new Color(74, 222, 128),
                new Color(52, 211, 153),
                new Color(16, 185, 129),
                new Color(167, 243, 208)
        );
        String[] rows = {
                "......................",
                "......................",
                "......................",
                "......................",
                "......................",
                "......................",
                "......................",
                "......................",
                "......................",
                "......................",
                "......................",
                "......................",
                "......................",
                "......................",
                "......................",
                "......................"
        };
        return GameMap.fromAscii(
                "classic_meadow",
                "Đồng Cỏ Cổ Điển",
                "Xuyên biên tự do",
                "Không vật cản, đi xuyên qua mép bản đồ để thư giãn.",
                true,
                theme,
                defaultSpawn(),
                Direction.RIGHT,
                rows
        );
    }

    private static GameMap createAncientRuins() {
        MapTheme theme = new MapTheme(
                new Color(22, 20, 28),
                new Color(10, 8, 14),
                new Color(104, 92, 80),
                new Color(62, 58, 54),
                new Color(53, 49, 46),
                new Color(158, 145, 130),
                new Color(104, 93, 82),
                new Color(245, 158, 11),
                new Color(251, 191, 36),
                new Color(217, 119, 6),
                new Color(254, 243, 199)
        );
        String[] rows = {
                "......................",
                "......................",
                "..###............###..",
                "..#................#..",
                "..#....##....##....#..",
                "......................",
                ".........#..#.........",
                "......................",
                "......................",
                ".........#..#.........",
                "......................",
                "..#....##....##....#..",
                "..#................#..",
                "..###............###..",
                "......................",
                "......................"
        };
        return GameMap.fromAscii(
                "ancient_ruins",
                "Mê Cung Đá Cổ",
                "Biên kín & cột đá 3D",
                "Hành lang đá cổ đối xứng, đòi hỏi căn góc cua chính xác.",
                false,
                theme,
                defaultSpawn(),
                Direction.RIGHT,
                rows
        );
    }

    private static GameMap createFrostGlacier() {
        MapTheme theme = new MapTheme(
                new Color(12, 23, 38),
                new Color(5, 12, 22),
                new Color(72, 134, 178),
                new Color(38, 68, 96),
                new Color(31, 58, 84),
                new Color(165, 224, 250),
                new Color(88, 154, 194),
                new Color(56, 189, 248),
                new Color(103, 232, 249),
                new Color(6, 182, 212),
                new Color(224, 247, 250)
        );
        String[] rows = {
                "......................",
                "....IIII......IIII....",
                "....IIII..##..IIII....",
                "......................",
                "..##..............##..",
                ".......IIIIIIII.......",
                ".......II....II.......",
                "......................",
                "......................",
                ".......II....II.......",
                ".......IIIIIIII.......",
                "..##..............##..",
                "......................",
                "....IIII..##..IIII....",
                "....IIII......IIII....",
                "......................"
        };
        return GameMap.fromAscii(
                "frost_glacier",
                "Đảo Băng Tuyết",
                "Ô băng tăng tốc +45%",
                "Lướt qua dải băng phát sáng để tăng tốc vượt chướng ngại.",
                false,
                theme,
                defaultSpawn(),
                Direction.RIGHT,
                rows
        );
    }

    private static GameMap createAmberDesert() {
        MapTheme theme = new MapTheme(
                new Color(30, 21, 16),
                new Color(14, 9, 6),
                new Color(166, 114, 62),
                new Color(118, 82, 48),
                new Color(104, 72, 42),
                new Color(198, 138, 82),
                new Color(138, 88, 46),
                new Color(251, 146, 60),
                new Color(74, 222, 128),
                new Color(22, 163, 74),
                new Color(187, 247, 208)
        );
        String[] rows = {
                "......................",
                "......SSSS..SSSS......",
                "...#..SSSS..SSSS..#...",
                "...#..............#...",
                "........##..##........",
                "..SSS............SSS..",
                "..SSS............SSS..",
                "......................",
                "......................",
                "..SSS............SSS..",
                "..SSS............SSS..",
                "........##..##........",
                "...#..............#...",
                "...#..SSSS..SSSS..#...",
                "......SSSS..SSSS......",
                "......................"
        };
        return GameMap.fromAscii(
                "amber_desert",
                "Sa Mạc Hổ Phách",
                "Cát lún làm chậm -35%",
                "Vùng cát lún giúp giảm nhịp độ để luồn lách góc hẹp.",
                false,
                theme,
                defaultSpawn(),
                Direction.RIGHT,
                rows
        );
    }

    private static GameMap createPortalTemple() {
        MapTheme theme = new MapTheme(
                new Color(19, 15, 34),
                new Color(8, 6, 18),
                new Color(118, 86, 178),
                new Color(48, 39, 76),
                new Color(40, 32, 66),
                new Color(146, 122, 206),
                new Color(92, 70, 146),
                new Color(192, 132, 252),
                new Color(244, 114, 182),
                new Color(219, 39, 119),
                new Color(252, 231, 243)
        );
        String[] rows = {
                "......................",
                "......................",
                "..........##..........",
                "....A.....##..........",
                "..........##..........",
                "......................",
                "....###........###....",
                "......................",
                "......................",
                "....###........###....",
                "......................",
                "..........##..........",
                "..........##.....B....",
                "..........##..........",
                "......................",
                "......................"
        };
        return GameMap.fromAscii(
                "portal_temple",
                "Đền Cổng Không Gian",
                "Cổng dịch chuyển nối đôi",
                "Đi vào một cổng năng lượng để xuất hiện tức thì ở cổng kia.",
                false,
                theme,
                defaultSpawn(),
                Direction.RIGHT,
                rows
        );
    }
}
