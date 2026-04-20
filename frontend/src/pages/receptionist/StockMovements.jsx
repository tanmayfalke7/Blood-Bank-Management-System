import React, { useCallback, useEffect, useMemo, useState } from 'react';
import {
  Plus, Loader2, X, Check, TrendingUp, TrendingDown, ArrowLeftRight, Droplets,
  AlertTriangle, Package, Beaker, Archive, BellRing, Shield,
} from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';
import { getUserRole } from '../../utils/auth';

const MOVEMENT_TYPES = ['IN', 'OUT', 'ISSUE', 'ADJUSTMENT', 'TRANSFER_IN', 'TRANSFER_OUT'];
const TYPE_TONE = {
  IN:           'bg-emerald-100 text-emerald-700',
  OUT:          'bg-red-100 text-red-700',
  ISSUE:        'bg-blue-100 text-blue-700',
  ADJUSTMENT:   'bg-amber-100 text-amber-700',
  TRANSFER_IN:  'bg-sky-100 text-sky-700',
  TRANSFER_OUT: 'bg-violet-100 text-violet-700',
};
const TYPE_ICONS = {
  IN: TrendingUp, OUT: TrendingDown, ISSUE: Droplets,
  ADJUSTMENT: ArrowLeftRight, TRANSFER_IN: TrendingUp, TRANSFER_OUT: TrendingDown,
};

const todayISO = () => new Date().toISOString().slice(0, 10);
const daysAgoISO = (n) => new Date(Date.now() - n * 86400000).toISOString().slice(0, 10);

