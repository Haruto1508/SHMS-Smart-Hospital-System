import { UserRole } from '../types/api';

/**
 * Dedicated route path for each business role within its portal.
 */
export const ROLE_HOME_PATHS: Partial<Record<UserRole, string>> = {
  PATIENT: '/patient',
  RECEPTIONIST: '/receptionist',
  DOCTOR: '/doctor',
  NURSE: '/nurse',
  LAB_TECHNICIAN: '/lab-technician',
  RADIOLOGY_TECHNICIAN: '/radiology-technician',
  DIAGNOSTIC_REVIEWER: '/diagnostic-reviewer',
  PHARMACIST: '/pharmacist',
  CASHIER: '/cashier',
  STAFF_COORDINATOR: '/staff-coordinator',
  ADMIN: '/admin',
  HR_MANAGER: '/hr-manager',
  DEPARTMENT_MANAGER: '/department-manager',
};

/**
 * Returns the first allowed route path for the current user from the portal's supported roles.
 */
export function resolveDefaultRolePath(
  userRoles: readonly string[],
  portalRoles: readonly UserRole[],
): string | null {
  const matched = portalRoles.find((role) => userRoles.includes(role));
  return matched ? (ROLE_HOME_PATHS[matched] ?? null) : null;
}
