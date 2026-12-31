import React, { useCallback, useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import {
  billingUtils,
  clinicalUtils,
  createApiClient,
  diagnosticUtils,
  isUuid,
  pharmacyUtils,
  receptionUtils,
  schedulingUtils,
} from '@shms/api-client';
import { StatusBadge } from '@shms/shared-ui';
import { LiveRoleTable } from '../components/LiveRoleTable';

const GATEWAY_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';
const DEFAULT_ACTOR_FALLBACK = '40000000-0000-0000-0000-000000000001';

export interface StaffRolePageProps {
  actorUserId?: string;
}

function useStaffApi() {
  const { i18n } = useTranslation();
  return useMemo(() => createApiClient(GATEWAY_URL, undefined, () => i18n.language || 'vi'), [i18n]);
}

function resolveActorId(actorUserId?: string): string {
  return isUuid(actorUserId) ? actorUserId : DEFAULT_ACTOR_FALLBACK;
}

export const ReceptionistPage: React.FC<StaffRolePageProps> = ({ actorUserId }) => {
  const { t } = useTranslation();
  const api = useStaffApi();
  const actorId = resolveActorId(actorUserId);
  const fetchPage = useCallback((p: number, s: number) => receptionUtils.listTickets(api, p, s), [api]);
  return (
    <LiveRoleTable
      roleCode="RECEPTIONIST"
      title={t('staff.roles.RECEPTIONIST.title')}
      description={t('staff.roles.RECEPTIONIST.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: t('staff.cols.ticket'), render: (r) => <span className="font-semibold text-sky-900">{r.queueNumber}</span> },
        { header: t('staff.cols.priority'), render: (r) => r.priority },
        { header: t('staff.cols.missed'), render: (r) => r.missedCount },
        { header: t('staff.cols.status'), render: (r) => <StatusBadge status={r.status} /> },
      ]}
      rowActions={[
        { key: 'call', label: t('staff.actions.call'), isVisible: (r) => r.status === 'WAITING', onExecute: (r) => receptionUtils.callTicket(api, r.id, actorId) },
        { key: 'start', label: t('staff.actions.start'), isVisible: (r) => r.status === 'CALLED' || r.status === 'RECALLED', onExecute: (r) => receptionUtils.startService(api, r.id) },
        { key: 'missed', label: t('staff.actions.missed'), destructive: true, isVisible: (r) => r.status === 'CALLED' || r.status === 'RECALLED', onExecute: (r) => receptionUtils.markMissed(api, r.id) },
        { key: 'recall', label: t('staff.actions.recall'), isVisible: (r) => r.status === 'MISSED', onExecute: (r) => receptionUtils.recall(api, r.id) },
        { key: 'complete', label: t('staff.actions.complete'), isVisible: (r) => r.status === 'IN_SERVICE', onExecute: (r) => receptionUtils.complete(api, r.id) },
      ]}
    />
  );
};

export const DoctorPage: React.FC<StaffRolePageProps> = () => {
  const { t } = useTranslation();
  const api = useStaffApi();
  const fetchPage = useCallback((p: number, s: number) => clinicalUtils.listEncounters(api, p, s), [api]);
  return (
    <LiveRoleTable
      roleCode="DOCTOR"
      title={t('staff.roles.DOCTOR.title')}
      description={t('staff.roles.DOCTOR.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: t('staff.cols.visitId'), render: (r) => <span className="font-mono text-xs">{r.visitId}</span> },
        { header: t('staff.cols.diagnosis'), render: (r) => r.finalDiagnosis ?? '-' },
        { header: t('staff.cols.status'), render: (r) => <StatusBadge status={r.status} /> },
      ]}
      rowActions={[
        { key: 'startEncounter', label: t('staff.actions.startEncounter'), isVisible: (r) => r.status === 'WAITING', onExecute: (r) => clinicalUtils.startEncounter(api, r.id) },
        { key: 'completeEncounter', label: t('staff.actions.complete'), isVisible: (r) => r.status === 'IN_PROGRESS', onExecute: (r) => clinicalUtils.completeEncounter(api, r.id, t('staff.defaults.visitCompleted')) },
      ]}
    />
  );
};

export const NursePage: React.FC<StaffRolePageProps> = ({ actorUserId }) => {
  const { t } = useTranslation();
  const api = useStaffApi();
  const actorId = resolveActorId(actorUserId);
  const fetchPage = useCallback((p: number, s: number) => clinicalUtils.listEncounters(api, p, s), [api]);
  return (
    <LiveRoleTable
      roleCode="NURSE"
      title={t('staff.roles.NURSE.title')}
      description={t('staff.roles.NURSE.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: t('staff.cols.encounterId'), render: (r) => <span className="font-mono text-xs">{r.id}</span> },
        { header: t('staff.cols.visitId'), render: (r) => <span className="font-mono text-xs">{r.visitId}</span> },
        { header: t('staff.cols.status'), render: (r) => <StatusBadge status={r.status} /> },
      ]}
      rowActions={[
        {
          key: 'vitals',
          label: t('staff.actions.recordVitals'),
          isVisible: (r) => r.status === 'WAITING' || r.status === 'IN_PROGRESS',
          onExecute: (r) =>
            clinicalUtils.recordVitals(api, r.id, {
              recordedBy: actorId,
              temperatureC: 36.8,
              bloodPressure: '120/80',
              heartRateBpm: 75,
            }),
        },
      ]}
    />
  );
};

export const LabTechnicianPage: React.FC<StaffRolePageProps> = ({ actorUserId }) => {
  const { t } = useTranslation();
  const api = useStaffApi();
  const actorId = resolveActorId(actorUserId);
  const fetchPage = useCallback((p: number, s: number) => diagnosticUtils.listOrders(api, p, s), [api]);
  return (
    <LiveRoleTable
      roleCode="LAB_TECHNICIAN"
      title={t('staff.roles.LAB_TECHNICIAN.title')}
      description={t('staff.roles.LAB_TECHNICIAN.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: t('staff.cols.orderType'), render: (r) => r.orderType },
        { header: t('staff.cols.policy'), render: (r) => r.paymentPolicy },
        { header: t('staff.cols.status'), render: (r) => <StatusBadge status={r.status} /> },
      ]}
      rowActions={[
        {
          key: 'collect',
          label: t('staff.actions.collectSpecimen'),
          isVisible: (r) => r.status === 'READY',
          onExecute: (r) => diagnosticUtils.collectSpecimen(api, r.id, 'BLOOD', actorId),
        },
      ]}
    />
  );
};

export const RadiologyTechnicianPage: React.FC<StaffRolePageProps> = () => {
  const { t } = useTranslation();
  const api = useStaffApi();
  const fetchPage = useCallback((p: number, s: number) => diagnosticUtils.listOrders(api, p, s), [api]);
  return (
    <LiveRoleTable
      roleCode="RADIOLOGY_TECHNICIAN"
      title={t('staff.roles.RADIOLOGY_TECHNICIAN.title')}
      description={t('staff.roles.RADIOLOGY_TECHNICIAN.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: t('staff.cols.orderId'), render: (r) => <span className="font-mono text-xs">{r.id}</span> },
        { header: t('staff.cols.orderType'), render: (r) => r.orderType },
        { header: t('staff.cols.status'), render: (r) => <StatusBadge status={r.status} /> },
      ]}
    />
  );
};

export const DiagnosticReviewerPage: React.FC<StaffRolePageProps> = ({ actorUserId }) => {
  const { t } = useTranslation();
  const api = useStaffApi();
  const actorId = resolveActorId(actorUserId);
  const fetchPage = useCallback((p: number, s: number) => diagnosticUtils.listResults(api, p, s), [api]);
  return (
    <LiveRoleTable
      roleCode="DIAGNOSTIC_REVIEWER"
      title={t('staff.roles.DIAGNOSTIC_REVIEWER.title')}
      description={t('staff.roles.DIAGNOSTIC_REVIEWER.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: t('staff.cols.version'), render: (r) => `v${r.resultVersion}` },
        { header: t('staff.cols.summary'), render: (r) => r.summary },
        { header: t('staff.cols.status'), render: (r) => <StatusBadge status={r.status} /> },
      ]}
      rowActions={[
        {
          key: 'verify',
          label: t('staff.actions.verifyRelease'),
          isVisible: (r) => r.status === 'PENDING_VERIFICATION',
          onExecute: (r) => diagnosticUtils.verifyResult(api, r.id, actorId),
        },
        {
          key: 'amend',
          label: t('staff.actions.amend'),
          isVisible: (r) => r.status === 'VERIFIED' || r.status === 'RELEASED',
          onExecute: (r) => diagnosticUtils.amendResult(api, r.id, `${r.summary} (${t('staff.defaults.amendedSuffix')})`, actorId),
        },
      ]}
    />
  );
};

export const PharmacistPage: React.FC<StaffRolePageProps> = ({ actorUserId }) => {
  const { t } = useTranslation();
  const api = useStaffApi();
  const actorId = resolveActorId(actorUserId);
  const fetchPage = useCallback((p: number, s: number) => pharmacyUtils.listBatches(api, p, s), [api]);
  const isBatchUsable = (expiryDate: string, recalled: boolean, available: number) =>
    !recalled && available > 0 && new Date(expiryDate) >= new Date(new Date().toISOString().slice(0, 10));

  return (
    <LiveRoleTable
      roleCode="PHARMACIST"
      title={t('staff.roles.PHARMACIST.title')}
      description={t('staff.roles.PHARMACIST.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: t('staff.cols.batch'), render: (r) => <span className="font-mono">{r.batchNumber}</span> },
        { header: t('staff.cols.expiry'), render: (r) => r.expiryDate },
        { header: t('staff.cols.available'), render: (r) => `${r.onHandQty - r.reservedQty} / ${r.onHandQty}` },
        { header: t('staff.cols.recalled'), render: (r) => (r.recalled ? t('common.yes') : t('common.no')) },
      ]}
      rowActions={[
        {
          key: 'reserve',
          label: t('staff.actions.reserveOne'),
          isDisabled: (r) => !isBatchUsable(r.expiryDate, r.recalled, r.onHandQty - r.reservedQty),
          onExecute: (r) => pharmacyUtils.reserveStock(api, r.id, 1),
        },
        {
          key: 'dispense',
          label: t('staff.actions.dispenseOne'),
          isDisabled: (r) => !isBatchUsable(r.expiryDate, r.recalled, r.onHandQty - r.reservedQty),
          onExecute: (r) => pharmacyUtils.dispense(api, r.id, r.id, 1, actorId),
        },
      ]}
    />
  );
};

export const CashierPage: React.FC<StaffRolePageProps> = ({ actorUserId }) => {
  const { t, i18n } = useTranslation();
  const api = useStaffApi();
  const actorId = resolveActorId(actorUserId);
  const fetchPage = useCallback((p: number, s: number) => billingUtils.listInvoices(api, p, s), [api]);
  return (
    <LiveRoleTable
      roleCode="CASHIER"
      title={t('staff.roles.CASHIER.title')}
      description={t('staff.roles.CASHIER.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: t('staff.cols.invoiceNo'), render: (r) => <span className="font-mono">{r.invoiceNo}</span> },
        { header: t('staff.cols.total'), render: (r) => `${r.totalAmount.toLocaleString(i18n.language)} ${r.currency}` },
        { header: t('staff.cols.paid'), render: (r) => `${r.paidAmount.toLocaleString(i18n.language)} ${r.currency}` },
        { header: t('staff.cols.status'), render: (r) => <StatusBadge status={r.status} /> },
      ]}
      rowActions={[
        {
          key: 'pay',
          label: t('staff.actions.payBalance'),
          isVisible: (r) => r.status !== 'PAID' && r.status !== 'REFUNDED' && r.totalAmount - r.paidAmount > 0,
          onExecute: (r) =>
            billingUtils.recordPayment(api, r.id, Math.max(0, r.totalAmount - r.paidAmount), 'CASH', actorId),
        },
      ]}
    />
  );
};

export const StaffCoordinatorPage: React.FC<StaffRolePageProps> = () => {
  const { t } = useTranslation();
  const api = useStaffApi();
  const fetchPage = useCallback((p: number, s: number) => schedulingUtils.listShifts(api, p, s), [api]);
  return (
    <LiveRoleTable
      roleCode="STAFF_COORDINATOR"
      title={t('staff.roles.STAFF_COORDINATOR.title')}
      description={t('staff.roles.STAFF_COORDINATOR.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: t('staff.cols.date'), render: (r) => r.shiftDate },
        { header: t('staff.cols.time'), render: (r) => `${r.startTime} - ${r.endTime}` },
        { header: t('staff.cols.status'), render: (r) => <StatusBadge status={r.status} /> },
      ]}
      rowActions={[
        {
          key: 'publishShift',
          label: t('staff.actions.publishShift'),
          isVisible: (r) => r.status === 'DRAFT',
          onExecute: (r) => schedulingUtils.publishShift(api, r.id),
        },
      ]}
    />
  );
};
