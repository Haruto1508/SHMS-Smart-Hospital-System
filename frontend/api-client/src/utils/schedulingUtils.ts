import { AxiosInstance } from 'axios';
import { ApiResponse, PageResponse } from '../types/api';
import { buildPageQuery } from './authAndPaginationUtils';

export interface WorkingShiftDto {
  id: string;
  departmentId: string;
  roomId: string;
  shiftDate: string;
  startTime: string;
  endTime: string;
  status: string;
}

export const schedulingUtils = {
  async listShifts(client: AxiosInstance, page = 0, size = 10): Promise<ApiResponse<PageResponse<WorkingShiftDto>>> {
    const res = await client.get<ApiResponse<PageResponse<WorkingShiftDto>>>('/api/v1/scheduling/shifts', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async publishShift(client: AxiosInstance, shiftId: string) {
    const res = await client.post<ApiResponse<WorkingShiftDto>>(`/api/v1/scheduling/shifts/${shiftId}/publish`);
    return res.data;
  },
};
