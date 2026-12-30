import React from 'react';
import { useTranslation } from 'react-i18next';

export interface NotificationModalProps {
  open: boolean;
  variant: 'success' | 'error';
  title?: string;
  message: string;
  onClose: () => void;
}

/**
 * Reusable modal displaying operation success or error feedback.
 */
export const NotificationModal: React.FC<NotificationModalProps> = ({
  open,
  variant,
  title,
  message,
  onClose,
}) => {
  const { t } = useTranslation();

  if (!open) return null;

  const isSuccess = variant === 'success';
  const resolvedTitle = title ?? t(isSuccess ? 'modal.successTitle' : 'modal.errorTitle');

  return (
    <div className="fixed inset-0 z-[60] flex items-center justify-center bg-slate-900/40 px-4">
      <div className="w-full max-w-md rounded-xl bg-white p-6 shadow-xl border border-sky-100">
        <h3 className={`text-lg font-semibold ${isSuccess ? 'text-emerald-700' : 'text-red-700'}`}>
          {resolvedTitle}
        </h3>
        <p className="mt-2 text-sm text-slate-600">{message}</p>
        <div className="mt-5 flex justify-end">
          <button
            type="button"
            onClick={onClose}
            className="px-4 py-2 text-sm font-medium rounded-lg bg-sky-600 text-white hover:bg-sky-700 transition"
          >
            {t('common.close')}
          </button>
        </div>
      </div>
    </div>
  );
};
