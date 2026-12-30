import React, { useCallback, useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { ConfirmActionModal, NotificationModal, Pagination } from '@shms/shared-ui';
import { ApiResponse, PageResponse } from '@shms/api-client';

export interface TableColumn<T> {
  header: string;
  render: (row: T) => React.ReactNode;
}

export interface RowAction<T> {
  label: string;
  destructive?: boolean;
  onExecute: (row: T) => Promise<ApiResponse<unknown>>;
}

export interface LiveRoleTableProps<T extends { id: string }> {
  roleCode: string;
  title: string;
  description: string;
  columns: TableColumn<T>[];
  fetchPage: (page: number, size: number) => Promise<ApiResponse<PageResponse<T>>>;
  rowActions?: RowAction<T>[];
}

/**
 * Reusable live data table connecting a dedicated role workspace directly to backend APIs
 * with server-side pagination, mandatory confirmation before mutations, and result modals.
 */
export function LiveRoleTable<T extends { id: string }>({
  roleCode,
  title,
  description,
  columns,
  fetchPage,
  rowActions = [],
}: LiveRoleTableProps<T>) {
  const { t } = useTranslation();
  const [rows, setRows] = useState<T[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(false);
  const [pending, setPending] = useState<{ row: T; action: RowAction<T> } | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [feedback, setFeedback] = useState<{ variant: 'success' | 'error'; message: string } | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const res = await fetchPage(page, 10);
      setRows(res.data?.items ?? []);
      setTotalPages(res.data?.totalPages ?? 0);
    } catch {
      setRows([]);
      setTotalPages(0);
    } finally {
      setLoading(false);
    }
  }, [fetchPage, page]);

  useEffect(() => {
    void load();
  }, [load]);

  const confirmExecute = async () => {
    if (!pending) return;
    setSubmitting(true);
    try {
      const res = await pending.action.onExecute(pending.row);
      setFeedback({ variant: 'success', message: res.message || t('staff.successMsg', { action: pending.action.label }) });
      await load();
    } catch (err: unknown) {
      const apiMsg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ??
        t('modal.errorTitle');
      setFeedback({ variant: 'error', message: apiMsg });
    } finally {
      setSubmitting(false);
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
          <h1 className="mt-3 text-2xl font-bold text-slate-900">{title}</h1>
          <p className="mt-1 text-sm text-slate-600">{description}</p>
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
              <thead className="bg-sky-50 text-sky-900">
                <tr>
                  {columns.map((col) => (
                    <th key={col.header} className="px-4 py-3 font-medium whitespace-nowrap">
                      {col.header}
                    </th>
                  ))}
                  {rowActions.length > 0 && <th className="px-4 py-3 font-medium text-right">Actions</th>}
                </tr>
              </thead>
              <tbody className="divide-y divide-sky-50">
                {rows.map((row) => (
                  <tr key={row.id} className="hover:bg-sky-50/40">
                    {columns.map((col) => (
                      <td key={col.header} className="px-4 py-3 text-slate-700">
                        {col.render(row)}
                      </td>
                    ))}
                    {rowActions.length > 0 && (
                      <td className="px-4 py-3 text-right whitespace-nowrap space-x-2">
                        {rowActions.map((action) => (
                          <button
                            key={action.label}
                            type="button"
                            onClick={() => setPending({ row, action })}
                            className={`px-3 py-1 rounded-md text-xs font-medium transition cursor-pointer ${
                              action.destructive
                                ? 'bg-red-50 text-red-700 border border-red-200 hover:bg-red-100'
                                : 'bg-sky-600 text-white hover:bg-sky-700'
                            }`}
                          >
                            {action.label}
                          </button>
                        ))}
                      </td>
                    )}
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
        title={t('staff.confirmTitle')}
        message={t('staff.confirmMsg', { action: pending?.action.label ?? '' })}
        destructive={pending?.action.destructive}
        loading={submitting}
        onConfirm={() => void confirmExecute()}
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
}
