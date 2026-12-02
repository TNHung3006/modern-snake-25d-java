# Design Document: Modern 2.5D Java Snake Mini-Game

**Date:** 2026-12-02
**Status:** Approved
**Scope:** Project (Pure Java Desktop 2.5D Game + Full OOP Structure + Tests + GitHub README)

---

## 1. Intent & Why

The user wants a desktop Snake mini-game to play for **casual relaxation during spare time** ("giải trí lúc rảnh rỗi") and also wants it built as a **complete, well-structured Java project ready to push to GitHub** (including a clear `README.md` describing the game and keyboard controls).

Unlike basic grid-snapping Snake clones that feel stiff and outdated, this version prioritizes:
- **Fluid, modern 2.5D feel:** Smooth interpolated snake movement and extruded 2.5D visuals with depth, shadows, and lighting.
- **Replayable variety without complexity:** Multiple themed maps where each map introduces at most one easy-to-read terrain mechanic, plus a classic open map for stress-free play.
- **Zero-friction setup:** Pure Java using only the standard library on the user's installed **JDK 24**, so anyone cloning the GitHub repository can compile and play immediately without installing Maven, Gradle, or external SDKs.

---

## 2. Goals, Non-Goals, and Anti-Goals

### Goals
- **Responsive keyboard controls:** Support both `WASD` and `Arrow Keys` with a 2-step input buffer so rapid direction changes feel snappy and never get dropped.
- **Modern 2.5D visuals & smooth motion:** 60 FPS Java2D rendering with continuous interpolation between logic ticks, organic rounded/tapered snake rendering, extruded 3D-style terrain blocks, directional lighting, soft shadows, and subtle particle effects.
- **5 themed maps with distinct terrain mechanics (Direction B):** 1 classic open wrap-around map + 4 themed maps with distinct obstacles and one intuitive terrain effect each.
- **Complete casual game loop:** Map selector with visual previews and personal best scores, 3 speed presets, pause/resume, timed golden bonus food, procedural sound effects with mute toggle, and persistent per-map high scores.
- **Clean GitHub-ready Java project:** Modular package layout under `src/`, zero-dependency unit tests under `test/`, 1-command run/test scripts under `scripts/`, `.gitignore`, and a clear Vietnamese `README.md`.

### Non-Goals
- Web/browser runtime (explicitly pivoted away from single-file HTML to pure Java Desktop).
- True free-camera 3D engine (no JavaFX 3D, LWJGL, or OpenGL dependencies).
- Online multiplayer, cloud leaderboards, or user accounts.
- External binary assets (no external `.png`, `.wav`, or `.mp3` files required).
- External build tools or third-party JAR dependencies (no Maven, Gradle, or JUnit JARs required).

### Anti-Goals (Failure Conditions)
- Stiff, choppy cell-by-cell snake jumps instead of continuous smooth motion.
- Flat, unshaded retro 2D squares with no 2.5D depth or modern polish.
- Unfair gameplay bugs: food spawning inside walls/portals, snake spawning into an obstacle, visual lines tearing across the board during wrap-around/teleport, or dying when stepping onto a vacating tail cell.
- Cluttered or cryptic terrain rules that force players to study instructions before enjoying a map.
- Requiring extra toolchain installs (Maven/Gradle/JavaFX) just to build or run on a JDK 24 machine.

---

## 3. Constraints

- **Platform & Runtime:** Pure Java standard library targeting **JDK 24** (compatible with Java 17+ standard APIs: `javax.swing`, `java.awt`, `javax.sound.sampled`, `java.nio.file`, `java.util`). Verified JDK 24 is installed at `C:\Program Files\Java\jdk-24`; Maven and Gradle are not installed on PATH.
- **Zero external dependencies:** Must compile and run with `javac` and `java` directly, including the unit test suite.
- **Graceful audio fallback:** Sound synthesis via `javax.sound.sampled` must fail silently if no audio device is available or audio is muted, never crashing or blocking the game loop.
- **Clean Git working tree during play:** High scores persist in a user-local file (`~/.modern-snake-25d/highscores.properties`, configurable/injectable for tests) so playing the game does not dirty the Git repository.
- **Keyboard focus reliability:** Swing input bindings must remain responsive regardless of mouse clicks on HUD/menu buttons (no lost keyboard focus after clicking Mute or Pause).

