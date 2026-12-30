import { AxiosInstance } from 'axios';
import { ApiResponse, PageResponse } from '../types/api';
import { buildPageQuery } from './authAndPaginationUtils';

export interface QueueTicketDto {
  id: string;
  queueNumber: string;
  departmentId: string;
  roomId: string;
  priority: number;
  status: string;
  missedCount: number;
}

export const receptionUtils = {
  async listTickets(client: AxiosInstance, page = 0, size = 10): Promise<ApiResponse<PageResponse<QueueTicketDto>>> {
    const res = await client.get<ApiResponse<PageResponse<QueueTicketDto>>>('/api/v1/queues/manage', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async checkIn(client: AxiosInstance, payload: { patientId: string; departmentId: string; roomId: string; appointmentId?: string; ticketPrefix?: string }) {
    const res = await client.post<ApiResponse<QueueTicketDto>>('/api/v1/reception/check-in', payload, {
      headers: { 'Idempotency-Key': crypto.randomUUID() },
    });
    return res.data;
  },

  async callTicket(client: AxiosInstance, ticketId: string, staffId: string) {
    const res = await client.post<ApiResponse<QueueTicketDto>>(`/api/v1/queues/${ticketId}/call`, null, { params: { staffId } });
    return res.data;
  },

  async startService(client: AxiosInstance, ticketId: string) {
    const res = await client.post<ApiResponse<QueueTicketDto>>(`/api/v1/queues/${ticketId}/start`);
    return res.data;
  },

  async markMissed(client: AxiosInstance, ticketId: string) {
    const res = await client.post<ApiResponse<QueueTicketDto>>(`/api/v1/queues/${ticketId}/mark-missed`);
    return res.data;
  },

  async recall(client: AxiosInstance, ticketId: string) {
    const res = await client.post<ApiResponse<QueueTicketDto>>(`/api/v1/queues/${ticketId}/recall`);
    return res.data;
  },

  async requeue(client: AxiosInstance, ticketId: string, reason?: string) {
    const res = await client.post<ApiResponse<QueueTicketDto>>(`/api/v1/queues/${ticketId}/requeue`, null, { params: { reason } });
    return res.data;
  },

  async complete(client: AxiosInstance, ticketId: string) {
    const res = await client.post<ApiResponse<QueueTicketDto>>(`/api/v1/queues/${ticketId}/complete`);
    return res.data;
  },
};
