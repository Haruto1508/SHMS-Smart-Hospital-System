import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { ConfirmActionModal, NotificationModal } from '@shms/shared-ui';

export interface RoleWorkspaceShellProps {
  roleCode: string;
}

/**
 * Reusable light-blue workspace layout for a dedicated staff role route.
 * Wraps every mutating action trigger with the mandatory {@link ConfirmActionModal}
 * and {@link NotificationModal}.
 */
export const RoleWorkspaceShell: React.FC<RoleWorkspaceShellProps> = ({ roleCode }) => {
  const { t } = useTranslation();
  const baseKey = `staff.roles.${roleCode}`;
  const actions = t(`${baseKey}.actions`, { returnObjects: true }) as string[];

  const [pendingAction, setPendingAction] = useState<string | null>(null);
  const [doneAction, setDoneAction] = useState<string | null>(null);

  return (
    <div className="max-w-6xl mx-auto px-4 py-10 space-y-6">
      <section className="rounded-2xl bg-gradient-to-r from-sky-50 to-white border border-sky-200 p-8">
        <span className="inline-block px-3 py-1 rounded-full text-xs font-semibold bg-sky-100 text-sky-800">
          {roleCode}
        </span>
        <h1 className="mt-3 text-2xl font-bold text-slate-900">{t(`${baseKey}.title`)}</h1>
        <p className="mt-2 text-sm text-slate-600">{t(`${baseKey}.desc`)}</p>
      </section>

      <section className="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
        {Array.isArray(actions) &&
          actions.map((label) => (
            <button
              key={label}
              type="button"
              onClick={() => setPendingAction(label)}
              className="text-left rounded-xl bg-white border border-sky-100 p-5 shadow-sm hover:border-sky-400 hover:bg-sky-50/40 transition cursor-pointer"
            >
              <div className="font-semibold text-sky-900">{label}</div>
              <div className="mt-1 text-xs text-slate-500">{roleCode}</div>
            </button>
          ))}
      </section>

      <ConfirmActionModal
        open={pendingAction !== null}
        title={t('staff.confirmTitle')}
        message={t('staff.confirmMsg', { action: pendingAction ?? '' })}
        onConfirm={() => {
          const action = pendingAction;
          setPendingAction(null);
          setDoneAction(action);
        }}
        onCancel={() => setPendingAction(null)}
      />

      <NotificationModal
        open={doneAction !== null}
        variant="success"
        message={t('staff.successMsg', { action: doneAction ?? '' })}
        onClose={() => setDoneAction(null)}
      />
    </div>
  );
};
