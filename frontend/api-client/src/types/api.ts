/**
 * Standard API response wrapper mirroring backend ApiResponse<T>.
 */
export interface ApiResponse<T> {
  status: number;
  code?: string;
  message: string;
  data?: T;
  timestamp: string;
}

/**
 * Standard paginated payload mirroring backend PageResponse<T>.
 */
export interface PageResponse<T> {
  items: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

/**
 * Supported hospital user roles issued by Keycloak.
 */
export type UserRole =
  | 'PATIENT'
  | 'RECEPTIONIST'
  | 'DOCTOR'
  | 'NURSE'
  | 'LAB_TECHNICIAN'
  | 'RADIOLOGY_TECHNICIAN'
  | 'DIAGNOSTIC_REVIEWER'
  | 'PHARMACIST'
  | 'CASHIER'
  | 'STAFF_COORDINATOR'
  | 'HR_MANAGER'
  | 'DEPARTMENT_MANAGER'
  | 'ADMIN'
  | 'SYSTEM';
