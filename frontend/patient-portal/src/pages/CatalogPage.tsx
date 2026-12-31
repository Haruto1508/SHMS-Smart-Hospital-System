import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createApiClient,
  DepartmentDto,
  organizationUtils,
  resolveApiErrorMessage,
  ServiceCatalogDto,
} from '@shms/api-client';
import { NotificationModal, Pagination } from '@shms/shared-ui';

const GATEWAY_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

/**
 * Displays paginated hospital departments and services fetched from organization module.
 */
export const CatalogPage: React.FC = () => {
  const { t, i18n } = useTranslation();
  const api = useMemo(() => createApiClient(GATEWAY_URL, undefined, () => i18n.language || 'vi'), [i18n]);

  const [departments, setDepartments] = useState<DepartmentDto[]>([]);
  const [deptPage, setDeptPage] = useState(0);
  const [deptTotalPages, setDeptTotalPages] = useState(0);
  const [deptLoading, setDeptLoading] = useState(false);

  const [services, setServices] = useState<ServiceCatalogDto[]>([]);
  const [svcPage, setSvcPage] = useState(0);
  const [svcTotalPages, setSvcTotalPages] = useState(0);
  const [svcLoading, setSvcLoading] = useState(false);

  const [errorInfo, setErrorInfo] = useState<{ message: string; code?: string } | null>(null);

  const loadDepartments = useCallback(async () => {
    setDeptLoading(true);
    try {
      const res = await organizationUtils.listDepartments(api, deptPage, 6);
      setDepartments(res.data?.items ?? []);
      setDeptTotalPages(res.data?.totalPages ?? 0);
    } catch (err) {
      setErrorInfo(resolveApiErrorMessage(err, t));
    } finally {
      setDeptLoading(false);
    }
  }, [api, deptPage, t]);

  const loadServices = useCallback(async () => {
    setSvcLoading(true);
    try {
      const res = await organizationUtils.listServices(api, svcPage, 6);
      setServices(res.data?.items ?? []);
      setSvcTotalPages(res.data?.totalPages ?? 0);
    } catch (err) {
      setErrorInfo(resolveApiErrorMessage(err, t));
    } finally {
      setSvcLoading(false);
    }
  }, [api, svcPage, t]);

  useEffect(() => {
    void loadDepartments();
  }, [loadDepartments]);

  useEffect(() => {
    void loadServices();
  }, [loadServices]);

  return (
    <div className="max-w-7xl mx-auto px-4 py-10 space-y-10">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-900">{t('catalog.title')}</h1>
        <button
          type="button"
          onClick={() => {
            void loadDepartments();
            void loadServices();
          }}
          className="px-3.5 py-1.5 rounded-lg border border-sky-200 bg-white text-sm font-medium text-sky-700 hover:bg-sky-50 cursor-pointer"
        >
          {t('common.refresh')}
        </button>
      </div>

      <section className="space-y-4">
        <h2 className="text-lg font-semibold text-sky-900">{t('catalog.departments')}</h2>
        {deptLoading ? (
          <div className="rounded-xl bg-white border border-sky-100 p-8 text-center text-sm text-slate-500">
            {t('common.loading')}
          </div>
        ) : departments.length === 0 ? (
          <div className="rounded-xl bg-white border border-sky-100 p-8 text-center text-sm text-slate-500">
            {t('common.empty')}
          </div>
        ) : (
          <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
            {departments.map((d) => (
              <div key={d.id} className="rounded-xl bg-white border border-sky-100 p-5 shadow-sm">
                <span className="text-xs font-medium text-sky-700 bg-sky-50 px-2 py-0.5 rounded">{d.code}</span>
                <h3 className="mt-2 font-semibold text-slate-900">{d.name}</h3>
                {d.description && <p className="mt-1 text-sm text-slate-600">{d.description}</p>}
              </div>
            ))}
          </div>
        )}
        <Pagination page={deptPage} totalPages={deptTotalPages} onPageChange={setDeptPage} />
      </section>

      <section className="space-y-4">
        <h2 className="text-lg font-semibold text-sky-900">{t('catalog.services')}</h2>
        {svcLoading ? (
          <div className="rounded-xl bg-white border border-sky-100 p-8 text-center text-sm text-slate-500">
            {t('common.loading')}
          </div>
        ) : services.length === 0 ? (
          <div className="rounded-xl bg-white border border-sky-100 p-8 text-center text-sm text-slate-500">
            {t('common.empty')}
          </div>
        ) : (
          <div className="overflow-x-auto rounded-xl bg-white border border-sky-100 shadow-sm">
            <table className="w-full text-sm text-left">
              <thead className="bg-sky-50 text-sky-900">
                <tr>
                  <th className="px-4 py-3 font-medium">{t('catalog.colCode')}</th>
                  <th className="px-4 py-3 font-medium">{t('catalog.colName')}</th>
                  <th className="px-4 py-3 font-medium">{t('catalog.colDuration')}</th>
                  <th className="px-4 py-3 font-medium text-right">{t('catalog.colPrice')}</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sky-50">
                {services.map((s) => (
                  <tr key={s.id} className="hover:bg-sky-50/40">
                    <td className="px-4 py-3 font-mono text-xs text-sky-700">{s.serviceCode}</td>
                    <td className="px-4 py-3 text-slate-900">{s.name}</td>
                    <td className="px-4 py-3 text-slate-600">{t('catalog.minutes', { count: s.durationMinutes })}</td>
                    <td className="px-4 py-3 text-right font-semibold text-slate-900">
                      {s.basePrice.toLocaleString(i18n.language)} {s.currency}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        <Pagination page={svcPage} totalPages={svcTotalPages} onPageChange={setSvcPage} />
      </section>

      <NotificationModal
        open={errorInfo !== null}
        variant="error"
        code={errorInfo?.code}
        message={errorInfo?.message ?? ''}
        onClose={() => setErrorInfo(null)}
      />
    </div>
  );
};
