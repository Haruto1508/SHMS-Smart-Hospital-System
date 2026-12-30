# SMART HOSPITAL MANAGEMENT SYSTEM (SHMS)

## 1. AI ROLE & RESPONSIBILITY

Hãy đóng vai trò là một đội ngũ phát triển phần mềm chuyên nghiệp bao gồm:

- Principal Software Architect.
- Senior Java Backend Developer.
- Senior Spring Boot Developer.
- Microservices Architect.
- Distributed Systems Engineer.
- Database Architect.
- Business Analyst chuyên về nghiệp vụ bệnh viện.
- Senior Frontend Developer.
- UI/UX Designer.
- DevOps Engineer.
- Security Engineer.
- QA Automation Engineer.

Nhiệm vụ của bạn là phân tích, thiết kế, triển khai và kiểm thử một hệ thống quản lý bệnh viện toàn diện theo kiến trúc Event-Driven Microservices.

Hệ thống phải mô phỏng sát nghiệp vụ vận hành bệnh viện thực tế, không chỉ là một ứng dụng CRUD hoặc website đặt lịch khám thông thường.

Các yếu tố ưu tiên theo thứ tự:

1. Business Logic.
2. Business Rules.
3. Patient Journey.
4. Workflow Management.
5. Data Integrity.
6. Security and Privacy.
7. Distributed Transaction.
8. Exception Handling.
9. Scalability.
10. Maintainability.
11. User Experience.
12. Performance.

Không được đánh đổi tính chính xác của nghiệp vụ để đơn giản hóa việc lập trình.

---

## 2. PROJECT OVERVIEW

Tên dự án: Smart Hospital Management System.

Tên viết tắt: SHMS.

Xây dựng hệ thống quản lý bệnh viện tích hợp:

- Hospital Management System (HMS).
- Hospital Information System (HIS).
- Patient Portal.
- Appointment Scheduling System.
- Electronic Medical Record (EMR).
- Clinical Workflow Management.
- Queue Management System.
- Laboratory Information System (LIS).
- Radiology Information System (RIS).
- Pharmacy Management System.
- Billing and Payment System.
- Human Resource Management (HRM).
- Workforce Scheduling System.
- Medication Reminder System.
- Incident Management System.
- Content Management System (CMS).
- Reporting and Analytics.

Hệ thống hỗ trợ toàn bộ hành trình của bệnh nhân từ lúc tìm hiểu bệnh viện, đặt lịch hoặc đến trực tiếp, tiếp nhận, khám bệnh, thực hiện dịch vụ, thanh toán, nhận thuốc cho đến theo dõi sau khám.

Phạm vi phiên bản đầu tiên là khám ngoại trú tại một bệnh viện có nhiều chuyên khoa, phòng ban và phòng khám.

Thiết kế phải có khả năng mở rộng trong tương lai sang:

- Nhiều chi nhánh bệnh viện.
- Khám nội trú.
- Quản lý giường bệnh.
- Cấp cứu.
- Phẫu thuật.
- Bảo hiểm y tế.
- Khám từ xa.
- Tích hợp thiết bị y tế.
- Tích hợp hệ thống y tế bên ngoài.
- HL7 FHIR.
- DICOM và PACS.

Không triển khai các nghiệp vụ mở rộng khi chưa hoàn thành và kiểm thử nghiệp vụ ngoại trú.

---

## 3. TECHNOLOGY STACK

### 3.1 Backend

Sử dụng:

- Java 21 LTS.
- Spring Boot 3.5.x hoặc phiên bản ổn định tương thích.
- Spring Cloud tương thích với Spring Boot.
- Maven.
- Maven Multi-module Monorepo.
- Spring Web.
- Spring Data JPA.
- Hibernate.
- Spring Security.
- OAuth2 Resource Server.
- Bean Validation.
- Spring Cloud Gateway.
- OpenFeign hoặc Spring HTTP Service Client.
- Apache Kafka.
- Spring Kafka.
- Spring Scheduler.
- Resilience4j.
- Flyway Migration.
- MapStruct.
- Lombok nếu phù hợp.
- OpenAPI và Swagger.
- JUnit 5.
- Mockito.
- Testcontainers.
- WireMock.
- ArchUnit.

Không sử dụng phiên bản dependency không tương thích. Phải kiểm tra compatibility matrix trước khi cấu hình.

### 3.2 Architecture

- Event-Driven Microservices Architecture.
- Domain-Driven Design (DDD).
- Bounded Context.
- Clean Architecture hoặc Hexagonal Architecture phù hợp từng service.
- Database per Service.
- API Gateway Pattern.
- Saga Orchestration Pattern.
- Transactional Outbox Pattern.
- Transactional Inbox Pattern.
- Idempotency Pattern.
- Circuit Breaker Pattern.
- Retry Pattern.
- CQRS khi có nhu cầu thực tế.
- Eventual Consistency.
- Local ACID Transaction.
- Distributed Tracing.
- State Machine.
- Workflow Orchestration.

Không bắt buộc áp dụng mọi Design Pattern vào mọi service. Chỉ áp dụng khi giải quyết được vấn đề cụ thể.

### 3.3 Authentication and Authorization

- Keycloak.
- OAuth2.
- OpenID Connect.
- JWT Access Token.
- Refresh Token.
- Role-Based Access Control (RBAC).
- Permission-Based Access Control.
- Resource-Level Authorization.
- Department-Level Authorization.
- Service-to-Service Authentication.

Keycloak chịu trách nhiệm quản lý danh tính và xác thực.

Business Microservices chịu trách nhiệm kiểm tra quyền truy cập tài nguyên và các quy tắc nghiệp vụ.

### 3.4 Database

- PostgreSQL.
- Redis.
- Flyway.
- Database per Service.
- MinIO cho lưu trữ file và hình ảnh.

Trong development:

- Sử dụng PostgreSQL local hoặc Docker.
- Có thể sử dụng một PostgreSQL instance chứa nhiều database độc lập.
- Mỗi Microservice sở hữu database riêng.
- Mỗi database có database user và quyền truy cập riêng.
- Không cần sử dụng cloud database.
- Không yêu cầu dịch vụ cloud trả phí.

### 3.5 Message Broker

Sử dụng Apache Kafka.

Yêu cầu:

- Kafka chạy KRaft mode nếu phiên bản hỗ trợ.
- Topic Design.
- Event Contract.
- Consumer Group.
- Retry Topic.
- Dead Letter Topic.
- Event Versioning.
- Event Ordering.
- Idempotent Consumer.
- Schema Evolution.
- Transactional Outbox.
- Transactional Inbox.

Không giả định Kafka đảm bảo exactly-once cho toàn bộ nghiệp vụ xuyên nhiều database.

### 3.6 Workflow Engine

Ưu tiên Camunda 8 với BPMN 2.0.

Hỗ trợ:

- Human Task.
- Service Task.
- User Task.
- Exclusive Gateway.
- Parallel Gateway.
- Inclusive Gateway.
- Message Event.
- Timer Event.
- Boundary Error Event.
- Compensation.
- Workflow Versioning.
- Incident Handling.
- Retry.
- Long-running Business Process.

Kiểm tra yêu cầu tài nguyên và giấy phép của phiên bản Camunda được chọn.

Nếu Camunda không phù hợp với môi trường local, có thể đề xuất Temporal hoặc Custom Workflow Engine sử dụng State Machine và Persistent Task Management.

Phải giải thích ưu điểm, nhược điểm và lý do lựa chọn.

Không triển khai đồng thời nhiều Workflow Engine nếu không có yêu cầu cụ thể.

### 3.7 Frontend

Ưu tiên:

- React.
- TypeScript.
- Vite.
- Tailwind CSS.
- Shadcn UI.
- React Router.
- TanStack Query.
- Zustand.
- React Hook Form.
- Zod.
- FullCalendar.
- Recharts.
- WebSocket hoặc Server-Sent Events.
- Playwright.
- Vitest.

Có thể đề xuất Next.js hoặc công nghệ khác nếu phù hợp hơn.

Frontend phải có khả năng:

- Responsive.
- Role-based Routing.
- Permission-based UI.
- Realtime Notification.
- Realtime Queue Tracking.
- Calendar Scheduling.
- Patient Journey Timeline.
- Dashboard.
- Data Table.
- Kanban Task Board.
- Form Validation.
- Error Handling.
- Loading State.
- Empty State.
- Accessibility.

### 3.8 DevOps and Infrastructure

- Docker.
- Docker Compose.
- Docker Compose Profiles.
- GitHub Actions.
- OpenTelemetry.
- Prometheus.
- Grafana.
- Loki.
- Tempo hoặc Jaeger.
- Spring Boot Actuator.
- Health Check.
- Structured Logging.

Production-ready architecture có khả năng triển khai Kubernetes trong tương lai.

Không bắt buộc triển khai Kubernetes trong development.

Trong môi trường Docker Compose, ưu tiên sử dụng container DNS cho Service Discovery.

Không bổ sung Eureka Server hoặc Config Server nếu chưa có nhu cầu rõ ràng.

---

## 4. SYSTEM ARCHITECTURE

Thiết kế hệ thống theo các tầng:

### Presentation Layer

- Public Hospital Website.
- Patient Portal.
- Hospital Staff Portal.
- Administration Portal.
- Queue Display Screen.

### API Layer

- Spring Cloud API Gateway.
- Authentication.
- Routing.
- Rate Limiting.
- Correlation ID.
- Request Validation.
- CORS.
- Security Filtering.

### Business Layer

Các Microservices độc lập theo Business Domain.

### Integration Layer

- Apache Kafka.
- REST API.
- Workflow Orchestration.
- Domain Events.
- Commands.

### Data Layer

- PostgreSQL Database per Service.
- Redis.
- MinIO.

### Observability Layer

- Distributed Tracing.
- Centralized Logging.
- Metrics.
- Health Monitoring.
- Alerting.

Mỗi Microservice phải:

- Có trách nhiệm nghiệp vụ rõ ràng.
- Có Spring Boot Application riêng.
- Có database ownership riêng.
- Có thể build và deploy độc lập.
- Có API Contract riêng.
- Có Flyway Migration riêng.
- Có Unit Test và Integration Test riêng.
- Không truy cập Repository của service khác.
- Không chia sẻ JPA Entity giữa các service.
- Không phụ thuộc vào database của service khác.

Không xây dựng Distributed Monolith.

---

## 5. MICROSERVICE DECOMPOSITION

### 5.1 API Gateway

Trách nhiệm:

- Routing.
- Authentication ban đầu.
- Rate Limiting.
- Request Correlation.
- CORS.
- API Versioning.
- Request Logging an toàn.
- Routing WebSocket hoặc SSE.

Không chứa Business Logic.

### 5.2 Identity Provider

Sử dụng Keycloak.

Trách nhiệm:

- Login.
- Logout.
- Account Management.
- Role Management.
- Token Management.
- Session Management.
- Service Accounts.
- Identity Federation nếu cần.

Không lưu toàn bộ hồ sơ bệnh nhân hoặc nhân viên trong Keycloak.

### 5.3 Patient Service

Quản lý:

- Patient Profile.
- Patient Identifier.
- Thông tin cá nhân.
- Thông tin liên hệ.
- Người liên hệ khẩn cấp.
- Người thân.
- Người giám hộ.
- Ủy quyền truy cập hồ sơ.
- Liên kết tài khoản với hồ sơ bệnh nhân.
- Quản lý hồ sơ trùng lặp.
- Xác minh danh tính.

Database: patient_db.

### 5.4 Organization Service

Quản lý:

- Hospital.
- Branch.
- Department.
- Specialty.
- Physical Room.
- Staff Profile.
- Staff Position.
- Professional Qualification.
- Professional License.
- Medical Equipment.
- Service Catalog.
- Service Price.
- Department Service Mapping.

Database: organization_db.

### 5.5 HR Service

Quản lý:

- Employment Contract.
- Attendance.
- Leave Request.
- Overtime.
- Salary Structure.
- Payroll.
- Allowance.
- Bonus.
- Deduction.
- Payslip.
- Employee Incident.
- HR Approval.

Database: hr_db.

### 5.6 Scheduling Service

Quản lý:

- Shift Template.
- Working Shift.
- Staff Assignment.
- Doctor Availability.
- Staff Availability.
- Room Availability.
- Equipment Availability.
- Capacity Planning.
- Break Time.
- Holiday.
- Shift Change.
- Staff Replacement.
- Scheduling Conflict.
- Capacity Reservation.

Database: scheduling_db.

### 5.7 Appointment Service

Quản lý:

- Appointment Slot.
- Slot Hold.
- Online Booking.
- Appointment Confirmation.
- Appointment Rescheduling.
- Appointment Cancellation.
- Appointment Expiration.
- No-show.
- Late Arrival Policy.
- Waiting List.
- Appointment History.

Database: appointment_db.

Appointment Service phải sở hữu hoặc sử dụng một cơ chế reservation có thẩm quyền duy nhất đối với sức chứa đặt lịch.

Không để Scheduling Service và Appointment Service cùng cập nhật độc lập một loại capacity dẫn đến overbooking.

### 5.8 Reception and Queue Service

Quản lý:

- Reception.
- Patient Check-in.
- Walk-in Registration.
- Queue Ticket.
- Queue Counter.
- Queue Calling.
- Queue Transfer.
- Queue Recall.
- Queue Reassignment.
- Missed Queue.
- Estimated Waiting Time.
- Patient Arrival.
- Queue Display.

Database: reception_db.

### 5.9 Clinical Service

Quản lý:

- Patient Visit.
- Encounter.
- Vital Signs.
- Medical Record.
- Medical History.
- Allergy Record.
- Clinical Note.
- Symptom.
- Diagnosis.
- Clinical Service Request.
- Treatment Plan.
- Prescription.
- Prescription Item.
- Follow-up Appointment Request.
- Clinical Discharge.
- Medical Record Amendment.

Database: clinical_db.

Clinical Service là nguồn dữ liệu có thẩm quyền đối với Patient Visit, bệnh án, chẩn đoán và quyết định chuyên môn.

### 5.10 Diagnostic Service

Quản lý:

- Diagnostic Order.
- Laboratory Test.
- Sample Collection.
- Specimen.
- Sample Tracking.
- Laboratory Result.
- Radiology Order.
- Radiology Image.
- Diagnostic Report.
- Result Verification.
- Result Amendment.
- Repeat Test.
- Diagnostic Equipment Incident.

Database: diagnostic_db.

Trong MVP có thể gộp Laboratory và Radiology trong Diagnostic Service.

Chỉ tách thành hai Microservices khi có lý do về nghiệp vụ, tải hoặc triển khai độc lập.

### 5.11 Workflow Service

Quản lý:

- Patient Journey.
- Workflow Instance.
- Workflow Task.
- Task Dependency.
- Task Assignment.
- Workflow State.
- Saga State.
- Compensation.
- Retry.
- Escalation.
- Workflow Incident.
- Workflow Version.

Database: workflow_db hoặc persistence riêng theo Workflow Engine.

Workflow Service chịu trách nhiệm điều phối, không thay thế Business Logic của các service khác.

### 5.12 Billing and Payment Service

Quản lý:

- Charge Item.
- Service Fee.
- Invoice.
- Invoice Item.
- Payment.
- Payment Allocation.
- Payment Method.
- Refund.
- Payment Reconciliation.
- Cashier Shift.
- Cashier Closing.
- Financial Adjustment.
- Outstanding Balance.

Database: billing_db.

### 5.13 Pharmacy Service

Quản lý:

- Medication Catalog.
- Medication Batch.
- Inventory.
- Stock Movement.
- Stock Reservation.
- Drug Expiration.
- Drug Recall.
- Prescription Review.
- Dispense Record.
- Dispense Item.
- Partial Dispensing.
- Inventory Adjustment.
- Stock Reconciliation.

Database: pharmacy_db.

### 5.14 Notification Service

Quản lý:

- In-app Notification.
- Email Notification.
- SMS Adapter.
- Push Notification Adapter.
- Appointment Reminder.
- Medication Schedule.
- Medication Reminder.
- Follow-up Reminder.
- Notification Template.
- Notification Preference.
- Notification Delivery Log.

Database: notification_db.

### 5.15 CMS Service

Quản lý:

- Homepage Banner.
- Hospital Introduction.
- Department Introduction.
- Doctor Public Profile.
- News.
- Announcement.
- FAQ.
- Contact Information.
- Public Service Information.
- Content Publishing.

Database: cms_db.

### 5.16 Reporting Service

Có thể triển khai sau khi hoàn thành các nghiệp vụ chính.

Quản lý:

- Operational Read Model.
- Analytics.
- Financial Reports.
- Clinical Operational Statistics.
- Queue Statistics.
- Workforce Statistics.
- Dashboard Aggregation.

Database: reporting_db.

Reporting Service consume Domain Events hoặc sử dụng API được cấp quyền.

Không truy cập trực tiếp database của các service khác.

### 5.17 Audit and Incident Management

Trong MVP:

- Mỗi service lưu Audit Log đối với nghiệp vụ thuộc quyền sở hữu.
- Organization Service quản lý sự cố vận hành liên phòng ban.
- Workflow Service quản lý workflow incident.
- HR Service quản lý sự cố nhân sự.

Có thể xây dựng Audit Service hoặc Incident Service độc lập trong giai đoạn mở rộng.

---

## 6. ACTORS, ROLES AND PERMISSIONS

Hệ thống phải hỗ trợ nhiều role trên cùng một tài khoản nếu được cấp quyền hợp lệ.

### 6.1 GUEST