---

## 4. Approaches Considered

| Approach | Summary | Tradeoffs | Verdict |
|---|---|---|---|
| **1. Pure Java Desktop (Swing / Java2D 2.5D)** | 100% Java on JDK 24; Swing window + 60 FPS `Graphics2D` 2.5D renderer with motion interpolation, extruded terrain, procedural audio, pure-Java tests, and run scripts. | Desktop window instead of browser; 2.5D depth rather than rotatable 3D camera. Zero external dependencies, 100% Java repo on GitHub, runs immediately on JDK 24. | **Picked by user** |
| **2. Java `HttpServer` Backend + Modular Web Frontend** | JDK `HttpServer` serves map config & JSON score API; browser frontend handles modular HTML/CSS/JS 3D rendering. | Keeps browser play and easier true 3D, but gameplay and rendering logic are JavaScript rather than pure Java. | Not picked |
| **3. JavaFX 3D Desktop** | 100% Java using JavaFX `MeshView` and 3D cameras. | Requires Maven/Gradle and JavaFX SDK downloads not present on machine; heavier setup for GitHub cloners. | Not picked |

---

## 5. Product & Gameplay Design

Items marked **[User Decided]** reflect explicit user choices. Items marked **[Our Call]** were filled in per the user's request to complete missing details and should be reviewed during design approval.

### 5.1 Controls
- **Move Up / Down / Left / Right:** `W / S / A / D` or `↑ / ↓ / ← / →` **[User Decided]**.
- **2-Step Input Buffer & Reversal Guard:** Up to 2 queued direction inputs per tick; direct 180° reversals relative to the last queued direction are ignored so rapid turns (e.g., Right → Down → Left) execute smoothly across consecutive ticks without accidental self-collision **[Our Call]**.
- **Pause / Resume:** `Space` or `P` **[Our Call]**.
- **Quick Restart (on Pause or Game Over):** `R` or `Enter` **[Our Call]**.
- **Return to Map Menu:** `Esc` **[Our Call]**.
- **Mute / Unmute Sound:** `M` **[Our Call]**.
- **Mouse Support:** Clicking map cards, speed buttons, "Chơi ngay", Pause, and Mute buttons in UI overlays **[Our Call]**.

### 5.2 Core Loop, Speed Presets & Scoring
- **Speed Presets [Our Call]:**
  - **Thư giãn (Relaxed):** Base `5.5` cells/sec, caps at `8.0` cells/sec.
  - **Tiêu chuẩn (Standard):** Base `7.5` cells/sec, caps at `11.0` cells/sec.
  - **Thử thách (Challenge):** Base `10.0` cells/sec, caps at `14.5` cells/sec.
  - Gradual speed ramp: `+0.15` cells/sec for every 2 regular foods eaten, up to the preset cap.
- **Food & Scoring [Our Call]:**
  - **Regular Food:** Always 1 on the board (unless the board is completely full). Spawns on any walkable tile not occupied by the snake, solid walls, or portal tiles. Grants `+10` points and `+1` length.
  - **Bonus Golden Food:** Spawns after every 5 regular foods eaten on a separate valid tile and remains for `7.0` seconds (displayed with a shrinking golden ring timer). Grants `+30` points, `+1` length, and a celebratory particle burst.
  - **High Scores:** Saved per map (`mapId -> highestScore`, across speeds). Beating the current record updates the HUD live and shows a "Kỷ lục mới!" badge on the end overlay.
- **Collision & Win Rules [Our Call]:**
  - Stepping onto the tile currently occupied by the snake's tail tip is **legal** when the snake is not growing on that tick (tail moves out simultaneously).
  - Hitting a solid obstacle, solid border, or non-vacating body segment triggers **Game Over**.
  - If no empty walkable tiles remain for regular food (board mastered), triggers **Victory** ("Chiến thắng!") instead of looping infinitely.

