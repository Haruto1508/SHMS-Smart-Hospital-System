# SHMS — Danh sách Tài khoản & Mật khẩu Test (Local Dev)

> [!CAUTION]
> Toàn bộ tài khoản và mật khẩu dưới đây **CHỈ dùng cho môi trường development local**, tuyệt đối không sử dụng cho production.

---

## 1. Tài khoản Nhân viên & Quản trị Nội bộ (`staff-portal` — http://localhost:5174)
- **Keycloak Realm**: `shms-staff` *(không cho phép tự đăng ký)*
- **Nguồn import**: [realm-shms-staff.json](../../infrastructure/keycloak/realm-shms-staff.json)
- **Mật khẩu chung**: `Shms@123456` *(đã tắt bắt đổi mật khẩu lần đầu)*

| STT | Role | Username | Email | Họ tên | Mật khẩu | URL sau khi đăng nhập |
|---|---|---|---|---|---|---|
| 1 | `RECEPTIONIST` | `receptionist1` | `receptionist1@shms.local` | Lan Nguyen | `Shms@123456` | http://localhost:5174/receptionist |
| 2 | `DOCTOR` | `doctor1` | `doctor1@shms.local` | Minh Tran | `Shms@123456` | http://localhost:5174/doctor |
| 3 | `NURSE` | `nurse1` | `nurse1@shms.local` | Hoa Le | `Shms@123456` | http://localhost:5174/nurse |
| 4 | `LAB_TECHNICIAN` | `labtech1` | `labtech1@shms.local` | Hung Pham | `Shms@123456` | http://localhost:5174/lab-technician |
| 5 | `RADIOLOGY_TECHNICIAN` | `radtech1` | `radtech1@shms.local` | Tuan Vo | `Shms@123456` | http://localhost:5174/radiology-technician |
| 6 | `DIAGNOSTIC_REVIEWER` | `reviewer1` | `reviewer1@shms.local` | An Do | `Shms@123456` | http://localhost:5174/diagnostic-reviewer |
| 7 | `PHARMACIST` | `pharmacist1` | `pharmacist1@shms.local` | Mai Hoang | `Shms@123456` | http://localhost:5174/pharmacist |
| 8 | `CASHIER` | `cashier1` | `cashier1@shms.local` | Thao Bui | `Shms@123456` | http://localhost:5174/cashier |
| 9 | `STAFF_COORDINATOR` | `coordinator1` | `coordinator1@shms.local` | Nam Dang | `Shms@123456` | http://localhost:5174/staff-coordinator |
| 10 | `HR_MANAGER` | `hrmanager1` | `hrmanager1@shms.local` | Linh Ngo | `Shms@123456` | http://localhost:5174/hr-manager |
| 11 | `DEPARTMENT_MANAGER` | `deptmanager1` | `deptmanager1@shms.local` | Khoa Truong | `Shms@123456` | http://localhost:5174/department-manager |
| 12 | `ADMIN` | `admin1` | `admin1@shms.local` | System Admin | `Shms@123456` | http://localhost:5174/admin |

---

## 2. Tài khoản Bệnh nhân (`patient-portal` — http://localhost:5173)
- **Keycloak Realm**: `shms` *(**cho phép tự đăng ký**)*
- Realm `shms` không tạo sẵn mật khẩu cố định — hãy bấm **Đăng nhập** trên http://localhost:5173 → chọn **Register** để tự tạo tài khoản test (role mặc định: `PATIENT`).

*(Màn hình gọi số công cộng http://localhost:5176 **không cần đăng nhập**.)*

---

## 3. Hạ tầng Quản trị Local (tham khảo)
| Dịch vụ | URL | Tài khoản mặc định (`.env.example`) | Ghi chú |
|---|---|---|---|
| Keycloak Admin Console | http://localhost:8180 | `admin` / giá trị `KEYCLOAK_ADMIN_PASSWORD` trong `.env` | Dùng mật khẩu bạn đã đổi nếu đã cập nhật trên UI |
| PostgreSQL (`shms_db`) | `localhost:5432` | `shms_user` / giá trị `SHMS_DB_PASSWORD` trong `.env` | Chứa 14 schema nghiệp vụ |
| PostgreSQL superuser | `localhost:5432` | `postgres` / giá trị `POSTGRES_SUPERUSER_PASSWORD` trong `.env` | Chỉ dùng để admin / seed |

---

## 4. Cách nạp 12 tài khoản nhân viên vào Keycloak
1. Mở http://localhost:8180 → đăng nhập Admin Console.
2. Nếu **chưa có** realm `shms-staff`: góc trên trái → **Create Realm** → chọn [realm-shms-staff.json](../../infrastructure/keycloak/realm-shms-staff.json) → **Create**.
3. Nếu **đã có** realm `shms-staff`: chọn realm `shms-staff` → **Realm settings → Action → Partial import** → chọn [realm-shms-staff.json](../../infrastructure/keycloak/realm-shms-staff.json) → **Overwrite** → **Import**.

*(Xem thêm hướng dẫn luồng sử dụng & seed database tại [role-portals-and-test-accounts.md](role-portals-and-test-accounts.md).)*
