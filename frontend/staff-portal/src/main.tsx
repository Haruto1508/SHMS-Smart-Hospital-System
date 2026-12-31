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
import { setupStaffPortalI18n } from './i18n/staffLocales';
import { AdminRolePage } from './components/AdminRolePage';
import {
  CashierPage,
  DiagnosticReviewerPage,
  DoctorPage,
  LabTechnicianPage,
  NursePage,
  PharmacistPage,
  RadiologyTechnicianPage,
  ReceptionistPage,
  StaffCoordinatorPage,
} from './pages/StaffRolePages';
import './index.css';

setupStaffPortalI18n();

const GATEWAY_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

const STAFF_ROLES: UserRole[] = [
  'RECEPTIONIST',
  'DOCTOR',
  'NURSE',
  'LAB_TECHNICIAN',
  'RADIOLOGY_TECHNICIAN',
  'DIAGNOSTIC_REVIEWER',
  'PHARMACIST',
  'CASHIER',
  'STAFF_COORDINATOR',
  'HR_MANAGER',
  'DEPARTMENT_MANAGER',
  'ADMIN',
];

const StaffLoginPage: React.FC = () => {
  const { t } = useTranslation();
  return (
    <div className="max-w-md mx-auto px-4 py-16">
      <div className="rounded-2xl bg-white border border-sky-100 p-8 shadow-sm text-center">
        <h1 className="text-xl font-bold text-slate-900">{t('staff.loginTitle')}</h1>
        <p className="mt-2 text-sm text-slate-600">{t('staff.loginDesc')}</p>
        <a
          href={bffAuthUtils.staffLoginUrl(GATEWAY_URL)}
          className="mt-6 block w-full py-2.5 rounded-lg bg-sky-600 text-white font-medium hover:bg-sky-700 transition"
        >
          {t('staff.loginBtn')}
        </a>
      </div>
    </div>
  );
};

const StaffApp: React.FC = () => {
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

  const defaultPath = resolveDefaultRolePath(session.roles, STAFF_ROLES);
  const allowedRoles = STAFF_ROLES.filter((role) => session.roles.includes(role));
  const guardProps = {
    isAuthenticated: session.authenticated,
    loading: authLoading,
    userRoles: session.roles,
    fallbackPath: defaultPath ?? '/login',
  };

  return (
    <BrowserRouter>
      <AppHeader
        portalLabel={t('staff.label')}
        navItems={allowedRoles.map((role) => (
          <Link key={role} to={ROLE_HOME_PATHS[role] ?? '/'} className="hover:text-sky-700 whitespace-nowrap">
            {t(`staff.roles.${role}.nav`)}
          </Link>
        ))}
        rightActions={
          authLoading ? null : session.authenticated ? (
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
              {t('staff.loginBtn')}
            </a>
          )
        }
      />

      <main className="shms-page-offset min-h-screen">
        <Routes>
          <Route
            path="/"
            element={
              authLoading ? (
                <div className="max-w-md mx-auto p-10 m-10 rounded-xl bg-white border border-sky-100 text-center text-sm text-slate-600 shadow-sm">
                  {t('common.loading')}
                </div>
              ) : session.authenticated ? (
                defaultPath ? (
                  <Navigate to={defaultPath} replace />
                ) : (
                  <div className="max-w-lg mx-auto p-8 m-10 rounded-xl bg-white border border-sky-200 text-center text-sm text-slate-700">
                    {t('staff.noRole')}
                  </div>
                )
              ) : (
                <Navigate to="/login" replace />
              )
            }
          />
          <Route path="/login" element={<StaffLoginPage />} />
          <Route path="/receptionist" element={<ProtectedRoute {...guardProps} requiredRoles={['RECEPTIONIST']}><ReceptionistPage actorUserId={session.userId} /></ProtectedRoute>} />
          <Route path="/doctor" element={<ProtectedRoute {...guardProps} requiredRoles={['DOCTOR']}><DoctorPage actorUserId={session.userId} /></ProtectedRoute>} />
          <Route path="/nurse" element={<ProtectedRoute {...guardProps} requiredRoles={['NURSE']}><NursePage actorUserId={session.userId} /></ProtectedRoute>} />
          <Route path="/lab-technician" element={<ProtectedRoute {...guardProps} requiredRoles={['LAB_TECHNICIAN']}><LabTechnicianPage actorUserId={session.userId} /></ProtectedRoute>} />
          <Route path="/radiology-technician" element={<ProtectedRoute {...guardProps} requiredRoles={['RADIOLOGY_TECHNICIAN']}><RadiologyTechnicianPage actorUserId={session.userId} /></ProtectedRoute>} />
          <Route path="/diagnostic-reviewer" element={<ProtectedRoute {...guardProps} requiredRoles={['DIAGNOSTIC_REVIEWER']}><DiagnosticReviewerPage actorUserId={session.userId} /></ProtectedRoute>} />
          <Route path="/pharmacist" element={<ProtectedRoute {...guardProps} requiredRoles={['PHARMACIST']}><PharmacistPage actorUserId={session.userId} /></ProtectedRoute>} />
          <Route path="/cashier" element={<ProtectedRoute {...guardProps} requiredRoles={['CASHIER']}><CashierPage actorUserId={session.userId} /></ProtectedRoute>} />
          <Route path="/staff-coordinator" element={<ProtectedRoute {...guardProps} requiredRoles={['STAFF_COORDINATOR']}><StaffCoordinatorPage actorUserId={session.userId} /></ProtectedRoute>} />
          <Route path="/hr-manager" element={<ProtectedRoute {...guardProps} requiredRoles={['HR_MANAGER']}><AdminRolePage roleCode="HR_MANAGER" actorUserId={session.userId} /></ProtectedRoute>} />
          <Route path="/department-manager" element={<ProtectedRoute {...guardProps} requiredRoles={['DEPARTMENT_MANAGER']}><AdminRolePage roleCode="DEPARTMENT_MANAGER" actorUserId={session.userId} /></ProtectedRoute>} />
          <Route path="/admin" element={<ProtectedRoute {...guardProps} requiredRoles={['ADMIN']}><AdminRolePage roleCode="ADMIN" actorUserId={session.userId} /></ProtectedRoute>} />
          <Route path="*" element={<Navigate to={defaultPath ?? '/login'} replace />} />
        </Routes>
      </main>
    </BrowserRouter>
  );
};

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <StaffApp />
  </React.StrictMode>,
);
