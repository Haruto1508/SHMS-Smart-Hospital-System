# SHMS — Cổng đăng nhập theo Role & Dữ liệu mẫu Test (Local Dev)

> **Lưu ý bảo mật**: Toàn bộ tài khoản và mật khẩu dưới đây **CHỈ dùng cho môi trường development local**, tuyệt đối không dùng cho production.

## 1. Hai cổng đăng nhập tách biệt (Keycloak Multi-Realm)
| Đối tượng | Portal URL | Endpoint BFF Login | Keycloak Realm | Tự đăng ký |
|---|---|---|---|---|
| **Bệnh nhân** | http://localhost:5173 | `http://localhost:8080/oauth2/authorization/keycloak` | `shms` | Có |
| **Nhân viên bệnh viện** | http://localhost:5174 | `http://localhost:8080/oauth2/authorization/keycloak-staff` | `shms-staff` | **Không** |
| **Quản trị / Quản lý** | http://localhost:5175 | `http://localhost:8080/oauth2/authorization/keycloak-staff` | `shms-staff` | **Không** |
| **Màn hình gọi số công cộng** | http://localhost:5176 | *(Không cần đăng nhập — không lộ PII)* | — | — |

## 2. Danh sách URL riêng & Tài khoản mẫu từng Role (`shms-staff`)
*(Tất cả tài khoản mẫu trong `realm-shms-staff.json` đều đã đặt `temporary: false` — đăng nhập thẳng, **không bị bắt đổi mật khẩu**.)*

| Role | URL truy cập riêng | Username mẫu | Mật khẩu (dev) | Chức năng chính |
|---|---|---|---|---|
| `RECEPTIONIST` | http://localhost:5174/receptionist | `receptionist1` | `Shms@123456` | Check-in online, đăng ký walk-in, cấp & điều phối số thứ tự |
| `DOCTOR` | http://localhost:5174/doctor | `doctor1` | `Shms@123456` | Encounter, chẩn đoán, chỉ định cận lâm sàng, ký đơn thuốc |
| `NURSE` | http://localhost:5174/nurse | `nurse1` | `Shms@123456` | Ghi nhận dấu hiệu sinh tồn (Vital Signs), hỗ trợ lấy mẫu |
| `LAB_TECHNICIAN` | http://localhost:5174/lab-technician | `labtech1` | `Shms@123456` | Lấy mẫu xét nghiệm, tạo mã `Specimen`, gửi kết quả |
| `RADIOLOGY_TECHNICIAN` | http://localhost:5174/radiology-technician | `radtech1` | `Shms@123456` | Tiếp nhận chụp X-quang/siêu âm, gửi ghi chú & hình ảnh |
| `DIAGNOSTIC_REVIEWER` | http://localhost:5174/diagnostic-reviewer | `reviewer1` | `Shms@123456` | Xác nhận, phát hành & đính chính kết quả (versioning) |
| `PHARMACIST` | http://localhost:5174/pharmacist | `pharmacist1` | `Shms@123456` | Kiểm tra hạn dùng/thu hồi, giữ tồn kho & cấp phát thuốc |
| `CASHIER` | http://localhost:5174/cashier | `cashier1` | `Shms@123456` | Tạo khoản phí, thu tiền hóa đơn (`BigDecimal`), hoàn tiền |
| `STAFF_COORDINATOR` | http://localhost:5174/staff-coordinator | `coordinator1` | `Shms@123456` | Tạo/công bố ca trực, phân công, báo nghỉ đột xuất |
| `ADMIN` | http://localhost:5175/admin | `admin1` | `Shms@123456` | Quản lý phòng khám, chính sách nghiệp vụ, duyệt bảng lương, CMS |
| `HR_MANAGER` | http://localhost:5175/hr-manager | `hrmanager1` | `Shms@123456` | Duyệt nghỉ phép, tạo bảng lương |
| `DEPARTMENT_MANAGER` | http://localhost:5175/department-manager | `deptmanager1` | `Shms@123456` | Báo cáo vận hành khoa, duyệt nghỉ phép khoa, skip task tùy chọn |

*(Ngoài ra có thể test `PATIENT` ở http://localhost:5173/patient bằng tài khoản bạn tạo/đăng ký trong realm `shms`.)*

## 3. Cách import realm & tài khoản mẫu nhân viên
1. Mở http://localhost:8180 → đăng nhập Admin Console.
2. Góc trên trái → dropdown realm → **Create Realm** → **Browse...** chọn [realm-shms-staff.json](../../infrastructure/keycloak/realm-shms-staff.json) → **Create**.
   - *(Nếu realm `shms-staff` đã tồn tại rồi, vào `shms-staff` → **Realm settings** → **Action** → **Partial import** → chọn file trên → chọn `Overwrite` để nạp thêm toàn bộ 12 tài khoản mẫu.)*
3. Mở http://localhost:5174 (hoặc http://localhost:5175) → bấm **Đăng nhập bằng Keycloak SSO** → đăng nhập bằng bất kỳ tài khoản ở bảng trên.
4. Hệ thống tự động đưa bạn vào đúng URL riêng của role đó!

## 4. Dữ liệu mẫu Database (`scripts/seed/seed-modular-dev-data.sql`)
- Script idempotent cho **Modular Monolith (`shms_db`, 14 schema)**: [seed-modular-dev-data.sql](../../scripts/seed/seed-modular-dev-data.sql).
- Bao gồm dữ liệu mẫu cho: **phòng ban/dịch vụ** (đã có sẵn qua Flyway `organization/V2__seed_organization_data.sql`), **bệnh nhân mẫu**, **khung giờ đặt lịch (`appointment.appointment_slots`)**, **hồ sơ thu ngân / thuốc / ca trực / CMS / báo cáo ngày**.
- Chạy sau khi `shms-app` (`8081`) đã khởi động lần đầu (để `ModularFlywayConfig` migrate đủ 14 schema):
  ```powershell
  Get-Content "scripts\seed\seed-modular-dev-data.sql" -Raw | docker exec -i shms-postgres psql -v ON_ERROR_STOP=1 -U postgres -d shms_db
  ```
- *(Script cũ [seed-dev-data.sql](../../scripts/seed/seed-dev-data.sql) vẫn giữ cho trường hợp multi-DB cũ.)*