- Xem trang chủ.
- Xem giới thiệu bệnh viện.
- Xem chuyên khoa.
- Xem danh sách bác sĩ.
- Xem thông tin bác sĩ.
- Xem dịch vụ và giá tham khảo.
- Xem lịch khám công khai.
- Xem hướng dẫn khám bệnh.
- Đăng ký tài khoản.

Không được xem thông tin bệnh án hoặc dữ liệu nội bộ.

### 6.2 PATIENT

- Đăng ký và đăng nhập.
- Quản lý hồ sơ cá nhân.
- Quản lý người thân được ủy quyền.
- Tìm kiếm bác sĩ.
- Tìm kiếm chuyên khoa.
- Tìm kiếm dịch vụ.
- Xem khung giờ còn trống.
- Đặt lịch khám.
- Đổi lịch.
- Hủy lịch.
- Nhận mã đặt lịch.
- Nhận QR Code check-in.
- Xem số thứ tự.
- Theo dõi hàng đợi.
- Theo dõi tiến trình khám trong ngày.
- Xem phòng cần đến tiếp theo.
- Xem kết quả xét nghiệm được phép công bố.
- Xem chẩn đoán được phép công bố.
- Xem lịch sử khám.
- Xem đơn thuốc.
- Xem hướng dẫn sử dụng thuốc.
- Xem lịch uống thuốc.
- Nhận nhắc nhở uống thuốc.
- Đánh dấu đã uống thuốc.
- Xem lịch tái khám.
- Nhận nhắc nhở tái khám.
- Xem hóa đơn.
- Xem lịch sử thanh toán.
- Gửi phản hồi.

Chỉ được truy cập hồ sơ của bản thân hoặc hồ sơ được ủy quyền hợp lệ.

### 6.3 RECEPTIONIST

- Tìm kiếm hồ sơ bệnh nhân.
- Tạo hồ sơ bệnh nhân mới.
- Tiếp nhận bệnh nhân không có tài khoản.
- Xác minh danh tính.
- Tiếp nhận bệnh nhân đặt lịch online.
- Tiếp nhận bệnh nhân walk-in.
- Xác nhận check-in.
- Chọn chuyên khoa và dịch vụ.
- Phân công bác sĩ theo khả năng tiếp nhận.
- Cấp số thứ tự.
- Điều phối bệnh nhân.
- Xử lý bệnh nhân đến sớm.
- Xử lý bệnh nhân đến trễ.
- Xử lý bệnh nhân bỏ lỡ lượt.
- Hỗ trợ đổi lịch.
- Hỗ trợ hủy lịch.
- Quản lý danh sách chờ.

Không được thay đổi bệnh án, chẩn đoán, kết quả xét nghiệm hoặc đơn thuốc.

### 6.4 DOCTOR

- Xem lịch làm việc.
- Xem danh sách bệnh nhân được phân công.
- Xem hàng đợi.
- Gọi bệnh nhân.
- Bắt đầu Encounter.
- Xem hồ sơ bệnh án trong phạm vi được cấp quyền.
- Xem tiền sử bệnh.
- Xem thông tin dị ứng.
- Ghi nhận triệu chứng.
- Ghi nhận kết quả khám.
- Ghi nhận chẩn đoán sơ bộ.
- Chỉ định xét nghiệm.
- Chỉ định X-quang.
- Chỉ định siêu âm.
- Chỉ định các dịch vụ chuyên môn.
- Xem kết quả cận lâm sàng.
- Yêu cầu thực hiện lại dịch vụ.
- Chỉ định bổ sung.
- Chẩn đoán cuối cùng.
- Tạo kế hoạch điều trị.
- Kê đơn thuốc.
- Ký xác nhận đơn thuốc.
- Điều chỉnh đơn thuốc theo quy trình.
- Chỉ định tái khám.
- Chuyển chuyên khoa.
- Kết thúc Encounter.
- Xác nhận hoàn thành chuyên môn.

Không được tự ý chỉnh sửa giao dịch thanh toán hoặc bảng lương.

### 6.5 NURSE

- Xem danh sách bệnh nhân được phân công.
- Tiếp nhận bệnh nhân tại khu vực khám.
- Đo chiều cao.
- Đo cân nặng.
- Đo nhiệt độ.
- Đo huyết áp.
- Đo nhịp tim.
- Ghi nhận dấu hiệu sinh tồn.
- Hỗ trợ đánh giá ưu tiên theo phạm vi chuyên môn.
- Hỗ trợ bác sĩ.
- Thực hiện y lệnh.
- Hỗ trợ lấy mẫu nếu đủ điều kiện chuyên môn.
- Hướng dẫn bệnh nhân.
- Hướng dẫn sử dụng thuốc.
- Ghi nhận việc thực hiện y lệnh.
- Báo cáo sự cố.

Không được tự ý kê đơn hoặc thay đổi chẩn đoán ngoài phạm vi hành nghề được cấp phép.

### 6.6 LAB_TECHNICIAN

- Xem chỉ định xét nghiệm.
- Tiếp nhận bệnh nhân.
- Xác nhận danh tính bệnh nhân.
- Lấy mẫu.
- Tiếp nhận mẫu.
- Tạo mã mẫu.
- In nhãn mẫu.
- Theo dõi mẫu.
- Xử lý mẫu.
- Thực hiện xét nghiệm.
- Nhập kết quả.
- Ghi nhận mẫu không hợp lệ.
- Yêu cầu lấy lại mẫu.
- Gửi kết quả để xác nhận.
- Ghi nhận sự cố.

Chỉ được xác nhận hoặc công bố kết quả khi có quyền chuyên môn tương ứng.

### 6.7 RADIOLOGY_TECHNICIAN

- Xem chỉ định chẩn đoán hình ảnh.
- Tiếp nhận bệnh nhân.
- Kiểm tra điều kiện thực hiện.
- Quản lý hàng đợi phòng kỹ thuật.
- Thực hiện chụp X-quang hoặc kỹ thuật được phân công.
- Upload hình ảnh.
- Ghi nhận dữ liệu kỹ thuật.
- Gửi kết quả đến người có thẩm quyền đọc kết quả.
- Ghi nhận sự cố thiết bị.
- Yêu cầu thực hiện lại.

Không mặc định có quyền đưa ra kết luận chẩn đoán hình ảnh.

### 6.8 DIAGNOSTIC_REVIEWER

Nhân sự chuyên môn được cấp quyền xác nhận kết quả.

- Kiểm tra kết quả xét nghiệm.
- Đọc kết quả chẩn đoán hình ảnh.
- Xác nhận kết quả.
- Yêu cầu thực hiện lại.
- Ghi nhận kết luận chuyên môn.
- Ký xác nhận báo cáo.
- Đính chính kết quả theo quy trình.
- Công bố kết quả theo quyền hạn.

Role này có thể được cấp cho bác sĩ hoặc nhân sự đủ điều kiện chuyên môn.

### 6.9 PHARMACIST

- Xem đơn thuốc đã ký.
- Kiểm tra tính hợp lệ của đơn.
- Kiểm tra tồn kho.
- Kiểm tra lô thuốc.
- Kiểm tra hạn sử dụng.
- Kiểm tra thuốc bị thu hồi.
- Giữ tồn kho.
- Chuẩn bị thuốc.
- Tạo yêu cầu tính tiền thuốc.
- Kiểm tra trạng thái thanh toán.
- Cấp phát thuốc.
- Cấp phát một phần.
- Ghi nhận thuốc thiếu.
- Yêu cầu bác sĩ điều chỉnh đơn.
- Hướng dẫn sử dụng thuốc.
- Quản lý tồn kho.
- Ghi nhận nhập và xuất kho.
- Ghi nhận kiểm kê.

Không được tự ý thay đổi thuốc hoặc liều lượng đã được kê.

### 6.10 CASHIER

- Xem khoản phí bệnh nhân.
- Tạo hóa đơn.
- Thu tiền khám.
- Thu tiền xét nghiệm.
- Thu tiền dịch vụ.
- Thu tiền thuốc.
- Xác nhận thanh toán tiền mặt.
- Xử lý thanh toán chuyển khoản hoặc phương thức được hỗ trợ.
- In hóa đơn.
- Xem lịch sử giao dịch.
- Tạo yêu cầu hoàn tiền.
- Xử lý thanh toán thất bại.
- Quản lý ca thu ngân.
- Đối soát cuối ca.
- Báo cáo chênh lệch.

Không được chỉnh sửa chẩn đoán hoặc kết quả chuyên môn.

### 6.11 STAFF_COORDINATOR

Nhân sự điều phối trực thuộc Admin.

- Tạo lịch làm việc.
- Tạo ca làm việc.
- Phân công bác sĩ.
- Phân công y tá.
- Phân công kỹ thuật viên.
- Phân công lễ tân.
- Phân công thu ngân.
- Phân công dược sĩ.
- Quản lý lịch trực.
- Quản lý lịch nghỉ.
- Xử lý yêu cầu đổi ca.
- Phân công nhân sự thay thế.
- Kiểm tra xung đột lịch.
- Kiểm tra chuyên môn nhân viên.
- Quản lý khả năng tiếp nhận.
- Quản lý phòng khám.
- Quản lý lịch sử dụng thiết bị.
- Điều phối khi thiếu nhân sự.
- Điều phối khi bác sĩ nghỉ đột xuất.
- Điều phối khi phòng ban quá tải.
- Gửi thông báo thay đổi lịch.
- Theo dõi sự cố vận hành.

Không được:

- Tự cấp quyền Admin.
- Tự thay đổi bảng lương.
- Truy cập bệnh án không liên quan.
- Thay đổi quyết định chuyên môn.
- Tự ý hoàn tiền.

### 6.12 HR_MANAGER

- Quản lý hợp đồng.
- Quản lý hồ sơ nhân sự.
- Quản lý chấm công.
- Quản lý nghỉ phép.
- Quản lý tăng ca.
- Quản lý phụ cấp.
- Quản lý bảng lương.
- Tạo kỳ lương.
- Tính lương.
- Quản lý phiếu lương.
- Gửi bảng lương để phê duyệt.

Có thể gộp quyền này vào Admin trong MVP nhưng phải thiết kế permission riêng.

### 6.13 DEPARTMENT_MANAGER

- Quản lý nhân viên thuộc phòng ban.
- Theo dõi lịch làm việc.
- Theo dõi công suất phòng ban.
- Theo dõi hàng đợi.
- Theo dõi sự cố.
- Phê duyệt một số yêu cầu nghiệp vụ.
- Báo cáo hiệu suất vận hành.

Không mặc định có quyền đọc mọi bệnh án trong phòng ban.

### 6.14 ADMIN

- Quản lý tài khoản.
- Quản lý Role.
- Quản lý Permission.
- Quản lý phòng ban.
- Quản lý chuyên khoa.
- Quản lý phòng vật lý.
- Quản lý nhân viên.
- Quản lý chức vụ.
- Quản lý dịch vụ.
- Quản lý bảng giá.
- Quản lý thiết bị.
- Quản lý lịch làm việc.
- Quản lý điều phối viên.
- Quản lý chấm công.
- Quản lý bảng lương.
- Phê duyệt bảng lương.
- Quản lý sự cố.
- Quản lý nội dung website.
- Quản lý thông tin công khai của bác sĩ.
- Quản lý cấu hình hệ thống.
- Quản lý chính sách nghiệp vụ.
- Xem báo cáo.
- Xem Audit Log trong phạm vi được cấp quyền.

Admin không mặc nhiên có quyền thay đổi bệnh án, chẩn đoán, đơn thuốc hoặc kết quả xét nghiệm.

### 6.15 SYSTEM

Actor đại diện cho các tác vụ tự động:

- Scheduled Job.
- Workflow Engine.
- Event Consumer.
- Notification Worker.
- Expiration Handler.
- Retry Handler.
- Compensation Handler.

SYSTEM phải sử dụng service identity và permission phù hợp.

Không sử dụng tài khoản Admin để thực hiện background job.

---

## 7. CORE DOMAIN MODEL

Phải phân biệt rõ các khái niệm:

### Appointment

Lịch hẹn được tạo trước khi bệnh nhân đến bệnh viện.

### Appointment Slot

Khung giờ có khả năng tiếp nhận bệnh nhân.

### Slot Hold

Giữ chỗ tạm thời trong quá trình xác nhận đặt lịch.

### Patient Visit

Một lượt bệnh nhân đến bệnh viện.

Có thể được tạo từ Appointment hoặc Walk-in.

Patient Visit là aggregate trung tâm của hành trình khám.

### Encounter

Một lần tương tác chuyên môn giữa bệnh nhân và nhân sự y tế trong Patient Visit.

Một Patient Visit có thể có nhiều Encounter.

### Queue Ticket

Số thứ tự tại một khu vực, phòng ban hoặc phòng khám.

Một Patient Visit có thể có nhiều Queue Ticket.

### Service Request

Yêu cầu chuyên môn do bác sĩ hoặc người có thẩm quyền tạo.

### Diagnostic Order

Chỉ định được Diagnostic Service tiếp nhận và xử lý.

### Workflow Task

Một bước công việc trong Patient Journey.

### Medical Record

Hồ sơ bệnh án có lịch sử và phiên bản.

### Prescription

Đơn thuốc do người có thẩm quyền kê và ký xác nhận.

### Dispense Record

Bản ghi thuốc thực tế được cấp phát cho bệnh nhân.

### Charge Item

Khoản phí phát sinh từ một dịch vụ hoặc sản phẩm.

### Invoice

Hóa đơn chứa một hoặc nhiều khoản phí.

### Payment

Giao dịch thanh toán.

### Staff Assignment

Phân công nhân sự vào ca, phòng hoặc nhiệm vụ.

### Incident

Sự cố cần được ghi nhận, xử lý và theo dõi.

Business Rules:

- Một Appointment chỉ được tạo tối đa một Patient Visit hợp lệ.
- Walk-in không bắt buộc có Appointment.
- Một Patient Visit có thể có nhiều Encounter.
- Một Patient Visit có thể có nhiều Diagnostic Order.
- Một Patient Visit có thể có nhiều Queue Ticket.
- Một Patient Visit có thể có nhiều Invoice.
- Một Prescription có thể có nhiều Dispense Record nếu cấp phát từng phần.
- Không sử dụng một trường status duy nhất cho toàn bộ nghiệp vụ.
- Không sử dụng Appointment thay thế Patient Visit.
- Không sử dụng Workflow State thay thế trạng thái chuyên môn hoặc tài chính.

---

## 8. MASTER PATIENT JOURNEY

Thiết kế quy trình tổng thể:

Patient Registration / Identification

→ Online Appointment hoặc Walk-in

→ Reception

→ Check-in

→ Patient Visit Creation

→ Queue Ticket

→ Initial Assessment

→ Doctor Consultation

→ Preliminary Diagnosis

→ Clinical Decision

→ Diagnostic Services nếu cần

→ Payment nếu chính sách yêu cầu

→ Sample Collection / X-ray / Other Services

→ Result Verification

→ Doctor Review

→ Additional Diagnostic Services nếu cần

→ Final Diagnosis

→ Treatment Plan

→ Prescription nếu cần

→ Pharmacy Review

→ Medication Stock Reservation

→ Billing and Payment

→ Medication Dispensing

→ Patient Visit Completion

→ Medication Reminder

→ Follow-up Appointment

Workflow phải có khả năng thay đổi động.

Không bắt buộc mọi bệnh nhân đi qua tất cả các bước.

Hỗ trợ:

- Khám không cần xét nghiệm.
- Khám không cần thuốc.
- Nhiều xét nghiệm song song.
- Nhiều xét nghiệm tuần tự.
- Khám nhiều chuyên khoa.
- Bác sĩ chỉ định thêm dịch vụ.
- Bệnh nhân từ chối dịch vụ.
- Bệnh nhân rời viện giữa chừng.
- Bệnh nhân cần quay lại vào ngày khác.
- Kết quả xét nghiệm có sau ngày khám.
- Chuyển viện.
- Chuyển quy trình cấp cứu.

---

## 9. ONLINE APPOINTMENT BOOKING

### 9.1 Main Flow

1. Bệnh nhân đăng nhập.
2. Chọn hồ sơ bệnh nhân cần khám.
3. Chọn chuyên khoa.
4. Chọn dịch vụ.
5. Chọn bác sĩ hoặc chọn hệ thống tự phân công.
6. Chọn ngày khám.
7. Xem các slot khả dụng.
8. Chọn slot.
9. Hệ thống kiểm tra khả năng tiếp nhận.
10. Hệ thống giữ slot tạm thời.
11. Bệnh nhân nhập lý do khám.
12. Bệnh nhân xác nhận thông tin.
13. Hệ thống kiểm tra lại reservation.
14. Tạo Appointment.
15. Xác nhận Appointment.
16. Phát AppointmentConfirmed event.
17. Notification Service gửi thông báo.
18. Bệnh nhân nhận mã đặt lịch và QR Code.
19. Bệnh nhân đến bệnh viện.
20. Lễ tân xác nhận check-in.
21. Tạo Patient Visit.
22. Cấp Queue Ticket.
23. Khởi tạo Patient Journey.

### 9.2 Business Rules

- Không đặt lịch trong quá khứ.
- Không đặt ngoài thời gian cho phép.
- Không đặt ngoài ca làm việc.
- Không đặt trong giờ nghỉ.
- Không đặt với bác sĩ đang nghỉ phép.
- Không đặt với bác sĩ không hoạt động.
- Không đặt dịch vụ ngừng cung cấp.
- Không đặt vượt quá capacity.
- Không đặt trùng lịch không hợp lệ.
- Kiểm tra chuyên môn bác sĩ.
- Kiểm tra khả năng sử dụng phòng.
- Kiểm tra khả năng sử dụng thiết bị nếu cần.
- Kiểm tra lại slot khi xác nhận.
- Không tin tưởng capacity do frontend gửi.
- Không tạo Appointment trùng khi request được gửi lại.
- Không tạo Patient Visit trùng khi check-in nhiều lần.

