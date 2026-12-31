import React, { useCallback, useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { ConfirmActionModal, NotificationModal, Pagination } from '@shms/shared-ui';
import { ApiResponse, PageResponse, resolveApiErrorMessage } from '@shms/api-client';

export interface TableColumn<T> {
  header: string;
  render: (row: T) => React.ReactNode;
}

export interface RowAction<T> {
  key: string;
  label: string;
  destructive?: boolean;
  isVisible?: (row: T) => boolean;
  isDisabled?: (row: T) => boolean;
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
 * Reusable live data table connecting a dedicated role workspace to backend APIs
 * with server-side pagination, visible API error handling, status-aware actions,
 * mandatory confirmation modals, and localized result feedback.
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
  const [loadError, setLoadError] = useState<{ message: string; code?: string } | null>(null);
  const [pending, setPending] = useState<{ row: T; action: RowAction<T> } | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [feedback, setFeedback] = useState<{ variant: 'success' | 'error'; code?: string; message: string } | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setLoadError(null);
    try {
      const res = await fetchPage(page, 10);
      setRows(res.data?.items ?? []);
      setTotalPages(res.data?.totalPages ?? 0);
    } catch (err) {
      const resolved = resolveApiErrorMessage(err, t);
      setRows([]);
      setTotalPages(0);
      setLoadError({ message: resolved.message, code: resolved.code });
    } finally {
      setLoading(false);
    }
  }, [fetchPage, page, t]);

  useEffect(() => {
    void load();
  }, [load]);

  const confirmExecute = async () => {
    if (!pending) return;
    setSubmitting(true);
    try {
      const res = await pending.action.onExecute(pending.row);
      setFeedback({
        variant: 'success',
        code: res.code,
        message: res.message || t('staff.successMsg', { action: pending.action.label }),
      });
      await load();
    } catch (err) {
      const resolved = resolveApiErrorMessage(err, t);
      setFeedback({ variant: 'error', code: resolved.code, message: resolved.message });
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
          {t('common.refresh')}
        </button>
      </section>

      <section className="rounded-2xl bg-white border border-sky-100 shadow-sm overflow-hidden">
        {loading ? (
          <div className="p-10 text-center text-sm text-slate-500">{t('common.loading')}</div>
        ) : loadError ? (
          <div className="p-10 text-center space-y-3">
            <p className="text-sm font-medium text-red-700">{loadError.message}</p>
            {loadError.code && (
              <p className="inline-block px-2 py-0.5 rounded bg-red-50 border border-red-100 text-xs font-mono text-red-700">
                {t('common.code')}: {loadError.code}
              </p>
            )}
            <div>
              <button
                type="button"
                onClick={() => void load()}
                className="px-4 py-2 rounded-lg bg-sky-600 text-white text-sm font-medium hover:bg-sky-700 cursor-pointer"
              >
                {t('common.retry')}
              </button>
            </div>
          </div>
        ) : rows.length === 0 ? (
          <div className="p-10 text-center text-sm text-slate-500">{t('common.empty')}</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="bg-sky-50 text-sky-900">
                <tr>
                  {columns.map((col, idx) => (
                    <th key={idx} className="px-4 py-3 font-medium whitespace-nowrap">
                      {col.header}
                    </th>
                  ))}
                  {rowActions.length > 0 && (
                    <th className="px-4 py-3 font-medium text-right whitespace-nowrap">
                      {t('common.actions')}
                    </th>
                  )}
                </tr>
              </thead>
              <tbody className="divide-y divide-sky-50">
                {rows.map((row) => (
                  <tr key={row.id} className="hover:bg-sky-50/40">
                    {columns.map((col, idx) => (
                      <td key={idx} className="px-4 py-3 text-slate-700">
                        {col.render(row)}
                      </td>
                    ))}
                    {rowActions.length > 0 && (
                      <td className="px-4 py-3 text-right whitespace-nowrap space-x-2">
                        {rowActions
                          .filter((action) => (action.isVisible ? action.isVisible(row) : true))
                          .map((action) => {
                            const disabled = action.isDisabled ? action.isDisabled(row) : false;
                            return (
                              <button
                                key={action.key}
                                type="button"
                                disabled={disabled}
                                onClick={() => setPending({ row, action })}
                                className={`px-3 py-1 rounded-md text-xs font-medium transition disabled:opacity-40 disabled:cursor-not-allowed cursor-pointer ${
                                  action.destructive
                                    ? 'bg-red-50 text-red-700 border border-red-200 hover:bg-red-100'
                                    : 'bg-sky-600 text-white hover:bg-sky-700'
                                }`}
                              >
                                {action.label}
                              </button>
                            );
                          })}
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
        code={feedback?.code}
        message={feedback?.message ?? ''}
        onClose={() => setFeedback(null)}
      />
    </div>
  );
}
