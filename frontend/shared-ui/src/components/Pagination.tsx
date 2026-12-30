import React from 'react';
import { useTranslation } from 'react-i18next';

export interface PaginationProps {
  /** Zero-based current page index matching Spring Data PageResponse. */
  page: number;
  totalPages: number;
  onPageChange: (nextPage: number) => void;
}

/**
 * Reusable server-side pagination control synchronized with backend PageResponse.
 */
export const Pagination: React.FC<PaginationProps> = ({ page, totalPages, onPageChange }) => {
  const { t } = useTranslation();

  if (totalPages <= 1) return null;

  return (
    <div className="flex items-center justify-between gap-4 py-3 text-sm text-slate-600">
      <button
        type="button"
        disabled={page <= 0}
        onClick={() => onPageChange(page - 1)}
        className="px-3 py-1.5 rounded-md border border-sky-200 bg-white text-sky-700 disabled:opacity-40 hover:bg-sky-50"
      >
        {t('common.previous')}
      </button>
      <span>{t('common.pageOf', { page: page + 1, total: totalPages })}</span>
      <button
        type="button"
        disabled={page >= totalPages - 1}
        onClick={() => onPageChange(page + 1)}
        className="px-3 py-1.5 rounded-md border border-sky-200 bg-white text-sky-700 disabled:opacity-40 hover:bg-sky-50"
      >
        {t('common.next')}
      </button>
    </div>
  );
};