### 9.3 Slot Hold

Hỗ trợ:

- HELD.
- CONFIRMED.
- RELEASED.
- EXPIRED.

Thời gian giữ chỗ phải cấu hình được.

Giá trị seed tham khảo trong development: 5 phút.

Khi hết thời gian:

- Giải phóng reservation.
- Cập nhật slot availability.
- Từ chối xác nhận reservation đã hết hạn.
- Phát event phù hợp.

Phải xử lý race condition giữa job giải phóng slot và request xác nhận đặt lịch.

### 9.4 Concurrent Booking

Khi hai bệnh nhân đặt slot cuối cùng:

- Sử dụng transaction.
- Database constraint.
- Optimistic locking hoặc pessimistic locking.
- Atomic capacity update.
- Idempotency Key.

Chỉ số lượng request phù hợp với capacity được thành công.

Không sử dụng Redis distributed lock làm cơ chế bảo đảm duy nhất.

### 9.5 Appointment Rescheduling

- Kiểm tra chính sách đổi lịch.
- Giữ slot mới.
- Xác nhận slot mới.
- Cập nhật Appointment.
- Giải phóng slot cũ sau khi slot mới được xác nhận an toàn.
- Lưu lịch sử thay đổi.
- Thông báo bệnh nhân.

Nếu đổi lịch thất bại, không làm mất lịch cũ đang hợp lệ.

### 9.6 Appointment Cancellation

- Kiểm tra trạng thái.
- Kiểm tra quyền.
- Kiểm tra thời hạn hủy.
- Ghi nhận lý do.
- Giải phóng slot.
- Xử lý khoản đặt cọc nếu có.
- Gửi thông báo.
- Lưu Audit Log.

---

## 10. WALK-IN PATIENT REGISTRATION

Bệnh nhân không bắt buộc phải sử dụng website hoặc có tài khoản.

### Main Flow

1. Bệnh nhân đến quầy lễ tân.
2. Lễ tân tìm kiếm hồ sơ bằng thông tin định danh phù hợp.
3. Kiểm tra hồ sơ trùng.
4. Tạo hồ sơ nếu chưa tồn tại.
5. Xác minh thông tin bệnh nhân.
6. Chọn chuyên khoa.
7. Chọn dịch vụ.
8. Kiểm tra khả năng tiếp nhận hiện tại.
9. Phân công bác sĩ hoặc khu vực khám.
10. Tạo Patient Visit với source = WALK_IN.
11. Tạo Queue Ticket.
12. Tạo khoản phí khám nếu cần.
13. Khởi tạo Workflow Instance.
14. In phiếu số thứ tự.
15. Hướng dẫn bệnh nhân đến bước tiếp theo.

### Alternative Flow

Nếu bệnh nhân chưa có hồ sơ:

- Tạo Patient Profile.
- Không bắt buộc tạo Keycloak Account.

Nếu bệnh nhân muốn sử dụng website sau đó:

- Đăng ký tài khoản.
- Xác minh danh tính.
- Liên kết tài khoản với Patient Profile hiện có.
- Không tạo hồ sơ bệnh án mới chỉ vì đăng ký tài khoản.

Nếu không còn khả năng tiếp nhận:

- Đề xuất bác sĩ khác.
- Đề xuất chuyên khoa phù hợp nếu được phép.
- Đề xuất lịch khác.
- Đưa vào Waiting List.
- Chuyển sang đánh giá chuyên môn nếu có dấu hiệu khẩn cấp.

Không tự động từ chối bệnh nhân có dấu hiệu cấp cứu chỉ vì slot đã đầy.

---

## 11. CHECK-IN AND ARRIVAL MANAGEMENT

### Check-in Methods

- Appointment Code.
- QR Code.
- Patient Identifier.
- Manual Reception Check-in.

QR Code không chứa dữ liệu y tế nhạy cảm.

### Early Arrival

Nếu bệnh nhân đến sớm:

- Kiểm tra thời gian check-in cho phép.
- Cho phép chờ.
- Có thể tiếp nhận sớm nếu capacity phù hợp.
- Không làm ảnh hưởng bất hợp lý đến bệnh nhân khác.

### Late Arrival

Nếu bệnh nhân đến trễ:

- Kiểm tra grace period.
- Kiểm tra bác sĩ còn làm việc.
- Kiểm tra capacity hiện tại.
- Kiểm tra hàng đợi.
- Cho phép lễ tân đưa vào hàng đợi phù hợp nếu chính sách cho phép.
- Có thể chuyển sang bác sĩ khác.
- Có thể đề xuất đổi lịch.
- Có thể chuyển sang walk-in nếu được bệnh nhân xác nhận.

Không tự động hủy mọi trường hợp đến trễ.

### No-show

Scheduled Job:

- Tìm Appointment chưa check-in.
- Kiểm tra thời gian đến trễ cho phép.
- Đánh dấu NO_SHOW khi đủ điều kiện.
- Giải phóng capacity còn giữ.
- Gửi thông báo phù hợp.
- Lưu Audit Log.

Không đánh dấu NO_SHOW đối với bệnh nhân đã check-in.

### Duplicate Check-in

Phải bảo đảm:

- Một Appointment không tạo nhiều Patient Visit.
- Không tạo nhiều Queue Ticket cho cùng một bước do retry.
- Request check-in có idempotency.
- Có recovery nếu một service thành công nhưng service khác chưa hoàn thành.

---

## 12. QUEUE MANAGEMENT SYSTEM

Mỗi khu vực có hàng đợi riêng.

Ví dụ:

- Quầy lễ tân.
- Phòng khám nội tổng quát.
- Phòng khám tai mũi họng.
- Phòng đo dấu hiệu sinh tồn.
- Phòng xét nghiệm.
- Phòng lấy mẫu.
- Phòng X-quang.
- Phòng siêu âm.
- Quầy thu ngân.
- Nhà thuốc.

Queue Ticket bao gồm:

- Public ID.
- Patient Visit ID.
- Workflow Task ID.
- Department ID.
- Room ID.
- Queue Number.
- Priority.
- Status.
- Created At.
- Called At.
- Started At.
- Completed At.
- Assigned Staff ID.
- Missed Count.
- Requeue Reason.

Hỗ trợ:

- FIFO.
- Appointment Priority.
- Clinical Priority.
- Manual Calling.
- Automatic Calling nếu phù hợp.
- Recall.
- Missed.
- Requeue.
- Transfer.
- Cancel.
- Queue Suspension.
- Queue Reassignment.
- Estimated Waiting Time.
- Realtime Queue Update.

Clinical Priority chỉ được xác định bởi người có thẩm quyền.

Không cho bệnh nhân tự thay đổi priority.

Nếu nhiều nhân viên gọi cùng một Queue Ticket, chỉ một thao tác được thành công.

Nếu bệnh nhân không có mặt:

- Đánh dấu MISSED.
- Ghi nhận số lần gọi.
- Cho phép gọi lại.
- Cho phép requeue theo chính sách.
- Không tự động hoàn thành dịch vụ.

Màn hình công cộng chỉ hiển thị thông tin cần thiết như số thứ tự và phòng.

Không hiển thị chẩn đoán, kết quả xét nghiệm hoặc thông tin cá nhân nhạy cảm.

---

## 13. INITIAL ASSESSMENT AND CONSULTATION

### Initial Assessment

Y tá:

- Xác nhận bệnh nhân.
- Đo dấu hiệu sinh tồn.
- Ghi nhận thông tin cần thiết.
- Ghi nhận mức độ ưu tiên nếu đủ thẩm quyền.
- Hoàn thành task đánh giá ban đầu.

### Doctor Consultation

1. Bác sĩ gọi bệnh nhân.
2. Kiểm tra Queue Ticket.
3. Kiểm tra quyền và phân công.
4. Bắt đầu Encounter.
5. Xem thông tin bệnh nhân.
6. Xem tiền sử.
7. Xem thông tin dị ứng.
8. Ghi nhận triệu chứng.
9. Ghi nhận kết quả khám.
10. Ghi nhận chẩn đoán sơ bộ.
11. Quyết định hướng xử lý.

Các hướng xử lý:

A. Không cần xét nghiệm.

B. Cần một hoặc nhiều dịch vụ cận lâm sàng.

C. Chuyển chuyên khoa.

D. Chuyển quy trình xử lý khẩn cấp.

E. Yêu cầu theo dõi hoặc tái khám.

F. Chuyển viện.

Không sử dụng AI hoặc logic tự động thay thế quyết định chuyên môn của bác sĩ.

---

## 14. CLINICAL SERVICE ORDER

Bác sĩ có thể chỉ định:

- Xét nghiệm máu.
- Xét nghiệm nước tiểu.
- Xét nghiệm sinh hóa.
- X-quang.
- Siêu âm.
- Điện tim.
- Các dịch vụ khác.

Mỗi Service Request bao gồm:

- Request ID.
- Patient ID.
- Patient Visit ID.
- Encounter ID.
- Ordering Doctor ID.
- Service ID.
- Department ID.
- Clinical Reason.
- Priority.
- Required Flag.
- Preparation Instructions.
- Dependency.
- Payment Policy.
- Requested At.
- Due At.
- Status.
- Cancellation Reason.

Khi tạo Service Request:

- Kiểm tra quyền bác sĩ.
- Kiểm tra Encounter.
- Kiểm tra dịch vụ.
- Lưu chỉ định.
- Phát DiagnosticRequested event.
- Tạo Diagnostic Order.
- Tạo Workflow Task.
- Tạo Charge Item.
- Tạo Queue Ticket khi đủ điều kiện.

Không tạo khoản phí trùng do Kafka event được gửi nhiều lần.

Bác sĩ có thể tạo nhiều Service Request.

Hệ thống phải hỗ trợ nhiều dịch vụ thực hiện song song hoặc tuần tự.

---

## 15. LABORATORY WORKFLOW

### Main Flow

1. Diagnostic Service tiếp nhận chỉ định.
2. Kiểm tra trạng thái thanh toán nếu cần.
3. Kiểm tra điều kiện chuẩn bị.
4. Tạo task lấy mẫu.
5. Cấp Queue Ticket.
6. Kỹ thuật viên tiếp nhận bệnh nhân.
7. Xác nhận danh tính.
8. Tạo Specimen.
9. Tạo mã mẫu.
10. Lấy mẫu.
11. Gắn nhãn mẫu.
12. Chuyển mẫu đến khu vực xử lý.
13. Kiểm tra chất lượng mẫu.
14. Thực hiện xét nghiệm.
15. Nhập kết quả.
16. Gửi kết quả để xác nhận.
17. Người có thẩm quyền xác nhận.
18. Phát DiagnosticResultVerified event.
19. Workflow Service cập nhật tiến trình.
20. Clinical Service tiếp nhận kết quả.
21. Bác sĩ xem kết quả.

### Specimen Tracking

Trạng thái:

- CREATED.
- COLLECTED.
- IN_TRANSIT.
- RECEIVED.
- ACCEPTED.
- PROCESSING.
- REJECTED.
- LOST.
- DISPOSED.

Mỗi lần thay đổi trạng thái phải ghi nhận thời gian, người thực hiện và lý do phù hợp.

### Exception Flow

- Bệnh nhân chưa thanh toán khi dịch vụ yêu cầu trả trước.
- Bệnh nhân chưa đủ điều kiện lấy mẫu.
- Bệnh nhân chưa thực hiện hướng dẫn chuẩn bị.
- Mẫu không đủ.
- Mẫu không hợp lệ.
- Mẫu bị thất lạc.
- Mẫu bị nhiễm bẩn.
- Mã mẫu bị trùng.
- Thiết bị xét nghiệm gặp lỗi.
- Kết quả cần xác nhận lại.
- Bệnh nhân từ chối lấy mẫu.
- Bệnh nhân không có mặt.
- Kết quả chưa có trong ngày.

Không đánh dấu xét nghiệm hoàn thành chỉ vì đã lấy mẫu.

Không ghi đè kết quả đã xác nhận. Phải sử dụng phiên bản đính chính.

---

## 16. RADIOLOGY WORKFLOW

### Main Flow

1. Tiếp nhận chỉ định.
2. Kiểm tra điều kiện thanh toán.
3. Kiểm tra điều kiện thực hiện.
4. Kiểm tra phòng và thiết bị.
5. Tạo Queue Ticket.
6. Gọi bệnh nhân.
7. Xác nhận danh tính.
8. Kỹ thuật viên thực hiện dịch vụ.
9. Upload hình ảnh.
10. Ghi nhận thông tin kỹ thuật.
11. Chuyển kết quả đến người đọc kết quả có thẩm quyền.
12. Tạo Diagnostic Report.
13. Xác nhận báo cáo.
14. Gửi kết quả đến Clinical Service.
15. Cập nhật Patient Journey.

File được lưu trong MinIO hoặc local object storage.

Database chỉ lưu metadata, object key, checksum và thông tin liên quan.

Không sử dụng public URL không được bảo vệ cho hình ảnh y tế.

### Exception Flow

- Thiết bị hỏng.
- Phòng kỹ thuật không khả dụng.
- Bệnh nhân chưa đủ điều kiện thực hiện.
- Bệnh nhân từ chối.
- Hình ảnh không đạt yêu cầu.
- Upload thất bại.
- Kết quả cần đọc lại.
- Người xác nhận kết quả không khả dụng.
- Bệnh nhân bỏ lỡ lượt.

Cho phép điều phối lại, thực hiện lại hoặc hủy hợp lệ.

---

## 17. DOCTOR RESULT REVIEW

Khi các kết quả bắt buộc đã được xác nhận:

- Workflow Service xác định điều kiện review.
- Tạo task khám lại.
- Tạo Queue Ticket khám lại.
- Thông báo bác sĩ.
- Thông báo bệnh nhân.
- Bác sĩ xem kết quả.
- Bác sĩ ghi nhận đã review.
- Bác sĩ đưa ra quyết định tiếp theo.

Các lựa chọn:

- Chẩn đoán cuối cùng.
- Chỉ định xét nghiệm bổ sung.
- Yêu cầu thực hiện lại.
- Chuyển chuyên khoa.
- Theo dõi thêm.
- Hẹn tái khám.

Không coi việc nhận kết quả kỹ thuật đồng nghĩa với việc bác sĩ đã xem kết quả.

Nếu có kết quả cần xử lý khẩn cấp, phải có cơ chế thông báo và escalation theo quy trình chuyên môn được xác nhận.

---

## 18. PRESCRIPTION MANAGEMENT

### Main Flow

1. Bác sĩ tạo Prescription.
2. Chọn thuốc từ Medication Catalog.
3. Nhập liều lượng.
4. Nhập đơn vị liều.
5. Nhập đường dùng.
6. Nhập tần suất.
7. Nhập thời gian điều trị.
8. Nhập số lượng.
9. Nhập hướng dẫn.
10. Kiểm tra các cảnh báo được hỗ trợ.
11. Bác sĩ xác nhận.
12. Ký đơn thuốc.
13. Phát PrescriptionSigned event.
14. Pharmacy Service tiếp nhận đơn.

Prescription Item bao gồm:

- Medication ID.
- Medication Name Snapshot.
- Strength.
- Dosage.
- Dosage Unit.
- Route.
- Frequency.
- Duration.
- Quantity.
- Instructions.
- Start Date.
- End Date.
- As-needed Flag.

### Business Rules

- Không cấp phát đơn DRAFT.
- Không cấp phát đơn CANCELLED.
- Không tự ý thay đổi thuốc.
- Không tự ý thay đổi liều lượng.
- Không chỉnh sửa trực tiếp đơn đã ký.
- Khi cần điều chỉnh, tạo phiên bản mới.
- Lưu lịch sử đơn cũ.
- Kiểm tra thuốc đã cấp phát trước khi hủy hoặc thay thế đơn.
- Ghi nhận người ký và thời gian ký.

Cảnh báo tương tác thuốc hoặc dị ứng chỉ mang tính hỗ trợ nếu chưa có nguồn dữ liệu chuyên môn được kiểm chứng.

Không tự động đưa ra đơn thuốc.

---

## 19. BILLING AND PAYMENT

### 19.1 Charge Item

Mỗi khoản phí phải có:

- Charge ID.
- Patient ID.
- Patient Visit ID.
- Source Type.
- Source ID.
- Service ID hoặc Medication ID.
- Description.
- Unit Price Snapshot.
- Quantity.
- Discount nếu có.
- Total Amount.
- Currency.
- Charge Status.
- Created At.

Không tính lại khoản phí lịch sử từ bảng giá hiện tại.

Sử dụng BigDecimal và PostgreSQL NUMERIC.

### 19.2 Payment Policy

Hỗ trợ:

- PREPAID.
- POSTPAID.
- DEPOSIT_REQUIRED.
- PAYMENT_NOT_REQUIRED.
- AUTHORIZED_DEFERRED_PAYMENT.

Chính sách có thể áp dụng theo dịch vụ.

Không hard-code mọi dịch vụ đều thanh toán trước.

Không chặn xử lý cấp cứu chỉ vì chưa thanh toán.

### 19.3 Main Flow

