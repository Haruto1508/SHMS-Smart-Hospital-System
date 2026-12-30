import React from 'react';
import { Navigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';

export interface ProtectedRouteProps {
  isAuthenticated: boolean;
  userRoles: readonly string[];
  requiredRoles?: readonly string[];
  redirectTo?: string;
  children: React.ReactElement;
}

/**
 * Route guard enforcing authentication and optional role-based access control.
 */
export const ProtectedRoute: React.FC<ProtectedRouteProps> = ({
  isAuthenticated,
  userRoles,
  requiredRoles = [],
  redirectTo = '/login',
  children,
}) => {
  const { t } = useTranslation();

  if (!isAuthenticated) {
    return <Navigate to={redirectTo} replace />;
  }

  const allowed =
    requiredRoles.length === 0 || requiredRoles.some((role) => userRoles.includes(role));

  if (!allowed) {
    return (
      <div className="p-8 text-center text-sm text-red-700 bg-red-50 rounded-lg border border-red-200 m-6">
        {t('auth.forbidden')}
      </div>
    );
  }

  return children;
};
