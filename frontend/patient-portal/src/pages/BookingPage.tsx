import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  appointmentUtils,
  AppointmentSlotDto,
  createApiClient,
  DepartmentDto,
  organizationUtils,
} from '@shms/api-client';
import { ConfirmActionModal, NotificationModal } from '@shms/shared-ui';

const api = createApiClient(import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080');

export interface BookingPageProps {
  patientUserId?: string;
}

/**
 * Online booking page wired to real backend APIs through the API Gateway BFF:
 * 1) Lists departments from organization-service
 * 2) Lists open slots from appointment-service
 * 3) Holds slot + confirms appointment after mandatory ConfirmActionModal approval
 */
export const BookingPage: React.FC<BookingPageProps> = ({ patientUserId }) => {
  const { t } = useTranslation();
  const [departments, setDepartments] = useState<DepartmentDto[]>([]);
  const [departmentId, setDepartmentId] = useState('');
  const [slots, setSlots] = useState<AppointmentSlotDto[]>([]);
  const [selectedSlotId, setSelectedSlotId] = useState('');
  const [reason, setReason] = useState('');
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [feedback, setFeedback] = useState<{ variant: 'success' | 'error'; message: string } | null>(null);

  useEffect(() => {
    organizationUtils
      .listDepartments(api, 0, 20)
      .then((res) => {
        const items = res.data?.items ?? [];
        setDepartments(items);
        if (items.length > 0 && !departmentId) {
          setDepartmentId(items[0].id);
        }
      })
      .catch(() => setFeedback({ variant: 'error', message: t('catalog.loadError') }));
  }, [t]);

  useEffect(() => {
    if (!departmentId) return;
    const from = new Date().toISOString();
    const to = new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString();
    appointmentUtils
      .listSlots(api, departmentId, from, to, 0, 20)
      .then((res) => {
        const items = res.data?.items ?? [];
        setSlots(items);
        setSelectedSlotId(items.length > 0 ? items[0].id : '');
      })
      .catch(() => setSlots([]));
  }, [departmentId]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedSlotId) {
      setFeedback({ variant: 'error', message: t('booking.errorMsg') });
      return;
    }
    setConfirmOpen(true);
  };

  const handleConfirm = async () => {
    setConfirmOpen(false);
    setSubmitting(true);
    try {
      const patientId = patientUserId && /^[0-9a-f-]{36}$/i.test(patientUserId)
        ? patientUserId
        : crypto.randomUUID();
      const holdRes = await appointmentUtils.holdSlot(api, selectedSlotId, patientId);
      const holdId = holdRes.data?.id;
      if (!holdId) {
        throw new Error('Missing hold ID');
      }
      const confirmRes = await appointmentUtils.confirmAppointment(api, holdId, reason);
      const bookingCode = confirmRes.data?.bookingCode ?? '';
      setFeedback({
        variant: 'success',
        message: `${t('booking.successMsg')} ${bookingCode ? `(${bookingCode})` : ''}`.trim(),
      });
      setReason('');
    } catch {
      setFeedback({ variant: 'error', message: t('booking.errorMsg') });
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="max-w-2xl mx-auto px-4 py-10">
      <div className="rounded-2xl bg-white border border-sky-100 p-8 shadow-sm">
        <h1 className="text-2xl font-bold text-slate-900">{t('booking.title')}</h1>
        <form onSubmit={handleSubmit} className="mt-6 space-y-5">
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">
              {t('booking.departmentId')}
            </label>
            <select
              required
              value={departmentId}
              onChange={(e) => setDepartmentId(e.target.value)}
              className="w-full rounded-lg border border-sky-200 px-3 py-2 text-sm bg-white focus:outline-none focus:ring-2 focus:ring-sky-400"
            >
              {departments.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.code} — {d.name}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">
              {t('booking.slotLabel')}
            </label>
            {slots.length === 0 ? (
              <div className="rounded-lg border border-sky-100 bg-sky-50 px-3 py-2 text-sm text-slate-600">
                {t('common.empty')}
              </div>
            ) : (
              <select
                required
                value={selectedSlotId}
                onChange={(e) => setSelectedSlotId(e.target.value)}
                className="w-full rounded-lg border border-sky-200 px-3 py-2 text-sm bg-white focus:outline-none focus:ring-2 focus:ring-sky-400"
              >
                {slots.map((s) => {
                  const avail = s.totalCapacity - s.bookedCount - s.heldCount;
                  return (
                    <option key={s.id} value={s.id}>
                      {new Date(s.startAt).toLocaleString()} ({avail}/{s.totalCapacity})
                    </option>
                  );
                })}
              </select>
            )}
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">
              {t('booking.reasonLabel')}
            </label>
            <textarea
              rows={3}
              required
              value={reason}
              placeholder={t('booking.reasonPlaceholder')}
              onChange={(e) => setReason(e.target.value)}
              className="w-full rounded-lg border border-sky-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-400"
            />
          </div>

          <button
            type="submit"
            disabled={submitting || slots.length === 0}
            className="w-full py-2.5 rounded-lg bg-sky-600 text-white font-medium hover:bg-sky-700 disabled:opacity-50 transition"
          >
            {submitting ? t('common.loading') : t('booking.submit')}
          </button>
        </form>
      </div>

      <ConfirmActionModal
        open={confirmOpen}
        title={t('booking.confirmTitle')}
        message={t('booking.confirmMsg')}
        loading={submitting}
        onConfirm={() => void handleConfirm()}
        onCancel={() => setConfirmOpen(false)}
      />

      <NotificationModal
        open={feedback !== null}
        variant={feedback?.variant ?? 'success'}
        message={feedback?.message ?? ''}
        onClose={() => setFeedback(null)}
      />
    </div>
  );
};
