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
│ Flash | Horizon | Grid | Style | AI │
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
│ [PROFESSIONAL only: Pro control panel] │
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
| Không fake feature | Nếu device không hỗ trợ manual control, UI phải disabled/hidden kèm hint ngắn — không giả vờ đã wire hardware. |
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
    val captureStyle: CaptureStyle = CaptureStyle.None,
    val aiCoachEnabled: Boolean = false,
    val previewHintState: PreviewHintState = PreviewHintState.Idle,
    val previewHintText: String? = null,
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

// Preview AI Hint (Phase 8A) — ephemeral, not persisted to Room
sealed interface PreviewHintState {
    data object Idle : PreviewHintState
    data object Requesting : PreviewHintState
    data class Success(val hint: String) : PreviewHintState
    data class Error(val message: String) : PreviewHintState
}

// PROFESSIONAL mode (Phase 6) — capability-gated
data class ProCameraSettings(
    val iso: Int? = null,
    val exposureTimeNs: Long? = null,
    val whiteBalanceMode: WhiteBalanceMode? = null,
    val exposureCompensation: Float? = null,
    val focusDistance: Float? = null,
)

data class CameraCapabilities(
    val manualExposureSupported: Boolean = false,
    val isoRange: IntRange? = null,
    val exposureTimeRangeNs: LongRange? = null,
    val manualWbSupported: Boolean = false,
    val manualFocusSupported: Boolean = false,
    val exposureCompensationSupported: Boolean = false,
)
```

**Camera stack:** CameraX là stack chính; manual controls trong PROFESSIONAL dùng **Camera2Interop** (`Camera2CameraControl` + `CaptureRequestOptions`). Không dùng Camera2 thuần trong MVP.

---

# 4. Top Quick Bar

## 4.1 Vị trí

Top Quick Bar nằm ở phía trên cùng của Camera View.

```text
Flash     Horizon     Grid     Style     AI Coach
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
- Không dùng Motion Photo hoặc free-form color mixing ở top bar; curated Style selector là ngoại lệ đã wire vào capture output.

---

## 4.3 Horizon button

Top bar hiển thị icon horizon/level.

### Behavior

| Hành động | Kết quả |
|---|---|
| Tap Horizon | Toggle `horizonEnabled` On/Off. |
| Nếu đang mở tray | Không bắt buộc đóng tray. |
| Khi bật | Hiện horizon line overlay trên viewfinder. |

### MVP

- Toggle `horizonEnabled`.
- Không có menu con ở top bar.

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

## 4.5 Capture Style button

Icon Style nằm chính xác giữa Grid và AI Coach. Selector gồm:

```text
None (default), Natural, Vivid, Warm, Film, Vintage, Black & White
```

| Hành động | Kết quả |
|---|---|
| Tap Style ở top bar | Bật/tắt nhanh `None` ↔ `Natural`. |
| Long press Style ở top bar | Mở selector; style hiện tại có dấu chọn. |
| Tap Style trong tray | Mở selector. |
| Chọn style | Cập nhật `captureStyle`, render color effect trực tiếp lên live preview, đóng selector và clear Preview Hint cũ vì advice không còn cùng ngữ cảnh. |
| `None` | Palette giữ hình bản vẽ mặc định, không có badge/emoji và không có highlight xanh. Không áp preset, không gửi `targetStyle`. |
| Chụp | Crop/mirror rồi áp preset hoàn chỉnh lên JPEG trong background thread; `None` và Natural giữ màu gốc. |
| Rời viewfinder | Session mới trở về `None`. |
| Tap AI Coach | Nếu style đã chọn, gửi style đó làm `targetStyle`; nếu `None`, AI chỉ đưa advice/bố cục trung tính và không gợi ý phong cách. |

Live preview dùng cùng color matrix với captured JPEG và được GPU render trên
`PreviewView` ở chế độ `COMPATIBLE`, nên đổi style không rebind CameraX và
không xử lý từng frame trên CPU. Film hiển thị tone màu ngay trên preview; hạt
film được hoàn thiện khi xử lý JPEG. Vintage tạo tông trầm ấm; Black & White
chuyển đơn sắc.
Không có slider intensity hoặc free-form color mixing trong scope hiện tại.