const formatDateTime = (d, t) => {
  if (!d) return '—';
  const dateObj = new Date(`${d}T${t || '00:00'}:00`);
  return Number.isNaN(dateObj.getTime())
    ? String(d)
    : dateObj.toLocaleString(undefined, { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' });
};

const EMPTY_FORM = {
  movementType: 'IN',
  bloodUnitId: '',
  componentId: '',
  quantity: 1,
  movementDate: todayISO(),
  movementTime: new Date().toTimeString().slice(0, 5),
  reason: '',
  referenceId: '',
  notes: '',
};

const StatCard = ({ icon: Icon, label, value, tone = 'bg-highlight text-primary', hint }) => (
  <Card>
    <CardContent>
      <div className="flex items-center gap-3 mb-2">
        <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${tone}`}>
          <Icon className="w-5 h-5" />
        </div>
        <span className="text-xs font-semibold uppercase tracking-wide text-gray-500">{label}</span>
      </div>
      <p className="text-2xl font-bold text-gray-900">{value}</p>
      {hint && <p className="text-xs text-gray-500 mt-1">{hint}</p>}
    </CardContent>
  </Card>
);

export default function StockMovements() {
  const toast = useToast();
  const role = getUserRole();
  const canRecord = role === 'ADMIN' || role === 'BLOOD_BANK';

  const [dashboard, setDashboard] = useState(null);
  const [movements, setMovements] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [typeFilter, setTypeFilter] = useState('ALL');
  const [dateRange, setDateRange] = useState({ start: daysAgoISO(30), end: todayISO() });
  const [showRecord, setShowRecord] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);

  const fetchAll = useCallback(() => {
    setLoading(true);
    const moveUrl = `/api/bloodbank/stock/movements?startDate=${dateRange.start}&endDate=${dateRange.end}`;
    Promise.allSettled([
      apiClient.get('/api/bloodbank/stock/dashboard'),
      apiClient.get(moveUrl),
      apiClient.get('/api/bloodbank/stock/alerts/unacknowledged'),
    ]).then(([dashRes, moveRes, alertRes]) => {
      if (dashRes.status === 'fulfilled') setDashboard(dashRes.value.data?.data ?? dashRes.value.data);
      if (moveRes.status === 'fulfilled') {
        const payload = moveRes.value.data?.data ?? moveRes.value.data;
        setMovements(Array.isArray(payload) ? payload : payload?.content || []);
      }
      if (alertRes.status === 'fulfilled') {
        const payload = alertRes.value.data?.data ?? alertRes.value.data;
        setAlerts(Array.isArray(payload) ? payload : []);
      }
    }).finally(() => setLoading(false));
  }, [dateRange]);

  useEffect(() => { fetchAll(); }, [fetchAll]);

  const filtered = useMemo(() => {
    if (typeFilter === 'ALL') return movements;
    return movements.filter(m => m.movementType === typeFilter);
  }, [movements, typeFilter]);

  const handleRecord = async (e) => {
    e.preventDefault();
    if (!form.bloodUnitId && !form.componentId) {
      toast.error('Provide either a blood unit ID or a component ID.'); return;
    }
    if (!form.quantity || Number(form.quantity) <= 0) {
      toast.error('Quantity must be greater than zero.'); return;
    }
    setSaving(true);
    try {
      await apiClient.post('/api/bloodbank/stock/movements', {
        movementType: form.movementType,
        bloodUnitId: form.bloodUnitId ? Number(form.bloodUnitId) : null,
        componentId: form.componentId ? Number(form.componentId) : null,
        quantity: Number(form.quantity),
        movementDate: form.movementDate,
        movementTime: form.movementTime,
        reason: form.reason || null,
        referenceId: form.referenceId ? Number(form.referenceId) : null,
        notes: form.notes || null,
      });
      toast.success('Stock movement recorded.');
      setShowRecord(false);
      setForm(EMPTY_FORM);
      fetchAll();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not record movement.');
    } finally {
      setSaving(false);
    }
  };

  const acknowledgeAlert = async (id) => {
    try {
      await apiClient.put(`/api/bloodbank/stock/alerts/${id}/acknowledge`);
      toast.success('Alert acknowledged.');
      fetchAll();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not acknowledge alert.');
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold text-gray-900">Stock Movements</h1>
          <p className="text-sm text-gray-500 mt-1">Inventory health at a glance, plus the full IN/OUT ledger.</p>
        </div>
        {canRecord && (
          <Button variant="primary" onClick={() => setShowRecord(true)} className="flex items-center gap-2">
            <Plus className="w-4 h-4" /> Record Movement
          </Button>
        )}
      </div>

      {/* Dashboard */}
      {dashboard && (
        <>
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
            <StatCard icon={Package}       label="Units Available"       value={dashboard.totalBloodUnitsAvailable ?? 0} hint="Ready for issue" />
            <StatCard icon={Beaker}        label="Components Available"  value={dashboard.totalComponentsAvailable ?? 0} tone="bg-sky-100 text-sky-700" />
            <StatCard icon={Shield}        label="Reserved"              value={dashboard.totalUnitsReserved ?? 0} tone="bg-indigo-100 text-indigo-700" />
            <StatCard icon={Archive}       label="Expired"               value={dashboard.totalUnitsExpired ?? 0} tone="bg-red-100 text-red-700" />
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
            <StatCard icon={AlertTriangle} label="Expiring in 7 days"    value={dashboard.unitsExpiringIn7Days ?? 0} tone="bg-amber-100 text-amber-700" />
            <StatCard icon={AlertTriangle} label="Expiring in 30 days"   value={dashboard.unitsExpiringIn30Days ?? 0} tone="bg-amber-100 text-amber-700" />
            <StatCard icon={BellRing}      label="Active alerts"         value={dashboard.activeAlertsCount ?? 0} tone="bg-red-100 text-red-700" hint={`${dashboard.criticalAlertsCount ?? 0} critical`} />
          </div>

          {/* Blood groups */}
          {dashboard.bloodUnitsByGroup && Object.keys(dashboard.bloodUnitsByGroup).length > 0 && (
            <Card>
              <CardHeader>
                <h2 className="font-bold text-gray-800">Available by Blood Group</h2>
              </CardHeader>
              <CardContent>
                <div className="grid grid-cols-2 sm:grid-cols-4 lg:grid-cols-8 gap-3">
                  {Object.entries(dashboard.bloodUnitsByGroup).map(([group, count]) => (
                    <div key={group} className="border border-gray-100 rounded-lg p-3 text-center">
                      <div className="w-10 h-10 mx-auto rounded-lg bg-primary text-white flex items-center justify-center font-extrabold text-sm">
                        {group.replace('_POSITIVE', '+').replace('_NEGATIVE', '-')}
                      </div>
                      <p className="mt-2 text-lg font-bold text-gray-900">{count}</p>
                      <p className="text-xs text-gray-500">units</p>
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
          )}
        </>
      )}

      {/* Alerts */}
      {alerts.length > 0 && (
        <Card>
          <CardHeader>
            <div className="flex items-center gap-2">
              <BellRing className="h-4 w-4 text-red-600" />
              <h2 className="font-bold text-gray-800">Unacknowledged Alerts</h2>
              <span className="text-xs font-semibold px-2 py-0.5 rounded-full bg-red-100 text-red-700">{alerts.length}</span>
            </div>
          </CardHeader>
          <CardContent>
            <ul className="space-y-2">
              {alerts.map((a) => (
                <li key={a.alertId || a.id} className="flex items-start justify-between gap-3 border border-red-100 bg-red-50/40 rounded-lg p-3">
                  <div className="min-w-0">
                    <p className="text-sm font-semibold text-gray-900">{a.alertType || a.title || 'Stock alert'}</p>
                    <p className="text-xs text-gray-600 mt-0.5">{a.message || a.description || ''}</p>
                    {a.bloodGroup && <p className="text-xs text-gray-500 mt-0.5">Group: {a.bloodGroup}</p>}
                  </div>
                  {canRecord && (
                    <button onClick={() => acknowledgeAlert(a.alertId || a.id)} className="shrink-0 text-xs font-medium text-primary hover:underline">
                      Acknowledge
                    </button>
                  )}
                </li>
              ))}
            </ul>
          </CardContent>
        </Card>
      )}

      {/* Date range + type filter */}
      <Card>
        <CardHeader>
          <div className="flex flex-wrap items-center justify-between gap-3">
            <h2 className="font-bold text-gray-800">Movements Ledger</h2>
            <div className="flex flex-wrap items-end gap-2">
              <label className="text-xs text-gray-500">
                From
                <input type="date" value={dateRange.start} onChange={e => setDateRange(r => ({ ...r, start: e.target.value }))} className="ml-1 px-2 py-1 border border-gray-200 rounded text-sm" />
              </label>
              <label className="text-xs text-gray-500">
                To
                <input type="date" value={dateRange.end} onChange={e => setDateRange(r => ({ ...r, end: e.target.value }))} className="ml-1 px-2 py-1 border border-gray-200 rounded text-sm" />
              </label>
            </div>
          </div>
        </CardHeader>
        <div className="px-6 pt-2 pb-3 flex flex-wrap gap-2 border-b border-gray-100">
          <button onClick={() => setTypeFilter('ALL')} className={`px-3 py-1 rounded-full text-xs font-semibold border ${typeFilter === 'ALL' ? 'bg-primary text-white border-primary' : 'bg-white text-gray-600 border-gray-200'}`}>All</button>
          {MOVEMENT_TYPES.map((t) => (
            <button key={t} onClick={() => setTypeFilter(t)} className={`px-3 py-1 rounded-full text-xs font-semibold border ${typeFilter === t ? 'bg-primary text-white border-primary' : 'bg-white text-gray-600 border-gray-200'}`}>
              {t.replace(/_/g, ' ')}
            </button>
          ))}
        </div>

        {loading ? (
          <div className="py-20 flex items-center justify-center">
            <Loader2 className="h-10 w-10 text-primary animate-spin" />
          </div>
        ) : filtered.length === 0 ? (
          <div className="py-16 text-center">
            <ArrowLeftRight className="mx-auto h-10 w-10 text-gray-300 mb-3" />
            <p className="text-gray-700 font-semibold">No movements in this range</p>
            <p className="text-sm text-gray-500 mt-1">Expand the date range or pick a different type.</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="bg-gray-50 border-b border-gray-100 text-xs uppercase tracking-wide text-gray-500">
                  <th className="text-left px-4 py-3 font-semibold">When</th>
                  <th className="text-left px-4 py-3 font-semibold">Type</th>
                  <th className="text-left px-4 py-3 font-semibold">Item</th>
                  <th className="text-left px-4 py-3 font-semibold">Qty</th>
                  <th className="text-left px-4 py-3 font-semibold">Reason</th>
                  <th className="text-left px-4 py-3 font-semibold">By</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {filtered.map((m) => {
                  const Icon = TYPE_ICONS[m.movementType] || ArrowLeftRight;
                  return (
                    <tr key={m.movementId} className="hover:bg-gray-50/60">
                      <td className="px-4 py-3 text-gray-600">{formatDateTime(m.movementDate, m.movementTime)}</td>
                      <td className="px-4 py-3">
                        <span className={`inline-flex items-center gap-1 text-[11px] font-semibold px-2 py-0.5 rounded-full ${TYPE_TONE[m.movementType] || 'bg-gray-100 text-gray-700'}`}>
                          <Icon className="w-3 h-3" />
                          {String(m.movementType).replace(/_/g, ' ')}
                        </span>
                      </td>
                      <td className="px-4 py-3 font-mono text-xs text-gray-800">
                        {m.bloodUnitBarcode || m.componentCode || (m.bloodUnitId ? `Unit #${m.bloodUnitId}` : `Comp #${m.componentId}`)}
                      </td>
                      <td className="px-4 py-3 text-gray-700 font-semibold">{m.quantity}</td>
                      <td className="px-4 py-3 text-gray-600">{m.reason || '—'}</td>
                      <td className="px-4 py-3 text-gray-600">{m.performedByUsername || m.performedBy || '—'}</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      {/* Record modal */}
      {showRecord && (
        <div className="fixed inset-0 bg-black/40 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-xl max-h-[90vh] overflow-y-auto">
            <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100">
              <h3 className="font-bold text-gray-900">Record Stock Movement</h3>
              <button onClick={() => setShowRecord(false)} className="p-1 text-gray-400 hover:text-gray-600 rounded-lg">
                <X className="w-5 h-5" />
              </button>
            </div>
            <form onSubmit={handleRecord} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Type</label>
                <select className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white" value={form.movementType} onChange={e => setForm(f => ({ ...f, movementType: e.target.value }))}>
                  {MOVEMENT_TYPES.map(t => <option key={t} value={t}>{t.replace(/_/g, ' ')}</option>)}
                </select>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <Input label="Blood Unit ID" type="number" value={form.bloodUnitId} onChange={e => setForm(f => ({ ...f, bloodUnitId: e.target.value }))} placeholder="Optional if component" />
                <Input label="Component ID" type="number" value={form.componentId} onChange={e => setForm(f => ({ ...f, componentId: e.target.value }))} placeholder="Optional if blood unit" />
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                <Input label="Quantity" type="number" min={1} value={form.quantity} onChange={e => setForm(f => ({ ...f, quantity: e.target.value }))} required />
                <Input label="Date" type="date" value={form.movementDate} onChange={e => setForm(f => ({ ...f, movementDate: e.target.value }))} />
                <Input label="Time" type="time" value={form.movementTime} onChange={e => setForm(f => ({ ...f, movementTime: e.target.value }))} />
              </div>
              <Input label="Reason" value={form.reason} onChange={e => setForm(f => ({ ...f, reason: e.target.value }))} placeholder="e.g. Stock arrival from drive" />
              <Input label="Reference ID (optional)" type="number" value={form.referenceId} onChange={e => setForm(f => ({ ...f, referenceId: e.target.value }))} placeholder="Request or transfer id" />
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Notes</label>
                <textarea rows={2} className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white" value={form.notes} onChange={e => setForm(f => ({ ...f, notes: e.target.value }))} />
              </div>
              <div className="flex items-center justify-end gap-3 pt-2">
                <Button type="button" variant="ghost" onClick={() => setShowRecord(false)}>Cancel</Button>
                <Button type="submit" variant="primary" disabled={saving} className="flex items-center gap-2">
                  {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Check className="w-4 h-4" />}
                  {saving ? 'Recording…' : 'Record'}
                </Button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
