import { AxiosInstance } from 'axios';
import { ApiResponse, PageResponse } from '../types/api';
import { buildPageQuery } from './authAndPaginationUtils';

export interface DepartmentDto {
  id: string;
  code: string;
  name: string;
  description?: string;
}

export interface ServiceCatalogDto {
  id: string;
  departmentId: string;
  serviceCode: string;
  name: string;
  basePrice: number;
  currency: string;
  paymentPolicy: string;
  durationMinutes: number;
}

/**
 * Per-use-case API helpers for public hospital organization and service catalog queries.
 */
export const organizationUtils = {
  async listDepartments(client: AxiosInstance, page = 0, size = 8): Promise<ApiResponse<PageResponse<DepartmentDto>>> {
    const res = await client.get<ApiResponse<PageResponse<DepartmentDto>>>('/api/v1/public/org/departments', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async listServices(client: AxiosInstance, page = 0, size = 8): Promise<ApiResponse<PageResponse<ServiceCatalogDto>>> {
    const res = await client.get<ApiResponse<PageResponse<ServiceCatalogDto>>>('/api/v1/public/org/services', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },
};
