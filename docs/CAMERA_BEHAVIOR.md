# CAMERA_BEHAVIOR.md

# X-Aesthetic Camera View — UI Behavior & Wiring Spec

Tài liệu này mô tả chi tiết behavior cho **Camera View** của X-Aesthetic.  
Mục tiêu của tài liệu là làm rõ:

- Mỗi khu vực trên camera screen có những button/icon nào.
- Người dùng tap / long press / chọn option thì điều gì xảy ra.
- Popup/picker/tray hiện ở đâu.
- State nào cần lưu trong Camera UI.
- Phần nào là MVP, phần nào là future capability-aware.

Tài liệu này dùng cho giai đoạn:

```text
Thiết kế giao diện trước
→ Sau đó wire behavior
→ Sau đó mới nối backend/camera capability/API thật
```

---

## 1. Tổng quan bố cục Camera View

Camera View được chia thành các lớp và vị trí chính:

```text
┌────────────────────────────────────┐
│ Top Quick Bar                       │
│ Flash | 3:4 | Grid | AI Coach       │
├────────────────────────────────────┤
│ Camera Preview / Viewfinder         │
│ Overlay Layer:                      │
│ - Grid                              │
│ - Focus ring                        │
│ - AI hint                           │
│ - Future: subject guide             │
├────────────────────────────────────┤
│ Lens Selector + Function Tray       │
│ 1x | 2 | 3           [Functions]     │
├────────────────────────────────────┤
│ Bottom Capture Layout               │
│ Gallery | Capture | Switch Camera   │
├────────────────────────────────────┤
│ Mode Carousel                       │
│ AUTO | PROFESSIONAL                 │
└────────────────────────────────────┘
```

---

## 2. Nguyên tắc chung

| Nguyên tắc | Mô tả |
|---|---|
| Camera luôn dark UI | Camera screen luôn dùng `Camera Native Dark UI`, không đổi theo Light/Dark Mode của app. |
| Preview là trung tâm | Không để popup/card che quá nhiều phần ảnh. |
| Top bar là thao tác nhanh | Top bar chỉ chứa chức năng dùng thường xuyên. |
| Tray là thao tác mở rộng | Các chức năng phụ hoặc cần chọn nhiều option nằm trong expandable tray. |
| Behavior phải đồng bộ | Ví dụ bật Grid ở top bar thì trạng thái Grid trong tray cũng phải cập nhật. |
| Không fake feature | Nếu backend/camera capability chưa có, UI phải là placeholder/disabled hoặc chỉ lưu state rõ ràng. |
| Không có Video | App chỉ hỗ trợ chụp ảnh. Không có Video mode. |
| AI dùng được ở mọi mode | AUTO và PROFESSIONAL đều có thể bật AI Coach. |

---

## 3. State model đề xuất

Nên có một `CameraUiState` hoặc ViewModel state tương đương.

```kotlin
data class CameraUiState(
    val selectedMode: CameraMode = CameraMode.Auto,
    val selectedRatio: CameraRatio = CameraRatio.Ratio3x4,
    val flashMode: FlashMode = FlashMode.Off,
    val gridMode: GridMode = GridMode.Off,
    val aiCoachEnabled: Boolean = false,
    val selectedZoom: ZoomOption = ZoomOption.OneX,
    val availableZoomOptions: List<ZoomOption> = listOf(
        ZoomOption.OneX,
        ZoomOption.TwoX,
        ZoomOption.ThreeX
    ),
    val timer: CaptureTimer = CaptureTimer.Off,
    val isFunctionTrayExpanded: Boolean = false,
    val isRatioPickerOpen: Boolean = false,
    val isGridSelectorOpen: Boolean = false,
    val isTimerPickerOpen: Boolean = false,
    val isAiGuideSettingsOpen: Boolean = false,
    val isCameraSettingsOpen: Boolean = false,
    val isCountingDown: Boolean = false,
    val countdownRemainingSeconds: Int? = null,
    val isCapturing: Boolean = false,
    val lastCapturedPhotoPath: String? = null
)
```

Enum đề xuất:

