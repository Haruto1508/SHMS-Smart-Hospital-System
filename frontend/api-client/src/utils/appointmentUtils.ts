import { AxiosInstance } from 'axios';
import { ApiResponse, PageResponse } from '../types/api';
import { buildPageQuery } from './authAndPaginationUtils';

export interface AppointmentSlotDto {
  id: string;
  doctorId: string;
  departmentId: string;
  serviceId: string;
  roomId: string;
  startAt: string;
  endAt: string;
  totalCapacity: number;
  bookedCount: number;
  heldCount: number;
  status: string;
}

export interface AppointmentDto {
  id: string;
  bookingCode: string;
  qrToken: string;
  slotId: string;
  departmentId: string;
  serviceId: string;
  reasonForVisit?: string;
  status: string;
}

/**
 * Per-use-case API helpers for appointment booking, slot holds, and cancellation.
 */
export const appointmentUtils = {
  async listSlots(
    client: AxiosInstance,
    departmentId: string,
    from: string,
    to: string,
    page = 0,
    size = 10,
  ): Promise<ApiResponse<PageResponse<AppointmentSlotDto>>> {
    const res = await client.get<ApiResponse<PageResponse<AppointmentSlotDto>>>('/api/v1/appointments/slots', {
      params: { departmentId, from, to, ...buildPageQuery(page, size) },
    });
    return res.data;
  },

  async holdSlot(client: AxiosInstance, slotId: string, patientId: string): Promise<ApiResponse<{ id: string }>> {
    const res = await client.post<ApiResponse<{ id: string }>>(
      '/api/v1/appointments/holds',
      { slotId, patientId },
      { headers: { 'Idempotency-Key': crypto.randomUUID() } },
    );
    return res.data;
  },

  async confirmAppointment(
    client: AxiosInstance,
    holdId: string,
    reasonForVisit: string,
  ): Promise<ApiResponse<AppointmentDto>> {
    const res = await client.post<ApiResponse<AppointmentDto>>(
      '/api/v1/appointments/confirm',
      { holdId, reasonForVisit },
      { headers: { 'Idempotency-Key': crypto.randomUUID() } },
    );
    return res.data;
  },

  async cancelAppointment(client: AxiosInstance, appointmentId: string, reason: string): Promise<ApiResponse<AppointmentDto>> {
    const res = await client.post<ApiResponse<AppointmentDto>>(`/api/v1/appointments/${appointmentId}/cancel`, { reason });
    return res.data;
  },
};
