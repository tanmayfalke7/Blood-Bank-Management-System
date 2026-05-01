import React, { useCallback, useEffect, useState } from 'react';
import {
  Plus, Loader2, Droplets, X, Check, History, ChevronLeft, ChevronRight,
  FlaskConical, Ban, PackageCheck, Send,
} from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';

const BLOOD_GROUPS = [
  { value: 'A_POSITIVE', label: 'A+' }, { value: 'A_NEGATIVE', label: 'A-' },
  { value: 'B_POSITIVE', label: 'B+' }, { value: 'B_NEGATIVE', label: 'B-' },
  { value: 'AB_POSITIVE', label: 'AB+' }, { value: 'AB_NEGATIVE', label: 'AB-' },
  { value: 'O_POSITIVE', label: 'O+' }, { value: 'O_NEGATIVE', label: 'O-' },
];
const STATUSES = [
  'COLLECTED', 'TESTING', 'TESTED_POSITIVE', 'TESTED_NEGATIVE',
  'PROCESSING', 'AVAILABLE', 'RESERVED', 'ISSUED', 'EXPIRED', 'DISCARDED',
];

const STATUS_TONE = {
  COLLECTED: 'bg-gray-100 text-gray-700 border-gray-200',
  TESTING: 'bg-amber-100 text-amber-700 border-amber-200',
  TESTED_POSITIVE: 'bg-red-100 text-red-700 border-red-200',
  TESTED_NEGATIVE: 'bg-sky-100 text-sky-700 border-sky-200',
  PROCESSING: 'bg-violet-100 text-violet-700 border-violet-200',
  AVAILABLE: 'bg-emerald-100 text-emerald-700 border-emerald-200',
  RESERVED: 'bg-indigo-100 text-indigo-700 border-indigo-200',
  ISSUED: 'bg-blue-100 text-blue-700 border-blue-200',
  EXPIRED: 'bg-red-100 text-red-600 border-red-200',
  DISCARDED: 'bg-red-100 text-red-700 border-red-200',
};

const getRhFactor = (bloodGroup) => (
  String(bloodGroup || '').endsWith('NEGATIVE') ? 'NEGATIVE' : 'POSITIVE'
);

const formatDate = (v) => {
  if (!v) return '—';
  const d = new Date(v);
  if (Number.isNaN(d.getTime())) return String(v);
  return d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
};

const EMPTY_FORM = {
  barcode: '',
  donorId: '',
  bloodGroup: 'O_POSITIVE',
  volumeMl: 450,
  collectionDate: new Date().toISOString().slice(0, 10),
  collectionTime: new Date().toTimeString().slice(0, 5),
  expiryDate: '',
  isWholeBlood: true,
  notes: '',
};

const StatusBadge = ({ status }) => (
  <span className={`inline-block text-[11px] font-semibold px-2 py-0.5 rounded-full border ${STATUS_TONE[status] || STATUS_TONE.COLLECTED}`}>
    {String(status || 'UNKNOWN').replace(/_/g, ' ')}
  </span>
);

