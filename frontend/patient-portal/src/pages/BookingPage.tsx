import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  appointmentUtils,
  AppointmentSlotDto,
  createApiClient,
  DepartmentDto,
  isUuid,
  organizationUtils,
  resolveApiErrorMessage,
} from '@shms/api-client';
import { ConfirmActionModal, NotificationModal } from '@shms/shared-ui';

const GATEWAY_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

export interface BookingPageProps {
  patientUserId?: string;
}

/**
 * Online booking page wired to real backend APIs through the BFF Gateway:
 * surfaces backend error codes/messages, guards against empty slots, and refreshes slots after booking.
 */
export const BookingPage: React.FC<BookingPageProps> = ({ patientUserId }) => {
  const { t, i18n } = useTranslation();
  const api = useMemo(() => createApiClient(GATEWAY_URL, undefined, () => i18n.language || 'vi'), [i18n]);

  const [departments, setDepartments] = useState<DepartmentDto[]>([]);
  const [departmentId, setDepartmentId] = useState('');
  const [slots, setSlots] = useState<AppointmentSlotDto[]>([]);
  const [selectedSlotId, setSelectedSlotId] = useState('');
  const [slotsLoading, setSlotsLoading] = useState(false);
  const [slotsError, setSlotsError] = useState<string | null>(null);
  const [reason, setReason] = useState('');
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [feedback, setFeedback] = useState<{ variant: 'success' | 'error'; code?: string; message: string } | null>(null);

  useEffect(() => {
    organizationUtils
      .listDepartments(api, 0, 50)
      .then((res) => {
        const items = res.data?.items ?? [];
        setDepartments(items);
        setDepartmentId((prev) => prev || (items[0]?.id ?? ''));
      })
      .catch((err) => {
        const resolved = resolveApiErrorMessage(err, t);
        setFeedback({ variant: 'error', code: resolved.code, message: resolved.message });
      });
  }, [api, t]);

  const loadSlots = useCallback(async () => {
    if (!departmentId) return;
    setSlotsLoading(true);
    setSlotsError(null);
    const from = new Date().toISOString();
    const to = new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString();
    try {
      const res = await appointmentUtils.listSlots(api, departmentId, from, to, 0, 20);
      const items = res.data?.items ?? [];
      setSlots(items);
      const firstOpen = items.find((s) => s.totalCapacity - s.bookedCount - s.heldCount > 0);
      setSelectedSlotId(firstOpen?.id ?? '');
    } catch (err) {
      const resolved = resolveApiErrorMessage(err, t);
      setSlots([]);
      setSelectedSlotId('');
      setSlotsError(resolved.message);
    } finally {
      setSlotsLoading(false);
    }
  }, [api, departmentId, t]);

  useEffect(() => {
    void loadSlots();
  }, [loadSlots]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedSlotId) {
      setFeedback({ variant: 'error', message: t('booking.noSlotSelected') });
      return;
    }
    if (!reason.trim()) {
      setFeedback({ variant: 'error', message: t('booking.reasonRequired') });
      return;
    }
    setConfirmOpen(true);
  };

  const handleConfirm = async () => {
    setConfirmOpen(false);
    if (!isUuid(patientUserId)) {
      setFeedback({ variant: 'error', code: 'COMMON_UNAUTHORIZED', message: t('errors.unauthorized') });
      return;
    }
    setSubmitting(true);
    try {
      const holdRes = await appointmentUtils.holdSlot(api, selectedSlotId, patientUserId);
      const holdId = holdRes.data?.id;
      if (!holdId) {
        setFeedback({ variant: 'error', code: holdRes.code, message: holdRes.message || t('booking.errorMsg') });
        return;
      }
      const confirmRes = await appointmentUtils.confirmAppointment(api, holdId, reason.trim());
      const bookingCode = confirmRes.data?.bookingCode ?? '';
      const msg = confirmRes.message || t('booking.successMsg');
      setFeedback({
        variant: 'success',
        code: confirmRes.code,
        message: bookingCode ? `${msg} (${bookingCode})` : msg,
      });
      setReason('');
      await loadSlots();
    } catch (err) {
      const resolved = resolveApiErrorMessage(err, t);
      setFeedback({ variant: 'error', code: resolved.code, message: resolved.message });
      await loadSlots();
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
            {slotsLoading ? (
              <div className="rounded-lg border border-sky-100 bg-sky-50 px-3 py-2 text-sm text-slate-600">
                {t('common.loading')}
              </div>
            ) : slotsError ? (
              <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700 flex items-center justify-between gap-2">
                <span>{slotsError}</span>
                <button
                  type="button"
                  onClick={() => void loadSlots()}
                  className="text-xs font-semibold underline cursor-pointer"
                >
                  {t('common.retry')}
                </button>
              </div>
            ) : slots.length === 0 ? (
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
                    <option key={s.id} value={s.id} disabled={avail <= 0}>
                      {new Date(s.startAt).toLocaleString(i18n.language)} ({avail}/{s.totalCapacity})
                      {avail <= 0 ? ` — ${t('status.FULL')}` : ''}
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
            disabled={submitting || slotsLoading || !selectedSlotId}
            className="w-full py-2.5 rounded-lg bg-sky-600 text-white font-medium hover:bg-sky-700 disabled:opacity-50 transition cursor-pointer"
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
        code={feedback?.code}
        message={feedback?.message ?? ''}
        onClose={() => setFeedback(null)}
      />
    </div>
  );
};
