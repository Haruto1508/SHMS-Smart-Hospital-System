import { initShmsI18n } from '@shms/shared-ui';

const staffVi = {
  staff: {
    label: 'Cổng nhân viên',
    loginTitle: 'Đăng nhập Cổng nhân viên SHMS',
    loginDesc: 'Mỗi vai trò nhân viên sẽ truy cập trang làm việc và URL riêng biệt sau khi xác thực.',
    loginBtn: 'Đăng nhập bằng Keycloak SSO',
    noRole: 'Tài khoản của bạn chưa được gán vai trò nhân viên nào.',
    confirmTitle: 'Xác nhận thao tác nghiệp vụ',
    confirmMsg: 'Bạn có chắc chắn muốn thực hiện thao tác "{{action}}"?',
    successMsg: 'Đã gửi yêu cầu "{{action}}" thành công.',
    roles: {
      RECEPTIONIST: {
        nav: 'Lễ tân',
        title: 'Trang nghiệp vụ Lễ tân',
        desc: 'Tiếp nhận bệnh nhân đặt lịch online, đăng ký walk-in và điều phối hàng đợi.',
        actions: ['Check-in lịch hẹn', 'Đăng ký Walk-in', 'Cấp số thứ tự mới', 'Đưa lại vào hàng đợi'],
      },
      DOCTOR: {
        nav: 'Bác sĩ',
        title: 'Trang làm việc Bác sĩ',
        desc: 'Thực hiện khám bệnh (Encounter), chỉ định cận lâm sàng, chẩn đoán và ký đơn thuốc.',
        actions: ['Gọi bệnh nhân tiếp theo', 'Bắt đầu Encounter', 'Tạo chỉ định xét nghiệm / CĐHA', 'Ký xác nhận đơn thuốc'],
      },
      NURSE: {
        nav: 'Y tá',
        title: 'Trang làm việc Y tá',
        desc: 'Đo dấu hiệu sinh tồn (Vital Signs), đánh giá ban đầu và hỗ trợ thực hiện y lệnh.',
        actions: ['Ghi nhận sinh hiệu', 'Đánh dấu sẵn sàng khám', 'Hỗ trợ lấy mẫu'],
      },
      LAB_TECHNICIAN: {
        nav: 'KTV Xét nghiệm',
        title: 'Trang làm việc Kỹ thuật viên Xét nghiệm',
        desc: 'Tiếp nhận chỉ định, lấy mẫu, sinh mã Specimen và gửi kết quả chờ xác nhận.',
        actions: ['Lấy mẫu & tạo mã Specimen', 'Nhập kết quả xét nghiệm', 'Báo mẫu không hợp lệ'],
      },
      RADIOLOGY_TECHNICIAN: {
        nav: 'KTV CĐHA',
        title: 'Trang làm việc Kỹ thuật viên Chẩn đoán Hình ảnh',
        desc: 'Quản lý hàng đợi chụp X-quang/siêu âm, tải ảnh kỹ thuật và chuyển bác sĩ đọc kết quả.',
        actions: ['Tiếp nhận ca chụp', 'Gửi hình ảnh & ghi chú kỹ thuật', 'Báo sự cố thiết bị'],
      },
      DIAGNOSTIC_REVIEWER: {
        nav: 'Xác nhận KQ',
        title: 'Trang Xác nhận Kết quả Cận lâm sàng',
        desc: 'Kiểm duyệt, ký phát hành kết quả và tạo phiên bản đính chính (không ghi đè lịch sử).',
        actions: ['Xác nhận & phát hành kết quả', 'Đính chính phiên bản mới', 'Yêu cầu thực hiện lại'],
      },
      PHARMACIST: {
        nav: 'Dược sĩ',
        title: 'Trang làm việc Nhà thuốc',
        desc: 'Kiểm tra đơn thuốc đã ký, lô/hạn dùng/thu hồi, giữ tồn kho và cấp phát thuốc.',
        actions: ['Giữ tồn kho theo lô', 'Cấp phát toàn bộ', 'Cấp phát một phần'],
      },
      CASHIER: {
        nav: 'Thu ngân',
        title: 'Trang làm việc Thu ngân',
        desc: 'Xem khoản phí, lập hóa đơn, thu tiền chính xác (BigDecimal) và yêu cầu hoàn tiền.',
        actions: ['Tạo khoản phí mới', 'Ghi nhận thanh toán', 'Gửi yêu cầu hoàn tiền'],
      },
      STAFF_COORDINATOR: {
        nav: 'Điều phối',
        title: 'Trang Điều phối Nhân sự & Lịch trực',
        desc: 'Tạo/công bố ca làm việc, phân công nhân sự, kiểm tra xung đột phòng và xử lý nghỉ đột xuất.',
        actions: ['Tạo ca làm việc mới', 'Công bố ca làm việc', 'Phân công nhân sự', 'Báo bác sĩ nghỉ đột xuất'],
      },
    },
  },
};

