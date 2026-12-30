import React, { useCallback, useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  cmsAndReportingUtils,
  createApiClient,
  hrUtils,
} from '@shms/api-client';
import { ConfirmActionModal, NotificationModal, Pagination } from '@shms/shared-ui';

const api = createApiClient(import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080');
const DEMO_APPROVER_ID = '40000000-0000-0000-0000-000000000001';

export interface AdminRolePageProps {
  roleCode: 'ADMIN' | 'HR_MANAGER' | 'DEPARTMENT_MANAGER';
}

interface GenericRow {
  id: string;
  col1: string;
  col2: string;
  col3: string;
  actionLabel?: string;
  onAction?: () => Promise<{ message?: string }>;
}

/**
 * Connects each management role route directly to its matching backend microservice APIs
 * with pagination, mandatory confirmation modals, and result notifications.
 */
export const AdminRolePage: React.FC<AdminRolePageProps> = ({ roleCode }) => {
  const { t } = useTranslation();
  const baseKey = `adminPortal.roles.${roleCode}`;

  const [rows, setRows] = useState<GenericRow[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(false);
  const [pending, setPending] = useState<GenericRow | null>(null);
  const [feedback, setFeedback] = useState<{ variant: 'success' | 'error'; message: string } | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      if (roleCode === 'ADMIN') {
        const res = await cmsAndReportingUtils.listAdminCms(api, page, 10);
        setRows(
          (res.data?.items ?? []).map((c) => ({
            id: c.id,
            col1: c.contentType,
            col2: c.title,
            col3: c.published ? 'PUBLISHED' : 'DRAFT',
            actionLabel: c.published ? undefined : 'Publish',
            onAction: c.published ? undefined : () => cmsAndReportingUtils.publishCms(api, c.id),
          })),
        );
        setTotalPages(res.data?.totalPages ?? 0);
      } else if (roleCode === 'HR_MANAGER') {
        const res = await hrUtils.listAllLeaves(api, page, 10);
        setRows(
          (res.data?.items ?? []).map((l) => ({
            id: l.id,
            col1: `${l.startDate} → ${l.endDate}`,
            col2: l.reason ?? '-',
            col3: l.status,
            actionLabel: l.status === 'PENDING' ? 'Approve' : undefined,
            onAction: l.status === 'PENDING' ? () => hrUtils.approveLeave(api, l.id, DEMO_APPROVER_ID) : undefined,
          })),
        );
        setTotalPages(res.data?.totalPages ?? 0);
      } else {
        const today = new Date().toISOString().slice(0, 10);
        const from = new Date(Date.now() - 30 * 86400000).toISOString().slice(0, 10);
        const res = await cmsAndReportingUtils.listOperationalReports(api, from, today, page, 10);
        setRows(
          (res.data?.items ?? []).map((r) => ({
            id: r.statDate,
            col1: r.statDate,
            col2: `Booked: ${r.appointmentsBooked} | Walk-in: ${r.walkInsRegistered}`,
            col3: `Completed: ${r.visitsCompleted}`,
          })),
        );
        setTotalPages(res.data?.totalPages ?? 0);
      }
    } catch {
      setRows([]);
      setTotalPages(0);
    } finally {
      setLoading(false);
    }
  }, [roleCode, page]);

  useEffect(() => {
    void load();
  }, [load]);

  const executeAction = async () => {
    if (!pending?.onAction) return;
    try {
      const res = await pending.onAction();
      setFeedback({ variant: 'success', message: res.message ?? t('adminPortal.successMsg', { action: pending.actionLabel ?? '' }) });
      await load();
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ??
        t('modal.errorTitle');
      setFeedback({ variant: 'error', message: msg });
    } finally {
      setPending(null);
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 py-10 space-y-6">
      <section className="rounded-2xl bg-gradient-to-r from-sky-50 to-white border border-sky-200 p-8 flex flex-wrap items-center justify-between gap-4">
        <div>
          <span className="inline-block px-3 py-1 rounded-full text-xs font-semibold bg-sky-100 text-sky-800">
            {roleCode}
          </span>
          <h1 className="mt-3 text-2xl font-bold text-slate-900">{t(`${baseKey}.title`)}</h1>
          <p className="mt-1 text-sm text-slate-600">{t(`${baseKey}.desc`)}</p>
        </div>
        <button
          type="button"
          onClick={() => void load()}
          className="px-4 py-2 rounded-lg border border-sky-200 bg-white text-sm font-medium text-sky-700 hover:bg-sky-50 cursor-pointer"
        >
          ↻ Refresh
        </button>
      </section>

      <section className="rounded-2xl bg-white border border-sky-100 shadow-sm overflow-hidden">
        {loading ? (
          <div className="p-10 text-center text-sm text-slate-500">{t('common.loading')}</div>
        ) : rows.length === 0 ? (
          <div className="p-10 text-center text-sm text-slate-500">{t('common.empty')}</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm text-left">
              <tbody className="divide-y divide-sky-50">
                {rows.map((r) => (
                  <tr key={r.id} className="hover:bg-sky-50/40">
                    <td className="px-4 py-3 font-medium text-sky-900">{r.col1}</td>
                    <td className="px-4 py-3 text-slate-700">{r.col2}</td>
                    <td className="px-4 py-3 text-slate-600">{r.col3}</td>
                    <td className="px-4 py-3 text-right">
                      {r.actionLabel && r.onAction && (
                        <button
                          type="button"
                          onClick={() => setPending(r)}
                          className="px-3 py-1 rounded-md text-xs font-medium bg-sky-600 text-white hover:bg-sky-700 cursor-pointer"
                        >
                          {r.actionLabel}
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        <div className="px-4 border-t border-sky-50">
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </div>
      </section>

      <ConfirmActionModal
        open={pending !== null}
        title={t('adminPortal.confirmTitle')}
        message={t('adminPortal.confirmMsg', { action: pending?.actionLabel ?? '' })}
        onConfirm={() => void executeAction()}
        onCancel={() => setPending(null)}
      />

      <NotificationModal
        open={feedback !== null}
        variant={feedback?.variant ?? 'success'}
        message={feedback?.message ?? ''}
        onClose={() => setFeedback(null)}
      />
    </div>
  );
};