```kotlin
enum class CameraMode { Auto, Professional }
enum class CameraRatio { Ratio1x1, Ratio3x4, Ratio9x16, Full }
enum class FlashMode { Off, Auto, On, Unavailable }
enum class GridMode { Off, RuleOfThirds, Center, GoldenRatio, Diagonal }
enum class ZoomOption { OneX, TwoX, ThreeX }
enum class CaptureTimer { Off, ThreeSeconds, FiveSeconds, TenSeconds }
```

---

# 4. Top Quick Bar

## 4.1 Vị trí

Top Quick Bar nằm ở phía trên cùng của Camera View.

```text
Flash     3:4     Grid     AI Coach
```

| Thuộc tính | Mô tả |
|---|---|
| Theme | Camera Native Dark UI |
| Nền | Transparent hoặc dark translucent nhẹ |
| Icon/text | Trắng; active dùng blue/aqua hoặc yellow tùy loại |
| Tap target | Ít nhất 48dp |
| Vai trò | Thao tác nhanh, không chứa chức năng phức tạp |

---

## 4.2 Flash button

| State | Gợi ý icon | Gợi ý label |
|---|---|---|
| Off | `flash_off` | Off |
| Auto | `flash_auto` | Auto |
| On | `flash_on` | On |
| Unavailable | `flash_off` disabled | N/A |

### Behavior

| Hành động | Kết quả |
|---|---|
| Tap Flash | Cycle `Off → Auto → On → Off`. |
| Nếu Flash = `Unavailable` | Không cycle, hiển thị disabled. |
| Nếu đổi front/back camera | Kiểm tra lại flash capability; nếu không hỗ trợ thì set `Unavailable`. |
| Nếu đang mở tray | Tap Flash vẫn đổi state, tray không nhất thiết phải đóng. |
| Khi chụp | Dùng state Flash hiện tại nếu CameraX/backend đã wire. |

### MVP

- UI cycle state trước.
- Nếu CameraX flash chưa wire xong, state vẫn đổi nhưng cần ghi rõ limitation.
- Không dùng Motion Photo hoặc color/filter ở top bar.

---

## 4.3 Ratio button: `3:4`

Top bar hiển thị ratio hiện tại:

```text
3:4
```

Các option:

| Ratio | Label |
|---|---|
| `Ratio1x1` | `1:1` |
| `Ratio3x4` | `3:4` |
| `Ratio9x16` | `9:16` |
| `Full` | `Full` |

### Behavior

| Hành động | Kết quả |
|---|---|
| Tap ratio trên top bar | Mở `Ratio Picker`. |
| Chọn ratio trong picker | Cập nhật `selectedRatio`, đóng picker. |
| Tap ngoài picker | Đóng picker, không đổi ratio. |
| Nếu đang mở tray | Có thể đóng tray trước khi mở picker để tránh chồng UI. |
| Khi capture | Future: output ảnh nên crop theo ratio đã chọn. |

### Ratio Picker hiển thị ở đâu?

Ưu tiên:

```text
Floating dark popup ngay dưới Top Quick Bar
```

Hoặc nếu không đủ không gian:

```text
Bottom sheet nhỏ phía dưới viewfinder
```

### MVP

- Hiển thị ratio picker.
- Đổi UI state.
- Chưa bắt buộc crop output ảnh vật lý ngay ở bước UI.

---

## 4.4 Grid button

### Behavior đã chốt

| Hành động | Kết quả |
|---|---|
| Tap Grid | Bật/tắt grid nhanh. |
| Long press Grid | Mở `Grid Selector`. |
| Nếu Grid đang Off và tap | Bật grid gần nhất; mặc định là `RuleOfThirds`. |
| Nếu Grid đang On và tap | Tắt grid, set `GridMode.Off`. |
| Nếu chọn grid type trong selector | Set `gridMode` tương ứng và đóng selector. |

### Grid Selector options

```text
Off
Rule of Thirds
Center
Golden Ratio
Diagonal
```

### Grid Selector hiển thị ở đâu?

Ưu tiên:

