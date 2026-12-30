import React, { useCallback } from 'react';
import { useTranslation } from 'react-i18next';
import {
  billingUtils,
  clinicalUtils,
  createApiClient,
  diagnosticUtils,
  pharmacyUtils,
  receptionUtils,
  schedulingUtils,
} from '@shms/api-client';
import { LiveRoleTable } from '../components/LiveRoleTable';

const api = createApiClient(import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080');
const DEMO_STAFF_ID = '40000000-0000-0000-0000-000000000001';

export const ReceptionistPage: React.FC = () => {
  const { t } = useTranslation();
  const fetchPage = useCallback((p: number, s: number) => receptionUtils.listTickets(api, p, s), []);
  return (
    <LiveRoleTable
      roleCode="RECEPTIONIST"
      title={t('staff.roles.RECEPTIONIST.title')}
      description={t('staff.roles.RECEPTIONIST.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: 'Ticket', render: (r) => <span className="font-semibold text-sky-900">{r.queueNumber}</span> },
        { header: 'Priority', render: (r) => r.priority },
        { header: 'Missed', render: (r) => r.missedCount },
        { header: 'Status', render: (r) => <span className="px-2 py-0.5 rounded bg-sky-50 text-sky-700 text-xs">{r.status}</span> },
      ]}
      rowActions={[
        { label: 'Call', onExecute: (r) => receptionUtils.callTicket(api, r.id, DEMO_STAFF_ID) },
        { label: 'Start', onExecute: (r) => receptionUtils.startService(api, r.id) },
        { label: 'Missed', destructive: true, onExecute: (r) => receptionUtils.markMissed(api, r.id) },
        { label: 'Recall', onExecute: (r) => receptionUtils.recall(api, r.id) },
        { label: 'Complete', onExecute: (r) => receptionUtils.complete(api, r.id) },
      ]}
    />
  );
};

export const DoctorPage: React.FC = () => {
  const { t } = useTranslation();
  const fetchPage = useCallback((p: number, s: number) => clinicalUtils.listEncounters(api, p, s), []);
  return (
    <LiveRoleTable
      roleCode="DOCTOR"
      title={t('staff.roles.DOCTOR.title')}
      description={t('staff.roles.DOCTOR.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: 'Visit ID', render: (r) => <span className="font-mono text-xs">{r.visitId}</span> },
        { header: 'Diagnosis', render: (r) => r.finalDiagnosis ?? '-' },
        { header: 'Status', render: (r) => <span className="px-2 py-0.5 rounded bg-sky-50 text-sky-700 text-xs">{r.status}</span> },
      ]}
      rowActions={[
        { label: 'Start Encounter', onExecute: (r) => clinicalUtils.startEncounter(api, r.id) },
        { label: 'Complete', onExecute: (r) => clinicalUtils.completeEncounter(api, r.id, 'Completed outpatient visit') },
      ]}
    />
  );
};

export const NursePage: React.FC = () => {
  const { t } = useTranslation();
  const fetchPage = useCallback((p: number, s: number) => clinicalUtils.listEncounters(api, p, s), []);
  return (
    <LiveRoleTable
      roleCode="NURSE"
      title={t('staff.roles.NURSE.title')}
      description={t('staff.roles.NURSE.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: 'Encounter ID', render: (r) => <span className="font-mono text-xs">{r.id}</span> },
        { header: 'Visit ID', render: (r) => <span className="font-mono text-xs">{r.visitId}</span> },
        { header: 'Status', render: (r) => r.status },
      ]}
      rowActions={[
        {
          label: 'Record Vitals',
          onExecute: (r) =>
            clinicalUtils.recordVitals(api, r.id, {
              recordedBy: DEMO_STAFF_ID,
              temperatureC: 36.8,
              bloodPressure: '120/80',
              heartRateBpm: 75,
            }),
        },
      ]}
    />
  );
};

export const LabTechnicianPage: React.FC = () => {
  const { t } = useTranslation();
  const fetchPage = useCallback((p: number, s: number) => diagnosticUtils.listOrders(api, p, s), []);
  return (
    <LiveRoleTable
      roleCode="LAB_TECHNICIAN"
      title={t('staff.roles.LAB_TECHNICIAN.title')}
      description={t('staff.roles.LAB_TECHNICIAN.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: 'Order Type', render: (r) => r.orderType },
        { header: 'Policy', render: (r) => r.paymentPolicy },
        { header: 'Status', render: (r) => r.status },
      ]}
      rowActions={[
        { label: 'Collect Blood Sample', onExecute: (r) => diagnosticUtils.collectSpecimen(api, r.id, 'BLOOD', DEMO_STAFF_ID) },
      ]}
    />
  );
};

export const RadiologyTechnicianPage: React.FC = () => {
  const { t } = useTranslation();
  const fetchPage = useCallback((p: number, s: number) => diagnosticUtils.listOrders(api, p, s), []);
  return (
    <LiveRoleTable
      roleCode="RADIOLOGY_TECHNICIAN"
      title={t('staff.roles.RADIOLOGY_TECHNICIAN.title')}
      description={t('staff.roles.RADIOLOGY_TECHNICIAN.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: 'Order ID', render: (r) => <span className="font-mono text-xs">{r.id}</span> },
        { header: 'Order Type', render: (r) => r.orderType },
        { header: 'Status', render: (r) => r.status },
      ]}
    />
  );
};

export const DiagnosticReviewerPage: React.FC = () => {
  const { t } = useTranslation();
  const fetchPage = useCallback((p: number, s: number) => diagnosticUtils.listResults(api, p, s), []);
  return (
    <LiveRoleTable
      roleCode="DIAGNOSTIC_REVIEWER"
      title={t('staff.roles.DIAGNOSTIC_REVIEWER.title')}
      description={t('staff.roles.DIAGNOSTIC_REVIEWER.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: 'Version', render: (r) => `v${r.resultVersion}` },
        { header: 'Summary', render: (r) => r.summary },
        { header: 'Status', render: (r) => r.status },
      ]}
      rowActions={[
        { label: 'Verify & Release', onExecute: (r) => diagnosticUtils.verifyResult(api, r.id, DEMO_STAFF_ID) },
        { label: 'Amend', onExecute: (r) => diagnosticUtils.amendResult(api, r.id, `${r.summary} (amended)`, DEMO_STAFF_ID) },
      ]}
    />
  );
};

export const PharmacistPage: React.FC = () => {
  const { t } = useTranslation();
  const fetchPage = useCallback((p: number, s: number) => pharmacyUtils.listBatches(api, p, s), []);
  return (
    <LiveRoleTable
      roleCode="PHARMACIST"
      title={t('staff.roles.PHARMACIST.title')}
      description={t('staff.roles.PHARMACIST.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: 'Batch', render: (r) => <span className="font-mono">{r.batchNumber}</span> },
        { header: 'Expiry', render: (r) => r.expiryDate },
        { header: 'Available', render: (r) => `${r.onHandQty - r.reservedQty} / ${r.onHandQty}` },
        { header: 'Recalled', render: (r) => (r.recalled ? 'YES' : 'NO') },
      ]}
      rowActions={[
        { label: 'Reserve 1', onExecute: (r) => pharmacyUtils.reserveStock(api, r.id, 1) },
        { label: 'Dispense 1', onExecute: (r) => pharmacyUtils.dispense(api, r.id, r.id, 1, DEMO_STAFF_ID) },
      ]}
    />
  );
};

export const CashierPage: React.FC = () => {
  const { t } = useTranslation();
  const fetchPage = useCallback((p: number, s: number) => billingUtils.listInvoices(api, p, s), []);
  return (
    <LiveRoleTable
      roleCode="CASHIER"
      title={t('staff.roles.CASHIER.title')}
      description={t('staff.roles.CASHIER.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: 'Invoice No', render: (r) => <span className="font-mono">{r.invoiceNo}</span> },
        { header: 'Total', render: (r) => `${r.totalAmount.toLocaleString()} ${r.currency}` },
        { header: 'Paid', render: (r) => `${r.paidAmount.toLocaleString()} ${r.currency}` },
        { header: 'Status', render: (r) => r.status },
      ]}
      rowActions={[
        {
          label: 'Pay Balance',
          onExecute: (r) =>
            billingUtils.recordPayment(api, r.id, Math.max(0, r.totalAmount - r.paidAmount), 'CASH', DEMO_STAFF_ID),
        },
      ]}
    />
  );
};

export const StaffCoordinatorPage: React.FC = () => {
  const { t } = useTranslation();
  const fetchPage = useCallback((p: number, s: number) => schedulingUtils.listShifts(api, p, s), []);
  return (
    <LiveRoleTable
      roleCode="STAFF_COORDINATOR"
      title={t('staff.roles.STAFF_COORDINATOR.title')}
      description={t('staff.roles.STAFF_COORDINATOR.desc')}
      fetchPage={fetchPage}
      columns={[
        { header: 'Date', render: (r) => r.shiftDate },
        { header: 'Time', render: (r) => `${r.startTime} - ${r.endTime}` },
        { header: 'Status', render: (r) => r.status },
      ]}
      rowActions={[
        { label: 'Publish Shift', onExecute: (r) => schedulingUtils.publishShift(api, r.id) },
      ]}
    />
  );
};