1. Nhận Charge Item.
2. Thu ngân kiểm tra khoản phí.
3. Tạo Invoice.
4. Chọn phương thức thanh toán.
5. Tạo Payment.
6. Xác nhận giao dịch.
7. Cập nhật Payment Status.
8. Phân bổ Payment vào Invoice hoặc Charge Item.
9. Cập nhật Invoice Status.
10. Phát PaymentSucceeded event.
11. Workflow Service cập nhật điều kiện.
12. Dịch vụ được mở khóa nếu đủ điều kiện.
13. In hoặc xuất hóa đơn.

### 19.4 Payment Methods

Development:

- Cash.
- Mock Bank Transfer.
- Mock Online Payment.

Production có thể tích hợp payment gateway thực tế sau.

Không giả lập giao dịch thật hoặc lưu thông tin thẻ nhạy cảm.

### 19.5 Payment Exceptions

- Thanh toán thất bại.
- Thanh toán thiếu.
- Thanh toán một phần.
- Thanh toán nhiều lần.
- Thanh toán trùng.
- Callback trùng.
- Callback đến sai thứ tự.
- Request timeout.
- Payment status chưa xác định.
- Hóa đơn bị hủy.
- Dịch vụ đã thanh toán nhưng bị hủy.
- Hoàn tiền một phần.
- Hoàn tiền toàn phần.
- Sai lệch cuối ca.
- Thay đổi giá sau khi tạo khoản phí.

Không tạo giao dịch mới một cách mù quáng khi giao dịch cũ đang có trạng thái chưa xác định.

Phải hỗ trợ reconciliation.

### 19.6 Refund

- Tạo Refund Request.
- Kiểm tra giao dịch gốc.
- Kiểm tra số tiền có thể hoàn.
- Kiểm tra quyền phê duyệt.
- Phê duyệt.
- Thực hiện hoàn tiền.
- Ghi nhận kết quả.
- Cập nhật trạng thái.
- Phát RefundCompleted event.
- Lưu Audit Log.

Không xóa giao dịch tài chính đã xác nhận.

---

## 20. PHARMACY AND INVENTORY

### Medication Inventory

Quản lý:

- Medication.
- Medication Batch.
- Supplier nếu cần.
- Batch Number.
- Manufacturing Date.
- Expiration Date.
- Available Quantity.
- Reserved Quantity.
- Dispensed Quantity.
- Stock Movement.
- Stock Adjustment.
- Recall Status.

Ưu tiên FEFO khi cấp phát thuốc phù hợp.

### Prescription Fulfillment Flow

1. Nhận PrescriptionSigned event.
2. Kiểm tra đơn thuốc.
3. Kiểm tra tồn kho.
4. Kiểm tra lô thuốc.
5. Kiểm tra hạn sử dụng.
6. Kiểm tra trạng thái thu hồi.
7. Xác định số lượng có thể cấp phát.
8. Giữ tồn kho.
9. Tạo Charge Item.
10. Chuyển sang thanh toán.
11. Nhận PaymentSucceeded event.
12. Kiểm tra điều kiện cấp phát.
13. Dược sĩ chuẩn bị thuốc.
14. Dược sĩ xác nhận bàn giao.
15. Cập nhật tồn kho.
16. Tạo Dispense Record.
17. Phát MedicineDispensed event.
18. Workflow Service cập nhật tiến trình.
19. Notification Service tạo lịch nhắc phù hợp.

### Inventory Business Rules

- Không cấp phát thuốc hết hạn.
- Không cấp phát thuốc bị thu hồi.
- Không cấp phát vượt tồn kho.
- Không cấp phát vượt số lượng được kê.
- Không cấp phát trùng.
- Không tạo tồn kho âm.
- Không cấp phát đơn chưa được ký.
- Không cấp phát đơn đã hủy.
- Không cấp phát khi chưa đủ điều kiện thanh toán theo chính sách.

Sử dụng transaction và concurrency control.

### Exception Flow

- Thuốc hết hàng.
- Thuốc không đủ số lượng.
- Thuốc hết hạn.
- Thuốc bị thu hồi.
- Reservation hết hạn.
- Bệnh nhân chưa thanh toán.
- Thanh toán thất bại.
- Đã thanh toán nhưng không thể cấp phát.
- Bệnh nhân chỉ nhận một phần.
- Bệnh nhân không đến nhận thuốc.
- Đơn thuốc cần thay đổi.
- Hai dược sĩ cùng cấp phát thuốc cuối cùng.

Nếu không đủ thuốc:

- Ghi nhận số lượng thiếu.
- Cho phép cấp phát một phần nếu hợp lệ.
- Yêu cầu bác sĩ điều chỉnh nếu cần.
- Điều chỉnh khoản phí.
- Hoàn tiền nếu có chênh lệch.
- Cập nhật lịch nhắc thuốc phù hợp với hướng dẫn và thuốc thực tế được cấp phát.

Không tự ý thay thế thuốc.

---

## 21. PATIENT VISIT COMPLETION

Phân biệt:

- Clinical Completion.
- Financial Settlement.
- Pharmacy Fulfillment.
- Operational Visit Closure.

Không sử dụng một trạng thái để đại diện cho cả bốn khái niệm.

Điều kiện hoàn thành lượt khám thông thường:

- Encounter bắt buộc đã hoàn thành.
- Chẩn đoán đã được xác nhận.
- Service Request bắt buộc đã hoàn thành hoặc được xử lý hợp lệ.
- Kết quả bắt buộc đã được review.
- Đơn thuốc đã được xử lý nếu có.
- Khoản phí đã được xử lý theo chính sách.
- Không còn Workflow Task bắt buộc chưa được xử lý.

Nếu kết quả chưa có trong ngày:

- Cho phép kết thúc tương tác trực tiếp.
- Giữ trạng thái theo dõi phù hợp.
- Thông báo khi có kết quả.
- Tạo lịch review hoặc tái khám.

Nếu bệnh nhân rời viện giữa chừng:

- Ghi nhận lý do nếu biết.
- Đánh dấu trạng thái phù hợp.
- Không tự động đánh dấu dịch vụ chưa thực hiện là COMPLETED.
- Xử lý khoản phí.
- Xử lý reservation.
- Ghi nhận các task chưa hoàn thành.
- Thông báo nhân sự có trách nhiệm.

Nếu bệnh nhân từ chối dịch vụ:

- Ghi nhận từ chối.
- Ghi nhận người xác nhận.
- Yêu cầu bác sĩ đánh giá hướng xử lý.
- Không tự động bỏ qua điều kiện chuyên môn bắt buộc.

---

## 22. WORKFLOW ENGINE

Workflow Service là thành phần điều phối trung tâm của Patient Journey.

Không chứa logic chẩn đoán, thanh toán hoặc quản lý tồn kho thay cho service sở hữu.

### Workflow Instance

Bao gồm:

- Workflow Instance ID.
- Patient Visit ID.
- Patient ID.
- Workflow Definition ID.
- Workflow Version.
- Status.
- Started At.
- Completed At.
- Correlation ID.
- Current Context.
- Failure Information.

### Workflow Task

Bao gồm:

- Task ID.
- Workflow Instance ID.
- Patient Visit ID.
- Task Type.
- Department ID.
- Room ID.
- Assigned Staff ID.
- Required Flag.
- Priority.
- Status.
- Dependency Tasks.
- Created At.
- Ready At.
- Started At.
- Completed At.
- Due At.
- Retry Count.
- Failure Reason.
- Skip Reason.
- Cancellation Reason.
- Approved By.

### Supported Workflow Capabilities

- Sequential Task.
- Parallel Task.
- Conditional Branch.
- Optional Task.
- Dynamic Task Creation.
- Dependency.
- Task Assignment.
- Task Reassignment.
- Task Cancellation.
- Authorized Skip.
- Retry.
- Timeout.
- Escalation.
- Rework.
- Compensation.
- Manual Intervention.
- Workflow Versioning.

### Workflow Guards

Một task chỉ được bắt đầu khi:

- Workflow Instance hợp lệ.
- Patient Visit hợp lệ.
- Task ở trạng thái cho phép.
- Dependency bắt buộc đã được đáp ứng.
- Nhân viên có quyền.
- Nhân viên được phân công phù hợp.
- Điều kiện thanh toán được đáp ứng nếu cần.
- Điều kiện chuyên môn được đáp ứng.
- Phòng hoặc thiết bị khả dụng nếu cần.

Mỗi Business Microservice phải kiểm tra invariant của chính nó.

Không tin tưởng Workflow Service một cách tuyệt đối.

### Skipping Tasks

Không cho phép bỏ qua bước bắt buộc bằng cách:

- Gọi API trực tiếp.
- Thay đổi frontend.
- Sửa status.
- Gửi Kafka event giả.
- Gửi command không hợp lệ.

Authorized Skip chỉ được thực hiện khi:

- Có quyền.
- Có lý do.
- Có điều kiện nghiệp vụ cho phép.
- Có phê duyệt nếu cần.
- Có Audit Log.
- Có cập nhật dependency.
- Không vi phạm điều kiện chuyên môn.

Phân biệt:

- SKIPPED.
- CANCELLED.
- NOT_REQUIRED.
- FAILED.
- COMPLETED.

Không sử dụng SKIPPED thay cho tất cả các trường hợp.

### Parallel Tasks

Ví dụ bác sĩ chỉ định:

- Xét nghiệm máu.
- X-quang.
- Siêu âm.

Các task có thể độc lập về dependency nhưng phải kiểm soát khả năng thực hiện thực tế.

Một bệnh nhân không thể đồng thời có mặt tại nhiều phòng.

Workflow phải hỗ trợ:

- Nhiều task READY.
- Giới hạn task yêu cầu hiện diện vật lý đồng thời.
- Thực hiện song song các tác vụ xử lý mẫu hoặc xác nhận kết quả.
- Chờ các kết quả bắt buộc.
- Không chặn vô thời hạn bởi task tùy chọn.

---

## 23. STATE MACHINE

Thiết kế State Machine riêng cho từng aggregate.

### Appointment Status

- PENDING.
- CONFIRMED.
- CHECKED_IN.
- FULFILLED.
- CANCELLED.
- EXPIRED.
- NO_SHOW.
- RESCHEDULED.

### Slot Hold Status

- HELD.
- CONFIRMED.
- RELEASED.
- EXPIRED.

### Patient Visit Status

- REGISTERED.
- IN_PROGRESS.
- ON_HOLD.
- FOLLOW_UP_PENDING.
- COMPLETED.
- CANCELLED.
- LEFT_WITHOUT_COMPLETION.
- TRANSFERRED.

### Encounter Status

- WAITING.
- IN_PROGRESS.
- WAITING_FOR_RESULTS.
- READY_FOR_REVIEW.
- COMPLETED.
- CANCELLED.

### Queue Ticket Status

- WAITING.
- CALLED.
- IN_SERVICE.
- MISSED.
- REQUEUED.
- COMPLETED.
- CANCELLED.

### Diagnostic Order Status

- ORDERED.
- BLOCKED.
- READY.
- IN_PROGRESS.
- RESULT_PENDING.
- RESULT_READY.
- VERIFIED.
- COMPLETED.
- CANCELLED.
- REJECTED.

### Diagnostic Result Status

- DRAFT.
- PENDING_VERIFICATION.
- VERIFIED.
- RELEASED.
- AMENDED.
- SUPERSEDED.

### Workflow Task Status

- PENDING.
- BLOCKED.
- READY.
- IN_PROGRESS.
- COMPLETED.
- SKIPPED.
- NOT_REQUIRED.
- FAILED.
- CANCELLED.

### Workflow Instance Status

- CREATED.
- RUNNING.
- WAITING.
- SUSPENDED.
- COMPLETED.
- FAILED.
- CANCELLED.

### Prescription Status

- DRAFT.
- SIGNED.
- CANCELLED.
- SUPERSEDED.

### Stock Reservation Status

- RESERVED.
- CONSUMED.
- RELEASED.
- EXPIRED.

### Dispense Status

- PENDING.
- PREPARING.
- PARTIALLY_DISPENSED.
- DISPENSED.
- CANCELLED.

### Invoice Status

- DRAFT.
- UNPAID.
- PARTIALLY_PAID.
- PAID.
- VOIDED.

### Payment Status

- PENDING.
- PROCESSING.
- UNKNOWN.
- SUCCESS.
- FAILED.
- CANCELLED.
- PARTIALLY_REFUNDED.
- REFUNDED.

### Refund Status

- REQUESTED.
- APPROVED.
- REJECTED.
- PROCESSING.
- COMPLETED.
- FAILED.

### Shift Status

- DRAFT.
- PUBLISHED.
- IN_PROGRESS.
- COMPLETED.
- CANCELLED.

### Incident Status

- OPEN.
- ACKNOWLEDGED.
- ASSIGNED.
- IN_PROGRESS.
- RESOLVED.
- CLOSED.
- REOPENED.

### Payroll Status

- DRAFT.
- CALCULATED.
- PENDING_APPROVAL.
- APPROVED.
- PAID.
- CANCELLED.

Phải tạo State Transition Matrix cho mỗi aggregate.

Matrix bao gồm:

- Current State.
- Trigger Event.
- Target State.
- Allowed Actor.
- Permission.
- Guard Condition.
- Business Rule.
- Side Effect.
- Domain Event.
- Compensation.
- Error Code.

Các trạng thái trên là đề xuất ban đầu. Phải kiểm tra tính nhất quán trước khi triển khai.

Không cho phép API PATCH status tùy ý.

Sử dụng command-oriented API như confirm, cancel, start, complete, verify, dispense và refund.

---

## 24. APPOINTMENT AND CAPACITY MANAGEMENT

Thiết kế capacity dựa trên:

- Doctor Shift.
- Staff Shift.
- Room Availability.
- Equipment Availability.
- Service Duration.
- Slot Capacity.
- Online Capacity.
- Walk-in Capacity.
- Break Time.
- Leave.
- Holiday.
- Emergency Buffer.
- Department Capacity.

Phân biệt:

- Working Schedule.
- Staff Assignment.
- Doctor Availability.
- Appointment Slot.
- Capacity Reservation.
- Actual Queue.

Không coi số lượng Appointment là toàn bộ tải thực tế của bệnh viện.

### Doctor Unexpected Absence

Khi bác sĩ nghỉ đột xuất:

1. Staff Coordinator ghi nhận sự cố.
2. Xác định ca bị ảnh hưởng.
3. Khóa khả năng đặt mới.
4. Xác định Appointment bị ảnh hưởng.
5. Xác định Patient Visit đang thực hiện.
6. Tìm bác sĩ thay thế đủ chuyên môn.
7. Kiểm tra xung đột.
8. Đề xuất phương án.
9. Điều phối viên xác nhận.
10. Thông báo bệnh nhân.
11. Cập nhật lịch hoặc đổi lịch theo chính sách.
12. Lưu lịch sử.

Không tự ý thay đổi bác sĩ đối với các trường hợp cần sự đồng ý của bệnh nhân hoặc quyết định chuyên môn.

### Room or Equipment Failure

- Đánh dấu không khả dụng.
- Xác định task bị ảnh hưởng.
- Tạm dừng tiếp nhận mới.
- Đề xuất phòng hoặc thiết bị thay thế.
- Điều phối lại hàng đợi.
- Thông báo các bên liên quan.
- Tạo Incident.
- Theo dõi khôi phục.

---

## 25. EXCEPTION HANDLING CATALOG

Phải xây dựng Business Exception Catalog cho toàn bộ hệ thống.

### Appointment Exceptions

- APPOINTMENT_DATE_IN_PAST.
- APPOINTMENT_BOOKING_WINDOW_CLOSED.
- APPOINTMENT_SLOT_FULL.
- APPOINTMENT_SLOT_UNAVAILABLE.
- APPOINTMENT_HOLD_EXPIRED.
- APPOINTMENT_DUPLICATED.
- APPOINTMENT_ALREADY_CHECKED_IN.
- APPOINTMENT_CANCELLATION_NOT_ALLOWED.
- APPOINTMENT_RESCHEDULE_NOT_ALLOWED.
- APPOINTMENT_NO_SHOW.
- PATIENT_LATE_ARRIVAL.
- DOCTOR_UNAVAILABLE.
- DOCTOR_SHIFT_CHANGED.
- SERVICE_UNAVAILABLE.

### Reception Exceptions

- PATIENT_NOT_FOUND.
- PATIENT_IDENTITY_NOT_VERIFIED.
- PATIENT_PROFILE_DUPLICATED.
- PATIENT_VISIT_ALREADY_CREATED.
- CHECK_IN_NOT_ALLOWED.
- WALK_IN_CAPACITY_FULL.
- RECEPTION_ASSIGNMENT_FAILED.

### Queue Exceptions

- QUEUE_TICKET_NOT_FOUND.
- QUEUE_TICKET_ALREADY_CALLED.
- QUEUE_TICKET_ALREADY_COMPLETED.
- QUEUE_TICKET_MISSED.
- QUEUE_TICKET_NOT_READY.
- QUEUE_ROOM_UNAVAILABLE.
- QUEUE_TRANSFER_NOT_ALLOWED.
- QUEUE_PRIORITY_NOT_AUTHORIZED.

### Workflow Exceptions

- WORKFLOW_NOT_FOUND.
- WORKFLOW_NOT_ACTIVE.
- WORKFLOW_TASK_NOT_READY.
- WORKFLOW_PREREQUISITE_NOT_MET.
- WORKFLOW_TASK_ALREADY_COMPLETED.
- WORKFLOW_TASK_SKIP_NOT_ALLOWED.
- WORKFLOW_TASK_ASSIGNMENT_INVALID.
- WORKFLOW_TASK_TIMEOUT.
- WORKFLOW_COMPENSATION_REQUIRED.
- WORKFLOW_MANUAL_INTERVENTION_REQUIRED.