```text
Floating dark popup gần Top Quick Bar hoặc gần nút Grid
```

Nếu UI khó xử lý:

```text
Bottom sheet nhỏ trong CameraDarkTheme
```

### Đồng bộ với tray

| Nguồn thao tác | Kết quả |
|---|---|
| Top bar Grid tap | Update `gridMode`. |
| Top bar Grid long press | Mở `Grid Selector`. |
| Tray Grid | Mở cùng `Grid Selector`. |
| Settings > Grid type | Update cùng `gridMode`. |

### MVP

- Tap Grid: `Off ↔ RuleOfThirds`.
- Long press hoặc Tray Grid: mở selector nếu đã implement.
- Nếu chưa implement selector ngay, để TODO item partial `[~]`.

---

## 4.5 AI Coach button

| State | Gợi ý UI |
|---|---|
| Off | AI icon bình thường |
| On | AI icon active blue/aqua |
| Paused | AI icon mờ |
| Error | AI icon warning nhỏ |

### Behavior đã chốt

| Hành động | Kết quả |
|---|---|
| Tap AI Coach | Bật/tắt AI hint. |
| Nếu bật | Hiển thị AI hint placeholder hoặc AI hint thật khi có backend. |
| Nếu tắt | Ẩn toàn bộ AI hint trên preview. |
| Nếu đang ở PROFESSIONAL | AI vẫn bật được. |
| Nếu đang mở tray | Tap vẫn toggle, không bắt buộc đóng tray. |

### AI hint hiển thị ở đâu?

Ưu tiên:

```text
Không dùng pill trên preview — chỉ đổi màu icon AI Coach ở top quick bar.
```

### MVP

- Toggle `aiCoachEnabled`.
- **Không** hiển thị text pill trên preview; active state qua màu icon top bar.
- Chưa gọi API/AI thật.

---

# 5. Viewfinder & Overlay Layer

## 5.1 Camera Preview

| Thành phần | Behavior |
|---|---|
| Camera preview | Hiển thị live CameraX preview. |
| Tap preview | Future/MVP nếu có: focus tại điểm tap. |
| Pinch zoom | Future: đổi zoom ratio, đồng bộ lens selector. |
| Overlay | Grid / AI hint / focus ring nằm trên preview. |

---

## 5.2 Grid Overlay

### Khi nào hiển thị?

| Điều kiện | Hiển thị |
|---|---|
| `gridMode = Off` | Không |
| `gridMode = RuleOfThirds` | Hiện lưới 3x3 |
| `gridMode = Center` | Hiện đường ngang/dọc ở giữa |
| `gridMode = GoldenRatio` | Hiện golden ratio guide |
| `gridMode = Diagonal` | Hiện diagonal guide |

### Style

| Thuộc tính | Giá trị gợi ý |
|---|---|
| Màu line | Trắng mờ hoặc aqua mờ |
| Độ dày | 1dp |
| Opacity | 35–55% |
| Vị trí | Chỉ trong vùng viewfinder |
| Clickable | Không |

### Behavior

- Grid overlay không nhận click.
- Chỉ được điều khiển qua Top bar Grid, Tray Grid, hoặc Camera Settings.

---

## 5.3 AI Hint Overlay

### Khi nào hiển thị?

| Điều kiện | Hiển thị |
|---|---|
| `aiCoachEnabled = false` | Không |
| `aiCoachEnabled = true` | Có |
| Camera đang capture | Có thể ẩn tạm |
| Countdown | Có thể ẩn hoặc giữ, tùy UI |
| Review screen | Không thuộc camera overlay |

### Nội dung MVP

Không hiển thị text pill trên viewfinder. Chỉ dùng **màu icon AI Coach** ở top bar để báo trạng thái bật.

### Nội dung future

```text
Thử đặt chủ thể gần đường lưới bên trái.
```

### Quy tắc future

| Rule | Mô tả |
|---|---|
| Tối đa 1 hint | Không hiện nhiều gợi ý cùng lúc |
| Ngắn | Một câu |
| Có cooldown | Không đổi liên tục |
| Có confidence threshold | Chỉ hiện khi đủ chắc |