---

## 4.6 AI Coach button

| State | Gợi ý UI |
|---|---|
| Idle (no hint) | AI icon bình thường |
| Requesting | AI icon active + loading nhẹ trên overlay |
| Success (hint visible) | AI icon active blue/aqua; hint text trên viewfinder |
| Error | AI icon warning nhỏ; message ngắn trên overlay |
| Cooldown / disabled | AI icon mờ; không nhận tap |

### Behavior (Preview AI Hint — Phase 8A)

| Hành động | Kết quả |
|---|---|
| Tap AI Coach | Gửi **Preview Hint request** với low-res snapshot/frame hiện tại + metadata camera và capture style hiện tại. |
| Đang request (`Requesting`) | Disable tap hoặc cooldown; hiện loading nhẹ trên overlay. |
| Thành công | Hiển thị hint **tối đa 2 câu**, bố cục đề xuất ở dòng riêng, và (ở PROFESSIONAL) bộ thông số đề xuất. Khi style là `None`, advice hoàn toàn trung tính và không đề xuất phong cách. **Không** hiển thị score. |
| Lỗi | Hiện message ngắn; user có thể thử lại sau cooldown. |
| Tap AI Coach lần nữa (khi đã có hint) | Policy: refresh hint (request mới) hoặc dismiss — chọn một behavior khi implement. |
| Rời camera / viewfinder | **Clear** toàn bộ hint state; không lưu Room. |
| Nếu đang ở PROFESSIONAL | Khi có style được chọn, AI theo policy style-aware, auto-preferred: giữ Auto khi đã phục vụ style, nhưng được đề xuất ISO + shutter, WB và/hoặc EV tinh chỉnh nhẹ nếu điều đó cải thiện ánh sáng, motion, highlight hoặc tonal intent. Khi `None`, AI chỉ đề xuất settings khi có lợi ích kỹ thuật rõ ràng và không đề xuất phong cách. User chọn **Áp dụng tất cả** hoặc **Từ chối** khi có setting. AI không đề xuất focus mode/distance. |
| Nếu đang mở tray | Tap vẫn trigger hint; tray không bắt buộc đóng. |

### Metadata gửi kèm Preview Hint

Gần giống post-capture analysis (`CaptureMetadata` / `capture_metadata`):

```text
mode, ratio, gridMode, lensZoom, flashMode,
iso, shutterSpeedNs, whiteBalance, ev, focusMode, focusDistance,
targetStyle (null khi capture style là None; ngược lại là style user đã chọn)
```

### Persistence rule (locked)

| Pipeline | Lưu Room? |
|---|---|
| Preview AI Hint | **Không** — không tạo `PhotoEvaluation`, không ghi `photo_evaluations` |
| Post-capture Analysis (Review) | **Có** — sau Save, Phase 8 pipeline |

### AI hint hiển thị ở đâu?

```text
Viewfinder overlay — card/panel mờ trên preview (advice + bố cục + Pro settings, không che shutter)
```

Icon top bar vẫn báo trạng thái active/requesting/error; **text hint** nằm trên overlay, không chỉ đổi màu icon.

### MVP (Phase 8A target)

- Tap AI Coach → request hint → overlay advice + bố cục đề xuất.
- Khi có style được chọn, advice, bố cục và lý do chỉnh thông số bám theo style; khi `None`, toàn bộ advice trung tính. Viewfinder preview render color effect tức thời, còn preset hoàn chỉnh vẫn được áp lên JPEG sau capture.
- PROFESSIONAL → trả thông số có cấu trúc khi một tinh chỉnh nhẹ mang lại lợi ích kỹ thuật hoặc phục vụ style; Apply All kiểm tra capability rồi chuyển control được đề xuất sang manual.
- Apply All đồng thời bật lưới bố cục được đề xuất; Reject chỉ clear kết quả ephemeral.
- Fake/debug provider cho dev (`FakeRemotePreviewHintDataSource`).
- Clear hint khi rời camera.
- Không score, không Room.

### Legacy MVP (superseded)

