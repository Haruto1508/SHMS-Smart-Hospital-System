import React, { useEffect, useState } from 'react';
import ReactDOM from 'react-dom/client';
import { useTranslation } from 'react-i18next';
import { createApiClient, PublicQueueDisplayDto, queueDisplayUtils } from '@shms/api-client';
import { AppHeader, initShmsI18n } from '@shms/shared-ui';
import './index.css';

const i18n = initShmsI18n('vi');
i18n.addResourceBundle('vi', 'translation', {
  queueBoard: { label: 'Bảng gọi số công cộng', ticket: 'Số thứ tự', status: 'Trạng thái', empty: 'Chưa có lượt gọi nào' },
}, true, true);
i18n.addResourceBundle('en', 'translation', {
  queueBoard: { label: 'Public Queue Board', ticket: 'Ticket', status: 'Status', empty: 'No tickets in queue' },
}, true, true);

const api = createApiClient(import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080');
const DEFAULT_DEPT_ID = import.meta.env.VITE_DEFAULT_DEPARTMENT_ID ?? '30000000-0000-0000-0000-000000000001';

/**
 * Privacy-safe public queue display screen showing ticket number and status only.
 */
const QueueDisplayApp: React.FC = () => {
  const { t } = useTranslation();
  const [items, setItems] = useState<PublicQueueDisplayDto[]>([]);

  useEffect(() => {
    const load = () => {
      queueDisplayUtils
        .fetchBoard(api, DEFAULT_DEPT_ID, 0, 12)
        .then((res) => setItems(res.data?.items ?? []))
        .catch(() => setItems([]));
    };
    load();
    const timer = setInterval(load, 5000);
    return () => clearInterval(timer);
  }, []);

  return (
    <div className="min-h-screen bg-sky-50">
      <AppHeader portalLabel={t('queueBoard.label')} />
      <main className="shms-page-offset max-w-6xl mx-auto p-6">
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
                <div className="mt-3 text-sm font-medium opacity-90">{item.status}</div>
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
