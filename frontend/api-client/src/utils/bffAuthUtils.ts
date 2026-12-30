import { AxiosInstance } from 'axios';
import { ApiResponse } from '../types/api';

/**
 * Sanitized user session returned by the API Gateway BFF ({@code /api/v1/auth/me}).
 */
export interface AuthSessionDto {
  authenticated: boolean;
  userId?: string;
  username?: string;
  email?: string;
  roles: string[];
}

/**
 * Per-use-case helpers for interacting with the API Gateway BFF authentication endpoints.
 */
export const bffAuthUtils = {
  async getCurrentSession(client: AxiosInstance): Promise<AuthSessionDto> {
    const res = await client.get<ApiResponse<AuthSessionDto>>('/api/v1/auth/me');
    return res.data.data ?? { authenticated: false, roles: [] };
  },

  loginUrl(gatewayBaseUrl: string): string {
    return `${gatewayBaseUrl}/oauth2/authorization/keycloak`;
  },

  /** Dedicated staff & admin login endpoint backed by the separate {@code shms-staff} realm. */
  staffLoginUrl(gatewayBaseUrl: string): string {
    return `${gatewayBaseUrl}/oauth2/authorization/keycloak-staff`;
  },

  logoutUrl(gatewayBaseUrl: string): string {
    return `${gatewayBaseUrl}/logout`;
  },
};
