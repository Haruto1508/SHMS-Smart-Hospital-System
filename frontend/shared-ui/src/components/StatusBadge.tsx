import React from 'react';
import { useTranslation } from 'react-i18next';

export interface StatusBadgeProps {
  status: string;
}

const STYLE_MAP: Record<string, string> = {
  COMPLETED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  PAID: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  APPROVED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  PUBLISHED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  VERIFIED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  RELEASED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  READY: 'bg-sky-50 text-sky-700 border-sky-200',
  OPEN: 'bg-sky-50 text-sky-700 border-sky-200',
  CALLED: 'bg-sky-100 text-sky-800 border-sky-300',
  IN_PROGRESS: 'bg-sky-50 text-sky-700 border-sky-200',
  IN_SERVICE: 'bg-sky-50 text-sky-700 border-sky-200',
  RECALLED: 'bg-amber-50 text-amber-800 border-amber-200',
  PENDING: 'bg-amber-50 text-amber-800 border-amber-200',
  PENDING_VERIFICATION: 'bg-amber-50 text-amber-800 border-amber-200',
  PARTIALLY_PAID: 'bg-amber-50 text-amber-800 border-amber-200',
  BLOCKED: 'bg-red-50 text-red-700 border-red-200',
  MISSED: 'bg-red-50 text-red-700 border-red-200',
  REJECTED: 'bg-red-50 text-red-700 border-red-200',
  CANCELLED: 'bg-slate-100 text-slate-600 border-slate-200',
  UNPAID: 'bg-amber-50 text-amber-800 border-amber-200',
  DRAFT: 'bg-slate-100 text-slate-600 border-slate-200',
  FULL: 'bg-red-50 text-red-700 border-red-200',
};

/**
 * Renders a localized status badge resolved from {@code status.<CODE>} i18n keys.
 */
export const StatusBadge: React.FC<StatusBadgeProps> = ({ status }) => {
  const { t } = useTranslation();
  const key = `status.${status}`;
  const label = t(key, { defaultValue: status });
  const classes = STYLE_MAP[status] ?? 'bg-sky-50 text-sky-700 border-sky-200';
  return (
    <span className={`inline-block px-2 py-0.5 rounded-full border text-xs font-medium whitespace-nowrap ${classes}`}>
      {label}
    </span>
  );
};