Trước Phase 8A, MVP chỉ toggle `aiCoachEnabled` và đổi màu icon — **không** gọi API. Phase 8A thay thế behavior này bằng on-demand hint request.

---

# 5. Viewfinder & Overlay Layer

## 5.1 Camera Preview

| Thành phần | Behavior |
|---|---|
| Camera preview | Hiển thị live CameraX preview trong **viewfinder frame** theo ratio đã chọn; render color effect của capture style đang chọn. |
| Tap preview | Future/MVP nếu có: focus tại điểm tap. |
| Pinch zoom | Future: đổi zoom ratio, đồng bộ lens selector. |
| Overlay | Grid / AI hint / focus ring nằm **trong frame** preview. |

### Viewfinder frame theo ratio (MVP UI)

| Ratio | Frame layout |
|---|---|
| **3:4** (default) | Full width, bắt đầu ngay dưới top quick bar; height = `width × 4/3`. |
| **9:16** | Full width, bắt đầu ngay dưới top quick bar; height = `width × 16/9`. Có thể tràn xuống dưới bottom chrome; UI overlay lên preview. |
| **1:1** | Vuông `min(width, availableHeight)`, căn giữa dọc với **bias lên trên** (`ONE_ONE_VERTICAL_BIAS = 0.35`). |
| **Full** | Edge-to-edge toàn màn hình. |

- Vùng ngoài frame: **letterbox đen solid** (`cameraColors.background`).
- Bottom chrome (lens row, shutter, mode carousel) luôn overlay; không cắt height frame theo vùng Column.
- Style preview dùng GPU color filter trên `TextureView`; không rebind camera khi đổi preset.
- Capture output crop khớp frame UI: follow-up Phase 6+ (CameraX target ratio only trong MVP).

Implementation: `ViewfinderFrameCalculator.kt`, `CameraViewfinderHost.kt`.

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
| `previewHintState = Success` | Có — text hint tối đa 2 câu |
| `previewHintState = Requesting` | Loading nhẹ (spinner/skeleton trên overlay) |
| `previewHintState = Error` | Message lỗi ngắn + optional retry |
| `previewHintState = Idle` | Không |
| User rời camera | Clear — overlay biến mất |
| Camera đang capture | Ẩn tạm hoặc giữ hint cũ (policy khi implement) |
| Countdown | Có thể ẩn tạm |
| Review screen | Không thuộc camera overlay — dùng post-capture analysis UI |

### Nội dung (Phase 8A)

```text
Tối đa 2 câu gợi ý ngắn, ví dụ:
"Ánh sáng hơi tối ở vùng chủ thể. Thử di chuyển nhẹ về phía nguồn sáng trước khi chụp."

Bên dưới advice:
- Bố cục đề xuất (một guide hợp lệ của app).
- Ở PROFESSIONAL: chip ISO / S / EV / WB và nút **Áp dụng tất cả** / **Từ chối**.
```

### Quy tắc nội dung (locked)

| Rule | Mô tả |
|---|---|
| Độ dài | **Tối đa 2 câu** — không paragraph dài |
| Bố cục | Không lặp lại tên lưới/guide trong advice; app hiển thị guide ở dòng riêng |
| Không score | Không hiển thị overall/factor scores trên viewfinder |
| Không lưu | Hint không ghi vào Room; clear khi rời camera |
| Một hint active | Chỉ một block hint tại một thời điểm |
| Cooldown | Sau request, disable tap ngắn để tránh spam API |
| Không che capture | Overlay không che shutter / lens row |
| PROFESSIONAL | Loading, error và advice card chừa chiều cao thực tế của Pro panel + 16dp; khi panel mở rộng, card tự nâng cao để không che chip hoặc action. |

### Style gợi ý

| Thuộc tính | Giá trị gợi ý |
|---|---|
| Vị trí | Cạnh trên hoặc dưới viewfinder, trong frame bounds |
| Nền | Dark translucent card |
| Text | Trắng / aqua nhạt, 13–14sp |
| Max lines | ~3–4 lines equivalent |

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

## 6.2 Options mặc định và theo capability