---

## 5.4 Focus Ring

| Hành động | Kết quả |
|---|---|
| Tap trên preview | Hiện focus ring tại điểm tap. |
| Nếu CameraX focus point supported | Gọi focus/metering point. |
| Sau 1–2 giây | Focus ring fade out. |
| Nếu tap nơi khác | Focus ring chuyển sang vị trí mới. |

MVP có thể để sau nếu chưa nằm trong phase hiện tại.

---

# 6. Lens Selector

## 6.1 Vị trí

Lens selector và function tray **dùng chung một row** (`CameraLensFunctionRow`), phía trên bottom capture layout.

**Collapsed:**

```text
        1x     2     3              [2×2]
```

- Lens pill căn giữa
- Nút function (2×2 grid) căn phải

**Expanded:** lens pill tạm ẩn; tray chiếm row, expand từ phải → trái (xem §7).

## 6.2 Options mặc định

| Option | Ý nghĩa |
|---|---|
| `1x` | Zoom/lens mặc định |
| `2` | Digital zoom 2x |
| `3` | Digital zoom 3x hoặc tele nếu support |

## 6.3 Behavior đã chốt

| Hành động | Kết quả |
|---|---|
| Tap `1x` | Set selected zoom = 1x. |
| Tap `2` | Set selected zoom = 2x. |
| Tap `3` | Set selected zoom = 3x. |
| Nếu zoom chưa wire CameraX | Chỉ update UI state, ghi limitation. |
| Nếu CameraX zoom available | Gọi zoom ratio tương ứng. |
| Nếu device không support | Future: disable/ẩn option không hợp lệ. |

## 6.4 Capability-aware future

| Capability | UI |
|---|---|
| Có ultra-wide | Hiển thị `0.5x` hoặc `0.6x`. |
| Có tele optical 3x | Map option `3x` sang camera/lens phù hợp nếu có thể. |
| Không support 3x | Disable hoặc ẩn `3x`. |
| Chỉ có một camera | Có thể ẩn lens selector. |

---

# 7. Expandable Function Tray

## 7.1 Vị trí & layout

**Cùng row với lens selector** (`CameraLensFunctionRow`). Không mở tray ở row riêng phía trên.

**Collapsed:** chỉ hiện nút 2×2 grid bên phải (lens pill ở giữa).

**Expanded:**

```text
Settings | Flash | Timer | Ratio | Grid | AI Guide | [X]
```

- Tray pill overlay lên vùng lens row
- Lens selector **ẩn** khi tray mở
- Animation expand **phải → trái**
- Nút **Close (`X`)** ở mép phải của tray pill

## 7.2 Behavior tổng quát

| Hành động | Kết quả |
|---|---|
| Tap Function button (2×2) | Mở tray; ẩn lens; tray expand phải → trái. |
| Tap Close (`X`) | Đóng tray; hiện lại lens pill. |
| Tap ngoài tray | Đóng tray. |
| Bấm capture khi tray đang mở | Đóng tray và tiếp tục capture. |
| Đổi mode | Đóng tray. |
| Mở picker từ tray | Khuyến nghị đóng tray để tránh chồng UI. |

---

## 7.3 Tray item: Settings

| Hành động | Kết quả |
|---|---|
| Tap Settings | Mở Camera Settings popup. |
| Tap outside popup | Đóng popup. |
| Chọn setting | Cập nhật Camera UI state. |

### Settings chứa gì?

MVP:

```text
- Horizon toggle
- Grid type
- AI Coach intensity
```

Future:

```text
- Save original photo
- Resolution
- Capability info
- Professional controls settings
```

### Horizon đã chốt

Horizon nằm trong Tray Settings.

| Hành động | Kết quả |
|---|---|
| Settings > Horizon toggle on | Hiện horizon overlay nếu đã support. |
| Settings > Horizon toggle off | Ẩn horizon overlay. |
| Nếu chưa có sensor | Toggle có thể disabled hoặc placeholder. |

---

## 7.4 Tray item: Flash

Đồng bộ hoàn toàn với Flash trên top bar.

