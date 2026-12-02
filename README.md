# Rắn Săn Mồi 2.5D (Modern Snake — Pure Java)

Một mini game **Rắn săn mồi 2.5D hiện đại** viết hoàn toàn bằng **Java thuần (không dùng thư viện ngoài)**, tối ưu cho giải trí nhẹ nhàng trên máy tính với chuyển động nội suy mượt 60 FPS, hiệu ứng nổi khối 2.5D, âm thanh tự tổng hợp và 5 bản đồ địa hình mang cơ chế riêng.

---

## Tính năng nổi bật

- **Đồ họa 2.5D hiện đại & chuyển động mượt 60 FPS:** Thân rắn tròn bóng có đổ bóng nền, thuôn dần về đuôi, mắt hướng theo mồi và nội suy liên tục giữa các bước đi (không giật cục từng ô).
- **Chống nuốt phím khi cua gấp:** Hàng đợi 2 bước di chuyển (`InputBuffer`) kết hợp chặn quay đầu 180° giúp thao tác đổi hướng nhanh cực mượt.
- **5 bản đồ địa hình khác nhau:** Mỗi bản đồ có bảng màu, bố cục khối 3D và tối đa 1 cơ chế trực quan riêng.
- **3 mức tốc độ chơi:** *Thư giãn*, *Tiêu chuẩn*, *Thử thách* — tốc độ tăng nhẹ theo số mồi ăn được.
- **Mồi vàng thưởng giới hạn thời gian:** Xuất hiện sau mỗi 5 mồi thường (tồn tại 7 giây, kèm vòng đếm ngược) với thưởng `+30` điểm.
- **Âm thanh tổng hợp bằng Java (`javax.sound.sampled`):** Không cần file nhạc ngoài, hỗ trợ bật/tắt tiếng nhanh và tự bỏ qua êm ái nếu máy không có thiết bị âm thanh.
- **Lưu kỷ lục riêng từng bản đồ:** Tự động lưu tại `~/.modern-snake-25d/highscores.properties` (không làm bẩn thư mục mã nguồn).

---

## 5 Bản đồ & Cơ chế địa hình

| # | Tên bản đồ | Cơ chế địa hình | Mô tả nhanh |
|---|---|---|---|
| 1 | **Đồng Cỏ Cổ Điển** | Xuyên biên tự do | Không vật cản, đi xuyên qua mép bản đồ để chơi thư giãn thuần túy. |
| 2 | **Mê Cung Đá Cổ** | Biên kín & cột đá 3D | Các khối đá cổ đối xứng tạo hành lang mở, đòi hỏi căn góc cua chính xác. |
| 3 | **Đảo Băng Tuyết** | Ô băng tăng tốc (`+45%`) | Lướt qua dải băng phát sáng để tăng tốc kèm vệt hạt băng. |
| 4 | **Sa Mạc Hổ Phách** | Cát lún làm chậm (`-35%`) | Vùng cát lún giúp giảm nhịp độ để luồn lách chính xác ở góc hẹp. |
| 5 | **Đền Cổng Không Gian** | Cổng dịch chuyển nối đôi | Đi vào một cổng năng lượng để xuất hiện tức thì tại cổng còn lại theo cùng hướng di chuyển. |

---

## Hướng dẫn nút bấm

### Trong lúc chơi

| Phím / Thao tác | Chức năng |
|---|---|
| `W` / `A` / `S` / `D` | Di chuyển Lên / Trái / Xuống / Phải |
| `↑` / `←` / `↓` / `→` | Di chuyển Lên / Trái / Xuống / Phải (phím mũi tên) |
| `Space` hoặc `P` | Tạm dừng / Tiếp tục |
| `R` | Chơi lại ngay bản đồ hiện tại |
| `Enter` | Tiếp tục (khi tạm dừng) hoặc Chơi lại (khi kết thúc) |
| `M` | Bật / Tắt âm thanh |
| `Esc` | Quay lại Menu chọn bản đồ |
| Chuột | Bấm nút **Âm thanh** / **Tạm dừng** trên thanh HUD hoặc các nút trong hộp thoại |

### Tại Menu chọn bản đồ

| Phím / Thao tác | Chức năng |
|---|---|
| `A` / `D` / `W` / `S` hoặc phím mũi tên | Di chuyển chọn bản đồ |
| `1` / `2` / `3` | Chọn nhanh tốc độ (*Thư giãn* / *Tiêu chuẩn* / *Thử thách*) |
| `Enter` hoặc `Space` | Bắt đầu chơi bản đồ đang chọn |
| Chuột | Click chọn bản đồ/tốc độ, double-click thẻ bản đồ hoặc bấm **CHƠI NGAY** |

---

## Yêu cầu & Cách chạy

### Yêu cầu
- **Java JDK 17 trở lên** (đã kiểm thử đầy đủ trên **JDK 24**).
- Không cần cài đặt Maven, Gradle hay thư viện bên ngoài.

### Chạy game nhanh bằng script

- **Windows:**
  ```bat
  scripts\run.bat
  ```
- **macOS / Linux:**
  ```bash
  chmod +x scripts/run.sh scripts/test.sh
  ./scripts/run.sh
  ```

### Chạy bộ kiểm thử (Unit Tests)

- **Windows:**
  ```bat
  scripts\test.bat
  ```
- **macOS / Linux:**
  ```bash
  ./scripts/test.sh
  ```

### Biên dịch & chạy thủ công bằng `javac` / `java`

```bash
mkdir -p out/main
javac -encoding UTF-8 -d out/main $(find src -name "*.java")
java -cp out/main com.snake25d.Main
```

---

## Cấu trúc dự án

```text
minigame-snake-superpower/
├── README.md                              # Mô tả dự án và hướng dẫn nút bấm
├── .gitignore                             # Loại trừ thư mục build & file tạm
├── docs/
│   └── superpowers/
│       ├── specs/                         # Tài liệu thiết kế game
│       └── plans/                         # Kế hoạch triển khai theo từng task
├── scripts/
│   ├── run.bat / run.sh                   # Script biên dịch & chạy game
│   └── test.bat / test.sh                 # Script biên dịch & chạy unit test
├── src/
│   └── com/snake25d/
│       ├── Main.java                      # Điểm khởi chạy ứng dụng Swing
│       ├── model/                         # Direction, GridPoint, TileType, SpeedPreset, Food, Snake, GameStatus
│       ├── map/                           # GameMap, PortalPair, MapTheme, MapRegistry (5 bản đồ)
│       ├── engine/                        # GameEngine, InputBuffer, GameEvent, Particle, ParticleSystem
│       ├── storage/                       # HighScoreStore (lưu kỷ lục từng map)
│       ├── audio/                         # SoundEffect, SoundEngine (âm thanh PCM tự tổng hợp)
│       ├── render/                        # RenderMetrics, UiLayoutCapture, Terrain/Snake/Food/Overlay/GameRenderer
│       └── ui/                            # GameFrame, GamePanel
└── test/
    └── com/snake25d/
        ├── TestRunner.java                # Trình chạy test thuần Java không phụ thuộc thư viện
        ├── model/CoreModelTest.java
        ├── map/MapMechanicsTest.java
        ├── engine/GameEngineTest.java
        ├── storage/HighScoreStoreTest.java
        ├── audio/SoundEngineTest.java
        ├── render/RenderSmokeTest.java
        └── ui/GamePanelWiringTest.java
```