### 5.3 The 5 Themed Maps (Direction B)
All maps use a unified **22 columns × 16 rows** logical grid **[Our Call]** so controls, proportions, and visual clarity remain consistent across every map. Each map starts the snake at length 3 with at least 5 clear walkable tiles ahead of its initial heading.

1. **Đồng Cỏ Cổ Điển (Classic Meadow)** — *Mechanic: Open Wrap-Around Borders (Xuyên biên).* **[Our Call]**
   - Lush emerald 2.5D meadow with no internal walls. Crossing one edge smoothly wraps to the opposite edge. Designed for stress-free classic play.
2. **Mê Cung Đá Cổ (Ancient Stone Ruins)** — *Mechanic: Solid 3D Stone Pillars & Corridors (Biên kín + Tường đá).* **[Our Call]**
   - Solid outer boundary with symmetric extruded stone wall formations and wide pathways (no 1-tile dead-end traps). Focuses on spatial routing and clean cornering.
3. **Đảo Băng Tuyết (Frost Glacier)** — *Mechanic: Ice Boost Zones (Vùng băng tăng tốc).* **[Our Call]**
   - Solid boundary, glacial rock formations, and glowing translucent ice zones. While the snake's head is on an ice tile, effective tick speed increases by **+45%** with frosty shimmer particles.
4. **Sa Mạc Hổ Phách (Amber Desert)** — *Mechanic: Quicksand Slow Zones (Vùng cát làm chậm).* **[Our Call]**
   - Solid boundary, sandstone monoliths, and textured amber sand patches. While the snake's head is on a sand tile, effective tick speed decreases by **-35%**, changing rhythm and enabling tight tactical turns.
5. **Đền Cổng Không Gian (Arcane Portal Temple)** — *Mechanic: Paired Teleport Portals (Cổng dịch chuyển).* **[Our Call]**
   - Solid boundary, temple divider blocks, and **1 pair of linked glowing portals** (Portal A ↔ Portal B), each surrounded by 4 open orthogonal tiles. Entering Portal A places the head on Portal B on that tick (suppressing immediate re-trigger on Portal B) and continues traveling in the same direction on the next tick.

### 5.4 Modern 2.5D Visuals & Smooth Motion
- **Fixed-Timestep Logic + 60 FPS Interpolation [Our Call]:**
  - Simulation advances in discrete grid ticks driven by an accumulator (`dt` scaled by base speed × terrain speed multiplier).
  - Renderer runs at ~60 FPS (`javax.swing.Timer` or high-res `nanoTime` loop with `SwingUtilities`/repaint) and computes `alpha = clamp(accumulator / tickDuration, 0, 1)`.
  - Each snake segment interpolates smoothly between its `previousGridPoint` and `currentGridPoint` using `alpha`.
- **Discontinuity-Safe Rendering [Our Call]:**
  - When two adjacent segments are separated by more than 1 grid cell (due to Classic wrap-around or Portal teleport), the renderer **does not** draw a connecting bridge across the board; it caps/tapers cleanly at the exit/entry edge so transitions look seamless.
- **2.5D Depth Presentation [Our Call]:**
  - Elevated board slab on a modern dark slate backdrop with subtle drop shadow and beveled edge.
  - Floor tiles rendered with soft checkerboard depth shading and distinct surface treatments for Ice (glossy cyan sheen), Sand (warm rippled amber), and Portals (animated rotating energy rings).
  - Solid obstacles extruded vertically (top face, lit highlight edge, darker front wall face, soft directional shadow cast onto neighboring floor).
  - Snake rendered as an organic glossy 3D-shaded body (ambient floor shadow, shaded body tube/spheres with specular highlight along the spine, slightly tapered tail, sculpted head with directional eyes and subtle tongue animation near food).
  - Lightweight particle bursts on food eat, bonus eat, ice boost trail, portal warp, and collision.
- **UI Language & Screens [Our Call]:**
  - Interface labels in clean **Vietnamese** (matching user language and README):
    1. **Menu Screen:** Title, 5 interactive map cards (mini terrain thumbnail, map name, 1-line mechanic badge, best score), speed selector pills, compact control hints, and "Chơi ngay" button.
    2. **Gameplay Screen:** Top translucent HUD bar (Map name, Score, High Score, active Terrain status pill, Mute & Pause buttons) above the 2.5D playfield.
    3. **Pause & Game Over / Victory Overlays:** Frosted semi-transparent modal over the board with final score, high-score indicator, and `Chơi lại (R/Enter)` / `Chọn Map (Esc)` buttons.