| Hành động | Kết quả |
|---|---|
| Tap Flash trong tray | Cycle `Off → Auto → On → Off`. |
| State đổi | Top bar Flash cập nhật. |
| Nếu unavailable | Disabled. |

---

## 7.5 Tray item: Timer

Options:

```text
Off
3s
5s
10s
```

| Hành động | Kết quả |
|---|---|
| Tap Timer | Mở Timer Picker. |
| Chọn Off | `timer = Off`, đóng picker. |
| Chọn 3s | `timer = ThreeSeconds`, đóng picker. |
| Chọn 5s | `timer = FiveSeconds`, đóng picker. |
| Chọn 10s | `timer = TenSeconds`, đóng picker. |

Timer Picker nên hiện dạng floating dark popup gần tray hoặc bottom sheet nhỏ.

---

## 7.6 Tray item: Ratio

Giống Ratio top bar.

| Hành động | Kết quả |
|---|---|
| Tap Ratio | Mở Ratio Picker. |
| Chọn ratio | Cập nhật `selectedRatio`, top bar text đổi theo. |

---

## 7.7 Tray item: Grid

Tray Grid **mở Grid Type Picker**, không chỉ toggle.

| Hành động | Kết quả |
|---|---|
| Tap Grid trong tray | Mở Grid Selector. |
| Chọn Off | Tắt grid. |
| Chọn Rule of Thirds | Hiện lưới 3x3. |
| Chọn Center | Hiện center guide. |
| Chọn Golden Ratio | Hiện golden ratio guide. |
| Chọn Diagonal | Hiện diagonal guide. |

Đồng bộ với top bar:

- Nếu chọn grid type khác `Off`, top bar Grid active.
- Nếu chọn `Off`, top bar Grid inactive.
- Tap top bar Grid sau đó vẫn bật/tắt nhanh.

---

## 7.8 Tray item: AI Guide

Tray AI Guide **mở AI Guide Settings**, không chỉ toggle.

| Hành động | Kết quả |
|---|---|
| Tap AI Guide trong tray | Mở AI Guide Settings. |
| Chọn Off | Tắt AI Coach. |
| Chọn Light | Bật AI Coach mức nhẹ. |
| Chọn Standard | Bật AI Coach mức thường. |
| Chọn Learning | Future: học theo kỹ năng. |

MVP option:

```text
Off
On
```

Future:

```text
Off
Light
Standard
Learning
```

Đồng bộ với top bar:

- Top bar AI Coach tap: bật/tắt nhanh.
- Tray AI Guide: mở settings chi tiết.
- Nếu chọn Off trong settings, top bar AI inactive.
- Nếu chọn Light/Standard/Learning, top bar AI active.

---

## 7.9 Tray item: Close

| Hành động | Kết quả |
|---|---|
| Tap Close | Đóng tray. |
| Không thay đổi state khác | Có |

---

# 8. Bottom Capture Layout

## 8.1 Vị trí

Phía dưới camera screen.

```text
Gallery thumbnail     Capture button     Switch Camera
```

Giữ tinh thần native camera app hiện tại.

---

## 8.2 Gallery Thumbnail

### Behavior đã chốt

Mở ảnh gần nhất hoặc gallery.

| Trạng thái | UI |
|---|---|
| Có ảnh gần nhất | Hiển thị thumbnail ảnh gần nhất. |
| Chưa có ảnh | Placeholder dark circle/square. |
| Gallery chưa implement | Tap mở review ảnh gần nhất nếu có, nếu không disabled. |

| Hành động | Kết quả |
|---|---|
| Tap thumbnail | Mở gallery nếu có. |
| Nếu gallery chưa có | Mở ảnh gần nhất trong review screen. |
| Nếu không có ảnh | Không làm gì hoặc hiện hint nhẹ. |
| Sau khi chụp | Thumbnail cập nhật ảnh mới. |

---

## 8.3 Capture Button

### Behavior đã chốt

Nếu timer on thì countdown.