| Option | Ý nghĩa |
|---|---|
| `1` | Zoom/lens mặc định |
| `2` | Digital zoom 2x, hoặc lens 2x quang học nếu có |
| `3` | Digital zoom 3x, hoặc lens 3x quang học nếu có |
| `0.5` / `0.6` | Chỉ hiện khi Camera2 phát hiện ultra-wide vật lý |
| `5`, `10`, `30`, ... | Chỉ hiện khi Camera2 phát hiện lens quang học tương ứng |

## 6.3 Behavior đã chốt

| Hành động | Kết quả |
|---|---|
| Tap `1` | Set selected zoom = 1x. |
| Tap `2` | Set selected zoom = 2x. |
| Tap `3` | Set selected zoom = 3x. |
| Nếu zoom chưa wire CameraX | Chỉ update UI state, ghi limitation. |
| Nếu CameraX zoom available | Gọi zoom ratio tương ứng. |
| Nếu device không support ultra-wide | Không hiện option; không hiện chip disabled. |
| Tap mức có lens quang học | Với logical multi-camera, dùng CameraX zoom để HAL chuyển lens liền mạch; chỉ rebind sang `cameraId` khi máy công khai các camera rời. Các rebind cũ bị hủy khi user đổi nhanh. |

## 6.4 Capability-aware future

| Capability | UI |
|---|---|
| Có ultra-wide | Hiển thị đúng mức `0.5` hoặc `0.6` được suy ra từ tiêu cự/sensor vật lý. |
| Có tele optical 3x | Map option `3` sang camera/lens phù hợp. |
| Có tele/periscope khác | Thêm chip theo mức quang học, ví dụ `5`, `10`, `30`. |
| Không có lens quang học | Vẫn luôn có `1`, `2`, `3` để zoom số. |

---

# 7. Expandable Function Tray

## 7.1 Vị trí & layout

**Cùng row với lens selector** (`CameraLensFunctionRow`). Không mở tray ở row riêng phía trên.

**Collapsed:** chỉ hiện nút 2×2 grid bên phải (lens pill ở giữa).

**Expanded:**

```text
Settings | Flash | Timer | Ratio | Grid | Style | AI Guide | [X]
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
```

Future:

```text
- Save original photo
- Resolution
- Capability info
```

Pro controls (ISO, shutter, WB, EV, focus) live in the **Pro control panel** when PROFESSIONAL mode is selected — not in Settings popup.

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

## 7.8 Tray item: Style

| Hành động | Kết quả |
|---|---|
| Tap Style trong tray | Mở selector, không bật/tắt nhanh. |
| Style đang chọn | Icon Palette trong tray hiển thị badge preset giống top bar; khi `None` không có badge hoặc highlight xanh. |
| Chọn style | Cập nhật cùng `captureStyle` cho top bar, tray, capture output và AI context. |

---

## 7.9 Tray item: AI Guide

| Hành động | Kết quả |
|---|---|
| Tap AI Guide trong tray | Giống tap AI Coach top bar — trigger **Preview Hint request** (Phase 8A). |
| Future | Có thể mở settings chi tiết (intensity, auto-hint) nếu cần. |

Đồng bộ với top bar:

- Top bar AI Coach tap: request preview hint.
- Tray AI Guide: cùng hành vi request hint.
- Top bar và tray icon phản ánh `previewHintState` (idle / requesting / success / error).

---