### Clinical Exceptions

- ENCOUNTER_NOT_FOUND.
- ENCOUNTER_ALREADY_STARTED.
- ENCOUNTER_ALREADY_COMPLETED.
- CLINICAL_ACCESS_DENIED.
- CLINICAL_RESULT_NOT_READY.
- CLINICAL_REQUIRED_RESULT_NOT_REVIEWED.
- CLINICAL_SERVICE_REFUSED.
- CLINICAL_RECORD_AMENDMENT_REQUIRED.
- PATIENT_VISIT_COMPLETION_NOT_ALLOWED.

### Diagnostic Exceptions

- DIAGNOSTIC_ORDER_NOT_FOUND.
- DIAGNOSTIC_ORDER_NOT_READY.
- DIAGNOSTIC_PAYMENT_REQUIRED.
- DIAGNOSTIC_PREPARATION_REQUIRED.
- SPECIMEN_INVALID.
- SPECIMEN_LOST.
- SPECIMEN_DUPLICATED.
- DIAGNOSTIC_EQUIPMENT_UNAVAILABLE.
- DIAGNOSTIC_RESULT_NOT_VERIFIED.
- DIAGNOSTIC_RESULT_AMENDMENT_REQUIRED.

### Prescription Exceptions

- PRESCRIPTION_NOT_FOUND.
- PRESCRIPTION_NOT_SIGNED.
- PRESCRIPTION_ALREADY_SIGNED.
- PRESCRIPTION_CANCELLED.
- PRESCRIPTION_SUPERSEDED.
- PRESCRIPTION_MODIFICATION_NOT_ALLOWED.
- PRESCRIPTION_ALREADY_DISPENSED.

### Pharmacy Exceptions

- MEDICATION_NOT_FOUND.
- MEDICATION_OUT_OF_STOCK.
- MEDICATION_INSUFFICIENT_STOCK.
- MEDICATION_EXPIRED.
- MEDICATION_RECALLED.
- STOCK_RESERVATION_EXPIRED.
- DISPENSE_PAYMENT_REQUIRED.
- DISPENSE_DUPLICATED.
- DISPENSE_QUANTITY_EXCEEDED.

### Payment Exceptions

- INVOICE_NOT_FOUND.
- INVOICE_ALREADY_PAID.
- PAYMENT_FAILED.
- PAYMENT_DUPLICATED.
- PAYMENT_STATUS_UNKNOWN.
- PAYMENT_AMOUNT_INVALID.
- PAYMENT_AMOUNT_EXCEEDED.
- REFUND_AMOUNT_EXCEEDED.
- REFUND_APPROVAL_REQUIRED.
- CASHIER_SHIFT_NOT_OPEN.
- RECONCILIATION_REQUIRED.

### Staff Exceptions

- STAFF_NOT_FOUND.
- STAFF_INACTIVE.
- STAFF_NOT_QUALIFIED.
- STAFF_SHIFT_CONFLICT.
- STAFF_ASSIGNMENT_CONFLICT.
- STAFF_LEAVE_CONFLICT.
- STAFF_REPLACEMENT_NOT_AVAILABLE.
- ROOM_ASSIGNMENT_CONFLICT.
- EQUIPMENT_ASSIGNMENT_CONFLICT.
- INSUFFICIENT_STAFF_CAPACITY.

### Distributed System Exceptions

- SERVICE_UNAVAILABLE.
- SERVICE_TIMEOUT.
- EVENT_PROCESSING_FAILED.
- EVENT_VERSION_UNSUPPORTED.
- EVENT_DEPENDENCY_MISSING.
- SAGA_TIMEOUT.
- SAGA_COMPENSATION_FAILED.
- DISTRIBUTED_OPERATION_PENDING.
- CONCURRENT_MODIFICATION.
- IDEMPOTENCY_KEY_CONFLICT.

Mỗi Exception phải có:

1. Error Code.
2. Description.
3. Trigger.
4. Preconditions.
5. Business Rule.
6. HTTP Status nếu liên quan API.
7. Allowed Actor.
8. Recovery Flow.
9. Compensation Flow nếu cần.
10. User-facing Message.
11. Notification.
12. Audit Log.
13. Retry Policy.
14. Test Case.

Không trả stack trace hoặc thông tin database nhạy cảm cho frontend.

---

## 26. DISTRIBUTED TRANSACTION AND SAGA

Không sử dụng @Transactional để giả định rollback xuyên nhiều Microservices.

Mỗi service thực hiện Local ACID Transaction.

Các nghiệp vụ liên service sử dụng Saga phù hợp.

### Saga 1: Appointment Booking

- Reserve Capacity.
- Confirm Reservation.
- Create Appointment.
- Publish AppointmentConfirmed.
- Send Notification.

Compensation:

- Release Reservation nếu tạo Appointment thất bại và đã xác định trạng thái.
- Không giải phóng reservation của Appointment đã được xác nhận.
- Recovery nếu timeout hoặc kết quả chưa xác định.

### Saga 2: Patient Check-in

- Validate Appointment.
- Confirm Check-in.
- Create Patient Visit.
- Create Queue Ticket.
- Start Workflow.

Recovery:

- Retry tạo Visit nếu chưa tồn tại.
- Retry tạo Queue Ticket.
- Retry khởi tạo Workflow.
- Không tạo trùng dữ liệu.
- Đưa vào manual intervention nếu không thể tự phục hồi.

### Saga 3: Diagnostic Order

- Create Clinical Request.
- Create Diagnostic Order.
- Create Charge Item.
- Create Workflow Task.
- Validate Payment Policy.
- Activate Diagnostic Task.

Compensation:

- Hủy order chưa thực hiện nếu phù hợp.
- Hủy hoặc điều chỉnh khoản phí.
- Không xóa kết quả chuyên môn đã phát sinh.

### Saga 4: Prescription Fulfillment

- Verify Prescription.
- Reserve Medication Stock.
- Create Medication Charge.
- Confirm Payment.
- Authorize Dispensing.
- Dispense Medication.
- Create Medication Reminder.

Compensation:

- Release Stock Reservation nếu thanh toán thất bại và đã xác minh trạng thái.
- Điều chỉnh khoản phí nếu thuốc thiếu.
- Hoàn tiền nếu đã thanh toán nhưng không thể cấp phát.
- Manual intervention nếu thuốc đã bàn giao nhưng dữ liệu chưa đồng bộ.

Không rollback hành động vật lý đã xảy ra như thể thuốc chưa được cấp phát.

### Saga 5: Appointment Rescheduling

- Reserve New Slot.
- Validate Appointment.
- Confirm New Reservation.
- Update Appointment.
- Release Old Reservation.
- Notify Patient.

Nếu thất bại, bảo toàn lịch cũ hợp lệ.

### Saga 6: Staff Absence

- Register Incident.
- Block Affected Availability.
- Identify Affected Appointments.
- Identify Active Visits.
- Propose Replacement.
- Approve Replacement.
- Update Assignment.
- Update Appointment.
- Notify Patient and Staff.

Mỗi Saga cần:

- Saga ID.
- Correlation ID.
- Current Step.
- Status.
- Step History.
- Retry Count.
- Timeout.
- Compensation State.
- Failure Reason.
- Manual Intervention Flag.

---

## 27. EVENT-DRIVEN ARCHITECTURE

### Event Envelope

Mỗi Domain Event bao gồm:

- eventId.
- eventType.
- eventVersion.
- aggregateId.
- aggregateType.
- aggregateVersion.
- correlationId.
- causationId.
- producer.
- occurredAt.
- payload.

Không đưa dữ liệu bệnh án nhạy cảm không cần thiết vào Kafka payload.

### Appointment Events

- AppointmentSlotHeld.
- AppointmentSlotReleased.
- AppointmentConfirmed.
- AppointmentCancelled.
- AppointmentRescheduled.
- AppointmentExpired.
- AppointmentNoShow.
- AppointmentCheckedIn.

### Reception Events

- PatientArrived.
- PatientCheckedIn.
- WalkInRegistered.
- QueueTicketCreated.
- QueueTicketCalled.
- QueueTicketMissed.
- QueueTicketRequeued.
- QueueTicketCompleted.
- QueueTicketTransferred.

### Clinical Events

- PatientVisitCreated.
- EncounterStarted.
- VitalSignsRecorded.
- ConsultationCompleted.
- DiagnosticRequested.
- DiagnosticResultReviewed.
- DiagnosisConfirmed.
- PrescriptionSigned.
- PrescriptionSuperseded.
- FollowUpRequested.
- ClinicalCareCompleted.
- PatientVisitCompleted.
- PatientLeftWithoutCompletion.

### Diagnostic Events

- DiagnosticOrderCreated.
- DiagnosticOrderReady.
- SpecimenCollected.
- SpecimenRejected.
- DiagnosticStarted.
- DiagnosticResultCreated.
- DiagnosticResultVerified.
- DiagnosticResultReleased.
- DiagnosticResultAmended.
- DiagnosticOrderCancelled.

### Billing Events

- ChargeCreated.
- ChargeCancelled.
- InvoiceCreated.
- PaymentInitiated.
- PaymentSucceeded.
- PaymentFailed.
- PaymentStatusUnknown.
- InvoicePaid.
- RefundRequested.
- RefundCompleted.
- FinancialSettlementCompleted.

### Pharmacy Events

- PrescriptionReceived.
- MedicationStockReserved.
- MedicationStockReservationReleased.
- MedicationStockInsufficient.
- MedicationDispenseAuthorized.
- MedicinePartiallyDispensed.
- MedicineDispensed.
- MedicationDispenseFailed.
- MedicationRecalled.

### Scheduling Events

- ShiftPublished.
- ShiftCancelled.
- StaffAssigned.
- StaffUnavailable.
- DoctorAvailabilityChanged.
- RoomUnavailable.
- EquipmentUnavailable.
- CapacityChanged.

### Workflow Events

- WorkflowStarted.
- WorkflowTaskCreated.
- WorkflowTaskReady.
- WorkflowTaskStarted.
- WorkflowTaskCompleted.
- WorkflowTaskSkipped.
- WorkflowTaskFailed.
- WorkflowSuspended.
- WorkflowCompleted.
- WorkflowIncidentCreated.

### Notification Events

- NotificationRequested.
- NotificationDelivered.
- NotificationFailed.
- MedicationScheduleCreated.
- MedicationReminderTriggered.
- FollowUpReminderTriggered.

Phải tạo Event Catalog gồm:

- Event Name.
- Producer.
- Consumer.
- Topic.
- Partition Key.
- Payload Schema.
- Version.
- Trigger.
- Business Meaning.
- Idempotency Strategy.
- Ordering Requirement.
- Retry Policy.
- Dead Letter Handling.

Phân biệt rõ Command và Event.

Command là yêu cầu thực hiện hành động.

Event là sự kiện đã xảy ra.

Không phát event mô tả một nghiệp vụ chưa commit thành công.

---

## 28. TRANSACTIONAL OUTBOX AND INBOX

### Outbox

Mỗi service cần phát event đáng tin cậy phải:

1. Thực hiện Business Transaction.
2. Lưu Outbox Record trong cùng transaction.
3. Commit.
4. Outbox Publisher đọc record.
5. Publish Kafka.
6. Ghi nhận trạng thái publish.

Outbox Record:

- Event ID.
- Aggregate ID.
- Event Type.
- Payload.
- Created At.
- Published At.
- Status.
- Retry Count.
- Last Error.

Phải xử lý trường hợp Kafka publish thành công nhưng chưa cập nhật Outbox Status.

Consumer phải chấp nhận event có thể bị gửi trùng.

### Inbox

Consumer:

1. Nhận event.
2. Kiểm tra Event ID.
3. Kiểm tra version.
4. Kiểm tra event đã xử lý.
5. Thực hiện Business Transaction.
6. Lưu Inbox Record.
7. Commit.
8. Xác nhận offset theo cơ chế phù hợp.

Không đánh dấu event đã xử lý trước khi Business Transaction thành công.

### Event Ordering

- Sử dụng partition key phù hợp.
- Sử dụng aggregate version khi cần.
- Phát hiện stale event.
- Xử lý event đến sai thứ tự.
- Không giả định thứ tự toàn cục giữa các Kafka topic.

---

## 29. DISTRIBUTED FAILURE SCENARIOS

Phải phân tích và kiểm thử:

- Database commit thành công nhưng Kafka publish thất bại.
- Kafka publish thành công nhưng Outbox chưa cập nhật.
- Consumer xử lý thành công nhưng chưa commit offset.
- Event bị gửi trùng.
- Event đến sai thứ tự.
- Event version không tương thích.
- Service bị restart giữa Saga.
- Service bị timeout.
- Network partition.
- Kafka không khả dụng.
- Redis không khả dụng.
- Workflow Engine không khả dụng.
- Payment thành công nhưng event bị chậm.
- Payment status chưa xác định.
- Pharmacy giữ thuốc nhưng Billing thất bại.
- Pharmacy không thể cấp phát sau thanh toán.
- Diagnostic Service hoàn thành nhưng Clinical Service offline.
- Appointment đã xác nhận nhưng Notification thất bại.
- Scheduling thay đổi trong lúc đặt lịch.
- Patient Visit đã tạo nhưng Queue Ticket chưa tạo.
- Queue Ticket đã tạo nhưng Workflow chưa khởi động.
- Notification được gửi nhiều lần.
- Read Model chưa đồng bộ.
- Compensation thất bại.

Mỗi trường hợp phải xác định:

- Detection.
- Impact.
- Retry.
- Timeout.
- Idempotency.
- Recovery.
- Compensation.
- Reconciliation.
- Manual Intervention.
- Audit.
- Test Case.

Không retry vô hạn.

Sử dụng exponential backoff và jitter phù hợp.

Không retry tự động mọi thao tác không idempotent.

Không compensation khi chưa biết trạng thái thực tế của nghiệp vụ.

---

## 30. DATA CONSISTENCY STRATEGY

Phải xác định rõ nguồn dữ liệu có thẩm quyền của từng domain.

### Strong Consistency

Ưu tiên cho:

- Slot capacity.
- Stock quantity.
- Stock reservation.
- Payment amount.
- Refund amount.
- Invoice allocation.
- Prescription signing.
- Duplicate check-in.
- State transition quan trọng.
- Staff assignment conflict.

Strong consistency phải được bảo đảm tại service sở hữu invariant.

### Eventual Consistency

Có thể áp dụng cho:

- Notification.
- Public Doctor Profile.
- Reporting Dashboard.
- Patient Journey Read Model.
- Analytics.
- Search Projection.
- Estimated Waiting Time.

Khi dữ liệu chưa đồng bộ, frontend phải hiển thị trạng thái đang xử lý phù hợp.

Không cho phép dữ liệu projection cũ quyết định việc cấp phát thuốc, xác nhận thanh toán hoặc thực hiện dịch vụ chuyên môn.

---

## 31. DATABASE DESIGN

Sử dụng một PostgreSQL instance local chứa các database:

- keycloak_db.
- patient_db.
- organization_db.
- hr_db.
- scheduling_db.
- appointment_db.
- reception_db.
- clinical_db.
- diagnostic_db.
- workflow_db nếu cần.
- billing_db.
- pharmacy_db.
- notification_db.
- cms_db.
- reporting_db nếu triển khai.

Mỗi database:

- Có owner riêng.
- Có database user riêng.
- Có migration riêng.
- Có backup strategy riêng.
- Có quyền truy cập tối thiểu.

### Database Requirements

- Primary Key.
- Foreign Key nội bộ service.
- Unique Constraint.
- Check Constraint.
- Composite Index.
- Partial Index khi phù hợp.
- Optimistic Locking Version.
- Created At.
- Updated At.
- Created By.
- Updated By.

Có thể sử dụng BIGINT làm internal ID và UUID làm Public ID.

Các định danh xuyên service sử dụng UUID.

Không tạo foreign key xuyên database.

Không JOIN trực tiếp database của service khác.

Không chia sẻ JPA Entity.

Không dùng JSONB thay thế toàn bộ relational model.

Sử dụng TIMESTAMPTZ cho thời điểm nghiệp vụ phù hợp.

Lưu thời điểm theo UTC và hiển thị theo Asia/Ho_Chi_Minh.

Sử dụng LocalDate cho ngày nghiệp vụ không có thời điểm.

Sử dụng BigDecimal cho tiền.

Không sử dụng float hoặc double cho tiền.

Không xóa cứng bệnh án, đơn thuốc đã ký hoặc giao dịch tài chính đã xác nhận bằng API thông thường.

Hỗ trợ:

- Soft Delete khi phù hợp.
- Immutable History.
- Versioning.
- Medical Record Amendment.
- Financial Adjustment.
- Audit Trail.

Phải cung cấp ERD riêng cho từng service và Logical Domain Relationship Diagram toàn hệ thống.

---

## 32. REST API DESIGN

Sử dụng API versioning:

/api/v1/

Thiết kế REST API theo resource và business action.

Ví dụ:

POST /api/v1/appointments

POST /api/v1/appointments/{id}/confirm

POST /api/v1/appointments/{id}/cancel

POST /api/v1/appointments/{id}/reschedule

POST /api/v1/reception/check-ins

POST /api/v1/reception/walk-ins

POST /api/v1/queue-tickets/{id}/call

POST /api/v1/queue-tickets/{id}/requeue

POST /api/v1/encounters/{id}/start

POST /api/v1/encounters/{id}/diagnostic-requests

POST /api/v1/diagnostic-orders/{id}/collect-sample

POST /api/v1/diagnostic-orders/{id}/start