export default function BloodUnits() {
  const toast = useToast();
  const [units, setUnits] = useState([]);
  const [totalPages, setTotalPages] = useState(0);
  const [page, setPage] = useState(0);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [showCreate, setShowCreate] = useState(false);
  const [creating, setCreating] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [donors, setDonors] = useState([]);
  const [statusModal, setStatusModal] = useState(null); // { unit, status, notes }
  const [historyModal, setHistoryModal] = useState(null); // { unit, history, loading }
  const eligibleDonors = donors.filter((d) => d?.bloodGroup);

  const fetchUnits = useCallback(() => {
    setLoading(true);
    const url = statusFilter === 'ALL'
      ? `/api/bloodbank/units?page=${page}&size=10&sortBy=createdAt&sortDir=DESC`
      : `/api/bloodbank/units/status/${statusFilter}`;
    apiClient
      .get(url)
      .then((res) => {
        const payload = res.data?.data ?? res.data;
        if (Array.isArray(payload)) {
          setUnits(payload);
          setTotalPages(1);
        } else {
          setUnits(payload?.content || []);
          setTotalPages(payload?.totalPages || 0);
        }
      })
      .catch(() => toast.error('Could not load blood units.'))
      .finally(() => setLoading(false));
  }, [page, statusFilter, toast]);

  useEffect(() => { fetchUnits(); }, [fetchUnits]);

  const openCreate = () => {
    setForm(EMPTY_FORM);
    setShowCreate(true);
    if (donors.length === 0) {
      apiClient.get('/api/donors/getAllDonors')
        .then((res) => setDonors(Array.isArray(res.data) ? res.data : res.data?.data || []))
        .catch(() => {});
    }
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!form.barcode.trim()) { toast.error('Barcode is required.'); return; }
    if (!form.donorId) { toast.error('Select a donor.'); return; }
    if (!form.expiryDate) { toast.error('Expiry date is required.'); return; }
    if (!eligibleDonors.some((d) => Number(d.donorId) === Number(form.donorId))) {
      toast.error('Selected donor must have a blood group on record.');
      return;
    }

    setCreating(true);
    try {
      await apiClient.post('/api/bloodbank/units', {
        ...form,
        donorId: Number(form.donorId),
        volumeMl: Number(form.volumeMl),
        rhFactor: getRhFactor(form.bloodGroup),
      });
      toast.success('Blood unit registered.');
      setShowCreate(false);
      fetchUnits();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not register unit.');
    } finally {
      setCreating(false);
    }
  };

  const submitStatusChange = async () => {
    if (!statusModal) return;
    try {
      await apiClient.put(`/api/bloodbank/units/${statusModal.unit.bloodUnitId}/status`, {
        status: statusModal.status,
        notes: statusModal.notes || null,
      });
      toast.success(`Unit marked as ${statusModal.status.replace(/_/g, ' ')}.`);
      setStatusModal(null);
      fetchUnits();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not update status.');
    }
  };

  const openHistory = (unit) => {
    setHistoryModal({ unit, history: [], loading: true });
    apiClient.get(`/api/bloodbank/units/${unit.bloodUnitId}/history`)
      .then((res) => {
        const payload = res.data?.data ?? res.data;
        setHistoryModal({ unit, history: Array.isArray(payload) ? payload : [], loading: false });
      })
      .catch(() => setHistoryModal({ unit, history: [], loading: false }));
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold text-gray-900">Blood Units</h1>
          <p className="text-sm text-gray-500 mt-1">Register new units from donations and manage their lifecycle.</p>
        </div>
        <Button variant="primary" onClick={openCreate} className="flex items-center gap-2">
          <Plus className="w-4 h-4" /> Register Unit
        </Button>
      </div>

      {/* Status filter */}
      <div className="flex flex-wrap gap-2">
        {['ALL', ...STATUSES].map((s) => (
          <button
            key={s}
            onClick={() => { setStatusFilter(s); setPage(0); }}
            className={`px-3 py-1.5 rounded-full text-xs font-semibold border transition-colors ${
              statusFilter === s
                ? 'bg-primary text-white border-primary'
                : 'bg-white text-gray-600 border-gray-200 hover:border-primary/40'
            }`}
          >
            {s === 'ALL' ? 'All' : s.replace(/_/g, ' ')}
          </button>
        ))}
      </div>

      {/* Table */}
      <Card>
        {loading ? (
          <div className="py-20 flex items-center justify-center">
            <Loader2 className="h-10 w-10 text-primary animate-spin" />
          </div>
        ) : units.length === 0 ? (
          <div className="py-16 text-center">
            <Droplets className="mx-auto h-10 w-10 text-gray-300 mb-3" />
            <p className="text-gray-700 font-semibold">No units found</p>
            <p className="text-sm text-gray-500 mt-1">
              {statusFilter === 'ALL' ? 'Register a unit from a donation to get started.' : 'No units in this status.'}
            </p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="bg-gray-50 border-b border-gray-100 text-xs uppercase tracking-wide text-gray-500">
                  <th className="text-left px-4 py-3 font-semibold">Barcode</th>
                  <th className="text-left px-4 py-3 font-semibold">Donor</th>
                  <th className="text-left px-4 py-3 font-semibold">Blood Group</th>
                  <th className="text-left px-4 py-3 font-semibold">Volume</th>
                  <th className="text-left px-4 py-3 font-semibold">Collected</th>
                  <th className="text-left px-4 py-3 font-semibold">Expires</th>
                  <th className="text-left px-4 py-3 font-semibold">Status</th>
                  <th className="text-right px-4 py-3 font-semibold">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {units.map((u) => (
                  <tr key={u.bloodUnitId} className="hover:bg-gray-50/60">
                    <td className="px-4 py-3 font-mono text-xs text-gray-800">{u.barcode}</td>
                    <td className="px-4 py-3 text-gray-700">{u.donorName || `Donor #${u.donorId}`}</td>
                    <td className="px-4 py-3 font-semibold">{u.bloodGroupLabel || u.bloodGroup}</td>
                    <td className="px-4 py-3 text-gray-600">{u.volumeMl ?? '—'} ml</td>
                    <td className="px-4 py-3 text-gray-600">{formatDate(u.collectionDate)}</td>
                    <td className="px-4 py-3 text-gray-600">{formatDate(u.expiryDate)}</td>
                    <td className="px-4 py-3"><StatusBadge status={u.status} /></td>
                    <td className="px-4 py-3">
                      <div className="flex items-center justify-end gap-1">
                        <IconAction title="Mark tested" onClick={() => setStatusModal({ unit: u, status: 'TESTED_NEGATIVE', notes: '' })} Icon={FlaskConical} />
                        <IconAction title="Mark available" onClick={() => setStatusModal({ unit: u, status: 'AVAILABLE', notes: '' })} Icon={PackageCheck} />
                        <IconAction title="Mark issued" onClick={() => setStatusModal({ unit: u, status: 'ISSUED', notes: '' })} Icon={Send} />
                        <IconAction title="Discard" onClick={() => setStatusModal({ unit: u, status: 'DISCARDED', notes: '' })} Icon={Ban} />
                        <IconAction title="History" onClick={() => openHistory(u)} Icon={History} />
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {statusFilter === 'ALL' && totalPages > 1 && (
          <div className="flex items-center justify-between px-4 py-3 border-t border-gray-100 text-sm">
            <span className="text-gray-500">Page {page + 1} of {totalPages}</span>
            <div className="flex items-center gap-2">
              <button disabled={page === 0} onClick={() => setPage(p => Math.max(0, p - 1))} className="p-1.5 rounded-md border border-gray-200 text-gray-600 hover:bg-gray-50 disabled:opacity-40">
                <ChevronLeft className="w-4 h-4" />
              </button>
              <button disabled={page >= totalPages - 1} onClick={() => setPage(p => p + 1)} className="p-1.5 rounded-md border border-gray-200 text-gray-600 hover:bg-gray-50 disabled:opacity-40">
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>
          </div>
        )}
      </Card>

      {/* Create modal */}
      {showCreate && (
        <Modal title="Register Blood Unit" onClose={() => setShowCreate(false)}>
          <form onSubmit={handleCreate} className="space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <Input label="Barcode" value={form.barcode} onChange={e => setForm(f => ({ ...f, barcode: e.target.value }))} placeholder="BU-2026-001" required />
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Donor</label>
                <select
                  className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-primary/30"
                  value={form.donorId}
                  onChange={e => {
                    const donorId = e.target.value;
                    const donor = eligibleDonors.find((item) => String(item.donorId) === donorId);
                    setForm(f => ({
                      ...f,
                      donorId,
                      bloodGroup: donor?.bloodGroup || f.bloodGroup,
                    }));
                  }}
                  required
                >
                  <option value="">Select donor...</option>
                  {eligibleDonors.map(d => (
                    <option key={d.donorId} value={d.donorId}>
                      {(d.name || d.user?.username || `Donor #${d.donorId}`)} ({d.bloodGroup?.replace('_POSITIVE', '+').replace('_NEGATIVE', '-')})
                    </option>
                  ))}
                </select>
                <p className="mt-1 text-xs text-gray-400">Only donors with a recorded blood group can be used here.</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Blood Group</label>
                <select
                  className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-primary/30"
                  value={form.bloodGroup}
                  onChange={e => setForm(f => ({ ...f, bloodGroup: e.target.value }))}
                >
                  {BLOOD_GROUPS.map(g => <option key={g.value} value={g.value}>{g.label}</option>)}
                </select>
              </div>
              <Input label="Volume (ml)" type="number" value={form.volumeMl} onChange={e => setForm(f => ({ ...f, volumeMl: e.target.value }))} />
              <Input label="Collection Date" type="date" value={form.collectionDate} onChange={e => setForm(f => ({ ...f, collectionDate: e.target.value }))} />
              <Input label="Collection Time" type="time" value={form.collectionTime} onChange={e => setForm(f => ({ ...f, collectionTime: e.target.value }))} />
              <Input label="Expiry Date" type="date" value={form.expiryDate} onChange={e => setForm(f => ({ ...f, expiryDate: e.target.value }))} required />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Notes</label>
              <textarea rows={2} className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-primary/30"
                value={form.notes} onChange={e => setForm(f => ({ ...f, notes: e.target.value }))} />
            </div>
            <div className="flex items-center justify-end gap-3 pt-2">
              <Button type="button" variant="ghost" onClick={() => setShowCreate(false)}>Cancel</Button>
              <Button type="submit" variant="primary" disabled={creating} className="flex items-center gap-2">
                {creating ? <Loader2 className="w-4 h-4 animate-spin" /> : <Check className="w-4 h-4" />}
                {creating ? 'Saving…' : 'Register'}
              </Button>
            </div>
          </form>
        </Modal>
      )}

      {/* Status-change modal */}
      {statusModal && (
        <Modal title={`Update status → ${statusModal.status.replace(/_/g, ' ')}`} onClose={() => setStatusModal(null)}>
          <div className="space-y-4">
            <p className="text-sm text-gray-600">
              Unit <span className="font-mono font-semibold">{statusModal.unit.barcode}</span> — current status{' '}
              <StatusBadge status={statusModal.unit.status} />.
            </p>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">New Status</label>
              <select
                className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white"
                value={statusModal.status}
                onChange={e => setStatusModal(m => ({ ...m, status: e.target.value }))}
              >
                {STATUSES.map(s => <option key={s} value={s}>{s.replace(/_/g, ' ')}</option>)}
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Notes (optional)</label>
              <textarea rows={2} className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white"
                value={statusModal.notes}
                onChange={e => setStatusModal(m => ({ ...m, notes: e.target.value }))} />
            </div>
            <div className="flex items-center justify-end gap-3">
              <Button type="button" variant="ghost" onClick={() => setStatusModal(null)}>Cancel</Button>
              <Button variant="primary" onClick={submitStatusChange}>Update Status</Button>
            </div>
          </div>
        </Modal>
      )}

      {/* History modal */}
      {historyModal && (
        <Modal title={`History — ${historyModal.unit.barcode}`} onClose={() => setHistoryModal(null)}>
          {historyModal.loading ? (
            <div className="py-10 flex justify-center"><Loader2 className="h-8 w-8 text-primary animate-spin" /></div>
          ) : historyModal.history.length === 0 ? (
            <p className="text-sm text-gray-500">No status changes recorded yet.</p>
          ) : (
            <ul className="space-y-3 max-h-80 overflow-y-auto">
              {historyModal.history.map((h, i) => (
                <li key={h.id || i} className="flex items-start gap-3 text-sm">
                  <div className="w-2 h-2 rounded-full bg-primary mt-1.5 shrink-0" />
                  <div className="flex-1">
                    <p className="font-semibold text-gray-800">
                      {h.fromStatus ? `${h.fromStatus.replace(/_/g, ' ')} → ` : ''}
                      {(h.toStatus || h.status || '').replace(/_/g, ' ')}
                    </p>
                    {h.notes && <p className="text-gray-500 text-xs mt-0.5">{h.notes}</p>}
                    <p className="text-xs text-gray-400 mt-0.5">{formatDate(h.changedAt || h.createdAt)}</p>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </Modal>
      )}
    </div>
  );
}

const IconAction = ({ title, onClick, Icon }) => (
  <button title={title} onClick={onClick} className="p-1.5 rounded-lg text-gray-400 hover:text-primary hover:bg-highlight transition-colors">
    <Icon className="w-4 h-4" />
  </button>
);

const Modal = ({ title, onClose, children }) => (
  <div className="fixed inset-0 bg-black/40 backdrop-blur-sm flex items-center justify-center z-50 p-4">
    <div className="bg-white rounded-2xl shadow-2xl w-full max-w-lg max-h-[90vh] overflow-y-auto">
      <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100">
        <h3 className="font-bold text-gray-900">{title}</h3>
        <button onClick={onClose} className="p-1 text-gray-400 hover:text-gray-600 rounded-lg">
          <X className="w-5 h-5" />
        </button>
      </div>
      <div className="p-6">{children}</div>
    </div>
  </div>
);