## 7.10 Tray item: Close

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
FREE-FORM FILTER / COLOR MIXING
```

## 9.2 Mode options

| Mode | Mô tả |
|---|---|
| AUTO | Chụp ảnh tự động; CameraX auto AE/AWB. Pro panel ẩn. |
| PROFESSIONAL | Hiện Pro control panel; manual ISO / shutter / WB / EV / focus qua Camera2Interop khi device hỗ trợ. |

Future:

```text
NIGHT
PORTRAIT
```

## 9.3 Behavior đã chốt

| Hành động | Kết quả |
|---|---|
| Tap AUTO / PROFESSIONAL | Cập nhật `selectedMode`; chi tiết transition xem §9.4. |
| Đổi mode | Đóng tray/picker đang mở. |
| Chụp ảnh | Lưu mode + Pro settings (nếu có) vào `CaptureMetadata`. |
| AI Coach | Vẫn dùng được ở mọi mode. |

## 9.4 AUTO ↔ PROFESSIONAL transition

| Hành động | Kết quả |
|---|---|
| Tap AUTO | `selectedMode = Auto`. Ẩn Pro panel. Khôi phục auto AE/AWB qua service layer. |
| Tap PROFESSIONAL | `selectedMode = Professional`. Hiện Pro panel. Probe capability; disable/hide control không support. |
| Đổi mode | Đóng tray/picker đang mở. |
| Chuyển AUTO → PROFESSIONAL | Giữ grid, ratio, timer, flash, AI Coach state. Áp dụng `ProCameraSettings` hiện tại (hoặc default trong range) lên preview. |
| Chuyển PROFESSIONAL → AUTO | Giữ UI state chung; bỏ manual exposure; không crash nếu device vừa ở `CONTROL_AE_MODE_OFF`. |
| Chụp ảnh | Lưu `selectedMode` + Pro settings vào `CaptureMetadata`. |
| AI Coach | Vẫn dùng được ở mọi mode. |

## 9.5 PROFESSIONAL mode — Pro control panel (MVP)

Pro panel xuất hiện khi `cameraMode == Professional` dưới dạng Samsung-style manual controls **overlay ở cạnh dưới viewfinder**, ngay phía trên lens selector row — không nằm dưới top quick bar.

**Vị trí layout (từ trên xuống):**

```text
Top Quick Bar
Viewfinder (preview)
  └─ Grid / horizon / tap (trong frame bounds)
