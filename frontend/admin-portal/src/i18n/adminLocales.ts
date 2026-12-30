import { initShmsI18n } from '@shms/shared-ui';

const adminVi = {
  adminPortal: {
    label: 'Cổng quản trị',
    loginTitle: 'Đăng nhập Cổng quản trị SHMS',
    loginDesc: 'Mỗi vai trò quản lý truy cập URL và chức năng riêng biệt sau khi xác thực.',
    loginBtn: 'Đăng nhập bằng Keycloak SSO',
    noRole: 'Tài khoản của bạn chưa được gán vai trò quản trị nào.',
    confirmTitle: 'Xác nhận thao tác quản trị',
    confirmMsg: 'Bạn có chắc chắn muốn thực hiện thao tác "{{action}}"?',
    successMsg: 'Đã gửi thao tác "{{action}}" thành công.',
    roles: {
      ADMIN: {
        nav: 'Admin',
        title: 'Trang Quản trị Hệ thống (ADMIN)',
        desc: 'Quản lý phòng khám, chính sách nghiệp vụ, phê duyệt bảng lương và xuất bản nội dung CMS.',
        actions: ['Tạo phòng khám mới', 'Cập nhật chính sách nghiệp vụ', 'Phê duyệt bảng lương', 'Xuất bản bài viết CMS'],
      },
      HR_MANAGER: {
        nav: 'Quản lý HR',
        title: 'Trang Quản lý Nhân sự & Lương (HR_MANAGER)',
        desc: 'Phê duyệt đơn nghỉ phép, tạo bảng lương định kỳ và quản lý hồ sơ nhân sự.',
        actions: ['Duyệt đơn nghỉ phép', 'Tạo bảng lương tháng', 'Gửi bảng lương chờ Admin duyệt'],
      },
      DEPARTMENT_MANAGER: {
        nav: 'Trưởng khoa',
        title: 'Trang Quản lý Khoa (DEPARTMENT_MANAGER)',
        desc: 'Theo dõi báo cáo vận hành theo ngày, duyệt nghỉ phép thuộc khoa và skip task tùy chọn có lý do.',
        actions: ['Xem báo cáo vận hành', 'Duyệt nghỉ phép khoa', 'Phê duyệt bỏ qua task tùy chọn'],
      },
    },
  },
};

const adminEn = {
  adminPortal: {
    label: 'Admin Portal',
    loginTitle: 'SHMS Admin Portal Sign In',
    loginDesc: 'Each management role accesses its own dedicated URL and controls after authentication.',
    loginBtn: 'Sign in with Keycloak SSO',
    noRole: 'Your account does not have any management role assigned.',
    confirmTitle: 'Confirm Administrative Action',
    confirmMsg: 'Are you sure you want to perform "{{action}}"?',
    successMsg: 'Action "{{action}}" submitted successfully.',
    roles: {
      ADMIN: {
        nav: 'Admin',
        title: 'System Administration (ADMIN)',
        desc: 'Manage rooms, business policies, final payroll approvals, and CMS publishing.',
        actions: ['Create room', 'Update business policy', 'Approve payroll', 'Publish CMS content'],
      },
      HR_MANAGER: {
        nav: 'HR Manager',
        title: 'HR & Payroll Management (HR_MANAGER)',
        desc: 'Approve staff leave requests, generate draft payrolls, and manage HR records.',
        actions: ['Approve leave request', 'Create monthly payroll', 'Submit payroll for approval'],
      },
      DEPARTMENT_MANAGER: {
        nav: 'Dept Manager',
        title: 'Department Management (DEPARTMENT_MANAGER)',
        desc: 'Monitor daily operational reports, approve department leaves, and authorize optional task skips.',
        actions: ['View operational report', 'Approve department leave', 'Authorize optional task skip'],
      },
    },
  },
};

export function setupAdminPortalI18n() {
  const instance = initShmsI18n('vi');
  instance.addResourceBundle('vi', 'translation', adminVi, true, true);
  instance.addResourceBundle('en', 'translation', adminEn, true, true);
  return instance;
}
