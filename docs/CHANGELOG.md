# Changelog

Lịch sử thay đổi dự án X-Aesthetic Android, sắp xếp từ mới đến cũ.

---

## [2026-07-08] feat: Gallery Photo Import & AI Auto-Scoring

### Tổng quan
Cung cấp tính năng nhập ảnh từ thư viện thiết bị thông qua nút "+" ở màn hình chính, tự động kích hoạt tiến trình phân tích ảnh AI sau khi chọn ảnh, và cung cấp tùy chọn "Lưu ảnh" hoặc "Bỏ qua" ở màn hình xem lại kết quả.

### Thay đổi chi tiết

#### 1. Data Layer — Photo Storage
| File | Thay đổi |
|------|----------|
| `data/local/PhotoFileStorage.kt` | Thêm signature `copyUriToTempFile(context, uri)` |
| `data/local/PhotoFileStorageImpl.kt` | Implement sao chép Uri thiết bị thành file tạm `import_<UUID>.jpg` trong thư mục cache, và cấu hình dọn dẹp file tạm này |
| `data/local/fake/FakePhotoFileStorage.kt` | Implement phương thức giả lập `copyUriToTempFile` cho mục đích testing |

#### 2. Presentation Layer — Navigation & ViewModel
| File | Thay đổi |
|------|----------|
| `navigation/AppViewModel.kt` | Thêm state `importMode` và helper `importPhotoFromUri()`. `onPhotoImported()` tự động kích hoạt `analyzeNow()`. Thêm `discardImportedPhoto()` để hủy và xóa ảnh nhập khi người dùng bỏ qua. Đánh dấu `source = "import"` |
| `navigation/AppNavigation.kt` | Lắng nghe cờ `importMode` từ ViewModel để truyền sang `ReviewScreen` cùng callback `onDiscard` |

#### 3. Presentation Layer — UI Screens
| File | Thay đổi |
|------|----------|
| `review/ReviewScreen.kt` | Chấp nhận cờ `isImportMode` và callback `onDiscard`. Điều chỉnh các nút hành động: hiển thị cặp nút "Bỏ qua" / "Lưu ảnh" khi phân tích xong hoặc "Hủy" / "Phân tích" khi ở trạng thái khác |
| `gallery/GalleryScreen.kt` | Khai báo `photoPickerLauncher` (ActivityResultContracts.PickVisualMedia) và kích hoạt khi người dùng nhấn nút "+" ở header |

#### 4. Unit Tests
| File | Thay đổi |
|------|----------|
| `test/.../fake/FakeLocalPhotoStoreTest.kt` | Thêm test case `save_importedPhoto_hasCorrectSource` để đảm bảo lưu đúng trường `source = "import"` |

### Verification
- ✅ `./gradlew test` — Tất cả 100% unit tests vượt qua thành công
- ✅ `./gradlew assembleDebug` — Build debug apk thành công

---

## [2026-07-08] feat: Recycle Bin (Thùng rác) — Soft-delete, Restore, Trash UI

### Tổng quan
Thêm tính năng **Thùng rác (Recycle Bin)** cho phép người dùng xóa mềm (soft-delete) ảnh, khôi phục ảnh đã xóa, và xóa vĩnh viễn. Kèm theo UI hoàn chỉnh cho trang Thùng rác và chỉnh sửa Gallery Header.

### Thay đổi chi tiết

#### 1. Domain Layer
| File | Thay đổi |
|------|----------|
| `domain/CapturedPhoto.kt` | Thêm field `isDeleted: Boolean = false` |

#### 2. Data Layer — Room Database
| File | Thay đổi |
|------|----------|
| `data/local/room/PhotoEntity.kt` | Thêm column `is_deleted` (default `false`) |
| `data/local/room/PhotoDao.kt` | Thêm queries: `getDeletedPhotos()`, `softDeletePhotos()`, `restorePhotos()`, `permanentlyDeletePhotos()`. Cập nhật `getAllPhotos()` chỉ trả về `is_deleted = 0` |
| `data/local/room/PhotoMappers.kt` | Map `isDeleted` qua lại giữa `PhotoEntity` ↔ `CapturedPhoto` |
| `data/local/LocalPhotoStore.kt` | Thêm interface methods: `getDeletedPhotos()`, `softDeletePhotos()`, `restorePhotos()`, `permanentlyDeletePhotos()` |
| `data/local/RoomLocalPhotoStore.kt` | Implement các methods trên bằng Room DAO |
| `data/local/fake/FakeLocalPhotoStore.kt` | Implement bằng in-memory list cho testing |

#### 3. Presentation Layer — Navigation
| File | Thay đổi |
|------|----------|
| `navigation/AppDestination.kt` | Thêm `Trash` destination enum |
| `navigation/AppNavigation.kt` | Thêm composable route cho `TrashScreen` |
| `navigation/AppViewModel.kt` | Thêm state & methods: `trashPhotos`, `trashSelectMode`, `trashSelectedPhotoIds`, `trashDetailPhotoIndex`, `loadTrashPhotos()`, `softDeletePhotos()`, `restorePhotos()`, `permanentlyDeletePhotos()`, back-nav handling cho Trash |

#### 4. Presentation Layer — UI Screens
| File | Thay đổi |
|------|----------|
| `gallery/TrashScreen.kt` | **[MỚI]** Trang Thùng rác: hiển thị grid ảnh đã xóa, multi-select, batch Restore / Delete, empty state, detail navigation, `statusBarsPadding()` |
| `gallery/GalleryScreen.kt` | Thay dropdown menu (MoreVert) bằng icon Trash trực tiếp. Đặt `height(56.dp)` cố định cho header Row để chống nhảy layout khi chuyển chế độ select |
| `gallery/GallerySelectionActionBar.kt` | Cập nhật action bar hỗ trợ soft-delete thay vì hard-delete |
| `gallery/PhotoDetailsScreen.kt` | Hỗ trợ xem chi tiết ảnh từ Thùng rác: ẩn nút Favorite, hiển thị Restore / Delete Permanently ở bottom overlay |

#### 5. Unit Tests
| File | Thay đổi |
|------|----------|
| `test/.../room/PhotoMappersTest.kt` | Thêm assertion verify `isDeleted` mapping |
| `test/.../fake/FakeLocalPhotoStoreTest.kt` | **[MỚI]** Test soft-delete, restore, permanently delete trên FakeLocalPhotoStore |

### Đã xóa
- `TargetStyleLibraryScreen.kt` — Đã xóa hoàn toàn (không cần thiết theo yêu cầu)
- Các references đến `StyleLibrary` destination trong `AppDestination`, `AppNavigation`, `AppViewModel`

### Verification
- ✅ `./gradlew test` — All tests passed
- ✅ `./gradlew assembleDebug` — Build successful
- ⚠️ Deprecation warnings (pre-existing): `Icons.Filled.ArrowBack`, `LinearProgressIndicator`, `setTargetAspectRatio`
