import { UserRole } from '../types/api';

/**
 * Utility helpers for role-based authorization checks in frontend routes and UI controls.
 */
export function hasAnyRole(userRoles: readonly string[], requiredRoles: readonly UserRole[]): boolean {
  if (requiredRoles.length === 0) return true;
  return requiredRoles.some((role) => userRoles.includes(role));
}

/**
 * Utility helper to build standard Spring Data pagination query parameters.
 */
export function buildPageQuery(page: number, size: number, sort?: string): Record<string, string | number> {
  const params: Record<string, string | number> = { page, size };
  if (sort) {
    params.sort = sort;
  }
  return params;
}
