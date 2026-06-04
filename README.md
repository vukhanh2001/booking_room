# 🚀 CMS Project - Hệ thống Quản trị Nội dung (Spring Boot 3 + React + Observability Stack)

Dự án CMS là một ứng dụng Spring Boot 3 kết hợp với React Frontend, được hiện đại hóa toàn diện với các quy trình Containerization, quy trình CI/CD Local, triển khai Kubernetes (k3d/Helm), và tích hợp hệ thống giám sát toàn diện (Observability Stack) bao gồm ELK, Prometheus, Grafana và Elastic APM.

---

## ⚡ Hướng dẫn Chạy Nhanh (Quick Start)

Đây là cách nhanh nhất để khởi động toàn bộ hệ thống phát triển cơ bản (App + DB + Redis) bằng Docker Compose mà không cần cài đặt thủ công.

**Yêu cầu duy nhất:** Máy tính đã cài đặt **Docker Desktop**.

### Bước 1: Khởi động toàn bộ hệ thống
Mở Terminal tại thư mục gốc của dự án và chạy:
```bash
docker compose up -d --build
```

### Bước 2: Truy cập ứng dụng
Sau khi Docker hoàn tất việc build và khởi chạy (khoảng 1-2 phút), bạn có thể truy cập ngay:

*   👉 **Tài liệu API (Swagger UI):** [http://localhost:8080/api/swagger-ui.html](http://localhost:8080/api/swagger-ui.html)
*   👉 **API Base URL:** `http://localhost:8080/api`

---

## 🛠️ Chi tiết Kỹ thuật & Thành phần

### 1. Cơ chế Build Tối ưu
Dự án sử dụng **Docker Multi-stage Build** kết hợp với **BuildKit Cache Mount**:
- **Lần đầu:** Tải dependencies và build JAR (khoảng 2-3 phút).
- **Lần sau:** Chỉ mất 5-10 giây nhờ cơ chế cache thông minh, không tải lại thư viện.

### 2. Thành phần hệ thống trong Docker Compose
| Dịch vụ | Image | Cổng (Host) | Ghi chú |
| :--- | :--- | :--- | :--- |
| **CMS App** | JRE 17 (Alpine) | `8080` | Tự động build từ mã nguồn. |
| **MySQL** | MySQL 8.0 | `3306` | User/Pass: `root`/`root`. Tự động persist qua volume `mysql_data`. |
| **Redis** | Redis Alpine | `6379` | Dùng làm Cache hệ thống. |

---

## 💻 Phát triển Local (Development mà không cần Docker)

Hướng dẫn này dành cho trường hợp muốn chạy trực tiếp mã nguồn trên máy phát triển để debug hoặc phát triển tính năng mới.

### Yêu cầu cài đặt
| Công cụ | Phiên bản | Ghi chú |
|---|---|---|
| JDK | 17+ | Khuyến nghị [Eclipse Temurin](https://adoptium.net/) hoặc Oracle JDK |
| MySQL | 8.0 | Chạy local hoặc qua container `docker compose up -d mysql` |
| Redis | 6+ | Chạy local hoặc qua container `docker compose up -d redis` |
| Node.js | 18+ | Cần thiết để phát triển & chạy frontend |
| pnpm | 8+ | Trình quản lý gói cho Frontend (`npm install -g pnpm`) |

---

### Bước 1 — Khởi chạy Database & Cache
Nếu không cài MySQL và Redis trực tiếp trên hệ điều hành, cách nhanh nhất là chạy chúng qua container:
```bash
docker compose up -d mysql redis
```
Hoặc nếu đã cài MySQL natively, tạo database và user:
```sql
CREATE DATABASE cms CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'cms_user'@'localhost' IDENTIFIED BY 'cms_password';
GRANT ALL PRIVILEGES ON cms.* TO 'cms_user'@'localhost';
FLUSH PRIVILEGES;
```

---

### Bước 2 — Cấu hình Môi trường Backend
Tạo file `.env` ở thư mục gốc của backend (cùng cấp với `build.gradle`). Hệ thống sẽ tự động đọc file này khi khởi chạy.

**Nếu dùng DB chạy qua Docker Compose:**
```env
DB_URL=jdbc:mysql://localhost:3306/cms?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh
DB_USERNAME=root
DB_PASSWORD=root
DB_DRIVER=com.mysql.cj.jdbc.Driver
DB_DIALECT=org.hibernate.dialect.MySQL8Dialect

REDIS_HOST=localhost
REDIS_PORT=6379

JWT_SECRET=bXktc3VwZXItc2VjcmV0LWtleS1mb3ItYW50aWdyYXZpdHk=
```

**Nếu dùng DB cài trực tiếp (Native):**
Thay đổi thông tin `DB_USERNAME` và `DB_PASSWORD` tương ứng với tài khoản đã cấu hình ở Bước 1.

---

### Bước 3 — Chạy Backend
*   **Windows (PowerShell):** Chạy script `run-dev.ps1`. Script này được tích hợp tính năng **tự động dò tìm JDK 17+** trong các thư mục cài đặt phổ biến và Registry trên Windows, tự thiết lập biến môi trường và chạy dự án.
    ```powershell
    .\run-dev.ps1
    ```
*   **Linux / macOS:**
    ```bash
    ./gradlew bootRun
    ```
*   **IDE (IntelliJ IDEA/Eclipse):** Mở project, chạy trực tiếp class `CmsApplication`. Khuyến nghị cài thêm plugin **EnvFile** trên IntelliJ để IDE tự động nhận diện các biến cấu hình từ file `.env`.

Ứng dụng Backend sẽ sẵn sàng tại `http://localhost:8080`. Cấu hình Hibernate `ddl-auto=update` sẽ tự động cập nhật schema.

---

### Bước 4 — Khởi chạy Frontend
Di chuyển sang thư mục dự án frontend [cms-fe](../cms-fe) (nằm cùng thư mục cha với `cms`):
```bash
# Di chuyển sang thư mục frontend
cd ../cms-fe

# Cài đặt dependencies (bắt buộc dùng pnpm)
pnpm install

# Khởi động dev server
pnpm dev
```
Truy cập Frontend tại địa chỉ **`http://localhost:5173`**. Vite đã cấu hình proxy `/api` chuyển tiếp đến backend `http://localhost:8080/api` nên không bị lỗi CORS khi phát triển local.

---

## 🌱 Seed Dữ liệu Mẫu (Data Seeding)

Hệ thống cung cấp sẵn dữ liệu mẫu bao gồm phân quyền, menu phân cấp, dictionaries, settings và tài khoản mẫu để phục vụ test và phát triển nhanh chóng.

### Cách kích hoạt Data Seeding

*   **Tự động khi Startup (Môi trường Dev):**
    Bằng cách giữ cấu hình `@Bean` của `seedData` trong class [CmsApplication.java](src/main/java/com/base/cms/CmsApplication.java) hoạt động (chỉ chạy với profile `dev`).
*   **Kích hoạt thủ công qua API (Yêu cầu quyền Super Admin):**
    ```bash
    # 1. Đăng nhập lấy JWT token
    curl -X POST http://localhost:8080/api/auth/login \
      -H "Content-Type: application/json" \
      -d '{"username": "admin", "password": "admin123"}'

    # 2. Gọi API seed dữ liệu (Thay <TOKEN> bằng token lấy được ở bước trên)
    curl -X POST http://localhost:8080/api/admin/dev/seed-test-data \
      -H "Authorization: Bearer <TOKEN>"
    ```

> ⚠️ **Cảnh báo:** Quá trình seed dữ liệu sẽ **xóa sạch toàn bộ dữ liệu hiện tại** trước khi tạo lại dữ liệu mẫu. Tuyệt đối không chạy trên môi trường production.

### Cơ cấu Dữ liệu Seed
- **Tài khoản mặc định:**
  | Username | Password | Vai trò | Trạng thái | Ghi chú |
  | :--- | :--- | :--- | :--- | :--- |
  | `admin` | `admin123` | Super Admin | Hoạt động | Toàn quyền hệ thống |
  | `user1` | `user123` | User | Hoạt động | Người dùng cơ bản |
  | `moderator1` | `mod123` | Moderator | Hoạt động | Điều hành viên nội dung |
  | `partner1` | `partner123` | Partner | Hoạt động | Vai trò đối tác |
  | `customer1` | `customer123` | Customer | **Đã khóa** | Dùng để test bộ lọc tài khoản bị khóa |

- **Vai trò (6 Roles):**
  - `ROLE_SUPER_ADMIN` (Super Admin)
  - `ROLE_ADMIN` (Admin)
  - `ROLE_MODERATOR` (Moderator)
  - `ROLE_USER` (User)
  - `ROLE_PARTNER` (Partner)
  - `ROLE_CUSTOMER` (Customer)

- **Chi tiết Khác:**
  - **36 Permissions** (Quản lý User, Role, Menu, Từ điển, Bài viết, Chuyên mục, Media, Audit log, dev tool...)
  - **11 Menus** (Gồm: Bảng điều khiển, Quản lý nội dung [Bài viết, Chuyên mục, Thư viện media], Quản trị hệ thống [Người dùng, Vai trò & Quyền, Cài đặt chung, Từ điển dữ liệu, Quản lý Menu]).
    *(Lưu ý: Menu "Phân quyền" cũ đã được ẩn và tích hợp trực tiếp các chức năng gán quyền vào giao diện của trang "Vai trò & Quyền")*
  - **3 Dictionaries** (Gender, Status, User Type) và các Dictionary Items tương ứng.
  - **3 Cài đặt hệ thống** (System config dạng JSON, Email SMTP config, Financial config).

---

## ☸️ Triển khai Kubernetes & Observability Stack

Dự án tích hợp đầy đủ hệ thống Kubernetes tự động hóa phát triển (local cluster) thông qua Helm và cung cấp hệ thống Giám sát Toàn diện (Full Observability Stack).

### 📐 Kiến trúc Namespace trên K8s
*   `default`: Chạy CMS App, MySQL và Redis.
*   `logging`: Chạy Elasticsearch, Kibana, Filebeat (để thu thập và hiển thị logs).
*   `monitoring`: Chạy Prometheus & Grafana (để giám sát metrics của JVM, CPU, Request).
*   `apm`: Chạy Elastic APM Server (để theo dõi hiệu năng chi tiết của các API request, SQL execution, traces).

### 🛠️ Điều kiện chuẩn bị
1.  **Container Runtime:** Đã cài đặt và đang chạy **Docker Desktop** hoặc **Podman Desktop**.
2.  **Công cụ CLI:** Cần có `kubectl` và `helm` trong biến môi trường.

---

### Bước 1: Khởi tạo Local Kubernetes Cluster
Chạy PowerShell script dưới đây để tự động tải `k3d`, khởi tạo cluster Kubernetes cục bộ `cms-cluster` có cổng chuyển tiếp (Port Forwarding) tương thích:
```powershell
.\setup-k8s.ps1
```
*Để xóa và khởi tạo lại cluster từ đầu, sử dụng tham số `-Reset`:*
```powershell
.\setup-k8s.ps1 -Reset
```

---

### Bước 2: Deploy toàn bộ Stack
Sử dụng script `deploy.ps1` để tự động hóa build image, nạp repo Helm, tạo namespace, cài đặt và kiểm tra toàn bộ dịch vụ:
```powershell
.\deploy.ps1
```

**Các tham số tùy chọn cấu hình nâng cao:**
- `.\deploy.ps1 -OnlyCms` : Chỉ deploy CMS App (kèm MySQL và Redis), bỏ qua toàn bộ hệ thống Observability để tiết kiệm RAM.
- `.\deploy.ps1 -SkipBuild` : Sử dụng image có sẵn trên Docker Hub (`kien05071995329/cms:latest`) thay vì build lại từ mã nguồn local.
- `.\deploy.ps1 -SkipLogging` / `-SkipMonitoring` / `-SkipApm` : Bỏ qua các thành phần giám sát tương ứng.
- `.\deploy.ps1 -Down` : Xóa toàn bộ các release Helm đã cài đặt để dọn dẹp hệ thống.

---

### 🌐 Danh mục các địa chỉ dịch vụ trên Kubernetes
Sau khi deploy thành công, bạn có thể truy cập các địa chỉ sau:

| Dịch vụ | Địa chỉ truy cập | Tài khoản mặc định | Ghi chú |
| :--- | :--- | :--- | :--- |
| **CMS API Swagger** | `http://localhost:30080/api/swagger-ui.html` | — | Tài liệu & Test API trên K8s |
| **Kibana** | `http://localhost:30561` | — | Xem logs tập trung & quản trị Elasticsearch |
| **Grafana** | `http://localhost:30300` | `admin` / `admin123` | Dashboard giám sát CPU/RAM/JVM metrics |
| **Prometheus** | `http://localhost:30090` | — | Dashboard truy vấn metrics gốc |
| **Elastic APM** | `http://localhost:30561/app/apm` | — | Giám sát Performance API, DB Query, latency |

---

### ⚙️ Bật/Tắt Elastic APM linh hoạt mà không cần rebuild
Bạn có thể điều chỉnh cấu hình APM động bằng Helm command:
- **Tắt APM Agent:**
  ```powershell
  helm upgrade cms ./helm/cms --set apm.enabled=false
  ```
- **Bật APM Agent & Đổi môi trường:**
  ```powershell
  helm upgrade cms ./helm/cms --set apm.enabled=true --set apm.environment=staging
  ```

---

## 📝 Tổng kết các Cổng mạng (Port Mappings) Local

Để tránh xung đột khi chạy đồng thời, dưới đây là bảng thống kê cổng:

| Môi trường | Dịch vụ | Địa chỉ |
| :--- | :--- | :--- |
| **Local / Compose** | Frontend | `http://localhost:5173` |
| | Backend API | `http://localhost:8080/api` |
| | Swagger UI | `http://localhost:8080/api/swagger-ui.html` |
| | MySQL / Redis | `localhost:3306` / `localhost:6379` |
| **Kubernetes (K8s)** | CMS API / Swagger | `http://localhost:30080/api/swagger-ui.html` |
| | Kibana | `http://localhost:30561` |
| | Grafana | `http://localhost:30300` |
| | Prometheus | `http://localhost:30090` |
| | Elastic APM | `http://localhost:30561/app/apm` |

---

**Chúc bạn có trải nghiệm phát triển tuyệt vời với CMS Project!**