import { AxiosInstance } from 'axios';
import { ApiResponse, PageResponse } from '../types/api';
import { buildPageQuery } from './authAndPaginationUtils';

/**
 * Privacy-safe queue item rendered on public waiting-room screens (zero PII).
 */
export interface PublicQueueDisplayDto {
  queueNumber: string;
  roomId: string;
  status: string;
  calledAt?: string;
}

/**
 * Per-use-case API helper for the public realtime queue board.
 */
export const queueDisplayUtils = {
  async fetchBoard(
    client: AxiosInstance,
    departmentId: string,
    page = 0,
    size = 12,
  ): Promise<ApiResponse<PageResponse<PublicQueueDisplayDto>>> {
    const res = await client.get<ApiResponse<PageResponse<PublicQueueDisplayDto>>>('/api/v1/queues/public-display', {
      params: { departmentId, ...buildPageQuery(page, size) },
    });
    return res.data;
  },
};