const staffEn = {
  staff: {
    label: 'Staff Portal',
    loginTitle: 'SHMS Staff Portal Sign In',
    loginDesc: 'Each staff role is routed to its own dedicated workspace URL after authentication.',
    loginBtn: 'Sign in with Keycloak SSO',
    noRole: 'Your account does not have any staff role assigned.',
    confirmTitle: 'Confirm Action',
    confirmMsg: 'Are you sure you want to execute "{{action}}"?',
    successMsg: 'Action "{{action}}" submitted successfully.',
    roles: {
      RECEPTIONIST: {
        nav: 'Reception',
        title: 'Receptionist Workspace',
        desc: 'Check in booked appointments, register walk-ins, and manage queue tickets.',
        actions: ['Check in appointment', 'Register walk-in', 'Issue queue ticket', 'Requeue missed ticket'],
      },
      DOCTOR: {
        nav: 'Doctor',
        title: 'Doctor Consultation Workspace',
        desc: 'Conduct encounters, order diagnostics, finalize diagnoses, and sign prescriptions.',
        actions: ['Call next patient', 'Start encounter', 'Create service request', 'Sign prescription'],
      },
      NURSE: {
        nav: 'Nurse',
        title: 'Nurse Station Workspace',
        desc: 'Record vital signs, perform initial assessment, and support clinical orders.',
        actions: ['Record vital signs', 'Mark patient ready', 'Assist sample collection'],
      },
      LAB_TECHNICIAN: {
        nav: 'Lab Tech',
        title: 'Laboratory Technician Workbench',
        desc: 'Receive lab orders, collect specimens, generate codes, and submit results for review.',
        actions: ['Collect & label specimen', 'Submit lab result', 'Report invalid specimen'],
      },
      RADIOLOGY_TECHNICIAN: {
        nav: 'Radiology Tech',
        title: 'Radiology Technician Workbench',
        desc: 'Manage scan queues, upload imaging references, and report equipment issues.',
        actions: ['Start scan', 'Submit imaging notes', 'Report equipment incident'],
      },
      DIAGNOSTIC_REVIEWER: {
        nav: 'Reviewer',
        title: 'Diagnostic Result Reviewer Console',
        desc: 'Verify, release diagnostic reports, and publish versioned amendments safely.',
        actions: ['Verify & release result', 'Amend with new version', 'Request repeat test'],
      },
      PHARMACIST: {
        nav: 'Pharmacist',
        title: 'Pharmacy Dispensing Workbench',
        desc: 'Review signed prescriptions, block expired/recalled batches, reserve stock, and dispense.',
        actions: ['Reserve valid batch stock', 'Dispense full order', 'Dispense partial order'],
      },
      CASHIER: {
        nav: 'Cashier',
        title: 'Billing & Cashier Desk',
        desc: 'Manage charge items, collect exact decimal payments, and submit refund requests.',
        actions: ['Create charge item', 'Record payment', 'Request refund'],
      },
      STAFF_COORDINATOR: {
        nav: 'Coordinator',
        title: 'Staff & Shift Coordinator Console',
        desc: 'Create and publish shifts, assign staff, prevent room conflicts, and manage absences.',
        actions: ['Create working shift', 'Publish shift', 'Assign staff', 'Report unexpected absence'],
      },
    },
  },
};

export function setupStaffPortalI18n() {
  const instance = initShmsI18n('vi');
  instance.addResourceBundle('vi', 'translation', staffVi, true, true);
  instance.addResourceBundle('en', 'translation', staffEn, true, true);
  return instance;
}
