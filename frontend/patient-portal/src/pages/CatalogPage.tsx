import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createApiClient,
  DepartmentDto,
  organizationUtils,
  ServiceCatalogDto,
} from '@shms/api-client';
import { NotificationModal, Pagination } from '@shms/shared-ui';

const api = createApiClient(import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080');

/**
 * Displays paginated hospital departments and services fetched from organization-service.
 */
export const CatalogPage: React.FC = () => {
  const { t } = useTranslation();
  const [departments, setDepartments] = useState<DepartmentDto[]>([]);
  const [deptPage, setDeptPage] = useState(0);
  const [deptTotalPages, setDeptTotalPages] = useState(0);

  const [services, setServices] = useState<ServiceCatalogDto[]>([]);
  const [svcPage, setSvcPage] = useState(0);
  const [svcTotalPages, setSvcTotalPages] = useState(0);

  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  useEffect(() => {
    organizationUtils
      .listDepartments(api, deptPage, 6)
      .then((res) => {
        setDepartments(res.data?.items ?? []);
        setDeptTotalPages(res.data?.totalPages ?? 0);
      })
      .catch(() => setErrorMsg(t('catalog.loadError')));
  }, [deptPage, t]);

  useEffect(() => {
    organizationUtils
      .listServices(api, svcPage, 6)
      .then((res) => {
        setServices(res.data?.items ?? []);
        setSvcTotalPages(res.data?.totalPages ?? 0);
      })
      .catch(() => setErrorMsg(t('catalog.loadError')));
  }, [svcPage, t]);

  return (
    <div className="max-w-7xl mx-auto px-4 py-10 space-y-10">
      <h1 className="text-2xl font-bold text-slate-900">{t('catalog.title')}</h1>

      <section className="space-y-4">
        <h2 className="text-lg font-semibold text-sky-900">{t('catalog.departments')}</h2>
        {departments.length === 0 ? (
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
        {services.length === 0 ? (
          <div className="rounded-xl bg-white border border-sky-100 p-8 text-center text-sm text-slate-500">
            {t('common.empty')}
          </div>
        ) : (
          <div className="overflow-x-auto rounded-xl bg-white border border-sky-100 shadow-sm">
            <table className="w-full text-sm text-left">
              <thead className="bg-sky-50 text-sky-900">
                <tr>
                  <th className="px-4 py-3 font-medium">Code</th>
                  <th className="px-4 py-3 font-medium">Name</th>
                  <th className="px-4 py-3 font-medium">Duration</th>
                  <th className="px-4 py-3 font-medium text-right">Price</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sky-50">
                {services.map((s) => (
                  <tr key={s.id} className="hover:bg-sky-50/40">
                    <td className="px-4 py-3 font-mono text-xs text-sky-700">{s.serviceCode}</td>
                    <td className="px-4 py-3 text-slate-900">{s.name}</td>
                    <td className="px-4 py-3 text-slate-600">{t('catalog.minutes', { count: s.durationMinutes })}</td>
                    <td className="px-4 py-3 text-right font-semibold text-slate-900">
                      {s.basePrice.toLocaleString()} {s.currency}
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
        open={errorMsg !== null}
        variant="error"
        message={errorMsg ?? ''}
        onClose={() => setErrorMsg(null)}
      />
    </div>
  );
};
