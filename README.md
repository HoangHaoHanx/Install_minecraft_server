<div align="center">

# 🎮 TRÌNH CÀI ĐẶT & HOSTING PANEL SERVER MINECRAFT ĐA NỀN TẢNG (`v2.0`)

![Platform](https://img.shields.io/badge/N%E1%BB%81n_T%E1%BA%A3ng-Windows_%7C_macOS_%7C_All_Linux-22c55e?style=for-the-badge)
![Minecraft](https://img.shields.io/badge/Minecraft-26.3_%7C_1.21.11_%7C_1.20.1_%7C_1.16.5_%7C_1.12.2-16a34a?style=for-the-badge)
![Java](https://img.shields.io/badge/Auto_JDK-GraalVM_25_%7C_JDK_21_%7C_JDK_17_%7C_JDK_8-3b82f6?style=for-the-badge)
![Panel](https://img.shields.io/badge/Web_Panel-Crafty_4_Docker_%7C_MCSManager_%7C_Lightweight_GUI-a855f7?style=for-the-badge)
![Security](https://img.shields.io/badge/B%E1%BA%A3o_M%E1%BA%ADt-CSRF_Token_%26_Safe_Volumes-f59e0b?style=for-the-badge)
![License](https://img.shields.io/badge/Gi%E1%BA%A5y_Ph%C3%A9p-MIT-0ea5e9?style=for-the-badge)

**Bộ công cụ cài đặt & quản trị Server Minecraft toàn diện cho cộng đồng Việt Nam:**  
Tích hợp **Docker Hosting Panel chuyên nghiệp (`Crafty Controller 4` & `MCSManager`)** • **Web GUI nhẹ nội bộ (`-Xmx128M`) cho máy yếu** • Tự động chọn **JDK 8 / 17 / GraalVM 25** theo phiên bản MC • Hỗ trợ `LeafMC`, `Paper`, `Purpur`, `Fabric`, `NeoForge`, `Forge`, `Vanilla` • Kho **Modrinth** lọc chuẩn • Mở IP công khai bằng **Playit.gg** • Tối ưu **MeowIce & Etil Flags**

</div>

---

## 📌 Mục Lục
- [✨ Điểm Mới & Tính Năng Nổi Bật (`v2.0`)](#-điểm-mới--tính-năng-nổi-bật-v20)
- [🧭 Kiến Trúc Kết Hợp: Docker Hosting Panel & Web GUI Nhẹ](#-kiến-trúc-kết-hợp-docker-hosting-panel--web-gui-nhẹ)
- [🚀 Hướng Dẫn Bắt Đầu Nhanh](#-hướng-dẫn-bắt-đầu-nhanh)
- [🐳 Hướng Dẫn Chế Độ Docker Hosting Panel (Như Web Thuê Server)](#-hướng-dẫn-chế-độ-docker-hosting-panel-như-web-thuê-server)
- [🌐 Mở IP Công Khai Với Playit.gg (Không Cần Mở Port Router)](#-mở-ip-công-khai-với-playitgg-không-cần-mở-port-router)
- [☕ Cơ Chế Tự Động Chọn Đúng Phiên Bản Java (Multi-JDK)](#-cơ-chế-tự-động-chọn-đúng-phiên-bản-java-multi-jdk)
- [⚔️ So Sánh Chuyên Sâu: MeowIce Flags vs Etil Flags](#️-so-sánh-chuyên-sâu-meowice-flags-vs-etil-flags)
- [🔐 Thiết Kế Bảo Mật & An Toàn Dữ Liệu](#-thiết-kế-bảo-mật--an-toàn-dữ-liệu)
- [🛠️ Cấu Trúc Mã Nguồn & Đóng Gói Cho Nhà Phát Triển](#️-cấu-trúc-mã-nguồn--đóng-gói-cho-nhà-phát-triển)
- [🛡️ Cam Kết Trách Nhiệm & Nguồn Mã Nguồn Mở](#️-cam-kết-trách-nhiệm--nguồn-mã-nguồn-mở)

---

## ✨ Điểm Mới & Tính Năng Nổi Bật (`v2.0`)

1. **Hai Chế Độ Giao Diện Quản Trị Web Linh Hoạt**:
   - **🐳 Chế Độ Docker Hosting Panel (`[6]`)**: Tích hợp sẵn cấu hình chuẩn của **Crafty Controller 4** (`https://127.0.0.1:8443`) và **MCSManager** (`http://127.0.0.1:23333`) — giao diện đầy đủ y hệt các nhà cung cấp dịch vụ cho thuê Server Minecraft (Biểu đồ CPU/RAM trực quan, Tạo đa Server, Quản lý & giải nén File trực tiếp, Hẹn giờ Backup/Restart, Phân quyền nhiều Quản trị viên).
   - **⚡ Chế Độ Web GUI Java Nhẹ Nội Bộ (`[7]`)**: Dành cho máy cấu hình yếu, máy không cài Docker hoặc môi trường hạn chế. Chỉ tiêu thụ tối đa `128MB RAM` cho tiến trình quản lý, tích hợp Console trực tiếp, Kho cài Modrinth, Trình sửa file cấu hình (`server.properties`, `paper-global.yml`, `ops.json`...) và nén Sao lưu `.zip` 1 chạm.
2. **Tự Động Chọn & Tải Đúng JDK (`JDK 8` / `JDK 17` / `GraalVM 25`)**:
   - Không còn lỗi crash khi chạy Forge hoặc Modpack đời cũ (`1.12.2`, `1.16.5`, `1.20.1`), đồng thời phát huy tối đa sức mạnh **GraalVM Community JDK 25** trên các phiên bản mới (`1.21.11`, `26.1.2`, `26.2`, `26.3`).
3. **Kho Tải Loader & Modrinth Chính Xác 100%**:
   - Cập nhật nguồn tải chính thức của **LeafMC** từ `Winds-Studio/Leaf` Releases.
   - Bộ lọc Modrinth tự động nhận diện hệ sinh thái tương thích (`Leaf` ⇄ `Purpur` ⇄ `Paper` ⇄ `Spigot`) và chặn hoàn toàn việc tải nhầm Mod khác Loader/Version gây sập server.
4. **Hỗ Trợ Đa Hệ Điều Hành Chuẩn Xác**:
   - **Windows 10 / 11**: Chạy mượt kể cả khi đặt thư mục ở đường dẫn có dấu cách hoặc tiếng Việt có dấu.
   - **macOS (Intel & Apple Silicon `M1–M4`)**: Cấp sẵn quyền thực thi `+x` cho `install_macos.command`, tự động gỡ bỏ cờ CPU x86 (`AVX`/`SSE`/`XMM`) trên chip `ARM64`.
   - **Toàn bộ Linux (`glibc` & `musl` Alpine)**: Tương thích hoàn toàn POSIX `sh`, không phụ thuộc `bash`, không ghi cứng `/tmp`.

---

## 🧭 Kiến Trúc Kết Hợp: Docker Hosting Panel & Web GUI Nhẹ

```mermaid
flowchart TD
    U["Người dùng mở Bộ Cài Đặt"] --> OS{"Chọn Hệ Điều Hành"}
    OS -- "Windows" --> WIN["install_windows.bat -> manager.ps1"]
    OS -- "macOS / All Linux" --> UNIX["install_macos.command / install_linux_mac.sh"]

    WIN --> MENU["Menu Chính Tiếng Việt Không Dấu"]
    UNIX --> MENU

    MENU --> MODE_DOCKER["[6] Chế Độ Docker Hosting Panel (Máy có Docker / VPS)"]
    MENU --> MODE_NATIVE["[1-5, 7] Chế Độ Cài Trực Tiếp & Web GUI Nhẹ (Mọi máy / Máy yếu)"]

    MODE_DOCKER --> CRAFTY["Crafty Controller 4 (HTTPS :8443) + Playit Container"]
    MODE_DOCKER --> MCSM["MCSManager Panel (:23333) + Playit Container"]

    MODE_NATIVE --> AUTOJDK["Tự chọn GraalVM 25 / JDK 17 / JDK 8"]
    AUTOJDK --> SRV["Server MC (26.3 / 1.21.11 / 1.20.1 / 1.16.5 / 1.12.2)"]
    SRV --> LITEUI["Web GUI Nhẹ (:8888 - Bảo mật CSRF Token + Backup + File Editor)"]
```

---

## 🚀 Hướng Dẫn Bắt Đầu Nhanh

| Hệ Điều Hành | Cách Khởi Chạy | Ghi Chú |
| :--- | :--- | :--- |
| **Windows 10 / 11** | Nhấn đúp `install_windows.bat` | Không cần cài sẵn Java, Python hay Node.js |
| **Toàn bộ Linux** | `sh install_linux_mac.sh` | Hỗ trợ Ubuntu, Debian, Fedora, Arch, Alpine (`musl`), Void, NixOS... |
| **macOS (Intel / Apple Silicon)** | Nhấn đúp `install_macos.command` hoặc `sh install_linux_mac.sh` | Tự động tối ưu cho chip Apple Silicon (`arm64`) |

### Tải & Chạy Nhanh 1 Dòng Trên Linux / macOS
```bash
git clone https://github.com/HoangHaoHanx/Install_minecraft_server.git
cd Install_minecraft_server && sh install_linux_mac.sh
```

### Quy Trình Dành Cho Người Mới (Không Cần Docker)
1. Mở bộ cài phù hợp với hệ điều hành của bạn.
2. Chọn **`[1]`** để tự động cài toàn bộ (**Auto JDK + Minecraft `1.21.11` + Loader + Web GUI Nhẹ + Playit.gg + MeowIce Flags**), hoặc chọn **`[2]`** nếu bạn muốn chọn phiên bản khác (`26.3`, `1.20.1`, `1.16.5`, `1.12.2`...) và Loader (`LeafMC`, `Paper`, `Fabric`, `NeoForge`, `Forge`...).
3. Chọn **`[7]`** để mở **Web GUI Nhẹ** tại `http://127.0.0.1:8888` (hoặc chọn **`[8]`** để chạy trực tiếp ngay trên cửa sổ Terminal).

---

## 🐳 Hướng Dẫn Chế Độ Docker Hosting Panel (Như Web Thuê Server)

Nếu máy tính hoặc VPS của bạn đã cài **Docker Desktop** (Windows/macOS) hoặc **Docker Engine + Compose v2** (Linux), hãy chọn **`[6] DOCKER HOSTING PANEL CHUYEN NGHIEP`** từ Menu chính:

| Panel Tích Hợp Sẵn | Cổng Mặc Định | Đặc Điểm Nổi Bật |
| :--- | :--- | :--- |
| **Crafty Controller 4** *(Khuyên dùng)* | `https://127.0.0.1:8443` | Chuyên biệt 100% cho Minecraft, gọn nhẹ chỉ **1 container**, có sẵn HTTPS, tạo nhiều server cùng lúc, tải jar trực tiếp, chỉnh sửa/giải nén file, hẹn giờ backup và phân quyền Staff. |
| **MCSManager Panel** | `http://127.0.0.1:23333` | Giao diện Hosting đa tiến trình hiện đại gồm `mcsm-web` + `mcsm-daemon`, quản lý đa Node và tệp tin cực mạnh. |

> [!IMPORTANT]
> **Bảo vệ an toàn dữ liệu trên Windows Docker Desktop (WSL2)**: Cấu hình `docker/crafty/docker-compose.yml` của dự án sử dụng **Docker Named Volumes** (`crafty_servers`, `crafty_backups`) thay vì NTFS bind-mount cho thư mục world, giúp **ngăn chặn hoàn toàn lỗi hỏng chunk Minecraft trên WSL2** được Crafty cảnh báo, trong khi vẫn tách riêng `./config` để Menu tự động đọc và in tài khoản/mật khẩu Admin mặc định (`default-creds.txt`) ra màn hình cho bạn!

---

## 🌐 Mở IP Công Khai Với Playit.gg (Không Cần Mở Port Router)

### Cách 1: Khi chạy trực tiếp hoặc qua Web GUI Nhẹ (`[7]` / `[8]`)
1. Bật **Playit.gg** từ nút **Bat Playit.gg** trên Web GUI (hoặc chọn `Y` khi bật server ở mục `[8]`).
2. Mở đường link `https://playit.gg/claim/...` hiện trên màn hình → đăng nhập tài khoản Playit.gg miễn phí.
3. Chọn **Add Tunnel** → **Minecraft Java** → Local Port `25565` → Copy địa chỉ tên miền/IP công khai gửi cho bạn bè!

### Cách 2: Khi chạy trong Docker Hosting Panel (`[6]` → `[4]`)
1. Truy cập `https://playit.gg/account/agents/new-docker` để tạo một Docker Agent và sao chép mã **`SECRET_KEY`**.
2. Trong Menu Docker (`[6]`), chọn **`[4]`** và dán `SECRET_KEY` vào (khóa này được lưu bảo mật với quyền `600` trong `.env` và bị chặn bởi `.gitignore` để không bao giờ lộ lên Git).
3. Trên trang quản lý Tunnel của Playit.gg, trỏ **Local Address** về `crafty:25565` (nếu dùng Crafty) hoặc `mcsm-daemon:25565` (nếu dùng MCSManager).

---

## ☕ Cơ Chế Tự Động Chọn Đúng Phiên Bản Java (Multi-JDK)

Hệ thống tự động phân tích phiên bản Minecraft bạn chọn để tải riêng bản Java tương thích vào từng ngăn độc lập trong `runtime/` và điều chỉnh cờ JVM an toàn:

| Nhóm Phiên Bản Minecraft | Java Tự Động Tải & Sử Dụng | Thư Mục Lưu | Ghi Chú Tương Thích |
| :--- | :--- | :--- | :--- |
| **`26.x` (`26.1.2`, `26.2`, `26.3`) & `1.20.5` – `1.21.11`** | **GraalVM CE 25** *(hoặc Temurin 21 trên Alpine musl / Win ARM64)* | `runtime/jdk25/` | Kích hoạt trọn bộ `MeowIce Flags` (`G1GC` / `ZGC`) hoặc `Etil Flags`. |
| **`1.17` – `1.20.4`** *(vd: `1.20.1`, `1.18.2`)* | **Eclipse Temurin JDK 17** | `runtime/jdk17/` | Tương thích tuyệt đối với Forge/ModLauncher thế hệ 1.18–1.20.1. |
| **`1.7.10` – `1.16.5`** *(vd: `1.16.5`, `1.12.2`)* | **Eclipse Temurin JDK 8** | `runtime/jdk8/` | Tự động gỡ `--add-modules=jdk.incubator.vector` để tránh lỗi khởi tạo JVM trên Java 8. |

---

## ⚔️ So Sánh Chuyên Sâu: MeowIce Flags vs Etil Flags

Bộ cài đặt tích hợp sẵn các bộ cờ tối ưu JVM hàng đầu cộng đồng Minecraft:
- **MeowIce's Flags** *(Mặc định cho JDK 21/25)*: [`https://github.com/MeowIce/meowice-flags`](https://github.com/MeowIce/meowice-flags)
- **Etil's Minecraft Flags**: [`https://github.com/etil2jz/etil-minecraft-flags`](https://github.com/etil2jz/etil-minecraft-flags)

| Tiêu Chí | `MeowIce Flags` (GraalVM CE 25) | `Etil Flags` (Adoptium / HotSpot) |
| :--- | :--- | :--- |
| **Đối tượng tối ưu** | Minecraft `1.21+` & `26.x` trên **GraalVM 25** | Các bản chạy trên **OpenJDK / Temurin HotSpot** |
| **Bộ thu gom rác (GC)** | **G1GC** (`< 32GB RAM`) & **ZGC** (`>= 32GB RAM`, `>= 10 Cores`) | **G1GC** (2 mức `<= 12GB` và `> 12GB RAM`) |
| **Tương thích GraalVM CE** | Đã chuẩn hóa `CompilerConfiguration=community` (không crash trên bản miễn phí CE) | Không sử dụng trình biên dịch JIT của Graal |
| **Tương thích ARM64** | Tự động gỡ cờ x86 (`AVX2`, `SSE4`, `XMM`) trên Apple Silicon & VPS ARM | Tự động gỡ cờ x86 (`AVX-512`, `SSE4`, `XMM`) trên ARM64 |

```mermaid
flowchart TD
    Q1{"Phiên bản Minecraft của bạn?"}
    Q1 -- "1.12.2 - 1.20.4" --> LEGACY["Hệ thống tự dùng G1GC an toàn cho JDK 8 / JDK 17"]
    Q1 -- "1.20.5+ / 1.21.11 / 26.x" --> Q2{"Dung lượng RAM cấp cho Server?"}
    Q2 -- "Dưới 32GB RAM" --> M_G1["Chọn: MEOWICE_G1GC (Khuyên dùng mặc định)"]
    Q2 -- "Từ 32GB RAM & >= 10 CPU Cores" --> M_ZGC["Chọn: MEOWICE_ZGC (Độ trễ GC siêu thấp)"]
```

---

## 🔐 Thiết Kế Bảo Mật & An Toàn Dữ Liệu

> [!WARNING]
> Khi vận hành Server Minecraft, tuyệt đối **không chia sẻ file `playit.toml` hoặc `.env`** cho người lạ vì bên trong chứa khóa điều khiển Tunnel công khai của bạn. Bộ `.gitignore` của dự án đã chặn tự động toàn bộ các tệp nhạy cảm này.

1. **Chống Tấn Công CSRF & DNS Rebinding Trên Web GUI Nhẹ (`127.0.0.1:8888`)**:
   - Mỗi lần khởi động, `WebServer.java` sinh ngẫu nhiên một mã `SESSION_TOKEN` (`SecureRandom` 256-bit) và kiểm tra nghiêm ngặt đồng thời 3 lớp trên mọi API: **`X-MC-Token`**, phương thức **`POST`**, và header **`Host` / `Origin`**. Không một trang web bên ngoài nào trên trình duyệt có thể gửi lệnh giả mạo vào Server của bạn.
2. **Bảo Vệ Chống Path Traversal & Tràn RAM Khi Upload**:
   - Trình chỉnh sửa file chỉ cho phép thao tác các tệp cấu hình văn bản nằm gọn bên trong `server/` (`Path.normalize().startsWith(serverDir)`).
   - Chức năng upload Mod/Plugin truyền trực tiếp luồng nhị phân (`application/octet-stream`), kiểm tra đuôi `.jar` và giới hạn an toàn `256MB`, không gây tốn RAM trên máy yếu.
3. **Mặc Định Chỉ Mở Cổng Quản Trị Ở Nội Bộ (`127.0.0.1`)**:
   - Cả Web GUI Nhẹ (`:8888`), Crafty Controller 4 (`:8443`) và MCSManager (`:23333`) đều mặc định chỉ lắng nghe trên `127.0.0.1` để bảo vệ máy cá nhân khỏi bị quét cổng trên mạng công cộng. Khi triển khai trên VPS Linux, bạn có thể bật chế độ mở mạng `0.0.0.0` ngay tại mục `[6] -> [5]` trong Menu.
4. **Bảo Toàn Bản Sao Lưu (`backups/`)**:
   - Ngay cả khi bạn chọn chức năng **`[11] Xóa sạch thư mục đã cài`**, thư mục `backups/` chứa các bản sao lưu `.zip` của `world` vẫn luôn được giữ nguyên an toàn.

---

## 🛠️ Cấu Trúc Mã Nguồn & Đóng Gói Cho Nhà Phát Triển

Mã nguồn đã được tách bạch minh bạch để bất kỳ ai cũng dễ dàng kiểm tra, đóng góp và tự đóng gói:

```text
Install_minecraft_server/
├── src/
│   ├── WebServer.java            # Lõi HTTP Server bảo mật + CLI Installer đa nền tảng (0 thư viện ngoài)
│   └── index.html                # Giao diện Web GUI Nhẹ (Console, Modrinth, File Editor, Backups)
├── docker/
│   ├── crafty/                   # Docker Compose chuẩn cho Crafty Controller 4 + Playit.gg
│   └── mcsmanager/               # Docker Compose chuẩn cho MCSManager Web/Daemon + Playit.gg
├── scripts/
│   └── build_bundle.py           # Công cụ nén GZip+Base64 đồng bộ từ src/ vào .sh & .ps1
├── install_windows.bat           # Trình khởi chạy nhanh cho Windows 10/11
├── manager.ps1                   # Menu quản lý PowerShell cho Windows
├── install_linux_mac.sh          # Menu quản lý POSIX sh cho toàn bộ Linux & macOS
├── install_macos.command         # Tệp nhấn đúp chạy ngay trên macOS Finder (+x)
├── .gitignore                    # Chặn lộ khóa Playit, runtime và dữ liệu server
├── .gitattributes                # Cố định chuẩn LF (.sh/.command) và CRLF (.bat/.ps1)
└── LICENSE                       # Giấy phép mã nguồn mở MIT
```

Sau khi chỉnh sửa mã nguồn trong `src/`, chạy lệnh sau để cập nhật đồng bộ bản nhúng vào `install_linux_mac.sh` và `manager.ps1`:
```bash
python3 scripts/build_bundle.py
python3 scripts/build_bundle.py --check
```

---

## 🛡️ Cam Kết Trách Nhiệm & Nguồn Mã Nguồn Mở

### Chính Sách Minh Bạch & Hỗ Trợ
1. **Mã nguồn mở & Minh bạch 100%**: Toàn bộ script cài đặt, cấu hình Docker và mã nguồn `src/WebServer.java` + `src/index.html` đều ở dạng văn bản rõ ràng, kiểm chứng được bằng `python3 scripts/build_bundle.py --check`. Cam kết tuyệt đối **không chứa mã độc, backdoor hay thu thập dữ liệu người dùng**.
2. **Chỉ sử dụng nguồn phát hành chính thức**: Mọi gói tải về đều lấy trực tiếp từ API/Registry chính chủ: **Mojang**, **FabricMC**, **PaperMC**, **PurpurMC**, **Winds-Studio/Leaf**, **NeoForged**, **MinecraftForge**, **Modrinth**, **GraalVM CE**, **Eclipse Adoptium**, **Playit-Cloud**, **Crafty Controller** và **MCSManager**.
3. **Tiếp nhận & Khắc phục lỗi**: Mọi lỗi phát sinh từ bộ công cụ đều được tiếp nhận và hỗ trợ xử lý qua mục **Issues** trên GitHub của dự án.

### Tác Giả & Ghi Nhận Đóng Góp
- **Chủ sở hữu & Bảo trì dự án**: **[HoangHaoHanx](https://github.com/HoangHaoHanx)** *(cùng sự hỗ trợ kỹ thuật một phần từ Google Antigravity)*.
- **Các dự án mã nguồn mở được tích hợp & tham khảo**:
  - 🐳 **Crafty Controller 4**: [`https://gitlab.com/crafty-controller/crafty-4`](https://gitlab.com/crafty-controller/crafty-4)
  - 🐳 **MCSManager**: [`https://github.com/MCSManager/MCSManager`](https://github.com/MCSManager/MCSManager)
  - 🍃 **LeafMC**: [`https://github.com/Winds-Studio/Leaf`](https://github.com/Winds-Studio/Leaf)
  - ⚡ **MeowIce's Flags**: [`https://github.com/MeowIce/meowice-flags`](https://github.com/MeowIce/meowice-flags) & **Etil's Flags**: [`https://github.com/etil2jz/etil-minecraft-flags`](https://github.com/etil2jz/etil-minecraft-flags)
  - 🌍 **Playit.gg Agent**: [`https://github.com/playit-cloud/playit-agent`](https://github.com/playit-cloud/playit-agent)
  - ☕ **GraalVM CE Builds** & **Eclipse Adoptium Temurin**
