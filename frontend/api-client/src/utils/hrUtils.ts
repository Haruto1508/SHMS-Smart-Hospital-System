import { AxiosInstance } from 'axios';
import { ApiResponse, PageResponse } from '../types/api';
import { buildPageQuery } from './authAndPaginationUtils';

export interface LeaveRequestDto {
  id: string;
  staffId: string;
  startDate: string;
  endDate: string;
  reason?: string;
  status: string;
}

export interface PayrollDto {
  id: string;
  periodCode: string;
  totalAmount: number;
  currency: string;
  status: string;
}

export const hrUtils = {
  async listAllLeaves(client: AxiosInstance, page = 0, size = 10): Promise<ApiResponse<PageResponse<LeaveRequestDto>>> {
    const res = await client.get<ApiResponse<PageResponse<LeaveRequestDto>>>('/api/v1/hr/leaves/all', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async approveLeave(client: AxiosInstance, leaveId: string, approverId: string) {
    const res = await client.post<ApiResponse<LeaveRequestDto>>(`/api/v1/hr/leaves/${leaveId}/approve`, null, {
      params: { approverId },
    });
    return res.data;
  },

  async listPayrolls(client: AxiosInstance, page = 0, size = 10): Promise<ApiResponse<PageResponse<PayrollDto>>> {
    const res = await client.get<ApiResponse<PageResponse<PayrollDto>>>('/api/v1/hr/payrolls', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async approvePayroll(client: AxiosInstance, payrollId: string, approverId: string) {
    const res = await client.post<ApiResponse<PayrollDto>>(`/api/v1/hr/payrolls/${payrollId}/approve`, null, {
      params: { approverId },
    });
    return res.data;
  },
};
