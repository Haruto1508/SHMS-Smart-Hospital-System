import { AxiosInstance } from 'axios';
import { ApiResponse, PageResponse } from '../types/api';
import { buildPageQuery } from './authAndPaginationUtils';

export interface DiagnosticOrderDto {
  id: string;
  serviceRequestId: string;
  orderType: string;
  paymentPolicy: string;
  status: string;
}

export interface DiagnosticResultDto {
  id: string;
  orderId: string;
  resultVersion: number;
  status: string;
  summary: string;
}

export const diagnosticUtils = {
  async listOrders(client: AxiosInstance, page = 0, size = 10): Promise<ApiResponse<PageResponse<DiagnosticOrderDto>>> {
    const res = await client.get<ApiResponse<PageResponse<DiagnosticOrderDto>>>('/api/v1/diagnostics/orders', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async listResults(client: AxiosInstance, page = 0, size = 10): Promise<ApiResponse<PageResponse<DiagnosticResultDto>>> {
    const res = await client.get<ApiResponse<PageResponse<DiagnosticResultDto>>>('/api/v1/diagnostics/results', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async collectSpecimen(client: AxiosInstance, orderId: string, specimenType: string, collectedBy: string) {
    const res = await client.post<ApiResponse<unknown>>(`/api/v1/diagnostics/orders/${orderId}/specimens`, null, {
      params: { specimenType, collectedBy },
    });
    return res.data;
  },

  async verifyResult(client: AxiosInstance, resultId: string, reviewerId: string) {
    const res = await client.post<ApiResponse<DiagnosticResultDto>>(`/api/v1/diagnostics/results/${resultId}/verify`, null, {
      params: { reviewerId },
    });
    return res.data;
  },

  async amendResult(client: AxiosInstance, resultId: string, summary: string, reviewerId: string) {
    const res = await client.post<ApiResponse<DiagnosticResultDto>>(`/api/v1/diagnostics/results/${resultId}/amend`, null, {
      params: { summary, reviewerId },
    });
    return res.data;
  },
};