| State | UI |
|---|---|
| Ready | Nút chụp trắng lớn. |
| Timer active | Hiển thị số đếm lớn. |
| Capturing | Disable hoặc loading nhẹ. |
| Saving | Disable tạm thời. |
| Error | Hiển thị snackbar/toast ngắn. |

### Interaction

| Điều kiện | Tap Capture làm gì |
|---|---|
| `timer = Off` | Chụp ngay. |
| `timer = 3s/5s/10s` | Bắt đầu countdown. |
| Đang countdown | Tap Capture lần nữa để cancel countdown. |
| Đang capture/saving | Ignore tap. |
| Tray đang mở | Đóng tray và capture/countdown. |
| Picker đang mở | Đóng picker và capture/countdown. |

### Countdown

| Behavior | Mô tả |
|---|---|
| Hiển thị | Số đếm lớn ở giữa viewfinder hoặc gần capture button. |
| Disable controls | Nên disable các control khác trong lúc countdown. |
| Cancel | Tap capture lần nữa hoặc nút X nếu có. |
| Kết thúc countdown | Gọi capture. |

Timer giữ nguyên sau khi chụp, giống camera app thông thường.

---

## 8.4 Switch Camera Button

| Hành động | Kết quả |
|---|---|
| Tap switch camera | Đổi front/back camera. |
| Sau khi đổi | Rebind CameraX. |
| Flash | Recompute flash capability. |
| Lens selector | Recompute zoom/lens options future. |
| AI Coach | Giữ state nếu được. |
| Grid | Giữ state. |
| Ratio | Giữ state. |

MVP:

- Nếu chưa support switch camera, icon có thể disabled.
- Nếu support, phải giữ capture flow không crash.

---

# 9. Mode Carousel

## 9.1 Vị trí

Nằm dưới hoặc gần bottom capture layout.

```text
AUTO     PROFESSIONAL
```

Không có:

```text
VIDEO
MOTION PHOTO
FILTER / COLOR MIXING
```

## 9.2 Mode options

| Mode | Mô tả |
|---|---|
| AUTO | Chụp ảnh tự động, ít control, phù hợp người mới. |
| PROFESSIONAL | Chế độ chuyên nghiệp, dành cho control nâng cao sau này. |

Future:

```text
NIGHT
PORTRAIT
```

## 9.3 Behavior đã chốt

| Hành động | Kết quả |
|---|---|
| Tap AUTO | `selectedMode = Auto`. |
| Tap PROFESSIONAL | `selectedMode = Professional`. |
| Đổi mode | Đóng tray/picker đang mở. |
| Chụp ảnh | Lưu selected mode vào `CaptureMetadata`. |
| AI Coach | Vẫn dùng được ở mọi mode. |

## 9.4 PROFESSIONAL mode MVP

MVP chưa cần hiện ISO/WB/Shutter.

| Thành phần | Behavior |
|---|---|
| PROFESSIONAL selected | Chỉ đổi selected state. |
| Pro controls | Future. |
| AI Coach trong Professional | Có thể bật, nhưng chỉ hiện hint placeholder hoặc basic. |

---

# 10. Popup / Picker Summary

## 10.1 Ratio Picker

Mở từ:

- Top bar Ratio
- Tray Ratio

Options:

```text
1:1
3:4
9:16
Full
```

Behavior:

- Chọn option → update `selectedRatio`.
- Đóng picker.
- Update top bar label.

---

## 10.2 Grid Selector

Mở từ:

- Long press Top bar Grid
- Tray Grid
- Settings > Grid type

Options:

```text
Off
Rule of Thirds
Center
Golden Ratio
Diagonal
```

Behavior:

- Chọn option → update `gridMode`.
- Đóng selector.
- Overlay cập nhật ngay.

---

## 10.3 Timer Picker

Mở từ:

- Tray Timer

Options:

```text
Off
3s
5s
10s
```

Behavior:

- Chọn option → update `timer`.
- Đóng picker.
- Capture button dùng timer này ở lần chụp tiếp theo.

---

## 10.4 AI Guide Settings

Mở từ:

- Tray AI Guide

Options MVP:

```text
Off
On
```

Options future:

