import React, { useEffect } from 'react';
import { useTranslation } from 'react-i18next';

export interface NotificationModalProps {
  open: boolean;
  variant: 'success' | 'error';
  title?: string;
  code?: string;
  message: string;
  onClose: () => void;
}

/**
 * Reusable modal displaying operation success or error feedback with optional machine code.
 */
export const NotificationModal: React.FC<NotificationModalProps> = ({
  open,
  variant,
  title,
  code,
  message,
  onClose,
}) => {
  const { t } = useTranslation();

  useEffect(() => {
    if (!open) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [open, onClose]);

  if (!open) return null;

  const isSuccess = variant === 'success';
  const resolvedTitle = title ?? t(isSuccess ? 'modal.successTitle' : 'modal.errorTitle');

  return (
    <div
      className="fixed inset-0 z-[60] flex items-center justify-center bg-slate-900/40 px-4"
      onClick={onClose}
      role="dialog"
      aria-modal="true"
    >
      <div
        className="w-full max-w-md rounded-xl bg-white p-6 shadow-xl border border-sky-100"
        onClick={(e) => e.stopPropagation()}
      >
        <h3 className={`text-lg font-semibold ${isSuccess ? 'text-emerald-700' : 'text-red-700'}`}>
          {resolvedTitle}
        </h3>
        <p className="mt-2 text-sm text-slate-600">{message}</p>
        {code && (
          <p className="mt-2 inline-block px-2 py-0.5 rounded bg-slate-100 text-xs font-mono text-slate-600">
            {t('common.code')}: {code}
          </p>
        )}
        <div className="mt-5 flex justify-end">
          <button
            type="button"
            onClick={onClose}
            className="px-4 py-2 text-sm font-medium rounded-lg bg-sky-600 text-white hover:bg-sky-700 transition cursor-pointer"
          >
            {t('common.close')}
          </button>
        </div>
      </div>
    </div>
  );
};
