import { initShmsI18n } from '@shms/shared-ui';

const portalVi = {
  portal: { label: 'Cổng bệnh nhân' },
  nav: { home: 'Trang chủ', dashboard: 'Trang của tôi', services: 'Chuyên khoa & Dịch vụ', booking: 'Đặt lịch khám', login: 'Đăng nhập' },
  patientDash: {
    greeting: 'Xin chào, {{name}}',
    subtitle: 'Không gian cá nhân dành riêng cho bệnh nhân để đặt lịch khám và theo dõi thông tin.',
    bookTitle: 'Đặt lịch khám trực tuyến',
    bookDesc: 'Chọn chuyên khoa, khung giờ trống và xác nhận lịch hẹn an toàn.',
    catalogTitle: 'Chuyên khoa & Bảng giá',
    catalogDesc: 'Tra cứu phòng ban và chi phí dịch vụ ngoại trú.',
    accountTitle: 'Tài khoản & Vai trò',
  },
  home: {
    badge: 'Chăm sóc sức khỏe hiện đại & tận tâm',
    title: 'Đặt lịch khám ngoại trú nhanh chóng, minh bạch',
    subtitle: 'Kết nối trực tiếp bác sĩ chuyên khoa, theo dõi số thứ tự theo thời gian thực và quản lý đơn thuốc an toàn.',
    ctaBook: 'Đặt lịch khám ngay',
    ctaCatalog: 'Xem dịch vụ & bảng giá',
    card1Title: 'Chuyên khoa đa dạng',
    card1Desc: 'Nội tổng quát, Nhi khoa, Tai Mũi Họng, Tim mạch, Xét nghiệm & Chẩn đoán hình ảnh.',
    card2Title: 'Theo dõi hàng đợi trực tiếp',
    card2Desc: 'Cập nhật số thứ tự và phòng khám rõ ràng, bảo vệ tuyệt đối quyền riêng tư.',
    card3Title: 'Hồ sơ & đơn thuốc điện tử',
    card3Desc: 'Xem kết quả đã xác nhận, hóa đơn và nhắc lịch uống thuốc sau khám.',
  },
  catalog: {
    title: 'Danh mục chuyên khoa & dịch vụ',
    departments: 'Phòng ban / Chuyên khoa',
    services: 'Dịch vụ & Giá tham khảo',
    colCode: 'Mã dịch vụ',
    colName: 'Tên dịch vụ',
    colDuration: 'Thời lượng',
    colPrice: 'Đơn giá',
    minutes: '{{count}} phút',
    loadError: 'Không thể tải dữ liệu từ máy chủ. Vui lòng thử lại.',
  },
  booking: {
    title: 'Đặt lịch khám trực tuyến',
    departmentId: 'Phòng ban / Chuyên khoa',
    slotLabel: 'Khung giờ khám khả dụng',
    noSlotSelected: 'Vui lòng chọn khung giờ khám còn chỗ.',
    reasonRequired: 'Vui lòng nhập lý do khám.',
    reasonLabel: 'Lý do khám',
    reasonPlaceholder: 'Mô tả ngắn triệu chứng hoặc nhu cầu khám',
    submit: 'Xác nhận đặt lịch',
    confirmTitle: 'Xác nhận đặt lịch khám',
    confirmMsg: 'Bạn có chắc chắn muốn xác nhận lịch khám này?',
    successMsg: 'Đặt lịch khám thành công.',
    errorMsg: 'Không thể đặt lịch khám. Vui lòng kiểm tra lại.',
  },
  login: {
    title: 'Đăng nhập cổng bệnh nhân',
    desc: 'Xác thực an toàn thông qua Keycloak OAuth2 / OIDC.',
    button: 'Đăng nhập bằng tài khoản SHMS',
  },
};

const portalEn = {
  portal: { label: 'Patient Portal' },
  nav: { home: 'Home', dashboard: 'My Portal', services: 'Departments & Services', booking: 'Book Appointment', login: 'Sign In' },
  patientDash: {
    greeting: 'Welcome, {{name}}',
    subtitle: 'Your dedicated patient workspace to book appointments and review your visit details.',
    bookTitle: 'Online Appointment Booking',
    bookDesc: 'Choose a department, pick an open slot, and confirm your appointment safely.',
    catalogTitle: 'Departments & Prices',
    catalogDesc: 'Browse hospital departments and outpatient service fees.',
    accountTitle: 'Account & Roles',
  },
  home: {
    badge: 'Modern & compassionate healthcare',
    title: 'Fast, transparent outpatient appointment booking',
    subtitle: 'Connect with specialist doctors, track your queue in real time, and manage prescriptions safely.',
    ctaBook: 'Book an appointment',
    ctaCatalog: 'View services & prices',
    card1Title: 'Comprehensive specialties',
    card1Desc: 'Internal Medicine, Pediatrics, ENT, Cardiology, Laboratory & Radiology.',
    card2Title: 'Realtime queue tracking',
    card2Desc: 'Clear ticket numbers and room directions with full privacy protection.',
    card3Title: 'Digital records & prescriptions',
    card3Desc: 'Access verified results, invoices, and medication reminders after your visit.',
  },
  catalog: {
    title: 'Departments & Service Catalog',
    departments: 'Departments / Specialties',
    services: 'Services & Reference Prices',
    colCode: 'Code',
    colName: 'Service Name',
    colDuration: 'Duration',
    colPrice: 'Price',
    minutes: '{{count}} min',
    loadError: 'Unable to load catalog data from the server. Please try again.',
  },
  booking: {
    title: 'Online Appointment Booking',
    departmentId: 'Department / Specialty',
    slotLabel: 'Available Time Slot',
    noSlotSelected: 'Please select an available time slot.',
    reasonRequired: 'Please enter the reason for your visit.',
    reasonLabel: 'Reason for visit',
    reasonPlaceholder: 'Briefly describe your symptoms or visit purpose',
    submit: 'Confirm booking',
    confirmTitle: 'Confirm appointment booking',
    confirmMsg: 'Are you sure you want to confirm this appointment?',
    successMsg: 'Appointment booked successfully.',
    errorMsg: 'Unable to book appointment. Please try again.',
  },
  login: {
    title: 'Patient Portal Sign In',
    desc: 'Secure authentication powered by Keycloak OAuth2 / OIDC.',
    button: 'Sign in with SHMS Account',
  },
};

export function setupPatientPortalI18n() {
  const instance = initShmsI18n('vi');
  instance.addResourceBundle('vi', 'translation', portalVi, true, true);
  instance.addResourceBundle('en', 'translation', portalEn, true, true);
  return instance;
}