### 5.5 Procedural Audio
- Generated in pure Java using `javax.sound.sampled` (`SourceDataLine` / `Clip` from synthesized PCM waveforms) **[Our Call]**:
  - Soft pop/chime when eating regular food.
  - Rising arpeggio chime when eating bonus golden food.
  - Subtle whoosh on portal teleport.
  - Gentle muted thud/descending tone on game over.
  - Toggleable at any time via `M` or HUD button; silent no-op fallback if audio hardware is unavailable.

---

## 6. Project Structure & Deliverables

Full structured pure-Java project **[User Decided structure + README; exact package layout Our Call]**:

```text
minigame-snake-superpower/
├── README.md                                 # Mô tả game, 5 map, yêu cầu JDK, cách chạy/test, bảng nút bấm
├── .gitignore                                # Bỏ qua out/, *.class, IDE files
├── docs/
│   └── superpowers/specs/                    # Tài liệu thiết kế
├── scripts/
│   ├── run.bat                               # Compile & run game (Windows)
│   ├── run.sh                                # Compile & run game (macOS/Linux)
│   ├── test.bat                              # Compile & run unit tests (Windows)
│   └── test.sh                               # Compile & run unit tests (macOS/Linux)
├── src/
│   └── com/snake25d/
│       ├── Main.java                         # Application entry point
│       ├── model/                            # Direction, GridPoint, TileType, SpeedPreset, Food, Snake, GameStatus, GameSnapshot
│       ├── map/                              # GameMap, PortalPair, MapTheme, MapRegistry (5 maps)
│       ├── engine/                           # GameEngine (pure logic), InputBuffer, Particle, ParticleSystem
│       ├── render/                           # GameRenderer, TerrainRenderer, SnakeRenderer, FoodRenderer, OverlayRenderer
│       ├── audio/                            # SoundEffect, SoundEngine
│       ├── storage/                          # HighScoreStore
│       └── ui/                               # GameFrame, GamePanel, MenuOverlayState
└── test/
    └── com/snake25d/
        ├── TestRunner.java                   # Zero-dependency pure Java test runner
        ├── engine/GameEngineTest.java        # Core movement, input buffer, collisions, food, win condition
        ├── map/MapMechanicsTest.java         # All 5 maps: playability invariants, wrap-around, ice, sand, portals
        └── storage/HighScoreStoreTest.java   # Persistence read/write/update tests
```

### GitHub `README.md` Requirements
Must include **[User Decided description & controls; layout Our Call]**:
- Game overview and feature highlights (2.5D smooth movement, 5 themed maps, procedural audio, zero-dependency Java).
- Summary table of the 5 maps and their unique terrain mechanics.
- Complete **keyboard controls table** (`WASD`, Arrow keys, `Space`/`P`, `R`/`Enter`, `Esc`, `M`).
- Requirements (JDK 17+ / verified on JDK 24) and step-by-step run & test commands (both via `scripts/run.bat` / `scripts/run.sh` and direct `javac`/`java` commands).
- Project folder structure overview.

---

## 7. Left to the Builder

The following details are intentionally left to the implementation plan and builder, provided they stay within the goals and constraints above:
- Exact RGB hex color palettes for each of the 5 map themes and snake skins.
- Exact window pixel dimensions (target ~1024×768 logical canvas with crisp HiDPI scaling) and cross-platform Java font selection.
- Exact obstacle, ice, sand, and portal tile coordinates on each 22×16 map, subject to invariants verified by automated tests:
  - Snake starting position has >= 5 clear tiles ahead.
  - All 4 orthogonal neighbors of every portal tile are walkable non-portal tiles.
  - Every walkable tile on a map is reachable from the snake's starting position (BFS connectivity check in unit tests).
- Exact PCM synthesis waveforms, frequencies, and envelope curves for sound effects.
- Internal helper class splits within the listed packages (keeping each class focused and readable).
