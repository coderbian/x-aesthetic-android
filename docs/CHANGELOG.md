# Changelog

Lịch sử thay đổi dự án X-Aesthetic Android, sắp xếp từ mới đến cũ.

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
