<div align="center">

# 🎮 TRÌNH CÀI ĐẶT & HOSTING PANEL SERVER MINECRAFT ĐA NỀN TẢNG (`v2.0`)

![Platform](https://img.shields.io/badge/N%E1%BB%81n_T%E1%BA%A3ng-Windows_%7C_macOS_%7C_All_Linux_%7C_Termux-22c55e?style=for-the-badge)
![Minecraft](https://img.shields.io/badge/Minecraft-26.3_%7C_1.21.11_%7C_1.20.1_%7C_1.16.5_%7C_1.12.2-16a34a?style=for-the-badge)
![Java](https://img.shields.io/badge/Auto_JDK-GraalVM_25_%7C_JDK_21_%7C_JDK_17_%7C_JDK_8-3b82f6?style=for-the-badge)
![Panel](https://img.shields.io/badge/Web_Panel-Crafty_4_Docker_%7C_MCSManager_%7C_Lightweight_GUI-a855f7?style=for-the-badge)
![Security](https://img.shields.io/badge/B%E1%BA%A3o_M%E1%BA%ADt-CSRF_Token_%26_Safe_Volumes-f59e0b?style=for-the-badge)
![License](https://img.shields.io/badge/Gi%E1%BA%A5y_Ph%C3%A9p-MIT-0ea5e9?style=for-the-badge)

**Giải pháp tự tạo & quản trị Server Minecraft từ A–Z cho cộng đồng Việt Nam (không cần biết lập trình, không cần mở Port Router):**  
Tích hợp **Docker Hosting Panel chuyên nghiệp (`Crafty Controller 4` & `MCSManager`)** • **Web GUI nhẹ nội bộ (`-Xmx128M`) cho máy yếu** • Tự động tải đúng **JDK 8 / 17 / GraalVM 25** • Hỗ trợ `LeafMC`, `Paper`, `Purpur`, `Fabric`, `NeoForge`, `Forge`, `Vanilla` • Kho **Modrinth** lọc chuẩn • Mở IP công khai miễn phí bằng **Playit.gg** • Tối ưu sẵn **MeowIce & Etil Flags**

</div>

---

## 📌 Mục Lục Chi Tiết
1. [💻 Yêu Cầu Cấu Hình Khuyên Dùng](#-1-yêu-cầu-cấu-hình-khuyên-dùng)
2. [🧭 Sơ Đồ Kiến Trúc & Nên Chọn Chế Độ Nào?](#-2-sơ-đồ-kiến-trúc--nên-chọn-chế-độ-nào)
3. [🚀 Hướng Dẫn Cài Đặt Chi Tiết Từ A–Z (Cho Từng Hệ Điều Hành)](#-3-hướng-dẫn-cài-đặt-chi-tiết-từ-az-cho-từng-hệ-điều-hành)
   - [🪟 3.1. Windows 10 / Windows 11 (Người mới 100%)](#-31-cài-đặt-trên-windows-10--windows-11-cầm-tay-chỉ-việc)
   - [🍎 3.2. macOS (Intel & Apple Silicon M1/M2/M3/M4)](#-32-cài-đặt-trên-macos-intel--apple-silicon-m1m2m3m4)
   - [🐧 3.3. Linux Desktop & VPS (Ubuntu, Debian, CentOS, Arch, Alpine...) + Treo 24/7](#-33-cài-đặt-trên-linux-desktop--vps--cách-treo-server-247)
   - [📱 3.4. Điện thoại Android (Qua ứng dụng Termux)](#-34-cài-đặt-trên-điện-thoại-android-termux)
4. [🎛️ Giải Thích Toàn Bộ 11 Mục Trên Menu Chính](#️-4-giải-thích-toàn-bộ-11-mục-trên-menu-chính)
5. [🐳 Hướng Dẫn Toàn Tập Docker Hosting Panel (Crafty Controller 4 & MCSManager)](#-5-hướng-dẫn-toàn-tập-docker-hosting-panel-như-web-thuê-server)
6. [⚡ Hướng Dẫn Sử Dụng Web GUI Java Nhẹ Nội Bộ (`:8888`)](#-6-hướng-dẫn-sử-dụng-web-gui-java-nhẹ-nội-bộ-cổng-8888)
7. [🌐 Mở IP Công Khai Với Playit.gg & Cho Điện Thoại (MCPE/Bedrock) Vào Chơi Chung](#-7-mở-ip-công-khai-với-playitgg--cho-điện-thoại-mcpebedrock-vào-chơi-chung)
8. [☕ Cơ Chế Tự Động Chọn Đúng Java (Multi-JDK) & ⚔️ So Sánh MeowIce vs Etil Flags](#-8-cơ-chế-tự-động-multi-jdk--so-sánh-meowice-flags-vs-etil-flags)
9. [🔧 Cẩm Nang Sửa Lỗi Thường Gặp (Troubleshooting / FAQ)](#-9-cẩm-nang-sửa-lỗi-thường-gặp-troubleshooting--faq)
10. [🔐 Bảo Mật, Cấu Trúc Mã Nguồn & Cam Kết Trách Nhiệm](#-10-bảo-mật-cấu-trúc-mã-nguồn--cam-kết-trách-nhiệm)

---

## 💻 1. Yêu Cầu Cấu Hình Khuyên Dùng

> [!IMPORTANT]
> **Nguyên tắc vàng khi cấp RAM (`-Xmx`)**: Tuyệt đối **KHÔNG** cấp toàn bộ 100% RAM của máy tính cho Server Minecraft! Hãy luôn chừa lại ít nhất **`2GB – 4GB RAM`** cho Hệ điều hành và hệ thống quản lý để máy không bị đơ hoặc tự tắt ngang.

| Nhu Cầu Sử Dụng | Loader Khuyên Dùng | RAM Cấp Cho Server (`-Xms` / `-Xmx`) | Tổng RAM Máy Tối Thiểu | Ổ Cứng Trống |
| :--- | :--- | :--- | :--- | :--- |
| **Chơi bạn bè 2–8 người (Máy yếu / Điện thoại Termux)** | `LeafMC` hoặc `Fabric` (+ Lithium, FerriteCore) | `1536MB` – `2560MB` | `4GB` – `6GB` | `5GB+` |
| **Sinh tồn / SMP 5–20 người + Plugin cơ bản** | `LeafMC` / `PaperMC` / `Purpur` | `4096MB` – `6144MB` *(Mặc định)* | `8GB+` | `10GB+` |
| **Modpack vừa & nặng (50–250+ Mods)** | `Fabric` / `NeoForge` / `Forge` | `6144MB` – `10240MB` | `12GB` – `16GB+` | `20GB+` |
| **Server cộng đồng lớn (30–100+ người chơi)** | `LeafMC` + `MeowIce Flags` (GraalVM 25) | `12288MB` – `32768MB+` | `16GB` – `64GB` (VPS/Dedicated) | `40GB+ NVMe` |

---

## 🧭 2. Sơ Đồ Kiến Trúc & Nên Chọn Chế Độ Nào?

Bộ công cụ tích hợp **song song 2 chế độ quản lý giao diện Web** để chạy tốt từ máy yếu tới VPS chuyên nghiệp:

| Tiêu Chí Chọn Lựa | ⚡ Chế Độ Cài Trực Tiếp + Web GUI Nhẹ (`[1]` & `[7]`) | 🐳 Chế Độ Docker Hosting Panel (`[6]`) |
| :--- | :--- | :--- |
| **Phù hợp nhất với ai?** | Người mới hoàn toàn, máy cá nhân mở chơi với bạn bè, máy cấu hình yếu, hoặc điện thoại Termux. | Người muốn giao diện chuyên nghiệp y hệt các trang thuê Hosting (`Crafty Controller 4` / `MCSManager`), chạy nhiều server cùng lúc, hoặc treo trên VPS Linux. |
| **Cần cài thêm phần mềm ngoài?** | **KHÔNG CẦN!** Tự động tải ngầm Java, Server, Mod và Playit.gg từ A–Z. | Cần cài sẵn **Docker Desktop** (Win/Mac) hoặc **Docker Engine** (Linux). |
| **Mức ngốn RAM của Web Panel** | Siêu nhẹ (giới hạn cứng **`<= 128MB RAM`**). | Trung bình (`~300MB – 600MB RAM` cho container quản lý). |
| **Tính năng nổi bật** | Bật/Tắt/Console trực tiếp, kho Modrinth 1 click, chỉnh `server.properties` & các file `.yml`/`.json`, nén Backup `.zip`, tự bắt link Playit.gg. | Biểu đồ CPU/RAM trực quan, tạo không giới hạn số lượng Server, File Manager giải nén `.zip` đầy đủ, hẹn giờ Backup/Restart tự động, phân quyền nhiều Admin/Staff. |

```mermaid
flowchart TD
    U["Người dùng tải Bộ Cài Đặt"] --> OS{"Hệ điều hành của bạn?"}
    OS -- "Windows 10/11" --> WIN["install_windows.bat -> manager.ps1"]
    OS -- "macOS / Toàn bộ Linux / Termux" --> UNIX["install_macos.command / install_linux_mac.sh"]

    WIN --> MENU["Menu Chính Tiếng Việt Không Dấu [0 - 11]"]
    UNIX --> MENU

    MENU --> NATIVE["Chế độ Trực Tiếp [1-5, 7, 8] (Không cần Docker)"]
    MENU --> DOCKER["Chế độ Docker Hosting Panel [6] (Khi có Docker)"]

    NATIVE --> JDK["Tự chọn GraalVM 25 / JDK 17 / JDK 8"]
    JDK --> LITE["Web GUI Nhẹ (:8888) + Console + Modrinth + Backup"]

    DOCKER --> CRAFTY["Crafty Controller 4 (HTTPS :8443) + Playit"]
    DOCKER --> MCSM["MCSManager (:23333) + Playit"]
```

---

## 🚀 3. Hướng Dẫn Cài Đặt Chi Tiết Từ A–Z (Cho Từng Hệ Điều Hành)

### 🪟 3.1. Cài Đặt Trên Windows 10 / Windows 11 (Cầm Tay Chỉ Việc)

#### Bước 1: Tải và Giải Nén Bộ Cài Đặt
- **Cách 1 — Tải file `.zip` (Dễ nhất, không cần cài Git)**:
  1. Bấm vào trang phát hành chính thức tại đây: **[Tải Bản Mới Nhất (Releases)](https://github.com/HoangHaoHanx/Install_minecraft_server/releases/latest)**.
  2. Nhấn vào tệp **`Install_minecraft_server_v2.0.0.zip`** (ở mục *Assets*) để tải về máy.
  3. **BẮT BUỘC GIẢI NÉN**: Nhấn chuột phải vào file `.zip` vừa tải → chọn **Extract All...** (hoặc *Extract Here* bằng WinRAR/7-Zip) ra một thư mục riêng như `D:\ServerMC` hoặc ngoài `Desktop`.
     > *(Lưu ý: Không nhấn đúp chạy trực tiếp khi đang xem bên trong cửa sổ WinRAR chưa giải nén!)*
- **Cách 2 — Bằng Git (Nếu máy đã có Git)**:
  ```powershell
  git clone https://github.com/HoangHaoHanx/Install_minecraft_server.git
  cd Install_minecraft_server
  ```

#### Bước 2: Mở Bộ Cài & Vượt Qua Cảnh Báo Windows (Lần Đầu)
1. Mở thư mục vừa giải nén, nhấn đúp chuột vào tệp **`install_windows.bat`**.
2. **Nếu hiện bảng màu xanh *“Windows protected your PC”* (Microsoft Defender SmartScreen)**:
   - Đây là thông báo mặc định của Windows với mọi file `.bat` tải từ trình duyệt.
   - Hãy bấm vào chữ **`More info`** (Thông tin thêm) → sau đó bấm nút **`Run anyway`** (Vẫn chạy).
3. Màn hình Menu màu xanh tiếng Việt không dấu sẽ hiện lên ngay lập tức!

#### Bước 3: Cài Đặt & Mở Server Trong 3 Phút
1. Trên Menu, gõ số **`1`** rồi nhấn **`Enter`** *(Chế độ 1: Cài đặt tất cả tự động — hệ thống sẽ tự tải ngầm GraalVM Java 25, Minecraft `1.21.11`, Fabric, Playit.gg và Web GUI, chỉ hiện đồng hồ đếm giây gọn gàng)*.
   - *Mẹo*: Nếu bạn muốn chơi bản khác (như `26.3`, `1.20.1`, `1.16.5`, `1.12.2`) hoặc dùng Plugin (`LeafMC` / `PaperMC`), hãy gõ số **`2`** thay vì `1`!
2. Đợi đồng hồ chạy xong hiện dòng chữ xanh **`[HOAN THANH]`**, nhấn `Enter` để quay lại Menu.
3. Gõ số **`7`** rồi nhấn **`Enter`** để mở **Giao diện Quản lý Web GUI** trên trình duyệt (`http://127.0.0.1:8888`), tại đó bấm nút màu xanh **`Khoi Dong Server`**!
4. **Quan trọng khi Windows hỏi quyền mạng (*Windows Security Alert*)**:
   - Lần đầu Server chạy, Windows sẽ bật bảng hỏi cho phép **`OpenJDK Platform binary (java.exe)`** kết nối mạng → Hãy **tích chọn cả 2 ô `Private networks` và `Public networks`** rồi bấm **`Allow access`** để bạn bè kết nối được vào server!

---

### 🍎 3.2. Cài Đặt Trên macOS (Intel & Apple Silicon `M1/M2/M3/M4`)

#### Cách 1: Tải File `.zip` & Nhấn Đúp Chuột
1. Tải file **`Install_minecraft_server_v2.0.0.zip`** tại trang **[Releases](https://github.com/HoangHaoHanx/Install_minecraft_server/releases/latest)** và nhấn đúp để giải nén.
2. **Xử lý chặn Gatekeeper của macOS trong lần mở đầu tiên**:
   - Thay vì nhấn đúp chuột trái ngay, hãy **giữ phím `Control` + Click chuột phải** vào tệp **`install_macos.command`** → chọn **`Open`** → bấm **`Open`** thêm lần nữa ở hộp thoại xác nhận.
   - *(Nếu macOS đời mới vẫn báo chặn trong System Settings, hãy mở ứng dụng **Terminal**, gõ lệnh sau rồi Enter là mở được vĩnh viễn)*:
     ```bash
     cd ~/Downloads/Install_minecraft_server
     xattr -d com.apple.quarantine install_macos.command install_linux_mac.sh 2>/dev/null || true
     sh install_linux_mac.sh
     ```

#### Cách 2: Chạy Trực Tiếp 1 Dòng Trên Terminal macOS
Mở **Terminal** (`Command + Space` → gõ `Terminal`) và dán lệnh sau:
```bash
git clone https://github.com/HoangHaoHanx/Install_minecraft_server.git && cd Install_minecraft_server && sh install_linux_mac.sh
```

---

### 🐧 3.3. Cài Đặt Trên Linux Desktop & VPS + Cách Treo Server 24/7

Hỗ trợ tự động mọi bản phân phối Linux phổ biến: **Ubuntu, Debian, Linux Mint, Kali, CentOS, Rocky, AlmaLinux, Fedora, Arch Linux, Manjaro, openSUSE, Alpine Linux (`musl`), Void, Gentoo, NixOS**.

#### Cách 1: Lệnh Cài 1 Dòng Siêu Gọn (Chỉ Tải Đúng 1 File `.sh`, Không Cần Git!)
Phù hợp khi bạn chỉ muốn cài trực tiếp Server + Playit.gg + Web GUI Nhẹ nhanh nhất trên máy Linux:
```bash
mkdir -p ~/mc-server && cd ~/mc-server && curl -fsSL https://raw.githubusercontent.com/HoangHaoHanx/Install_minecraft_server/main/install_linux_mac.sh -o install_linux_mac.sh && chmod +x install_linux_mac.sh && sh install_linux_mac.sh
```
*(Nếu VPS của bạn chưa có `curl` mà chỉ có `wget`, hãy dùng lệnh này)*:
```bash
mkdir -p ~/mc-server && cd ~/mc-server && wget -qO install_linux_mac.sh https://raw.githubusercontent.com/HoangHaoHanx/Install_minecraft_server/main/install_linux_mac.sh && chmod +x install_linux_mac.sh && sh install_linux_mac.sh
```

#### Cách 2: Tải Đầy Đủ Toàn Bộ Dự Án (Kèm Cả Cấu Hình Docker `Crafty 4` & `MCSManager`)
```bash
git clone https://github.com/HoangHaoHanx/Install_minecraft_server.git
cd Install_minecraft_server
sh install_linux_mac.sh
```

#### 🔥 Bí Quyết Treo Server Chạy Ngầm 24/7 Trên VPS Linux (Tắt SSH Không Mất Server)
Nếu bạn thuê VPS Linux và chạy chế độ trực tiếp (`[8]`), khi bạn đóng cửa sổ phần mềm SSH (PuTTY / Termius / CMD), tiến trình sẽ tắt theo trừ khi bạn đặt nó trong **`tmux`** hoặc chạy qua **Docker (`[6]`)**. Cách dùng `tmux` cực dễ:
```bash
# 1. Cài tmux (Ubuntu/Debian: sudo apt install -y tmux | Alpine: apk add tmux)
# 2. Tạo một phiên chạy ngầm tên là "mc":
tmux new -s mc

# 3. Chạy bộ cài và bật Server ở mục [8] như bình thường:
sh install_linux_mac.sh

# 4. Để thoát ra ngoài (giữ Server vẫn chạy 24/7):
#    Nhấn tổ hợp phím: Ctrl + B, thả tay ra rồi bấm phím D

# 5. Bất cứ lúc nào đăng nhập lại VPS muốn xem lại Console Server:
tmux attach -t mc
```

---

### 📱 3.4. Cài Đặt Trên Điện Thoại Android (`Termux`)

Bạn hoàn toàn có thể biến một chiếc điện thoại Android thành máy chủ Minecraft nhỏ cho hội bạn chơi chung:
1. Tải ứng dụng **Termux bản chuẩn từ [F-Droid](https://f-droid.org/en/packages/com.termux/) hoặc GitHub** *(không tải bản cũ trên Google Play Store vì kho gói đã ngừng cập nhật)*.
2. Mở Termux và chạy lệnh chuẩn bị môi trường + tải bộ cài:
   ```bash
   pkg update -y && pkg upgrade -y
   pkg install -y git curl openjdk-21
   git clone https://github.com/HoangHaoHanx/Install_minecraft_server.git
   cd Install_minecraft_server
   sh install_linux_mac.sh
   ```
3. **Thiết lập khuyên dùng để điện thoại mát và không bị văng ứng dụng**:
   - Vào mục **`[9]` (Cấu hình RAM & Flags)** → Đặt `Xms = 1536`, `Xmx = 2560` (với máy 6GB–8GB RAM).
   - Chọn mục **`[2]`** → Dùng nhân **`LeafMC`** hoặc **`Fabric`** (kèm gói tối ưu `[3] -> [1]` gồm `Lithium` + `FerriteCore`).
   - Bấm thông báo Termux trên thanh trạng thái điện thoại chọn **`Acquire wakelock`** để Android không đóng băng mạng khi tắt màn hình!

---

## 🎛️ 4. Giải Thích Toàn Bộ 11 Mục Trên Menu Chính

Khi chạy `install_windows.bat` hoặc `install_linux_mac.sh`, bạn sẽ thấy 11 tùy chọn rõ ràng:

| Phím Chọn | Chức Năng | Khi Nào Cần Dùng? |
| :---: | :--- | :--- |
| **`[1]`** | **Cài Đặt Tất Cả (Full Auto)** | Lần đầu mở — tự cài trọn gói `Java + MC 1.21.11 + Fabric + Playit.gg + Web GUI + MeowIce Flags`. |
| **`[2]`** | **Cài Riêng Server MC & Loader** | Khi muốn tự chọn phiên bản (`26.3`, `26.1.2`, `1.21.11`, `1.20.1`, `1.16.5`, `1.12.2`...) và nhân server (`LeafMC`, `Paper`, `Purpur`, `Fabric`, `NeoForge`, `Forge`, `Vanilla`). |
| **`[3]`** | **Cài Riêng Gói Mod / Plugin** | Cài nhanh gói tối ưu TPS chỉ 1 nút bấm, tải theo tên trên **Modrinth**, hoặc dán link `.jar`. |
| **`[4]`** | **Cài Riêng Playit.gg Agent** | Chỉ tải riêng công cụ tạo đường hầm mở IP công khai `Playit.gg`. |
| **`[5]`** | **Giải Nén / Cập Nhật Web GUI Nhẹ** | Tạo mới hoặc khôi phục thư mục `web_panel/` và cập nhật lại file khởi chạy `start_server`. |
| **`[6]`** | **🐳 Docker Hosting Panel Chuyên Nghiệp** | Bật/Tắt/Quản lý **Crafty Controller 4 (`:8443`)** hoặc **MCSManager (`:23333`)** + Playit Container. |
| **`[7]`** | **⚡ Mở Web GUI Java Nhẹ Nội Bộ** | Mở bảng điều khiển Web siêu nhẹ tại `http://127.0.0.1:8888` (dùng cho mọi máy, không cần Docker). |
| **`[8]`** | **Khởi Động Server Ngay Trên Terminal** | Chạy thẳng Server Minecraft trên cửa sổ dòng lệnh (có hỏi bật kèm Playit.gg hay không). |
| **`[9]`** | **Cấu Hình RAM & Chọn Bộ JVM Flags** | Chỉnh mức RAM `Min/Max` và chuyển đổi giữa `MeowIce G1GC`, `MeowIce ZGC`, `Etil Flags`, `Aikar`. |
| **`[10]`** | **Chỉnh Nhanh `server.properties`** | Bật/Tắt cho phép tài khoản Cracked (`online-mode=false`), đổi số người tối đa, chế độ chơi và tên `MOTD`. |
| **`[11]`** | **Xóa Sạch Thư Mục Đã Cài** | Gỡ sạch `server/`, `runtime/`, `playit/`, `web_panel/`, `logs/` để cài lại từ đầu *(vẫn giữ an toàn thư mục sao lưu `backups/`)*. |

---

## 🐳 5. Hướng Dẫn Toàn Tập Docker Hosting Panel (Như Web Thuê Server)

Nếu bạn muốn quản lý nhiều Server Minecraft trên một giao diện Web đẳng cấp như các bên cho thuê Hosting, hãy làm theo đúng 3 bước dưới đây:

### Bước 1: Cài Đặt Docker (Nếu Máy Chưa Có)
- **Trên Windows 10 / 11 & macOS**:
  1. Tải và cài đặt **[Docker Desktop chính thức tại đây](https://www.docker.com/products/docker-desktop/)**.
  2. *(Trên Windows)*: Sau khi cài xong, khởi động lại máy và mở ứng dụng **Docker Desktop** lên đợi biểu tượng cá voi ở góc dưới chuyển sang trạng thái *Engine running* màu xanh.
- **Trên Linux / VPS (Ubuntu, Debian, CentOS, Fedora...)**:
  Chạy đúng 1 lệnh chính chủ của Docker:
  ```bash
  curl -fsSL https://get.docker.com | sh
  sudo usermod -aG docker $USER && newgrp docker
  ```

### Bước 2: Lựa Chọn A — Dùng **Crafty Controller 4** *(Khuyên Dùng Nhất)*
1. Mở bộ cài đặt → Chọn mục **`[6]`** → Chọn tiếp **`[1] Bat CRAFTY CONTROLLER 4`**.
2. Đợi Docker tải image về và tự khởi động container `mc_crafty_panel`.
3. **Cách vượt qua màn hình cảnh báo HTTPS lần đầu trên trình duyệt**:
   - Trình duyệt mở địa chỉ **`https://127.0.0.1:8443`**. Vì Crafty tự tạo chứng chỉ mã hóa SSL nội bộ (Self-signed HTTPS), trình duyệt sẽ hiện trang cảnh báo *"Kết nối của bạn không phải là kết nối riêng tư" (Your connection is not private)*.
   - Hãy bấm nút **`Nâng cao` (`Advanced`)** → bấm vào dòng **`Tiếp tục truy cập 127.0.0.1 (không an toàn)` (`Proceed to 127.0.0.1`)** là vào thẳng trang đăng nhập!
4. **Lấy Tài Khoản & Mật Khẩu Admin Mặc Định**:
   - Ngay trên cửa sổ Menu sau khi bật `[1]`, hệ thống đã tự động in ra `username` (`admin`) và `password` ngẫu nhiên!
   - Nếu lỡ đóng màn hình, bạn chỉ cần vào lại Menu **`[6]` → chọn `[2]`** (hoặc mở file `docker/crafty/config/default-creds.txt`) để xem lại mật khẩu.
5. **Tạo Server Minecraft Đầu Tiên Trong Crafty**:
   - Sau khi đăng nhập → Bấm vào biểu tượng bánh răng góc trên đổi sang mật khẩu riêng của bạn.
   - Vào **Dashboard** → Bấm **`Create New Server`** → Chọn **`Minecraft - Java`** → Chọn loại Server (`Paper`, `Fabric`, `Forge`, `Vanilla`), chọn Phiên bản (vd: `1.21.11`), đặt mức RAM → Bấm **`Build Server`** rồi ấn **`Start`**!
   - Bạn có thể chỉnh sửa mọi file trong tab **`Files`**, tải lên Modpack `.zip` rồi nhấn chuột phải chọn **`Unzip`** ngay trên Web, và tạo lịch tự động sao lưu mỗi ngày ở tab **`Schedules`**!

> [!TIP]
> **An toàn tuyệt đối cho Windows Docker Desktop**: Cấu hình `docker/crafty/docker-compose.yml` của bộ cài đã tự động lưu dữ liệu Server vào **Docker Named Volumes** (`crafty_servers`, `crafty_backups`), giúp triệt tiêu hoàn toàn lỗi hỏng map (chunk corruption) thường gặp trên ổ đĩa WSL2 của Windows!

### Bước 3: Lựa Chọn B — Dùng **MCSManager Panel** (`:23333`)
1. Mở bộ cài đặt → Chọn mục **`[6]`** → Chọn **`[3] Bat MCSMANAGER PANEL`**.
2. Mở trình duyệt vào địa chỉ **`http://127.0.0.1:23333`** và tạo tài khoản Quản trị viên trong lần đầu truy cập.
3. Nếu vào mục **Nodes (Nút máy chủ)** cần kiểm tra kết nối Daemon: địa chỉ nội bộ trong mạng Docker là `mcsm-daemon` với cổng `24444` (lấy khóa ghép nối bằng lệnh `docker logs mc_mcsmanager_daemon`).

### Bước 4: Nếu Bạn Cài Docker Panel Trên VPS Từ Xa
Mặc định để bảo mật tối đa trên máy cá nhân, cổng `:8443` (Crafty) và `:23333` (MCSManager) chỉ mở ở nội bộ `127.0.0.1`. Nếu bạn cài trên **VPS Linux** và muốn mở bằng IP công khai của VPS (`https://<IP_VPS>:8443`):
1. Vào Menu **`[6]` → chọn `[5]`** → chọn chế độ **`[2] Mo 0.0.0.0 (VPS / Mang LAN)`**.
2. Chọn lại `[1]` hoặc `[3]` để áp dụng cấu hình cổng mới, đồng thời mở cổng tương ứng trên tường lửa VPS (`ufw allow 8443/tcp` và `ufw allow 25565/tcp`) và **đổi ngay mật khẩu Admin mạnh**!

---

## ⚡ 6. Hướng Dẫn Sử Dụng Web GUI Java Nhẹ Nội Bộ (Cổng `8888`)

Khi chọn **`[7] MO WEB GUI JAVA NHE NOI BO`**, trình duyệt sẽ mở tại **`http://127.0.0.1:8888`** gồm 5 Tab trực quan:

1. **Bảng Điều Khiển & Console**:
   - Bấm **Khởi Động / Dừng / Khởi Động Lại** Server và bật/tắt **Playit.gg**.
   - Xem log trực tiếp và gõ lệnh quản trị vào ô dưới Console *(lưu ý: trên Console không cần gõ dấu `/` ở đầu — ví dụ chỉ gõ `op TenNhanVat` hoặc `gamemode creative TenNhanVat` rồi bấm Gửi Lenh)*.
2. **Phiên Bản, Loader & JDK**:
   - Bấm chọn nhanh phiên bản (`26.3`, `26.2`, `26.1.2`, `1.21.11`, `1.20.1`, `1.16.5`, `1.12.2`...) và thẻ Loader tương ứng → hệ thống hiển thị ngay bản Java sẽ tự động tải (`JDK 8`, `JDK 17` hoặc `GraalVM 25`).
3. **Kho Mod / Plugin Modrinth**:
   - Tìm kiếm trực tiếp kho Modrinth đã lọc khớp phiên bản & loader hiện tại, bấm `+` cài nhanh các gói tối ưu phổ biến, dán link `.jar` hoặc chọn file `.jar` từ máy tính/điện thoại tải lên, bật/tắt tạm thời (`.disabled`) mà không cần xóa file.
4. **Quản Lý File & Backup**:
   - Chọn sửa trực tiếp nội dung các file cấu hình văn bản trong `server/` (`server.properties`, `paper-global.yml`, `spigot.yml`, `whitelist.json`, `ops.json`...).
   - Bấm **`+ Tạo Bản Sao Lưu (.zip) Ngay`** để nén toàn bộ `world` + cấu hình cất vào thư mục `backups/` an toàn trước khi nâng cấp!
5. **JVM Flags & `server.properties`**:
   - Chỉnh thanh RAM, chọn bộ cờ tối ưu (`MeowIce G1GC/ZGC`, `Etil`, `Aikar`), bật chế độ cho tài khoản Cracked (`online-mode = false`) và đặt tên hiển thị Server (`motd`).

---

## 🌐 7. Mở IP Công Khai Với Playit.gg & Cho Điện Thoại (MCPE/Bedrock) Vào Chơi Chung

### 7.1. Mở IP Cho Máy Tính (Minecraft Java Edition)

#### Trường hợp A: Chạy bằng Web GUI Nhẹ (`[7]`) hoặc Terminal (`[8]`)
1. Bấm nút **`Bat Playit.gg`** trên Web GUI (hoặc chọn `Y` khi khởi động ở mục `[8]`).
2. Sau vài giây, một thanh thông báo màu xanh lá sẽ hiện đường link dạng **`https://playit.gg/claim/xxxxxxxx`** → Hãy bấm vào đường link đó!
3. Trên trang web Playit.gg hiện ra: bấm **Continue** → Đăng nhập miễn phí (bằng Google/Discord/Email) → Đợi vài giây để ghép nối thiết bị thành công.
4. Bấm nút **`Add Tunnel`**:
   - **Region**: Chọn `Global Anycast (Free)` (tự động định tuyến qua máy chủ châu Á gần Việt Nam nhất).
   - **Tunnel Type**: Chọn **`Minecraft Java`**.
   - **Local Address / Local Port**: Giữ nguyên `127.0.0.1` và cổng **`25565`** → bấm **`Add`**.
5. Copy dòng địa chỉ công khai Playit.gg cấp (ví dụ: `something-random.gl.joinmc.link`) gửi cho bạn bè dán vào mục *Multiplayer → Direct Connect / Add Server* là vào chơi ngay!

#### Trường hợp B: Chạy bên trong Docker Hosting Panel (`[6]`)
1. Truy cập trang tạo khóa Docker của Playit: **`https://playit.gg/account/agents/new-docker`** → Đặt tên bất kỳ và copy chuỗi **`SECRET_KEY`** dài mà trang web hiện ra.
2. Trong Menu bộ cài, vào **`[6]` → chọn `[4]`** → Chọn Stack (`[1] Crafty` hoặc `[2] MCSManager`) → Dán `SECRET_KEY` vào rồi nhấn `Enter`.
3. Quay lại trang web Playit.gg vừa nãy → Bấm **`Add Tunnel`** → Chọn **`Minecraft Java`**:
   - **LƯU Ý CỰC QUAN TRỌNG Ở Ô LOCAL ADDRESS**: Vì Playit đang chạy trong mạng Docker cùng với Panel, hãy điền **Local IP / Address** là **`crafty`** (nếu dùng Crafty Controller 4) hoặc **`mcsm-daemon`** (nếu dùng MCSManager), và **Local Port** là **`25565`**!

---

### 7.2. Cho Bạn Bè Dùng Điện Thoại / iPad (Minecraft PE / Bedrock) Vào Chơi Chung Server Java

Bạn có thể mở 1 Server duy nhất cho cả **PC (Java)** lẫn **Điện thoại (Bedrock/MCPE)** cùng vào sinh tồn chung bằng bộ đôi plugin **GeyserMC + Floodgate**:
1. Cài Server dùng nhân **`LeafMC`**, **`PaperMC`** hoặc **`Purpur`** (phiên bản mới nhất như `1.21.11`).
2. Tải 2 file plugin chính chủ sau bỏ vào thư mục `server/plugins/` (hoặc bấm *Upload file `.jar`* ở Tab 3 trên Web GUI):
   - **Geyser-Spigot**: [`https://geysermc.org/download`](https://geysermc.org/download)
   - **Floodgate-Spigot** *(giúp điện thoại vào thẳng không cần mua tài khoản Java)*: [`https://geysermc.org/download/?project=floodgate`](https://geysermc.org/download/?project=floodgate)
3. Khởi động lại Server để Geyser tự mở cổng UDP **`19132`** *(nếu dùng Docker Crafty/MCSManager, dự án đã cấu hình mở sẵn cổng `19132:19132/udp` cho bạn!)*.
4. Mở trang quản lý **Playit.gg** → Bấm **`Add Tunnel`** thêm một đường hầm thứ 2:
   - **Tunnel Type**: Chọn **`Minecraft Bedrock`** (giao thức **UDP**).
   - **Local Port**: Điền **`19132`** *(nếu chạy Docker Crafty thì Local Address điền `crafty`, Local Port `19132`)*.
5. Playit.gg sẽ cấp cho bạn một **Địa chỉ IP + Cổng số riêng** (ví dụ `xxx.gl.at.ply.gg` và Port `14923`). Bạn bè trên điện thoại vào tab *Servers → Add External Server*, điền đúng tên miền vào ô *Server Address* và điền con số cổng mới đó vào ô *Port* là vào chơi chung được ngay!

---

## ☕ 8. Cơ Chế Tự Động Multi-JDK & So Sánh MeowIce Flags vs Etil Flags

### 8.1. Bảng Tự Động Chọn Phiên Bản Java (Không Bao Giờ Lỗi Sai Đời Java)

| Nhóm Phiên Bản Minecraft | Java Tự Động Tải & Sử Dụng | Thư Mục Lưu Độc Lập | Xử Lý Tương Thích Tự Động |
| :--- | :--- | :--- | :--- |
| **`26.x` (`26.1.2`, `26.2`, `26.3`) & `1.20.5` – `1.21.11`** | **GraalVM CE 25** *(hoặc Temurin 21 trên Alpine musl / Win ARM64)* | `runtime/jdk25/` | Bật trọn bộ cờ tăng tốc `MeowIce Flags` (`G1GC` / `ZGC`) hoặc `Etil Flags`. |
| **`1.17` – `1.20.4`** *(vd: `1.20.1`, `1.18.2`)* | **Eclipse Temurin JDK 17** | `runtime/jdk17/` | Dùng G1GC chuẩn + Vector Incubator, gỡ bỏ cờ Graal 25 tránh xung đột ModLauncher. |
| **`1.7.10` – `1.16.5`** *(vd: `1.16.5`, `1.12.2`)* | **Eclipse Temurin JDK 8** | `runtime/jdk8/` | Tự nhận diện file `forge-universal.jar` đời cũ & gỡ cờ `--add-modules` vốn chưa có trên Java 8. |

### 8.2. So Sánh Chuyên Sâu: `MeowIce Flags` vs `Etil Flags`

- **MeowIce's Flags** *(Mặc định cho JDK 21/25)*: [`https://github.com/MeowIce/meowice-flags`](https://github.com/MeowIce/meowice-flags)
- **Etil's Minecraft Flags**: [`https://github.com/etil2jz/etil-minecraft-flags`](https://github.com/etil2jz/etil-minecraft-flags)

| Tiêu Chí Kỹ Thuật | `MeowIce Flags` (GraalVM CE 25) | `Etil Flags` (Adoptium / HotSpot) |
| :--- | :--- | :--- |
| **Nền tảng tối ưu** | Thiết kế riêng cho **Java 25+**, **MC 1.21+ / 26.x** và trình biên dịch JIT của **GraalVM**. | Mở rộng từ Aikar's Flags cho trình biên dịch **HotSpot C2** truyền thống. |
| **Bộ thu gom rác (GC)** | Hỗ trợ **G1GC** (`< 32GB RAM`) và **ZGC** (`-XX:+UseZGC -XX:-ZProactive` cho `>= 32GB RAM` & `>= 10 Cores`). | Chỉ dùng **G1GC** (chia 2 mức `<= 12GB` và `> 12GB RAM`). |
| **Tương thích GraalVM CE** | Đã chuẩn hóa sang `CompilerConfiguration=community`, loại bỏ cờ Enterprise gây crash. | Không sử dụng các tham số `-Djdk.graal.*`. |
| **Tương thích CPU ARM64** | Tự động lọc bỏ cờ x86 (`AVX2`, `SSE4`, `XMM`) trên Apple Silicon & VPS ARM. | Tự động lọc bỏ cờ x86 (`AVX-512`, `SSE4`, `XMM`) trên ARM64. |

---

## 🔧 9. Cẩm Nang Sửa Lỗi Thường Gặp (Troubleshooting / FAQ)

<details open>
<summary><strong>❓ 1. Bạn bè dùng TLauncher / SKLauncher / Legacy vào server bị báo "Failed to verify username" hoặc "Invalid session"?</strong></summary>

- **Nguyên nhân**: Server đang bật chế độ kiểm tra tài khoản bản quyền Microsoft (`online-mode=true`).
- **Cách sửa**:
  - Vào mục **`[10]` trên Menu** (hoặc Tab 5 trên Web GUI Nhẹ, hoặc sửa file `server.properties` trong Crafty) → Đổi **`online-mode=false`** → Lưu lại và **Khởi động lại Server**!
  - *Khuyến nghị an toàn*: Khi mở `online-mode=false` công khai trên mạng, bạn nên cài thêm plugin đăng nhập mật khẩu trong game (như `AuthMeReloaded` hoặc `LoginSecurity`) hoặc bật `white-list=true` để tránh người lạ đặt trùng tên Admin!
</details>

<details>
<summary><strong>❓ 2. Đã gửi IP Playit.gg nhưng bạn bè báo "Connection timed out" / "Can't connect to server"?</strong></summary>

Hãy kiểm tra lần lượt 3 điểm sau:
1. **Server đã khởi động xong hoàn toàn chưa?**: Nhìn vào Console phải thấy dòng `Done (xx.xs)! For help, type "help"`. Lần đầu tạo map mới sẽ mất khoảng 20–60 giây.
2. **Playit.gg đang chạy ở chế độ nào?**:
   - Nếu chạy trực tiếp trên máy: Tunnel trên trang `playit.gg` phải trỏ về `127.0.0.1` cổng **`25565`** (trùng với `server-port` trong `server.properties`).
   - Nếu chạy container Playit bên trong Docker (`[6] -> [4]`): Local Address trên web Playit phải điền là **`crafty`** (cổng `25565`) chứ không phải `127.0.0.1`!
3. **Tường lửa Windows Firewall**: Mở *Windows Defender Firewall → Allow an app through firewall* và đảm bảo `Java(TM) Platform SE binary` / `OpenJDK Platform binary` đã được tích chọn cả ô **Private** và **Public**.
</details>

<details>
<summary><strong>❓ 3. Trên Windows nhấn đúp `install_windows.bat` thấy cửa sổ hiện lên 1 giây rồi tự tắt?</strong></summary>

- **Nguyên nhân phổ biến nhất**: Bạn đang nhấn đúp trực tiếp từ bên trong cửa sổ phần mềm nén **WinRAR / 7-Zip / File Explorer Zip** mà chưa giải nén! Khi đó `install_windows.bat` không tìm thấy file `manager.ps1` đi kèm.
- **Cách sửa**: Chuột phải vào file `.zip` → chọn **Extract All...** ra một thư mục bình thường rồi mới mở `install_windows.bat`.
</details>

<details>
<summary><strong>❓ 4. Hạ phiên bản Minecraft xuống bản thấp hơn (ví dụ từ `26.3` / `1.21.11` xuống `1.20.1`) thì Server báo lỗi crash ngay lúc bật?</strong></summary>

- **Nguyên nhân**: Minecraft cho phép nâng cấp Map (`world`) từ bản cũ lên bản mới, nhưng **không cho phép hạ cấp ngược Map từ bản mới về bản cũ** (khác `DataVersion` của chunk).
- **Cách sửa**: Vào Tab **Quản Lý File & Backup** tạo 1 bản sao lưu `.zip` cất đi, sau đó xóa (hoặc đổi tên) thư mục `server/world` (cùng `world_nether`, `world_the_end` nếu có) rồi bật lại Server để tạo thế giới mới đúng phiên bản.
</details>

<details>
<summary><strong>❓ 5. Cài Mod xong bấm bật Server thì dừng lại báo "Incompatible mod set" hoặc "Missing dependency"?</strong></summary>

- **Nguyên nhân**: Hầu hết các Mod của **Fabric** đều yêu cầu cài kèm thư viện gốc **`Fabric API`** (hoặc các thư viện phụ như `Cloth Config`, `Architectury API`).
- **Cách sửa**: Đọc dòng báo tên Mod còn thiếu trong khung **Console**, sau đó qua Tab **Kho Modrinth** gõ tên thư viện đó (hoặc bấm nút `+ Fabric API` có sẵn) để tải thêm rồi bấm **Khởi Động Server** lại.
</details>

<details>
<summary><strong>❓ 6. Đi khám phá mở vùng đất mới (chunk mới) thì Server bị giật lag, Console báo "Can't keep up! Is the server overloaded?"?</strong></summary>

- **Giải pháp chuẩn như các Server lớn**:
  1. Cài Mod/Plugin **`Chunky`** (có sẵn ngay nút cài nhanh ở Tab 3 hoặc Menu `[3]`).
  2. Lúc server chưa đông người, gõ lần lượt 3 lệnh sau vào Console để tạo trước bán kính `2000` block quanh Spawn:
     ```text
     chunky world world
     chunky radius 2000
     chunky start
     ```
  3. Đợi `Chunky` chạy đủ `100%` — từ đó về sau người chơi di chuyển trong vùng đó sẽ mượt tuyệt đối `20 TPS` không còn tốn CPU sinh địa hình!
</details>

---

## 🔐 10. Bảo Mật, Cấu Trúc Mã Nguồn & Cam Kết Trách Nhiệm

### Thiết Kế Bảo Mật Mặc Định (Security By Design)
1. **Bảo vệ chống CSRF & DNS Rebinding trên Web GUI Nhẹ (`127.0.0.1:8888`)**: Tự sinh `SESSION_TOKEN` ngẫu nhiên 256-bit mỗi phiên chạy, kiểm tra đồng thời `X-MC-Token`, phương thức `POST` và header `Host`/`Origin`.
2. **Cách ly đường dẫn & Truyền luồng an toàn**: Trình sửa file giới hạn nghiêm ngặt bên trong `server/`; upload `.jar` truyền luồng nhị phân kiểm tra định dạng và giới hạn `256MB`.
3. **Chặn lộ khóa nhạy cảm**: Tệp `.gitignore` tự động bảo vệ khóa bí mật `playit.toml`, `.env` và `default-creds.txt`.

### Cấu Trúc Thư Mục Mã Nguồn Mở
```text
Install_minecraft_server/
├── src/
│   ├── WebServer.java            # Lõi HTTP Server bảo mật + CLI Installer đa nền tảng
│   └── index.html                # Giao diện Web GUI Nhẹ (Console, Modrinth, File Editor, Backups)
├── docker/
│   ├── crafty/                   # Docker Compose chuẩn cho Crafty Controller 4 + Playit.gg
│   └── mcsmanager/               # Docker Compose chuẩn cho MCSManager Web/Daemon + Playit.gg
├── scripts/
│   └── build_bundle.py           # Công cụ nén GZip+Base64 đồng bộ từ src/ vào .sh & .ps1
├── install_windows.bat           # Trình khởi chạy nhanh cho Windows 10/11
├── manager.ps1                   # Menu quản lý PowerShell cho Windows
├── install_linux_mac.sh          # Menu quản lý POSIX sh cho toàn bộ Linux, macOS & Termux
├── install_macos.command         # Tệp nhấn đúp chạy ngay trên macOS Finder (+x)
└── LICENSE                       # Giấy phép mã nguồn mở MIT
```

### Cam Kết Trách Nhiệm & Nguồn Đóng Góp
- **Minh bạch mã nguồn 100%**: Không chứa mã độc, không thu thập dữ liệu người dùng; mọi bản nhúng đều kiểm chứng đối chiếu byte-for-byte với `src/` qua lệnh `python3 scripts/build_bundle.py --check`.
- **Chỉ tải từ nguồn chính chủ**: **Mojang**, **FabricMC**, **PaperMC**, **PurpurMC**, **Winds-Studio/Leaf**, **NeoForged**, **MinecraftForge**, **Modrinth**, **GraalVM CE**, **Eclipse Adoptium**, **Playit-Cloud**, **Crafty Controller** và **MCSManager**.
- **Tác giả & Bảo trì**: **[HoangHaoHanx](https://github.com/HoangHaoHanx)** *(cùng sự hỗ trợ kỹ thuật một phần từ Google Antigravity)*.
