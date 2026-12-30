import { AxiosInstance } from 'axios';
import { ApiResponse, PageResponse } from '../types/api';
import { buildPageQuery } from './authAndPaginationUtils';

export interface InvoiceDto {
  id: string;
  invoiceNo: string;
  visitId: string;
  totalAmount: number;
  paidAmount: number;
  currency: string;
  status: string;
}

export const billingUtils = {
  async listInvoices(client: AxiosInstance, page = 0, size = 10): Promise<ApiResponse<PageResponse<InvoiceDto>>> {
    const res = await client.get<ApiResponse<PageResponse<InvoiceDto>>>('/api/v1/billing/invoices', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async recordPayment(client: AxiosInstance, invoiceId: string, amount: number, method: string, cashierId: string) {
    const res = await client.post<ApiResponse<unknown>>(`/api/v1/billing/invoices/${invoiceId}/payments`, null, {
      params: { amount, method, cashierId },
      headers: { 'Idempotency-Key': crypto.randomUUID() },
    });
    return res.data;
  },
};