Pro control panel (PROFESSIONAL) — **dock cố định** ngay trên lens row, không gắn đáy preview frame
Lens selector + function tray row
Bottom capture (gallery | shutter | flip)
Mode carousel (AUTO | PROFESSIONAL)
```

Default collapsed:

```text
( ISO | SPEED | EV | AF | WB )
```

Expanded:

- Tap một config → bar mở full width thành 5 ô chữ nhật: ISO, SPEED, EV, FOCUS, WB.
- Ruler/manual slider hiện bên dưới bar cho config đang chọn.
- Tap viewfinder → collapse bar về pill gọn.
- Text màu `cameraActive` khi config đang được chọn hoặc đang ở manual mode.
- ISO, SPEED, WB có Auto mode; khi Auto hiển thị `A` trước giá trị **live** từ preview (`LiveCameraReadout` qua Camera2 capture callback).
- Ruler dùng **ScrollableRulerPicker**: thước rộng hơn màn hình, chỉ số cố định ở giữa, kéo ngang để chọn; dừng khi tick đầu/cuối chạm giữa.
- EV là manual mặc định; text chỉ vàng khi đang chọn hoặc giá trị khác `0.0`.
- Focus: AF-C là default/white; AF-M hoặc Manual là active/yellow.

### Controls MVP

| Control | Behavior khi user chỉnh |
|---|---|
| **ISO** | Cập nhật `ProCameraSettings.iso`; gửi `SENSOR_SENSITIVITY` qua Camera2Interop nếu `manualExposureSupported`. |
| **Shutter speed** | Cập nhật `exposureTimeNs` trong range device; gửi `SENSOR_EXPOSURE_TIME`. |
| **White balance** | Auto hoặc manual Kelvin; gửi `CONTROL_AWB_MODE_OFF` + color correction gains khi manual WB supported. |
| **EV** | Chỉnh exposure compensation khi AE còn partial auto hoặc như offset được device cho phép. |
| **Focus** | AF-C, AF-Multi, hoặc Manual focus slider tùy capability. |

### Capability & unsupported device

| Tình huống | Behavior |
|---|---|
| Device hỗ trợ manual exposure | ISO + shutter enabled trong range đã probe. |
| Device không hỗ trợ manual ISO/shutter | Control disabled hoặc hidden; label ngắn: *"Not supported on this device"*. |
| Chỉ hỗ trợ một phần (ví dụ WB preset, không manual shutter) | Chỉ enable control được support; phần còn lại disabled/hidden. |
| Front camera ít support hơn back | Re-probe sau switch camera; cập nhật panel. |
| PROFESSIONAL nhưng zero manual support | Vẫn cho chọn mode; panel hiện message ngắn; capture dùng auto (không crash). |

### Service boundary

- ViewModel chỉ emit events / cập nhật `ProCameraSettings`.
- `ManualCameraControl` trong `service/camera/` áp dụng `CaptureRequestOptions` — **không** gọi Camera2 từ Compose.

### AI Coach trong Professional

| Thành phần | Behavior |
|---|---|
| AI Coach | Tap request Preview Hint; metadata bao gồm Pro fields đang active. |
| Pro panel + AI hint overlay | Không che preview quá mức; ưu tiên preview là trung tâm. |

---

# 10. Popup / Picker Summary

## 10.1 Ratio Picker

Mở từ:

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
- Đóng picker bar.
- Nếu picker mở từ tray → quay về function tray.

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

- Tray AI Guide (future — MVP Phase 8A dùng tap trực tiếp để request hint)

MVP Phase 8A:

```text
Tap AI Coach / AI Guide → Preview Hint request (no separate settings dialog)
```

Options future:

```text
Off
Light (manual tap only)
Standard
Learning (auto-hint with cooldown)
```

Behavior future:

- Off → disable AI Coach tap.
- Light → manual tap only (same as Phase 8A).
- Standard/Learning → optional auto-refresh with cooldown.

---

## 10.5 Camera Settings Popup

Mở từ:

- Tray Settings

Options MVP:

```text
Horizon: On/Off
```

Behavior:

- Horizon On/Off → update horizon overlay state.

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
| AI Coach | Tap → Preview Hint request; overlay tối đa 2 câu + guide riêng; clear on leave camera. |
| Lens selector | Chọn 1x/2/3; wire CameraX zoom nếu khả thi. |
| Tray | Expand/collapse, mở picker/settings. |
| Timer | Picker + countdown + capture. |
| Capture | Chụp ảnh, lưu temp, review. |
| Gallery thumbnail | Mở ảnh gần nhất/review hoặc gallery nếu có. |
| Mode carousel | AUTO/PROFESSIONAL state + Pro panel visibility. |
| PROFESSIONAL Pro panel | ISO, shutter, WB, EV, focus — UI/state + Camera2Interop wiring (Phase 6). |

## 12.2 Future

| Nhóm | Future |
|---|---|
| Capability-aware lens | Ultra-wide, optical tele, hide unsupported options. |
| Horizon sensor | Sensor thật, indicator xoay theo góc nghiêng. |
| Histogram overlay | Live histogram trong PROFESSIONAL. |
| RAW / DNG capture | Không trong MVP. |
| Raw Camera2 session | Fallback nếu Camera2Interop không đủ cho device cụ thể. |
| AI Guide real-time streaming | Continuous frame analysis — **out of scope**; Phase 8A is on-demand tap only. |
| AI Guide auto-refresh | Periodic hints without tap — future settings tier. |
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
10. Mode carousel state + Pro panel state
11. CameraX zoom/flash nếu khả thi
12. Settings popup + Horizon
13. CameraCapabilitiesRepository probe
14. ManualCameraControl (Camera2Interop) cho PROFESSIONAL
15. CaptureMetadata Pro fields on capture
16. PreviewHintCoordinator + viewfinder overlay (Phase 8A)
```

---

# 14. Ghi chú cho coding agent

Khi implement:

- Không hardcode màu lung tung trong từng screen.
- Dùng token từ `docs/DESIGN.md`.
- Camera UI luôn dark.
- Non-camera screens dùng Ocean Light/Dark.
- Không thêm Video, Motion Photo, hoặc free-form color/filter mixing; chỉ dùng các curated capture style đã định nghĩa.
- PROFESSIONAL manual controls: CameraX + Camera2Interop only in MVP; không implement Camera2 thuần trừ khi được approve.
- Capability probe trước khi enable control; không hardcode range ISO/shutter.
- Các chức năng chưa có backend thật phải được đặt tên rõ là placeholder/state-only.
- Sau mỗi task phải update `TODO.md`.
