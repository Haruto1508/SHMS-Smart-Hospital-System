import { AxiosInstance } from 'axios';
import { ApiResponse, PageResponse } from '../types/api';
import { buildPageQuery } from './authAndPaginationUtils';

export interface MedicationBatchDto {
  id: string;
  batchNumber: string;
  expiryDate: string;
  recalled: boolean;
  onHandQty: number;
  reservedQty: number;
}

export const pharmacyUtils = {
  async listBatches(client: AxiosInstance, page = 0, size = 10): Promise<ApiResponse<PageResponse<MedicationBatchDto>>> {
    const res = await client.get<ApiResponse<PageResponse<MedicationBatchDto>>>('/api/v1/pharmacy/batches', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async reserveStock(client: AxiosInstance, batchId: string, qty: number) {
    const res = await client.post<ApiResponse<MedicationBatchDto>>(`/api/v1/pharmacy/batches/${batchId}/reserve`, null, {
      params: { qty },
    });
    return res.data;
  },

  async dispense(client: AxiosInstance, batchId: string, prescriptionId: string, qty: number, pharmacistId: string, partial = false) {
    const res = await client.post<ApiResponse<unknown>>(`/api/v1/pharmacy/batches/${batchId}/dispense`, null, {
      params: { prescriptionId, qty, pharmacistId, partial },
      headers: { 'Idempotency-Key': crypto.randomUUID() },
    });
    return res.data;
  },
};
