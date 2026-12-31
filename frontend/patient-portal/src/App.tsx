import React, { useEffect, useState } from 'react';
import { BrowserRouter, Link, Navigate, Route, Routes } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { AuthSessionDto, bffAuthUtils, createApiClient } from '@shms/api-client';
import { AppHeader, ProtectedRoute } from '@shms/shared-ui';
import { HomePage } from './pages/HomePage';
import { CatalogPage } from './pages/CatalogPage';
import { BookingPage } from './pages/BookingPage';
import { PatientDashboardPage } from './pages/PatientDashboardPage';

const GATEWAY_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

const LoginPage: React.FC = () => {
  const { t } = useTranslation();
  return (
    <div className="max-w-md mx-auto px-4 py-16">
      <div className="rounded-2xl bg-white border border-sky-100 p-8 shadow-sm text-center">
        <h1 className="text-xl font-bold text-slate-900">{t('login.title')}</h1>
        <p className="mt-2 text-sm text-slate-600">{t('login.desc')}</p>
        <a
          href={bffAuthUtils.loginUrl(GATEWAY_URL)}
          className="mt-6 block w-full py-2.5 rounded-lg bg-sky-600 text-white font-medium hover:bg-sky-700 transition"
        >
          {t('login.button')}
        </a>
      </div>
    </div>
  );
};

export const App: React.FC = () => {
  const { t, i18n } = useTranslation();
  const [session, setSession] = useState<AuthSessionDto>({ authenticated: false, roles: [] });
  const [authLoading, setAuthLoading] = useState(true);

  useEffect(() => {
    const api = createApiClient(GATEWAY_URL, undefined, () => i18n.language || 'vi');
    bffAuthUtils
      .getCurrentSession(api)
      .then(setSession)
      .catch(() => setSession({ authenticated: false, roles: [] }))
      .finally(() => setAuthLoading(false));
  }, [i18n]);

  const isPatient = session.authenticated && session.roles.includes('PATIENT');

  return (
    <BrowserRouter>
      <AppHeader
        portalLabel={t('portal.label')}
        navItems={
          <>
            <Link to="/" className="hover:text-sky-700 transition">{t('nav.home')}</Link>
            <Link to="/services" className="hover:text-sky-700 transition">{t('nav.services')}</Link>
            {isPatient && (
              <>
                <Link to="/patient" className="hover:text-sky-700 transition">{t('nav.dashboard')}</Link>
                <Link to="/patient/booking" className="hover:text-sky-700 transition">{t('nav.booking')}</Link>
              </>
            )}
          </>
        }
        rightActions={
          authLoading ? null : session.authenticated ? (
            <div className="flex items-center gap-2">
              <span className="text-xs font-medium text-sky-900 hidden sm:inline">
                {session.username ?? session.email}
              </span>
              <form method="POST" action={bffAuthUtils.logoutUrl(GATEWAY_URL)}>
                <button
                  type="submit"
                  className="text-sm font-medium px-3 py-1.5 rounded-lg border border-sky-200 text-sky-700 hover:bg-sky-50 transition cursor-pointer"
                >
                  {t('common.logout')}
                </button>
              </form>
            </div>
          ) : (
            <a
              href={bffAuthUtils.loginUrl(GATEWAY_URL)}
              className="text-sm font-medium px-3.5 py-1.5 rounded-lg bg-sky-600 text-white hover:bg-sky-700 transition whitespace-nowrap cursor-pointer"
            >
              {t('nav.login')}
            </a>
          )
        }
      />

      <main className="shms-page-offset min-h-screen">
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/services" element={<CatalogPage />} />
          <Route
            path="/patient"
            element={
              <ProtectedRoute
                isAuthenticated={session.authenticated}
                loading={authLoading}
                userRoles={session.roles}
                requiredRoles={['PATIENT']}
                fallbackPath="/"
              >
                <PatientDashboardPage session={session} />
              </ProtectedRoute>
            }
          />
          <Route
            path="/patient/booking"
            element={
              <ProtectedRoute
                isAuthenticated={session.authenticated}
                loading={authLoading}
                userRoles={session.roles}
                requiredRoles={['PATIENT']}
                fallbackPath="/"
              >
                <BookingPage patientUserId={session.userId} />
              </ProtectedRoute>
            }
          />
          <Route path="/booking" element={<Navigate to="/patient/booking" replace />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </BrowserRouter>
  );
};
