import React from 'react';
import { useTranslation } from 'react-i18next';

export interface ConfirmActionModalProps {
  open: boolean;
  title?: string;
  message?: string;
  destructive?: boolean;
  loading?: boolean;
  onConfirm: () => void;
  onCancel: () => void;
}

/**
 * Mandatory confirmation dialog shown before data mutations
 * (update, delete, cancel, revert, or undo operations).
 */
export const ConfirmActionModal: React.FC<ConfirmActionModalProps> = ({
  open,
  title,
  message,
  destructive = false,
  loading = false,
  onConfirm,
  onCancel,
}) => {
  const { t } = useTranslation();

  if (!open) return null;

  return (
    <div className="fixed inset-0 z-[60] flex items-center justify-center bg-slate-900/40 px-4">
      <div className="w-full max-w-md rounded-xl bg-white p-6 shadow-xl border border-sky-100">
        <h3 className="text-lg font-semibold text-slate-900">
          {title ?? t('modal.confirmTitle')}
        </h3>
        <p className="mt-2 text-sm text-slate-600">
          {message ?? t('modal.confirmDefaultMessage')}
        </p>
        <div className="mt-6 flex justify-end gap-3">
          <button
            type="button"
            disabled={loading}
            onClick={onCancel}
            className="px-4 py-2 text-sm font-medium rounded-lg border border-slate-300 text-slate-700 hover:bg-slate-50 transition"
          >
            {t('common.cancel')}
          </button>
          <button
            type="button"
            disabled={loading}
            onClick={onConfirm}
            className={`px-4 py-2 text-sm font-medium rounded-lg text-white transition ${
              destructive ? 'bg-red-600 hover:bg-red-700' : 'bg-sky-600 hover:bg-sky-700'
            }`}
          >
            {loading ? t('common.loading') : t('common.confirm')}
          </button>
        </div>
      </div>
    </div>
  );
};
