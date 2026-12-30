import React, { useEffect, useState } from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter, Link, Navigate, Route, Routes } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import {
  AuthSessionDto,
  bffAuthUtils,
  createApiClient,
  resolveDefaultRolePath,
  ROLE_HOME_PATHS,
  UserRole,
} from '@shms/api-client';
import { AppHeader, ProtectedRoute } from '@shms/shared-ui';
import { setupAdminPortalI18n } from './i18n/adminLocales';
import { AdminRolePage } from './components/AdminRolePage';
import './index.css';

setupAdminPortalI18n();

const GATEWAY_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';
const api = createApiClient(GATEWAY_URL);
const ADMIN_ROLES: UserRole[] = ['ADMIN', 'HR_MANAGER', 'DEPARTMENT_MANAGER'];

const AdminLoginPage: React.FC = () => {
  const { t } = useTranslation();
  return (
    <div className="max-w-md mx-auto px-4 py-16">
      <div className="rounded-2xl bg-white border border-sky-100 p-8 shadow-sm text-center">
        <h1 className="text-xl font-bold text-slate-900">{t('adminPortal.loginTitle')}</h1>
        <p className="mt-2 text-sm text-slate-600">{t('adminPortal.loginDesc')}</p>
        <a
          href={bffAuthUtils.staffLoginUrl(GATEWAY_URL)}
          className="mt-6 block w-full py-2.5 rounded-lg bg-sky-600 text-white font-medium hover:bg-sky-700 transition"
        >
          {t('adminPortal.loginBtn')}
        </a>
      </div>
    </div>
  );
};

const AdminApp: React.FC = () => {
  const { t } = useTranslation();
  const [session, setSession] = useState<AuthSessionDto>({ authenticated: false, roles: [] });

  useEffect(() => {
    bffAuthUtils
      .getCurrentSession(api)
      .then(setSession)
      .catch(() => setSession({ authenticated: false, roles: [] }));
  }, []);

  const defaultPath = resolveDefaultRolePath(session.roles, ADMIN_ROLES);
  const allowedRoles = ADMIN_ROLES.filter((role) => session.roles.includes(role));

  return (
    <BrowserRouter>
      <AppHeader
        portalLabel={t('adminPortal.label')}
        navItems={allowedRoles.map((role) => (
          <Link key={role} to={ROLE_HOME_PATHS[role] ?? '/'} className="hover:text-sky-700 whitespace-nowrap">
            {t(`adminPortal.roles.${role}.nav`)}
          </Link>
        ))}
        rightActions={
          session.authenticated ? (
            <div className="flex items-center gap-2">
              <span className="text-xs font-medium text-sky-900 hidden sm:inline">
                {session.username ?? session.email}
              </span>
              <form method="POST" action={bffAuthUtils.logoutUrl(GATEWAY_URL)}>
                <button
                  type="submit"
                  className="text-sm font-medium px-3 py-1.5 rounded-lg border border-sky-200 text-sky-700 hover:bg-sky-50 cursor-pointer"
                >
                  {t('common.logout')}
                </button>
              </form>
            </div>
          ) : (
            <a
              href={bffAuthUtils.staffLoginUrl(GATEWAY_URL)}
              className="text-sm font-medium px-3.5 py-1.5 rounded-lg bg-sky-600 text-white hover:bg-sky-700 whitespace-nowrap cursor-pointer"
            >
              {t('adminPortal.loginBtn')}
            </a>
          )
        }
      />

      <main className="shms-page-offset min-h-screen">
        <Routes>
          <Route
            path="/"
            element={
              session.authenticated ? (
                defaultPath ? (
                  <Navigate to={defaultPath} replace />
                ) : (
                  <div className="max-w-lg mx-auto p-8 m-10 rounded-xl bg-white border border-sky-200 text-center text-sm text-slate-700">
                    {t('adminPortal.noRole')}
                  </div>
                )
              ) : (
                <Navigate to="/login" replace />
              )
            }
          />
          <Route path="/login" element={<AdminLoginPage />} />
          <Route path="/admin" element={<ProtectedRoute isAuthenticated={session.authenticated} userRoles={session.roles} requiredRoles={['ADMIN']}><AdminRolePage roleCode="ADMIN" /></ProtectedRoute>} />
          <Route path="/hr-manager" element={<ProtectedRoute isAuthenticated={session.authenticated} userRoles={session.roles} requiredRoles={['HR_MANAGER']}><AdminRolePage roleCode="HR_MANAGER" /></ProtectedRoute>} />
          <Route path="/department-manager" element={<ProtectedRoute isAuthenticated={session.authenticated} userRoles={session.roles} requiredRoles={['DEPARTMENT_MANAGER']}><AdminRolePage roleCode="DEPARTMENT_MANAGER" /></ProtectedRoute>} />
        </Routes>
      </main>
    </BrowserRouter>
  );
};

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <AdminApp />
  </React.StrictMode>,
);