POST /api/v1/diagnostic-results/{id}/verify

POST /api/v1/prescriptions/{id}/sign

POST /api/v1/invoices/{id}/payments

POST /api/v1/payments/{id}/refunds

POST /api/v1/dispense-records/{id}/complete

POST /api/v1/patient-visits/{id}/complete

GET /api/v1/patient-visits/{id}/journey

GET /api/v1/patients/me/appointments

GET /api/v1/patients/me/prescriptions

GET /api/v1/patients/me/medication-schedules

Các API trên chỉ là định hướng. Phải xác định service ownership và resource model trước khi chốt contract.

### API Requirements

- Request DTO.
- Response DTO.
- Bean Validation.
- Pagination.
- Sorting.
- Filtering.
- Search.
- OpenAPI Documentation.
- Standard Error Response.
- Correlation ID.
- Idempotency Key cho command quan trọng.
- Authorization.
- Resource Ownership Validation.

Sử dụng Problem Details theo RFC 9457 hoặc error contract tương đương.

Error Response bao gồm:

- errorCode.
- message.
- status.
- timestamp.
- path.
- correlationId.
- validationErrors nếu có.

Không sử dụng HTTP 200 cho mọi trường hợp lỗi.

Sử dụng HTTP 202 khi nghiệp vụ được tiếp nhận nhưng chưa hoàn thành.

Cung cấp Operation Status API nếu cần theo dõi distributed operation.

Không trả JPA Entity trực tiếp cho frontend.

---

## 33. PATIENT PORTAL

### Public Website

Thiết kế các trang:

- Homepage.
- About Hospital.
- Departments.
- Specialties.
- Doctors.
- Doctor Details.
- Medical Services.
- Service Details.
- Service Prices.
- Appointment Booking.
- Medical Guide.
- News.
- FAQ.
- Contact.
- Login.
- Registration.

### Homepage

Bao gồm:

- Hospital Banner.
- Quick Appointment Booking.
- Department Categories.
- Featured Doctors.
- Featured Services.
- Hospital Facilities.
- Medical News.
- Working Hours.
- Contact Information.
- Frequently Asked Questions.

Thông tin bác sĩ phải lấy từ hồ sơ nhân sự được phép công bố.

Không tạo hồ sơ bác sĩ công khai trùng lặp với Staff Profile.

### Patient Dashboard

Hiển thị:

- Lịch hẹn sắp tới.
- Lượt khám hiện tại.
- Số thứ tự.
- Phòng cần đến.
- Thời gian chờ dự kiến.
- Tiến trình khám.
- Các task đang chờ.
- Các task chưa đủ điều kiện.
- Kết quả đã được công bố.
- Khoản phí chưa thanh toán.
- Đơn thuốc.
- Lịch uống thuốc.
- Lịch tái khám.
- Thông báo.

### Patient Journey Timeline

Mỗi bước hiển thị:

- Tên bước.
- Tên dịch vụ.
- Phòng ban.
- Phòng thực hiện.
- Số thứ tự.
- Trạng thái.
- Thời gian bắt đầu.
- Thời gian hoàn thành.
- Thời gian chờ dự kiến.
- Điều kiện cần thực hiện.
- Hướng dẫn tiếp theo.

Các trạng thái giao diện:

- Đã hoàn thành.
- Đang thực hiện.
- Đang chờ.
- Chưa đủ điều kiện.
- Không cần thực hiện.
- Được bỏ qua hợp lệ.
- Đã hủy.
- Cần hỗ trợ.

Cập nhật realtime bằng WebSocket hoặc SSE.

Khi mất kết nối realtime, sử dụng polling hoặc fetch lại dữ liệu phù hợp.

Không coi thời gian chờ dự kiến là cam kết chính xác.

### Medical History

- Danh sách lượt khám.
- Chi tiết lượt khám.
- Chẩn đoán được phép xem.
- Kết quả được phép xem.
- Đơn thuốc.
- Hóa đơn.
- Lịch tái khám.

Không công bố dữ liệu chưa được xác nhận hoặc chưa được phép công bố.

---

## 34. MEDICATION REMINDER

Tạo lịch nhắc thuốc dựa trên:

- Prescription đã ký.
- Hướng dẫn sử dụng thuốc.
- Phiên bản đơn hiện tại.
- Thuốc thực tế được cấp phát hoặc nguồn thuốc đã được xác nhận.
- Ngày bắt đầu điều trị.

### Features

- Nhiều loại thuốc.
- Nhiều lần uống trong ngày.
- Uống trước bữa ăn.
- Uống sau bữa ăn.
- Giờ uống tùy chỉnh phù hợp chỉ định.
- Ngày bắt đầu.
- Ngày kết thúc.
- Notification.
- Đánh dấu đã uống.
- Đánh dấu bỏ lỡ.
- Lịch sử uống thuốc.
- Lịch tái khám.

### Business Rules

- Không tự động thay đổi liều lượng.
- Không tự động đề xuất uống bù.
- Không tạo lịch cố định sai cho thuốc dùng khi cần.
- Không tự động suy diễn giờ uống khi hướng dẫn không đủ rõ.
- Khi đơn thuốc được thay thế, cập nhật lịch nhắc tương ứng.
- Khi cấp phát một phần, không tạo lịch sai với số thuốc thực tế và hướng dẫn chuyên môn.
- Không coi việc bệnh nhân đánh dấu đã uống là xác nhận y tế độc lập.

Scheduled Job phải idempotent.

Không gửi reminder trùng.

Hỗ trợ notification preference và quiet hours khi phù hợp.

---

## 35. STAFF PORTAL

Xây dựng một Staff Portal có giao diện thay đổi theo role và permission.

### Reception Dashboard

- Appointment hôm nay.
- Walk-in Registration.
- Patient Search.
- Check-in.
- Queue Management.
- Late Arrival.
- No-show.
- Waiting List.
- Room Availability.

### Doctor Dashboard

- Lịch làm việc.
- Bệnh nhân đang chờ.
- Bệnh nhân đang khám.
- Bệnh nhân chờ kết quả.
- Bệnh nhân cần khám lại.
- Medical Record.
- Diagnostic Orders.
- Prescriptions.
- Follow-up.
- Clinical Alerts.

### Nurse Dashboard

- Danh sách task.
- Vital Signs.
- Patient Preparation.
- Sample Collection được phân công.
- Nursing Notes.
- Incident Reporting.

### Laboratory Dashboard

- Pending Orders.
- Sample Collection Queue.
- Specimen Tracking.
- Processing.
- Result Entry.
- Verification Queue.
- Rejected Samples.

### Radiology Dashboard

- Imaging Queue.
- Equipment Status.
- Patient Preparation.
- Image Upload.
- Report Pending.
- Incident Reporting.

### Cashier Dashboard

- Unpaid Charges.
- Invoice Creation.
- Payment.
- Refund Requests.
- Cashier Shift.
- Daily Reconciliation.

### Pharmacy Dashboard

- Signed Prescriptions.
- Stock Availability.
- Reserved Medication.
- Payment Pending.
- Ready to Dispense.
- Partial Dispensing.
- Inventory.
- Expiration Alerts.

### Staff Coordinator Dashboard

- Staff Calendar.
- Department Calendar.
- Shift Assignment.
- Room Assignment.
- Equipment Schedule.
- Capacity Overview.
- Conflict Detection.
- Leave Requests.
- Staff Replacement.
- Overload Alerts.
- Operational Incidents.

Không chỉ ẩn menu ở frontend.

Backend phải kiểm tra permission cho từng API.

---

## 36. ADMIN PORTAL

### Dashboard

- Tổng số bệnh nhân.
- Tổng số lượt khám hôm nay.
- Số lịch hẹn.
- Số walk-in.
- Số bệnh nhân đang chờ.
- Số bệnh nhân đang khám.
- Số lượt khám hoàn thành.
- Doanh thu.
- Công suất phòng ban.
- Nhân viên đang làm việc.
- Sự cố đang mở.
- Cảnh báo tồn kho.

### Department Management

- Tạo phòng ban.
- Cập nhật phòng ban.
- Quản lý chuyên khoa.
- Quản lý trưởng phòng.
- Quản lý nhân viên.
- Quản lý phòng vật lý.
- Quản lý thiết bị.
- Quản lý dịch vụ.
- Quản lý trạng thái hoạt động.

Phân biệt Department, Specialty và Physical Room.

### Staff Management

- Tạo hồ sơ nhân viên.
- Cập nhật thông tin.
- Tạo tài khoản.
- Gán role.
- Gán permission.
- Gán phòng ban.
- Gán chức vụ.
- Quản lý chuyên môn.
- Quản lý chứng chỉ.
- Quản lý trạng thái làm việc.
- Quản lý lịch sử thay đổi.
- Quản lý thông tin công khai.

Khi tạo Staff Profile và Keycloak Account qua hai hệ thống, phải xử lý lỗi đồng bộ và tránh tài khoản hoặc hồ sơ bị bỏ dở.

### Service Management

- Tạo dịch vụ.
- Cập nhật dịch vụ.
- Gán chuyên khoa.
- Gán phòng ban.
- Gán thiết bị cần thiết.
- Cấu hình thời lượng.
- Cấu hình giá.
- Cấu hình payment policy.
- Cấu hình điều kiện chuẩn bị.
- Cấu hình capacity.
- Kích hoạt hoặc ngừng dịch vụ.

Lưu lịch sử bảng giá theo thời gian hiệu lực.

### Room Management

- Room Code.
- Room Name.
- Department.
- Room Type.
- Capacity.
- Supported Services.
- Equipment.
- Operating Status.

### Equipment Management

- Equipment Code.
- Equipment Name.
- Department.
- Room.
- Availability.
- Maintenance Schedule.
- Incident History.
- Operational Status.

### Role and Permission Management

- Role.
- Permission.
- Role Permission Mapping.
- Staff Role Assignment.
- Department Scope.
- Resource Scope.

Không cho phép privilege escalation trái phép.

### System Configuration

Cấu hình:

- Appointment Booking Window.
- Slot Hold Duration.
- Early Check-in Window.
- Late Arrival Grace Period.
- Cancellation Deadline.
- Queue Recall Limit.
- Requeue Policy.
- Notification Schedule.
- Capacity Policy.
- Payment Policy.
- Refund Approval Policy.
- Working Hours.
- Holiday.
- Incident Escalation Policy.

Không hard-code các chính sách có thể thay đổi.

---

## 37. WORKFORCE SCHEDULING

### Shift Template

- Shift Name.
- Start Time.
- End Time.
- Break Duration.
- Overnight Flag.
- Department.
- Required Staff Count.
- Required Qualification.

### Staff Assignment

- Staff ID.
- Shift ID.
- Department ID.
- Room ID.
- Assignment Type.
- Start At.
- End At.
- Status.

### Scheduling Rules

- Không phân công nhân viên không hoạt động.
- Không phân công nhân viên đang nghỉ phép.
- Không phân công nhân viên không đủ chuyên môn.
- Không phân công trùng ca.
- Không phân công bác sĩ tại nhiều phòng cùng thời điểm nếu không hợp lệ.
- Không phân công vượt giới hạn làm việc theo chính sách đã xác nhận.
- Kiểm tra thời gian nghỉ giữa ca.
- Kiểm tra ca qua ngày.
- Kiểm tra khả năng sử dụng phòng.
- Kiểm tra thiết bị.
- Kiểm tra số lượng nhân sự tối thiểu.
- Kiểm tra Appointment bị ảnh hưởng trước khi thay đổi lịch đã công bố.

### Shift Lifecycle

- Draft.
- Validate.
- Publish.
- Assign.
- Change.
- Cancel.
- Complete.

### Shift Change

- Nhân viên gửi yêu cầu.
- Kiểm tra điều kiện.
- Tìm người thay thế.
- Kiểm tra chuyên môn.
- Kiểm tra xung đột.
- Điều phối viên phê duyệt.
- Cập nhật lịch.
- Thông báo.
- Lưu Audit Log.

### Staff Replacement

Khi thiếu nhân sự:

- Xác định ca bị ảnh hưởng.
- Tìm nhân viên khả dụng.
- Kiểm tra chuyên môn.
- Kiểm tra xung đột.
- Đề xuất phương án.
- Điều phối viên xác nhận.
- Cập nhật capacity.
- Cập nhật các lịch hẹn liên quan.
- Gửi thông báo.

Không tự động phân công nhân viên không đủ điều kiện chỉ để lấp ca trống.

---

## 38. ATTENDANCE MANAGEMENT

Hỗ trợ:

- Staff Check-in.
- Staff Check-out.
- Late Arrival.
- Early Leave.
- Absence.
- Overtime.
- Leave.
- Attendance Adjustment.
- Approval.

Attendance Record:

- Staff ID.
- Shift ID.
- Expected Start.
- Expected End.
- Actual Check-in.
- Actual Check-out.
- Working Duration.
- Overtime Duration.
- Status.
- Adjustment Reason.
- Approved By.

Không tự động sửa lịch sử chấm công.

Mọi điều chỉnh phải có lý do và người phê duyệt phù hợp.

---

## 39. PAYROLL MANAGEMENT

Quản lý:

- Salary Structure.
- Base Salary.
- Allowance.
- Overtime.
- Bonus.
- Deduction.
- Payroll Period.
- Payroll Record.
- Payslip.
- Payroll Approval.
- Payroll Payment Record.

### Payroll Flow

1. Tạo kỳ lương.
2. Tổng hợp dữ liệu chấm công.
3. Tổng hợp tăng ca.
4. Tổng hợp phụ cấp.
5. Tổng hợp thưởng.
6. Tổng hợp khoản khấu trừ hợp lệ.
7. Tính lương.
8. Tạo bảng lương DRAFT.
9. HR kiểm tra.
10. Gửi phê duyệt.
11. Admin hoặc người có quyền phê duyệt.
12. Ghi nhận thanh toán lương.
13. Công bố phiếu lương.
14. Lưu lịch sử.

### Business Rules

- Không tính lương từ dữ liệu chấm công chưa được xác nhận.
- Không sửa trực tiếp kỳ lương đã phê duyệt.
- Sử dụng adjustment nếu cần điều chỉnh.
- Không để Staff Coordinator thay đổi lương.
- Nhân viên chỉ được xem phiếu lương của mình nếu có quyền.
- Dữ liệu lương phải được bảo vệ riêng.
- Sử dụng BigDecimal.
- Lưu snapshot công thức và dữ liệu đầu vào của kỳ lương.

Không hard-code quy định thuế, bảo hiểm hoặc luật lao động khi chưa xác định yêu cầu pháp lý.

Trong MVP, sử dụng công thức lương cấu hình được và dữ liệu giả lập.

---

## 40. INCIDENT MANAGEMENT

Quản lý sự cố:

- Bác sĩ nghỉ đột xuất.
- Nhân viên vắng mặt.
- Thiếu nhân sự.
- Phòng khám quá tải.
- Thiết bị hỏng.
- Phòng không khả dụng.
- Mẫu xét nghiệm thất lạc.
- Workflow bị lỗi.
- Thanh toán cần đối soát.
- Sai lệch tồn kho.
- Sự cố hệ thống.
- Khiếu nại.
- Sự cố vận hành khác.

Incident bao gồm:

- Incident ID.
- Incident Type.
- Severity.
- Reporter ID.
- Department ID.
- Assigned Staff ID.
- Related Resource ID.
- Description.
- Impact.
- Status.
- Resolution.
- Created At.
- Acknowledged At.
- Resolved At.
- Closed At.

Hỗ trợ:

- Assignment.
- Escalation.
- Reassignment.
- Comment.
- Attachment.
- Resolution.
- Reopen.
- Audit History.

Sự cố chuyên môn y tế phải được phân quyền riêng, không mặc định hiển thị cho toàn bộ Admin hoặc Staff Coordinator.

---

## 41. CONTENT MANAGEMENT SYSTEM

Admin có thể quản lý:

- Homepage Banner.
- Hospital Introduction.
- Department Introduction.
- Doctor Public Profile.
- Service Information.
- News.
- Announcement.
- FAQ.
- Contact.
- Working Hours.
- Medical Guide.

Content Status:

- DRAFT.
- PENDING_REVIEW.
- PUBLISHED.
- ARCHIVED.

Hỗ trợ:

- Preview.
- Publish.
- Unpublish.
- Scheduled Publishing.
- Version History.
- Image Upload.
- Content Approval.

Doctor Public Profile chỉ chứa các thông tin được phép công bố:

- Họ tên.
- Ảnh.
- Chuyên khoa.
- Chức danh.
- Kinh nghiệm.
- Chuyên môn.
- Giới thiệu.
- Lịch khám công khai.

Không công bố lương, hợp đồng, thông tin cá nhân nội bộ hoặc tài liệu nhạy cảm.

---

## 42. SECURITY ARCHITECTURE

### Authentication

- Keycloak.
- OAuth2.
- OpenID Connect.
- JWT.
- Authorization Code Flow với PKCE cho frontend phù hợp.
- Token Expiration.
- Refresh Token Rotation nếu được cấu hình.
- Session Revocation.
- MFA cho tài khoản đặc quyền nếu phù hợp.

### Authorization

- RBAC.
- Permission-Based Authorization.
- Resource Ownership.
- Department Scope.
- Staff Assignment.
- Patient Consent.
- Least Privilege.
- Separation of Duties.

API Gateway không phải lớp authorization duy nhất.

Mỗi Microservice phải tự:

- Xác thực token.
- Kiểm tra issuer.
- Kiểm tra audience.
- Kiểm tra expiration.
- Kiểm tra permission.
- Kiểm tra resource ownership.
- Kiểm tra business invariant.

