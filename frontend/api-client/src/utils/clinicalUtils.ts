import { AxiosInstance } from 'axios';
import { ApiResponse, PageResponse } from '../types/api';
import { buildPageQuery } from './authAndPaginationUtils';

export interface EncounterDto {
  id: string;
  visitId: string;
  doctorId: string;
  departmentId: string;
  finalDiagnosis?: string;
  status: string;
}

export interface PrescriptionDto {
  id: string;
  encounterId: string;
  patientId: string;
  status: string;
  signedAt?: string;
}

export const clinicalUtils = {
  async listEncounters(client: AxiosInstance, page = 0, size = 10): Promise<ApiResponse<PageResponse<EncounterDto>>> {
    const res = await client.get<ApiResponse<PageResponse<EncounterDto>>>('/api/v1/clinical/encounters', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async listPrescriptions(client: AxiosInstance, page = 0, size = 10): Promise<ApiResponse<PageResponse<PrescriptionDto>>> {
    const res = await client.get<ApiResponse<PageResponse<PrescriptionDto>>>('/api/v1/clinical/prescriptions', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async startEncounter(client: AxiosInstance, encounterId: string) {
    const res = await client.post<ApiResponse<EncounterDto>>(`/api/v1/clinical/encounters/${encounterId}/start`);
    return res.data;
  },

  async completeEncounter(client: AxiosInstance, encounterId: string, finalDiagnosis: string, treatmentPlan?: string) {
    const res = await client.post<ApiResponse<EncounterDto>>(`/api/v1/clinical/encounters/${encounterId}/complete`, null, {
      params: { finalDiagnosis, treatmentPlan },
    });
    return res.data;
  },

  async recordVitals(client: AxiosInstance, encounterId: string, params: Record<string, string | number>) {
    const res = await client.post<ApiResponse<unknown>>(`/api/v1/clinical/encounters/${encounterId}/vitals`, null, { params });
    return res.data;
  },

  async signPrescription(client: AxiosInstance, prescriptionId: string) {
    const res = await client.post<ApiResponse<PrescriptionDto>>(`/api/v1/clinical/prescriptions/${prescriptionId}/sign`);
    return res.data;
  },
};
