import { AxiosInstance } from 'axios';
import { ApiResponse, PageResponse } from '../types/api';
import { buildPageQuery } from './authAndPaginationUtils';

export interface CmsContentDto {
  id: string;
  contentType: string;
  slug: string;
  title: string;
  published: boolean;
}

export interface DailyOperationalStatDto {
  statDate: string;
  appointmentsBooked: number;
  walkInsRegistered: number;
  visitsCompleted: number;
  noShows: number;
}

export interface NotificationDto {
  id: string;
  channel: string;
  titleKey: string;
  bodyKey: string;
  status: string;
  createdAt: string;
}

export const cmsAndReportingUtils = {
  async listAdminCms(client: AxiosInstance, page = 0, size = 10): Promise<ApiResponse<PageResponse<CmsContentDto>>> {
    const res = await client.get<ApiResponse<PageResponse<CmsContentDto>>>('/api/v1/cms/contents', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async publishCms(client: AxiosInstance, contentId: string) {
    const res = await client.post<ApiResponse<CmsContentDto>>(`/api/v1/cms/contents/${contentId}/publish`);
    return res.data;
  },

  async listOperationalReports(client: AxiosInstance, from: string, to: string, page = 0, size = 10) {
    const res = await client.get<ApiResponse<PageResponse<DailyOperationalStatDto>>>('/api/v1/reports/operational', {
      params: { from, to, ...buildPageQuery(page, size) },
    });
    return res.data;
  },

  async listPolicies(client: AxiosInstance, page = 0, size = 10) {
    const res = await client.get<ApiResponse<PageResponse<{ id: string; policyKey: string; policyValue: string; policyVersion: number }>>>('/api/v1/org/policies', {
      params: buildPageQuery(page, size),
    });
    return res.data;
  },

  async listNotifications(client: AxiosInstance, userId: string, page = 0, size = 10) {
    const res = await client.get<ApiResponse<PageResponse<NotificationDto>>>('/api/v1/notifications', {
      params: { userId, ...buildPageQuery(page, size) },
    });
    return res.data;
  },
};
