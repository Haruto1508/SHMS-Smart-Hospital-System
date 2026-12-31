import React from 'react';
import { Link, Navigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';

export interface ProtectedRouteProps {
  isAuthenticated: boolean;
  loading?: boolean;
  userRoles: readonly string[];
  requiredRoles?: readonly string[];
  redirectTo?: string;
  fallbackPath?: string;
  children: React.ReactElement;
}

/**
 * Route guard enforcing authentication and optional role-based access control
 * without redirecting prematurely while the BFF session check is still loading.
 */
export const ProtectedRoute: React.FC<ProtectedRouteProps> = ({
  isAuthenticated,
  loading = false,
  userRoles,
  requiredRoles = [],
  redirectTo = '/login',
  fallbackPath = '/',
  children,
}) => {
  const { t } = useTranslation();

  if (loading) {
    return (
      <div className="max-w-md mx-auto p-10 m-10 rounded-xl bg-white border border-sky-100 text-center text-sm text-slate-600 shadow-sm">
        {t('common.loading')}
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to={redirectTo} replace />;
  }

  const allowed =
    requiredRoles.length === 0 || requiredRoles.some((role) => userRoles.includes(role));

  if (!allowed) {
    return (
      <div className="max-w-lg mx-auto p-8 text-center bg-red-50 rounded-xl border border-red-200 m-10 space-y-4">
        <p className="text-sm font-medium text-red-700">{t('auth.forbidden')}</p>
        <Link
          to={fallbackPath}
          className="inline-block px-4 py-2 rounded-lg bg-white border border-red-200 text-sm font-medium text-red-700 hover:bg-red-100 transition"
        >
          {t('common.backHome')}
        </Link>
      </div>
    );
  }

  return children;
};
