import React, { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { AuthSessionDto, cmsAndReportingUtils, createApiClient, isUuid, NotificationDto } from '@shms/api-client';
import { StatusBadge } from '@shms/shared-ui';

const GATEWAY_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

export interface PatientDashboardPageProps {
  session: AuthSessionDto;
}

/**
 * Dedicated dashboard page for authenticated {@code PATIENT} users (/patient)
 * wired to live notification module data when available.
 */
export const PatientDashboardPage: React.FC<PatientDashboardPageProps> = ({ session }) => {
  const { t, i18n } = useTranslation();
  const api = useMemo(() => createApiClient(GATEWAY_URL, undefined, () => i18n.language || 'vi'), [i18n]);
  const [notifications, setNotifications] = useState<NotificationDto[]>([]);

  useEffect(() => {
    if (!isUuid(session.userId)) return;
    cmsAndReportingUtils
      .listNotifications(api, session.userId, 0, 5)
      .then((res) => setNotifications(res.data?.items ?? []))
      .catch(() => setNotifications([]));
  }, [api, session.userId]);

  return (
    <div className="max-w-6xl mx-auto px-4 py-10 space-y-8">
      <section className="rounded-2xl bg-gradient-to-r from-sky-50 to-white border border-sky-200 p-8">
        <span className="inline-block px-3 py-1 rounded-full text-xs font-semibold bg-sky-100 text-sky-800">
          PATIENT
        </span>
        <h1 className="mt-3 text-2xl md:text-3xl font-bold text-slate-900">
          {t('patientDash.greeting', { name: session.username ?? session.email ?? '' })}
        </h1>
        <p className="mt-2 text-sm text-slate-600">{t('patientDash.subtitle')}</p>
      </section>

      <section className="grid sm:grid-cols-2 lg:grid-cols-3 gap-5">
        <Link
          to="/patient/booking"
          className="rounded-xl bg-white border border-sky-100 p-6 shadow-sm hover:border-sky-400 transition block"
        >
          <h2 className="text-lg font-semibold text-sky-900">{t('patientDash.bookTitle')}</h2>
          <p className="mt-2 text-sm text-slate-600">{t('patientDash.bookDesc')}</p>
        </Link>

        <Link
          to="/services"
          className="rounded-xl bg-white border border-sky-100 p-6 shadow-sm hover:border-sky-400 transition block"
        >
          <h2 className="text-lg font-semibold text-sky-900">{t('patientDash.catalogTitle')}</h2>
          <p className="mt-2 text-sm text-slate-600">{t('patientDash.catalogDesc')}</p>
        </Link>

        <div className="rounded-xl bg-white border border-sky-100 p-6 shadow-sm">
          <h2 className="text-lg font-semibold text-sky-900">{t('patientDash.accountTitle')}</h2>
          <p className="mt-2 text-sm text-slate-600">{session.email ?? session.username}</p>
          <p className="mt-1 text-xs font-mono text-sky-700">{session.roles.join(', ')}</p>
        </div>
      </section>

      {notifications.length > 0 && (
        <section className="rounded-2xl bg-white border border-sky-100 p-6 shadow-sm space-y-3">
          {notifications.map((n) => (
            <div key={n.id} className="flex items-center justify-between border-b border-sky-50 pb-2 text-sm">
              <span className="font-medium text-slate-800">{t(n.titleKey, { defaultValue: n.titleKey })}</span>
              <StatusBadge status={n.status} />
            </div>
          ))}
        </section>
      )}
    </div>
  );
};
