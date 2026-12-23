# MC Android Launcher

Launcher Android dạng nguồn mã (Kotlin + Jetpack Compose) để quản lý hồ sơ tài khoản, phiên bản Minecraft Java Edition, mod loader và cấu hình RAM/Java. Phiên bản này tập trung vào **khung ứng dụng có thể build được** và **tích hợp với app chạy Java Edition trên Android**; không kèm theo file game, texture hay tài sản Mojang/Microsoft.

## 1. Phạm vi tính năng hiện có

| Nhóm tính năng | Trạng thái trong mã nguồn | Ghi chú kỹ thuật |
|---|---|---|
| Chọn phiên bản game | Danh sách metadata từ Mojang | Tải `version_manifest_v2.json`; việc tải client/JAR, libraries, assets và natives do runtime hoặc app ngoài đảm nhiệm. |
| Tài khoản offline | Hoàn chỉnh UI lưu hồ sơ local | Chỉ là nickname local; không đăng nhập server online-mode và không thay thế bản quyền. |
| Tài khoản Microsoft | Khung trạng thái + điểm mở rộng | Cần Azure OAuth Client ID, WebView/device code flow, đổi token Xbox Live/XSTS và Minecraft Services. |
| Fabric | Tải metadata loader theo game version | Metadata từ Fabric API; cài mod/runtime cần tích hợp tiếp. |
| Quilt | Tải metadata loader theo game version | Metadata từ Quilt API; cài mod/runtime cần tích hợp tiếp. |
| Forge | Quét thư mục local | Không tự tải trình cài Forge; nên dùng app runtime ngoài hoặc trình cài chính thức trên Android. |
| Cấu hình RAM/Java | Lưu local và xuất vào profile | `minRamMb`, `maxRamMb`, `javaPath`, thư mục game, chế độ fullscreen. |
| Khởi chạy | Xuất `active-profile.json` và mở app ngoài | Tìm PojavLauncher/Primary-style package đã cài; app ngoài chịu trách nhiệm chạy Java. |

## 2. Yêu cầu build

- Android Studio bản stable mới nhất (khuyến nghị hỗ trợ AGP 8.7.x).
- JDK 17.
- Android SDK 35, min SDK 26.
- Gradle 8.9 (Android Studio có thể tự đồng bộ; hoặc chạy `gradle wrapper` nếu máy đã có Gradle).

Cách build:

1. Mở thư mục `MinecraftAndroidLauncher` bằng Android Studio.
2. Chờ Gradle Sync hoàn tất.
3. Chạy trên emulator Android 8.0+ hoặc điện thoại Android thật.
4. Nếu dùng máy lệnh: `./gradlew assembleDebug` sau khi sinh wrapper hoặc cài Gradle tương thích.

> Cloud môi trường tạo dự án này không có Android SDK nên thư mục hiện chứa mã nguồn và cấu hình, không phải APK đã ký.

### Build APK trực tiếp trên GitHub

Dự án đã có workflow `.github/workflows/android-debug-apk.yml`:

1. Tạo một repository GitHub mới và push toàn bộ thư mục `MinecraftAndroidLauncher`.
2. Mở tab **Actions**, chọn workflow **Build Android Debug APK**, bật chạy nếu GitHub hỏi.
3. Push lên `main`/`master` hoặc bấm **Run workflow** thủ công.
4. Khi job xong, mở run tương ứng, tải artifact tên `app-debug-apk`.
5. File APK trong artifact là `app/build/outputs/apk/debug/app-debug.apk`, dùng để cài thử trên Android.

Lưu ý: đây là **debug APK**, có thể cài thử nhưng không phù hợp để phát hành chính thức. Muốn release APK ký số, cần thêm keystore và GitHub Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) cùng cấu hình signing trong Gradle.

## 3. Cách dùng hợp lý

1. Cài một app runtime Java Edition trên Android đã được tin dùng (ví dụ PojavLauncher) từ nguồn chính thức/đáng tin cậy.
2. Đăng nhập Microsoft bằng tài khoản Minecraft đã mua trong chính app runtime đó nếu muốn chơi server online.
3. Mở app MC Android Launcher:
   - tạo hồ sơ offline cho mục đích local/offline server;
   - tải và chọn phiên bản;
   - chọn Fabric/Quilt cho phiên bản tương ứng;
   - chỉnh RAM và Java path;
   - bấm **Khởi chạy** để xuất profile và mở app runtime ngoài.
4. Trong app runtime, chọn version/mod loader hoặc thư mục `.minecraft` mà launcher này đã xuất profile nếu app yêu cầu.

## 4. Kiến trúc mã nguồn

```
app/src/main/java/com/dola/mcandroidlauncher/
├─ MainActivity.kt                     # Entry Compose
├─ data/
│  ├─ model/Models.kt                  # Account, Version, ModLoader, Settings, Profile
│  ├─ remote/                          # Retrofit services Mojang/Fabric/Quilt
│  └─ repository/                      # Tài khoản, cài đặt, phiên bản, mod loader
├─ launcher/
│  ├─ LauncherController.kt            # Kiểm tra và tạo profile khởi chạy
│  ├─ ProfileExporter.kt               # Ghi active-profile.json
│  └─ PojavLauncherAdapter.kt          # Mở app runtime ngoài
├─ ui/
│  ├─ navigation/AppNavigation.kt
│  ├─ screens/                         # Home, Accounts, Versions, ModLoaders, Settings
│  ├─ theme/Theme.kt
│  └─ viewmodel/LauncherViewModel.kt
```

## 5. Các API đang dùng

- Mojang version manifest: `https://launchermeta.mojang.com/mc/game/version_manifest_v2.json`
- Fabric meta: `https://meta.fabricmc.net/v2/versions/loader/{gameVersion}`
- Quilt meta: `https://meta.quiltmc.org/v3/versions/loader/{gameVersion}`

Minecraft client JAR, library, asset index và audio không được tải trong bản khung này.

## 6. Việc cần làm để hoàn thiện thành launcher độc lập

1. Microsoft/Minecraft authentication:
   - tạo Azure OAuth client ID;
   - triển khai authorization code/device code flow;
   - đổi token Microsoft → Xbox Live → XSTS → Minecraft Services;
   - lưu token mã hóa bằng Keystore/DataStore.
2. Tải phiên bản:
   - tải version JSON, client JAR, libraries, asset index, objects và natives;
   - kiểm tra checksum, retry, tiến trình tải;
   - quản lý cache theo từng version.
3. Mod loader:
   - cài Fabric/Quilt loader vào version-specific library;
   - quản lý thư mục `mods`;
   - tích hợp Forge installer hoặc metadata riêng.
4. Runtime Java trên Android:
   - nhúng/quản lý OpenJDK cho Android;
   - dựng lệnh JVM với `-Xms`, `-Xmx`, game directory, version arguments và natives;
   - xử lý renderGL/GL4ES và tài nguyên đặc thù Android.
5. UI nâng cao: tìm kiếm mod, tải mod từ nguồn hợp pháp, quản lý instance theo từng bộ mod, log cửa sổ console.

## 7. Lưu ý pháp lý

- Không sao chép, phân phối Minecraft, class game, texture, âm thanh hoặc tài sản Mojang/Microsoft.
- Tài khoản offline chỉ nên dùng cho thế giới local hoặc server cho phép offline; không dùng để vượt qua xác thực của server online-mode.
- Chỉ tích hợp Microsoft login theo tài khoản hợp lệ và điều khoản nền tảng liên quan.