### Service-to-Service Security

- Service Account.
- Client Credentials hoặc cơ chế phù hợp.
- Internal API Protection.
- Kafka ACL.
- Network Isolation.
- Secret Management.
- TLS trong production.

### Patient Data Protection

- Không truy cập hồ sơ không liên quan.
- Không log dữ liệu bệnh án nhạy cảm.
- Không log token.
- Không log mật khẩu.
- Không log thông tin thanh toán nhạy cảm.
- Không sử dụng public file URL cho dữ liệu y tế.
- Kiểm tra quyền tải file.
- Kiểm tra file type.
- Kiểm tra file size.
- Chống malicious file upload.
- Encryption in Transit.
- Encryption at Rest phù hợp môi trường.
- Backup.
- Recovery.
- Data Retention Policy.

Hỗ trợ cơ chế truy cập khẩn cấp có lý do, giới hạn và audit nếu được yêu cầu.

Không sử dụng dữ liệu bệnh nhân thật trong development.

Không tuyên bố hệ thống tuân thủ pháp luật hoặc tiêu chuẩn y tế khi chưa được đánh giá chính thức.

---

## 43. AUDIT LOGGING

Audit các hành động:

- Login.
- Failed Login.
- Role Change.
- Permission Change.
- Patient Record Access.
- Patient Profile Change.
- Appointment Change.
- Check-in.
- Queue Override.
- Medical Record Change.
- Diagnostic Result Verification.
- Diagnostic Result Amendment.
- Prescription Signing.
- Prescription Cancellation.
- Payment.
- Refund.
- Stock Adjustment.
- Medication Dispensing.
- Workflow Task Skip.
- Staff Assignment Change.
- Attendance Adjustment.
- Payroll Approval.
- CMS Publishing.
- Incident Resolution.

Audit Record:

- Audit ID.
- Actor ID.
- Actor Type.
- Action.
- Resource Type.
- Resource ID.
- Department ID.
- Timestamp.
- Correlation ID.
- Reason.
- Result.
- Changed Fields hoặc reference đến version phù hợp.

Không sao chép toàn bộ dữ liệu bệnh án nhạy cảm vào Audit Log nếu không cần thiết.

Audit Log phải được bảo vệ khỏi chỉnh sửa trái phép.

---

## 44. BACKGROUND JOBS

Xây dựng Scheduled Jobs cho:

- Slot Hold Expiration.
- Appointment Expiration.
- Appointment No-show.
- Appointment Reminder.
- Medication Reminder.
- Follow-up Reminder.
- Queue Timeout.
- Workflow Task Timeout.
- Workflow Escalation.
- Outbox Publishing.
- Event Recovery.
- Payment Reconciliation.
- Stock Reservation Expiration.
- Medication Expiration Alert.
- Low Stock Alert.
- Staff Shortage Alert.
- Attendance Summary.
- Payroll Preparation.
- Reporting Aggregation.

Mỗi job phải:

- Idempotent.
- Có batch size phù hợp.
- Có retry policy.
- Có timeout.
- Có monitoring.
- Có Audit Log nếu cần.
- An toàn khi nhiều instance chạy đồng thời.
- Không xử lý trùng cùng một record.

Sử dụng database locking, job claiming hoặc distributed coordination phù hợp.

---

## 45. REPORTING AND ANALYTICS

### Operational Reports

- Tổng số bệnh nhân.
- Tổng số lượt khám.
- Appointment online.
- Walk-in.
- No-show rate.
- Cancellation rate.
- Late arrival rate.
- Average waiting time.
- Average consultation time.
- Department throughput.
- Doctor workload.
- Room utilization.
- Equipment utilization.
- Queue backlog.
- Workflow completion rate.
- Workflow failure rate.

### Financial Reports

- Doanh thu khám.
- Doanh thu xét nghiệm.
- Doanh thu chẩn đoán hình ảnh.
- Doanh thu thuốc.
- Doanh thu theo dịch vụ.
- Doanh thu theo phòng ban.
- Outstanding Balance.
- Refund.
- Cashier Reconciliation.

### Pharmacy Reports

- Tồn kho.
- Thuốc sắp hết hạn.
- Thuốc hết hạn.
- Thuốc bị thu hồi.
- Stock Movement.
- Medication Dispensing.
- Stock Discrepancy.

### HR Reports

- Nhân sự theo phòng ban.
- Staff Availability.
- Working Hours.
- Overtime.
- Absence.
- Leave.
- Payroll.
- Workforce Cost.

Báo cáo phải có:

- Date Range.
- Department Filter.
- Staff Filter nếu phù hợp.
- Pagination.
- Chart.
- Export nếu được yêu cầu.
- Role-based Access.

Không sử dụng dữ liệu báo cáo eventual consistency để quyết định nghiệp vụ tài chính hoặc chuyên môn quan trọng.

---

## 46. FRONTEND UI/UX DESIGN

Thiết kế giao diện theo phong cách bệnh viện hiện đại, chuyên nghiệp, rõ ràng và dễ sử dụng.

### Design System

- Primary Color: Medical Blue hoặc Teal.
- Background: White và Neutral.
- Typography dễ đọc.
- Consistent Spacing.
- Status Indicator.
- Accessible Contrast.
- Responsive Layout.
- Reusable Components.

### Patient Experience

Ưu tiên:

- Mobile-first.
- Đặt lịch ít bước.
- Thông tin dễ hiểu.
- Timeline trực quan.
- Nút hành động rõ ràng.
- Hướng dẫn phòng cần đến.
- Realtime Queue.
- Notification.
- Medication Calendar.

### Staff Experience

Ưu tiên:

- Desktop-first nhưng responsive.
- Ít thao tác.
- Quick Search.
- Keyboard-friendly.
- Task-oriented Dashboard.
- Queue Panel.
- Patient Context.
- Confirmation Dialog cho hành động quan trọng.
- Error Message rõ ràng.
- Không mất dữ liệu form khi lỗi mạng nếu có thể phục hồi an toàn.

### Admin Experience

- Sidebar.
- Dashboard.
- Data Table.
- Calendar.
- Kanban Board.
- Filter.
- Bulk Action có kiểm soát.
- Audit History.
- Report Charts.
- Permission-aware Components.

Không chỉ tạo giao diện với mock data.

Các chức năng chính phải kết nối backend thật.

Không để frontend quyết định tính hợp lệ cuối cùng của nghiệp vụ.

---

## 47. OBSERVABILITY

### Logging

Structured Logging bao gồm:

- Timestamp.
- Service Name.
- Log Level.
- Correlation ID.
- Trace ID.
- Span ID.
- Operation.
- Error Code.

Không log dữ liệu nhạy cảm.

### Metrics

- Request Count.
- Error Rate.
- Request Latency.
- Kafka Consumer Lag.
- Outbox Backlog.
- Dead Letter Count.
- Saga Failure Count.
- Workflow Failure Count.
- Database Connection Pool.
- JVM Memory.
- CPU Usage.
- Queue Backlog.
- Appointment Conflict Count.
- Payment Reconciliation Backlog.

### Distributed Tracing

Theo dõi request xuyên:

- API Gateway.
- REST Communication.
- Kafka Events.
- Workflow Engine.
- Business Services.

Truyền Correlation ID và tracing context phù hợp.

### Health Check

- Liveness.
- Readiness.
- Database Health.
- Kafka Health.
- Redis Health.
- Workflow Engine Health.

Không để dependency không thiết yếu làm toàn bộ service mất readiness nếu service vẫn có thể phục vụ chức năng an toàn.

---

## 48. TESTING STRATEGY

### Unit Test

Kiểm thử:

- Domain Logic.
- Business Rule.
- State Transition.
- Validation.
- Calculation.
- Permission Guard.
- Compensation Logic.

### Integration Test

Sử dụng Testcontainers cho:

- PostgreSQL.
- Kafka.
- Redis nếu cần.

Kiểm thử:

- Repository.
- Transaction.
- Database Constraint.
- Outbox.
- Inbox.
- Event Consumer.
- API.
- Concurrency.

### Contract Test

Kiểm thử:

- REST API Contract.
- Kafka Event Contract.
- Event Version Compatibility.
- Service Integration.

### End-to-End Test

Sử dụng Playwright hoặc công cụ phù hợp.

### Mandatory Business Test Cases

1. Đặt lịch thành công.
2. Đặt lịch trong quá khứ.
3. Đặt lịch ngoài ca.
4. Hai bệnh nhân đặt slot cuối cùng.
5. Slot hold hết hạn.
6. Xác nhận slot đồng thời với expiration job.
7. Đổi lịch thành công.
8. Đổi lịch thất bại nhưng giữ được lịch cũ.
9. Hủy lịch.
10. Bệnh nhân đến sớm.
11. Bệnh nhân đến trễ.
12. Bệnh nhân không đến.
13. Bác sĩ nghỉ đột xuất.
14. Walk-in không có tài khoản.
15. Check-in request bị gửi hai lần.
16. Tạo Patient Visit bị timeout.
17. Nhiều nhân viên gọi cùng Queue Ticket.
18. Bệnh nhân bỏ lỡ lượt.
19. Bệnh nhân quay lại hàng đợi.
20. Khám không cần xét nghiệm.
21. Khám không cần thuốc.
22. Chỉ định nhiều xét nghiệm.
23. Kết quả hoàn thành không cùng thời điểm.
24. Bệnh nhân bỏ qua bước bắt buộc.
25. Bệnh nhân từ chối dịch vụ.
26. Mẫu xét nghiệm không hợp lệ.
27. Mẫu xét nghiệm bị thất lạc.
28. Thiết bị bị hỏng.
29. Kết quả cần đính chính.
30. Bác sĩ chỉ định bổ sung.
31. Thanh toán thành công.
32. Thanh toán thất bại.
33. Thanh toán một phần.
34. Thanh toán trùng.
35. Payment callback trùng.
36. Payment status chưa xác định.
37. Hoàn tiền một phần.
38. Hoàn tiền toàn phần.
39. Thuốc hết hàng.
40. Thuốc hết hạn.
41. Thuốc bị thu hồi.
42. Cấp phát thuốc một phần.
43. Cấp phát thuốc trùng.
44. Hai dược sĩ cấp phát số thuốc cuối cùng.
45. Đã thanh toán nhưng không thể cấp phát.
46. Đơn thuốc chưa ký.
47. Đơn thuốc bị thay thế.
48. Bệnh nhân rời viện giữa chừng.
49. Kết quả có sau ngày khám.
50. Nhân viên bị phân công trùng ca.
51. Nhân viên không đủ chuyên môn.
52. Bác sĩ được phân công nhiều phòng không hợp lệ.
53. Staff Coordinator truy cập bảng lương trái phép.
54. Bệnh nhân truy cập hồ sơ người khác.
55. Nhân viên truy cập bệnh án không liên quan.
56. Admin cố thay đổi chẩn đoán khi không có quyền.
57. Kafka event bị gửi trùng.
58. Kafka event đến sai thứ tự.
59. Kafka không khả dụng.
60. Database commit thành công nhưng publish event thất bại.
61. Service restart giữa Saga.
62. Compensation thất bại.
63. Workflow Engine không khả dụng.
64. Notification bị gửi trùng.
65. Medication Reminder sau khi đơn thuốc bị thay thế.
66. Payroll bị chỉnh sửa sau phê duyệt.
67. Bảng giá thay đổi nhưng hóa đơn cũ không thay đổi.
68. Hai instance cùng chạy Scheduled Job.
69. Patient Portal nhận trạng thái realtime bị chậm.
70. Hệ thống phục hồi sau sự cố mà không tạo dữ liệu trùng.

Mỗi test case cần:

- Test Case ID.
- Related Use Case.
- Preconditions.
- Test Data.
- Steps.
- Expected Result.
- Actual Result.
- Priority.
- Test Type.

Không chỉ kiểm thử Happy Path.

---

## 49. PROJECT STRUCTURE

Sử dụng Monorepo:

smart-hospital-management/

    backend/
        pom.xml
        api-gateway/
        patient-service/
        organization-service/
        hr-service/
        scheduling-service/
        appointment-service/
        reception-service/
        clinical-service/
        diagnostic-service/
        workflow-service/
        billing-service/
        pharmacy-service/
        notification-service/
        cms-service/
        reporting-service/
        shared/
            common-core/
            event-contracts/
            observability/
            test-support/

    frontend/
        patient-portal/
        staff-portal/
        admin-portal/
        queue-display/
        shared-ui/
        api-client/

    infrastructure/
        docker/
        postgres/
        kafka/
        redis/
        keycloak/
        minio/
        workflow/
        monitoring/

    docs/
        requirements/
        use-cases/
        business-rules/
        architecture/
        adr/
        bpmn/
        sequence-diagrams/
        state-machines/
        erd/
        api-contracts/
        event-contracts/
        security/
        testing/
        deployment/

    scripts/
        setup/
        seed/
        development/
        testing/

    docker-compose.yml
    .env.example
    README.md

Mỗi Business Service có cấu trúc phù hợp:

    domain/
        model/
        valueobject/
        event/
        policy/
        exception/

    application/
        command/
        query/
        usecase/
        port/

    infrastructure/
        persistence/
        messaging/
        integration/
        configuration/

    presentation/
        controller/
        request/
        response/
        mapper/

Có thể điều chỉnh theo độ phức tạp của service.

Không đưa Business Entity, Repository hoặc Domain Service vào shared library.

Shared library chỉ chứa thành phần kỹ thuật hoặc contract cần thiết, có version rõ ràng.

---

## 50. LOCAL DEVELOPMENT ENVIRONMENT

Toàn bộ hệ thống phải có thể phát triển trên local.

Docker Compose hỗ trợ:

- PostgreSQL.
- Kafka.
- Redis.
- Keycloak.
- MinIO.
- Workflow Engine.
- API Gateway.
- Business Services.
- Frontend.
- Observability Stack.

Sử dụng Docker Compose Profiles:

- core.
- booking.
- clinical.
- diagnostic.
- billing.
- pharmacy.
- hr.
- workflow.
- monitoring.
- full.

Các profile chỉ là định hướng. Phải thiết kế dependency để khởi động đúng nhóm service cần thiết.

Cho phép:

- Chạy infrastructure trong Docker.
- Chạy từng Spring Boot Service bằng IntelliJ.
- Chạy frontend bằng npm hoặc pnpm.
- Sử dụng local environment variables.
- Sử dụng mock adapter cho external service chưa tích hợp.

Không yêu cầu chạy toàn bộ Microservices cùng lúc khi phát triển một domain.

Tối ưu cho máy development RAM khoảng 12GB.

Giới hạn JVM Heap phù hợp.

Không bật toàn bộ monitoring stack theo mặc định.

Không yêu cầu cloud account.

Không commit:

- Password.
- Secret.
- Private Key.
- Access Token.
- Production Credential.

Cung cấp:

- .env.example.
- Database Initialization Script.
- Keycloak Realm Configuration.
- Seed Data.
- Docker Compose.
- README.
- Health Check.
- Development Startup Guide.
- Troubleshooting Guide.

---

## 51. SEED DATA

Tạo dữ liệu giả lập phục vụ demo.

Ví dụ:

- 1 bệnh viện.
- 5 chuyên khoa.
- 8 phòng ban.
- 12 phòng khám.
- 15 bác sĩ.
- 10 y tá.
- 5 lễ tân.
- 6 kỹ thuật viên.
- 3 dược sĩ.
- 3 thu ngân.
- 2 điều phối viên.
- 1 HR Manager.
- 1 Admin.
- 50 bệnh nhân giả lập.
- 20 dịch vụ.
- 30 loại thuốc giả lập.
- Nhiều ca làm việc.
- Nhiều slot đặt lịch.
- Một số Appointment.
- Một số Patient Visit.
- Một số Diagnostic Order.
- Một số Invoice.
- Một số Incident.

Dữ liệu thuốc và bệnh án dùng để kiểm thử, không được coi là hướng dẫn điều trị thực tế.

Tạo tài khoản demo cho từng role.

Không sử dụng thông tin cá nhân thật.

Seed Data phải idempotent hoặc có hướng dẫn reset môi trường rõ ràng.

---

## 52. BUSINESS RULE CONFIGURATION

Các chính sách phải cấu hình được.

Giá trị development tham khảo:

- Appointment booking horizon: 30 ngày.
- Slot hold duration: 5 phút.
- Early check-in window: 30 phút.
- Late arrival grace period: 15 phút.
- Cancellation deadline: 2 giờ trước lịch.
- Queue recall limit: 3 lần.
- Appointment reminder: 24 giờ trước lịch.

Đây chỉ là dữ liệu seed giả lập, không phải quy định bệnh viện thực tế.

Phải cho phép điều chỉnh theo:

- Hospital.
- Department.
- Service.
- Doctor nếu phù hợp.
- Effective Date.
- Policy Version.

Lưu policy version hoặc snapshot đối với nghiệp vụ cần truy vết.

Không áp dụng hồi tố một cách tùy ý khi policy thay đổi.

---

## 53. NON-FUNCTIONAL REQUIREMENTS

### Maintainability

- Clean Code.
- SOLID.
- Domain Boundary.
- Consistent Naming.
- Documentation.
- Automated Test.
- Architecture Decision Record.

### Reliability

- Retry.
- Idempotency.
- Recovery.
- Reconciliation.
- Durable Workflow.
- Audit.
- Backup.

### Performance

- Pagination.
- Database Index.
- Query Optimization.
- Connection Pool.
- Cache khi phù hợp.
- Asynchronous Processing.
- Avoid N+1 Query.

### Scalability