```text
Off
Light
Standard
Learning
```

Behavior:

- Off → `aiCoachEnabled = false`.
- On/Light/Standard/Learning → `aiCoachEnabled = true`.
- Top bar AI Coach active nếu AI không Off.

---

## 10.5 Camera Settings Popup

Mở từ:

- Tray Settings

Options MVP:

```text
Horizon: On/Off
Grid type
AI Coach intensity
```

Behavior:

- Horizon On/Off → update horizon overlay state.
- Grid type → mở/update grid mode.
- AI intensity → update AI Guide state.

---

# 11. Behavior khi nhiều popup/tray cùng lúc

Để tránh UI chồng chéo:

| Action mới | Behavior |
|---|---|
| Mở Ratio Picker | Đóng Grid Selector, Timer Picker, AI Guide Settings. |
| Mở Grid Selector | Đóng Ratio Picker, Timer Picker, AI Guide Settings. |
| Mở Timer Picker | Đóng Ratio Picker, Grid Selector, AI Guide Settings. |
| Mở AI Guide Settings | Đóng Ratio Picker, Grid Selector, Timer Picker. |
| Mở Camera Settings | Khuyến nghị đóng tray. |
| Tap outside | Đóng popup/picker đang mở. |
| Capture | Đóng tất cả popup/tray rồi capture/countdown. |
| Đổi mode | Đóng tất cả popup/tray. |

---

# 12. MVP vs Future

## 12.1 MVP cần wire behavior sau khi UI xong

| Nhóm | MVP behavior |
|---|---|
| Flash | Cycle Off/Auto/On ở UI state; wire CameraX nếu khả thi. |
| Ratio | Mở picker, update state. |
| Grid | Tap on/off; long press/tray mở selector. |
| AI Coach | Top bar toggle; tray mở settings đơn giản. |
| Lens selector | Chọn 1x/2/3; wire CameraX zoom nếu khả thi. |
| Tray | Expand/collapse, mở picker/settings. |
| Timer | Picker + countdown + capture. |
| Capture | Chụp ảnh, lưu temp, review. |
| Gallery thumbnail | Mở ảnh gần nhất/review hoặc gallery nếu có. |
| Mode carousel | AUTO/PROFESSIONAL state. |

## 12.2 Future

| Nhóm | Future |
|---|---|
| Capability-aware lens | Ultra-wide, optical tele, hide unsupported options. |
| Horizon sensor | Sensor thật, indicator xoay theo góc nghiêng. |
| Professional controls | ISO, WB, shutter, focus, EV, histogram. |
| AI Guide real-time | Gợi ý thật dựa trên frame/camera context. |
| Physical crop output | Ảnh output đúng selected ratio. |
| Gallery thật | Local gallery + metadata. |
| Camera settings đầy đủ | Resolution, storage, capability info. |
| Night/Portrait mode | Thêm mode khi có implementation thật. |

---

# 13. Checklist wiring sau khi giao diện xong

Sau khi UI shell hoàn thiện, wire behavior theo thứ tự:

```text
1. Central CameraUiState / ViewModel
2. Top bar state:
   - Flash
   - Ratio
   - Grid
   - AI Coach
3. Popup/picker state:
   - Ratio Picker
   - Grid Selector
   - Timer Picker
   - AI Guide Settings
4. Tray expand/collapse
5. Grid overlay render theo GridMode
6. Lens selector state
7. Timer countdown
8. Capture button tích hợp timer
9. Gallery thumbnail update sau capture
10. Mode carousel state
11. CameraX zoom/flash nếu khả thi
12. Settings popup + Horizon placeholder
```

---

# 14. Ghi chú cho coding agent

Khi implement:

- Không hardcode màu lung tung trong từng screen.
- Dùng token từ `docs/DESIGN.md`.
- Camera UI luôn dark.
- Non-camera screens dùng Ocean Light/Dark.
- Không thêm Video, Motion Photo, hoặc color/filter mixing.
- Các chức năng chưa có backend thật phải được đặt tên rõ là placeholder/state-only.
- Sau mỗi task phải update `TODO.md`.
