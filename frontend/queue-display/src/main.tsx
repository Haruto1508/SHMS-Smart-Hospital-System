import React, { useCallback, useEffect, useMemo, useState } from 'react';
import ReactDOM from 'react-dom/client';
import { useTranslation } from 'react-i18next';
import { createApiClient, PublicQueueDisplayDto, queueDisplayUtils, resolveApiErrorMessage } from '@shms/api-client';
import { AppHeader, initShmsI18n, StatusBadge } from '@shms/shared-ui';
import './index.css';

const i18n = initShmsI18n('vi');
i18n.addResourceBundle('vi', 'translation', {
  queueBoard: {
    label: 'Bảng gọi số công cộng',
    ticket: 'Số thứ tự',
    empty: 'Chưa có lượt gọi nào',
    connectionLost: 'Mất kết nối tới máy chủ. Hệ thống sẽ tự thử lại...',
  },
}, true, true);
i18n.addResourceBundle('en', 'translation', {
  queueBoard: {
    label: 'Public Queue Board',
    ticket: 'Ticket',
    empty: 'No tickets in queue',
    connectionLost: 'Connection lost. Retrying automatically...',
  },
}, true, true);

const GATEWAY_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';
const DEFAULT_DEPT_ID = import.meta.env.VITE_DEFAULT_DEPARTMENT_ID ?? '30000000-0000-0000-0000-000000000001';

/**
 * Privacy-safe public queue display screen showing localized ticket status only.
 */
const QueueDisplayApp: React.FC = () => {
  const { t } = useTranslation();
  const api = useMemo(() => createApiClient(GATEWAY_URL, undefined, () => i18n.language || 'vi'), []);
  const [items, setItems] = useState<PublicQueueDisplayDto[]>([]);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const load = useCallback(async () => {
    try {
      const res = await queueDisplayUtils.fetchBoard(api, DEFAULT_DEPT_ID, 0, 12);
      setItems(res.data?.items ?? []);
      setErrorMsg(null);
    } catch (err) {
      const resolved = resolveApiErrorMessage(err, t);
      setErrorMsg(resolved.message || t('queueBoard.connectionLost'));
    }
  }, [api, t]);

  useEffect(() => {
    void load();
    const timer = setInterval(() => void load(), 5000);
    return () => clearInterval(timer);
  }, [load]);

  return (
    <div className="min-h-screen bg-sky-50">
      <AppHeader portalLabel={t('queueBoard.label')} />
      <main className="shms-page-offset max-w-6xl mx-auto p-6 space-y-5">
        {errorMsg && (
          <div className="rounded-xl bg-amber-50 border border-amber-200 px-4 py-3 text-sm text-amber-800 flex items-center justify-between gap-3">
            <span>{errorMsg}</span>
            <button
              type="button"
              onClick={() => void load()}
              className="text-xs font-semibold underline cursor-pointer"
            >
              {t('common.retry')}
            </button>
          </div>
        )}
        {items.length === 0 ? (
          <div className="rounded-2xl bg-white border border-sky-200 p-16 text-center text-xl text-slate-500">
            {t('queueBoard.empty')}
          </div>
        ) : (
          <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-5">
            {items.map((item) => (
              <div
                key={item.queueNumber}
                className={`rounded-2xl border p-8 text-center shadow-sm ${
                  item.status === 'CALLED'
                    ? 'bg-sky-600 text-white border-sky-700'
                    : 'bg-white text-slate-900 border-sky-200'
                }`}
              >
                <div className="text-sm opacity-80">{t('queueBoard.ticket')}</div>
                <div className="mt-2 text-5xl font-bold tracking-wider">{item.queueNumber}</div>
                <div className="mt-3">
                  <StatusBadge status={item.status} />
                </div>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
};

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <QueueDisplayApp />
  </React.StrictMode>,
);