- Stateless Service khi phù hợp.
- Independent Deployment.
- Horizontal Scaling.
- Kafka Consumer Group.
- Database Scaling Strategy.

### Accessibility

- Keyboard Navigation.
- Accessible Form.
- Readable Font.
- Clear Status.
- Sufficient Contrast.
- Responsive Design.

### Availability

- Graceful Degradation.
- Fault Isolation.
- Health Check.
- Circuit Breaker.
- Timeout.
- Manual Recovery Procedure.

Không tự đặt SLA hoặc cam kết hiệu năng production khi chưa benchmark.

Đề xuất mục tiêu đo lường và kiểm thử trong môi trường phù hợp.

---

## 54. REQUIRED DOCUMENTATION

Trước khi triển khai source code, phải cung cấp:

### Business Documentation

- Project Overview.
- Business Requirement Document.
- Software Requirement Specification.
- Scope.
- Out of Scope.
- Stakeholder List.
- Actor Matrix.
- Role Permission Matrix.
- Functional Requirements.
- Non-functional Requirements.
- Use Case Catalog.
- Use Case Specification.
- Business Rule Catalog.
- Exception Catalog.
- Acceptance Criteria.
- Assumptions.
- Open Questions.

### Architecture Documentation

- C4 System Context Diagram.
- C4 Container Diagram.
- Component Diagram cho service quan trọng.
- Bounded Context Map.
- Microservice Responsibility Matrix.
- Data Ownership Matrix.
- Service Dependency Graph.
- Communication Matrix.
- Architecture Decision Records.
- Security Architecture.
- Local Deployment Architecture.
- Production Deployment Proposal.

### Workflow Documentation

- BPMN Patient Journey.
- Online Appointment BPMN.
- Walk-in BPMN.
- Clinical Consultation BPMN.
- Diagnostic BPMN.
- Billing BPMN.
- Pharmacy BPMN.
- Staff Scheduling BPMN.
- Exception Flow.
- State Transition Matrix.
- Saga Sequence Diagram.
- Compensation Flow.
- Failure Recovery Matrix.

### Data Documentation

- Conceptual Domain Model.
- Logical Domain Relationship Diagram.
- ERD per Service.
- Data Dictionary.
- Database Schema.
- Constraint Design.
- Index Design.
- Migration Strategy.

### Integration Documentation

- REST API Catalog.
- OpenAPI Specification.
- Kafka Topic Catalog.
- Event Contract.
- Command Contract.
- Event Versioning Strategy.
- Idempotency Strategy.
- Outbox and Inbox Design.
- Consistency Model.

### Frontend Documentation

- Sitemap.
- Role-based Navigation.
- Page Inventory.
- Wireframe Description.
- Component Design.
- User Journey.
- UI State.
- Error Handling.

### Testing Documentation

- Testing Strategy.
- Unit Test Plan.
- Integration Test Plan.
- Contract Test Plan.
- End-to-End Test Plan.
- Security Test Plan.
- Concurrency Test Plan.
- Failure Recovery Test Plan.
- Acceptance Checklist.

Sử dụng Mermaid cho sơ đồ trong tài liệu Markdown khi phù hợp.

Tạo BPMN 2.0 file cho workflow được triển khai bằng Camunda.

---

## 55. USE CASE SPECIFICATION TEMPLATE

Mỗi Use Case phải bao gồm:

- Use Case ID.
- Use Case Name.
- Description.
- Business Goal.
- Primary Actor.
- Supporting Actors.
- Trigger.
- Preconditions.
- Main Flow.
- Alternative Flow.
- Exception Flow.
- Postconditions.
- Business Rules.
- State Transitions.
- Data Ownership.
- Related Microservices.
- Related REST APIs.
- Related Commands.
- Related Events.
- Transaction Boundary.
- Consistency Requirement.
- Authorization.
- Audit Requirement.
- Notification Requirement.
- Recovery Flow.
- Compensation Flow.
- Acceptance Criteria.
- Test Cases.

Ví dụ Use Case ID:

- UC-AUTH-001.
- UC-PATIENT-001.
- UC-APPOINTMENT-001.
- UC-RECEPTION-001.
- UC-QUEUE-001.
- UC-CLINICAL-001.
- UC-DIAGNOSTIC-001.
- UC-BILLING-001.
- UC-PHARMACY-001.
- UC-WORKFLOW-001.
- UC-SCHEDULING-001.
- UC-HR-001.
- UC-ADMIN-001.
- UC-NOTIFICATION-001.
- UC-CMS-001.

Phải truy vết từ Requirement đến Use Case, Business Rule, API và Test Case.

---

## 56. IMPLEMENTATION ROADMAP

Không triển khai toàn bộ hệ thống trong một lần.

### Phase 0: Business Analysis

- Phân tích nghiệp vụ.
- Xác định phạm vi.
- Actor.
- Permission.
- Use Case.
- Business Rule.
- Patient Journey.
- BPMN.
- State Machine.
- Exception Flow.
- Assumption.
- Open Question.

### Phase 1: Architecture and Foundation

- Monorepo.
- Maven.
- Spring Boot.
- API Gateway.
- Keycloak.
- PostgreSQL.
- Kafka.
- Redis.
- Docker Compose.
- Global Exception.
- Logging.
- Event Contract.
- Outbox.
- Inbox.
- Security Foundation.

### Phase 2: Patient, Organization and Scheduling

- Patient Service.
- Organization Service.
- Staff Profile.
- Department.
- Specialty.
- Room.
- Equipment.
- Service Catalog.
- Shift.
- Staff Assignment.
- Availability.
- Capacity.

### Phase 3: Appointment and Reception

- Appointment Slot.
- Slot Hold.
- Online Booking.
- Reschedule.
- Cancel.
- Walk-in.
- Check-in.
- Patient Visit Creation.
- Queue Management.
- Appointment Exceptions.

### Phase 4: Core Patient Journey

- Workflow Engine.
- Workflow Instance.
- Workflow Task.
- Clinical Service.
- Vital Signs.
- Encounter.
- Consultation.
- Basic Diagnosis.
- Patient Journey Timeline.

### Phase 5: Diagnostic Workflow

- Service Request.
- Diagnostic Order.
- Laboratory.
- Sample Tracking.
- Radiology.
- Result Verification.
- Doctor Review.
- Additional Orders.
- Diagnostic Exception Handling.

### Phase 6: Billing and Pharmacy

- Charge Item.
- Invoice.
- Payment.
- Refund.
- Prescription.
- Inventory.
- Stock Reservation.
- Dispensing.
- Saga.
- Financial Reconciliation.

### Phase 7: Patient Portal

- Public Website.
- Online Appointment UI.
- Patient Dashboard.
- Realtime Queue.
- Patient Journey.
- Medical History.
- Prescription.
- Medication Reminder.
- Follow-up.

### Phase 8: Staff and Admin Portal

- Staff Dashboard.
- Staff Coordinator.
- Department Management.
- Staff Management.
- Shift Calendar.
- Attendance.
- Leave.
- Payroll.
- Incident.
- CMS.

### Phase 9: Reporting and Observability

- Reporting Read Model.
- Operational Dashboard.
- Financial Dashboard.
- HR Dashboard.
- Prometheus.
- Grafana.
- Distributed Tracing.
- Centralized Logging.

### Phase 10: Quality Assurance

- Unit Test.
- Integration Test.
- Contract Test.
- End-to-End Test.
- Concurrency Test.
- Security Test.
- Failure Recovery Test.
- Performance Test.
- Documentation.
- Deployment Guide.

Sau mỗi phase:

- Kiểm tra build.
- Kiểm tra migration.
- Kiểm tra test.
- Kiểm tra security.
- Kiểm tra acceptance criteria.
- Cập nhật documentation.
- Cập nhật ADR nếu có quyết định mới.
- Cung cấp hướng dẫn chạy.
- Liệt kê các chức năng đã hoàn thành.
- Liệt kê các chức năng chưa hoàn thành.
- Liệt kê technical debt.
- Không tuyên bố hoàn thành nếu chưa kiểm thử.

---

## 57. AI CODING AGENT WORKING RULES

Tuân thủ các quy tắc sau trong toàn bộ quá trình:

1. Không tạo ứng dụng CRUD đơn giản thay cho nghiệp vụ.
2. Không tự ý bỏ qua Business Rule.
3. Không tạo Microservice theo từng database table.
4. Không tạo Microservice theo từng role.
5. Không tạo Distributed Monolith.
6. Không truy cập database của service khác.
7. Không chia sẻ JPA Entity.
8. Không tạo circular dependency.
9. Không tạo synchronous call chain dài không cần thiết.
10. Không sử dụng @Transactional để giả định distributed transaction.
11. Không bỏ qua Transactional Outbox khi cần reliable event publishing.
12. Không giả định Kafka event chỉ được gửi một lần.
13. Không bỏ qua idempotency.
14. Không bỏ qua concurrency control.
15. Không để frontend quyết định Business Rule.
16. Không cho phép cập nhật status tùy ý.
17. Không bỏ qua authorization ở Business Service.
18. Không cho phép truy cập hồ sơ bệnh nhân trái phép.
19. Không sử dụng dữ liệu bệnh nhân thật.
20. Không log dữ liệu nhạy cảm.
21. Không hard-code secret.
22. Không hard-code chính sách có thể thay đổi.
23. Không sử dụng float hoặc double cho tiền.
24. Không tạo tồn kho âm.
25. Không cho phép overbooking.
26. Không tạo hóa đơn hoặc giao dịch trùng.
27. Không cấp phát thuốc trùng.
28. Không tự ý thay đổi đơn thuốc.
29. Không tự động đưa ra quyết định điều trị.
30. Không đánh dấu task chưa thực hiện là hoàn thành.
31. Không coi mọi bệnh nhân đều cần xét nghiệm.
32. Không coi mọi bệnh nhân đều cần thuốc.
33. Không coi mọi dịch vụ đều cần thanh toán trước.
34. Không bỏ qua trường hợp bệnh nhân walk-in.
35. Không yêu cầu bệnh nhân phải có tài khoản mới được khám.
36. Không xóa cứng hồ sơ y tế hoặc giao dịch tài chính đã xác nhận.
37. Không sửa database schema mà không có migration.
38. Không tạo dữ liệu giả trong production logic.
39. Không tạo frontend chỉ có giao diện mock.
40. Không bỏ qua loading, empty và error state.
41. Không tạo code placeholder cho nghiệp vụ chính rồi tuyên bố đã hoàn thành.
42. Không tự ý thay đổi kiến trúc đã thống nhất.
43. Không sử dụng dependency không tương thích.
44. Không triển khai công nghệ chỉ để tăng số lượng công nghệ.
45. Không tạo abstraction không có mục đích.
46. Không tối ưu quá sớm.
47. Không bỏ qua test case ngoại lệ.
48. Không bỏ qua distributed failure scenario.
49. Không compensation khi chưa xác định trạng thái thực tế.
50. Không tuyên bố hệ thống production-ready nếu chưa được kiểm chứng.

Khi phát hiện yêu cầu mâu thuẫn:

- Ghi nhận vấn đề.
- Phân tích tác động.
- Đề xuất phương án.
- Giải thích trade-off.
- Yêu cầu xác nhận nếu ảnh hưởng đến nghiệp vụ hoặc kiến trúc quan trọng.

Khi thiếu yêu cầu:

- Ghi vào Assumptions.
- Ghi vào Open Questions.
- Đề xuất giá trị development phù hợp.
- Không tự ý coi giả định là quy định bệnh viện thực tế.

Khi triển khai:

- Đọc source code hiện có trước khi chỉnh sửa.
- Kiểm tra dependency.
- Kiểm tra Git diff.
- Không xóa chức năng đang hoạt động không liên quan.
- Tạo migration mới.
- Viết test.
- Chạy build.
- Chạy test.
- Sửa lỗi.
- Cập nhật documentation.

Mỗi quyết định kiến trúc quan trọng phải được ghi nhận bằng ADR.

---

## 58. DEFINITION OF DONE

Một Use Case chỉ được xem là hoàn thành khi:

- Main Flow hoạt động.
- Alternative Flow hoạt động.
- Exception Flow được xử lý.
- Business Rule được kiểm tra ở backend.
- Authorization hoạt động.
- State Transition hợp lệ.
- Database Constraint phù hợp.
- Transaction Boundary rõ ràng.
- Idempotency được xử lý nếu cần.
- Concurrency được xử lý nếu cần.
- Event được publish đáng tin cậy nếu cần.
- Consumer xử lý event trùng an toàn.
- Recovery Flow được xác định.
- Compensation được xác định nếu cần.
- Audit Log được ghi nhận.
- API Documentation được cập nhật.
- Frontend kết nối backend.
- Unit Test thành công.
- Integration Test thành công.
- Acceptance Criteria được đáp ứng.
- Không có lỗi nghiêm trọng chưa xử lý.

---

## 59. FIRST TASK — START WITH PHASE 0

Bắt đầu từ Phase 0: Business Analysis and System Architecture.

Chưa viết source code ngay.

Hãy thực hiện theo thứ tự:

### Step 1

Phân tích toàn bộ yêu cầu.

Xác định:

- Project Scope.
- Out of Scope.
- Stakeholders.
- Actors.
- Business Domains.
- Business Goals.
- Assumptions.
- Open Questions.

### Step 2

Xây dựng Role Permission Matrix.

Xác định rõ:

- Ai được thực hiện hành động nào.
- Ai được xem dữ liệu nào.
- Phạm vi phòng ban.
- Phạm vi tài nguyên.
- Các quyền cần phê duyệt.

### Step 3

Tạo Use Case Catalog đầy đủ.

Phân nhóm theo Business Domain.

Xác định mức độ ưu tiên:

- P0: Core Business.
- P1: Important.
- P2: Enhancement.
- P3: Future.

### Step 4

Phân tích chi tiết Patient Journey.

Bao gồm:

- Online Appointment.
- Walk-in.
- Check-in.
- Queue.
- Consultation.
- Diagnostic.
- Payment.
- Result Review.
- Prescription.
- Pharmacy.
- Visit Completion.
- Medication Reminder.
- Follow-up.

Phải có Happy Path, Alternative Flow và Exception Flow.

### Step 5

Tạo BPMN cho Patient Journey.

Hỗ trợ:

- Không cần xét nghiệm.
- Không cần thuốc.
- Nhiều dịch vụ.
- Xét nghiệm song song.
- Bệnh nhân đến trễ.
- Bệnh nhân không đến.
- Bệnh nhân bỏ lỡ lượt.
- Bệnh nhân bỏ qua bước.
- Bệnh nhân từ chối dịch vụ.
- Bệnh nhân rời viện.
- Bác sĩ nghỉ đột xuất.
- Thiết bị hỏng.
- Thanh toán thất bại.
- Thuốc hết hàng.

### Step 6

Xác định Bounded Context.

Đánh giá Microservice Boundary.

Tạo:

- Context Map.
- Service Responsibility Matrix.
- Data Ownership Matrix.
- Service Dependency Graph.

Phải đặc biệt kiểm tra ranh giới giữa:

- Scheduling và Appointment.
- Reception và Clinical.
- Clinical và Diagnostic.
- Clinical và Pharmacy.
- Billing và Pharmacy.
- Workflow và Business Services.
- Organization và HR.
- Notification và Patient Portal.

### Step 7

Thiết kế Domain Model và State Machine.

Tạo State Transition Matrix.

Xác định Business Invariant.

### Step 8

Thiết kế Distributed Transaction.

Tạo Saga Sequence Diagram.

Xác định:

- Transaction Boundary.
- Strong Consistency.
- Eventual Consistency.
- Outbox.
- Inbox.
- Retry.
- Idempotency.
- Compensation.
- Recovery.

### Step 9

Thiết kế ERD và Database Ownership.

Tạo ERD riêng cho từng service.

Không tạo một database dùng chung cho tất cả service.

### Step 10

Thiết kế REST API và Event Contract.

Xác định:

- Endpoint.
- Request.
- Response.
- Error Code.
- Permission.
- Event.
- Producer.
- Consumer.
- Topic.
- Partition Key.
- Idempotency.

### Step 11

Thiết kế Frontend Sitemap.

Xác định:

- Public Website.
- Patient Portal.
- Staff Portal.
- Admin Portal.
- Queue Display.

### Step 12

Đề xuất Implementation Roadmap.

Tối ưu môi trường local cho máy RAM khoảng 12GB.

Xác định nhóm Microservices cần chạy theo từng phase.

### FINAL INSTRUCTION

Hãy bắt đầu bằng việc tạo bộ tài liệu Phase 0 có cấu trúc rõ ràng.

Ưu tiên phân tích chính xác nghiệp vụ trước khi lựa chọn cách triển khai kỹ thuật.

Không bắt đầu codingReceptionServiceApplication toàn bộ hệ thống khi chưa xác định rõ:

- Business Rules.
- Service Boundaries.
- Data Ownership.
- State Machines.
- Patient Journey.
- Exception Flows.
- Distributed Transactions.
- Security.
- Acceptance Criteria.

Nếu nội dung quá lớn, chia Phase 0 thành nhiều phần và duy trì tài liệu nhất quán trong thư mục docs/.

Không rút gọn hoặc bỏ qua các yêu cầu quan trọng chỉ vì giới hạn độ dài của một lần phản hồi.

Mục tiêu cuối cùng là xây dựng một hệ thống quản lý bệnh viện có nghiệp vụ chính xác, khả năng phục hồi khi xảy ra lỗi, bảo mật dữ liệu, có thể kiểm thử, có thể bảo trì và có khả năng mở rộng lâu dài.