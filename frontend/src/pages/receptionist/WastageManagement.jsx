import React, { useCallback, useEffect, useState } from 'react';
import { Trash2, Plus, Loader2, X, Check, PieChart, IndianRupee } from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';

const REASONS = [
  'EXPIRED',
  'CONTAMINATED',
  'DAMAGED',
  'FAILED_TESTING',
  'EQUIPMENT_FAILURE',
  'TEMPERATURE_DEVIATION',
  'OTHER',
];

const REASON_TONE = {
  EXPIRED: 'bg-red-100 text-red-700',
  CONTAMINATED: 'bg-amber-100 text-amber-700',
  DAMAGED: 'bg-rose-100 text-rose-700',
  FAILED_TESTING: 'bg-red-100 text-red-700',
  EQUIPMENT_FAILURE: 'bg-violet-100 text-violet-700',
  TEMPERATURE_DEVIATION: 'bg-sky-100 text-sky-700',
  OTHER: 'bg-gray-100 text-gray-700',
};

const DISPOSAL_METHODS = ['INCINERATION', 'AUTOCLAVE', 'CHEMICAL_TREATMENT', 'OTHER'];

const formatDate = (v) => {
  if (!v) return '—';
  const d = new Date(v);
  return Number.isNaN(d.getTime()) ? String(v) : d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
};

const EMPTY_FORM = {
  bloodUnitId: '',
  componentId: '',
  wastageReason: 'EXPIRED',
  wastageDate: new Date().toISOString().slice(0, 10),
  disposalMethod: 'INCINERATION',
  disposalDate: new Date().toISOString().slice(0, 10),
  quantityMl: '',
  costValue: '',
  notes: '',
};

export default function WastageManagement() {
  const toast = useToast();
  const [records, setRecords] = useState([]);
  const [loading, setLoading] = useState(true);
  const [byReason, setByReason] = useState([]);
  const [totalCost, setTotalCost] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [submitting, setSubmitting] = useState(false);

  const fetchData = useCallback(() => {
    setLoading(true);
    const end = new Date().toISOString().slice(0, 10);
    const start = new Date(Date.now() - 1000 * 60 * 60 * 24 * 30).toISOString().slice(0, 10);

    Promise.allSettled([
      apiClient.get('/api/bloodbank/wastage?page=0&size=20'),
      apiClient.get(`/api/bloodbank/wastage/by-reason?startDate=${start}&endDate=${end}`),
      apiClient.get(`/api/bloodbank/wastage/total-cost?startDate=${start}&endDate=${end}`),
    ]).then(([listRes, reasonRes, costRes]) => {
      if (listRes.status === 'fulfilled') {
        const payload = listRes.value.data?.data ?? listRes.value.data;
        setRecords(payload?.content || (Array.isArray(payload) ? payload : []));
      }
      if (reasonRes.status === 'fulfilled') {
        const payload = reasonRes.value.data?.data ?? reasonRes.value.data;
        setByReason(Array.isArray(payload) ? payload : []);
      }
      if (costRes.status === 'fulfilled') {
        const payload = costRes.value.data?.data ?? costRes.value.data;
        setTotalCost(typeof payload === 'number' ? payload : Number(payload) || 0);
      }
    }).finally(() => setLoading(false));
  }, []);

  useEffect(() => { fetchData(); }, [fetchData]);

  const openForm = () => { setForm(EMPTY_FORM); setShowForm(true); };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.bloodUnitId && !form.componentId) {
      toast.error('Provide either a blood unit ID or a component ID.');
      return;
    }
    if (!form.quantityMl) {
      toast.error('Enter the quantity discarded.');
      return;
    }

    setSubmitting(true);
    try {
      await apiClient.post('/api/bloodbank/wastage', {
        bloodUnitId: form.bloodUnitId ? Number(form.bloodUnitId) : null,
        componentId: form.componentId ? Number(form.componentId) : null,
        wastageReason: form.wastageReason,
        wastageDate: form.wastageDate,
        disposalMethod: form.disposalMethod,
        disposalDate: form.disposalDate,
        quantityMl: Number(form.quantityMl),
        costValue: form.costValue ? Number(form.costValue) : null,
        notes: form.notes || null,
      });
      toast.success('Wastage recorded.');
      setShowForm(false);
      fetchData();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not record wastage.');
    } finally {
      setSubmitting(false);
    }
  };

  const reasonTotal = byReason.reduce((a, r) => a + (r.count || r.total || 0), 0);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold text-gray-900">Wastage Management</h1>
          <p className="text-sm text-gray-500 mt-1">Record discarded blood units and analyse loss patterns.</p>
        </div>
        <Button variant="primary" onClick={openForm} className="flex items-center gap-2">
          <Plus className="w-4 h-4" /> Record Wastage
        </Button>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Card>
          <CardContent>
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-red-100 text-red-700 flex items-center justify-center">
                <Trash2 className="w-5 h-5" />
              </div>
              <div>
                <p className="text-xs font-semibold uppercase tracking-wide text-gray-500">Records (30d)</p>
                <p className="text-2xl font-bold text-gray-900">{records.length}</p>
              </div>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent>
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-amber-100 text-amber-700 flex items-center justify-center">
                <PieChart className="w-5 h-5" />
              </div>
              <div>
                <p className="text-xs font-semibold uppercase tracking-wide text-gray-500">Reasons Tracked</p>
                <p className="text-2xl font-bold text-gray-900">{byReason.length}</p>
              </div>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent>
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-highlight text-primary flex items-center justify-center">
                <IndianRupee className="w-5 h-5" />
              </div>
              <div>
                <p className="text-xs font-semibold uppercase tracking-wide text-gray-500">Total Cost (30d)</p>
                <p className="text-2xl font-bold text-gray-900">₹ {Number(totalCost || 0).toLocaleString('en-IN')}</p>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
        {/* By reason breakdown */}
        <Card>
          <CardHeader>
            <h2 className="font-bold text-gray-800">By Reason (30 days)</h2>
          </CardHeader>
          <CardContent>
            {byReason.length === 0 ? (
              <p className="text-sm text-gray-500">No wastage records in the last 30 days.</p>
            ) : (
              <ul className="space-y-3">
                {byReason.map((r, i) => {
                  const count = r.count || r.total || 0;
                  const pct = reasonTotal > 0 ? Math.round((count / reasonTotal) * 100) : 0;
                  return (
                    <li key={r.reason || i}>
                      <div className="flex items-center justify-between text-sm">
                        <span className={`text-[11px] font-semibold px-2 py-0.5 rounded-full ${REASON_TONE[r.reason] || 'bg-gray-100 text-gray-700'}`}>
                          {String(r.reason || 'OTHER').replace(/_/g, ' ')}
                        </span>
                        <span className="font-semibold text-gray-800">{count}</span>
                      </div>
                      <div className="mt-1 h-1.5 bg-gray-100 rounded-full overflow-hidden">
                        <div className="h-full bg-primary" style={{ width: `${pct}%` }} />
                      </div>
                    </li>
                  );
                })}
              </ul>
            )}
          </CardContent>
        </Card>

        {/* Records table */}
        <Card className="xl:col-span-2">
          <CardHeader>
            <h2 className="font-bold text-gray-800">Recent Records</h2>
          </CardHeader>
          {loading ? (
            <div className="py-20 flex items-center justify-center">
              <Loader2 className="h-10 w-10 text-primary animate-spin" />
            </div>
          ) : records.length === 0 ? (
            <div className="py-16 text-center">
              <Trash2 className="mx-auto h-10 w-10 text-gray-300 mb-3" />
              <p className="text-gray-700 font-semibold">No wastage records</p>
              <p className="text-sm text-gray-500 mt-1">Record discarded units to start analysing loss patterns.</p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="bg-gray-50 border-b border-gray-100 text-xs uppercase tracking-wide text-gray-500">
                    <th className="text-left px-4 py-3 font-semibold">Date</th>
                    <th className="text-left px-4 py-3 font-semibold">Item</th>
                    <th className="text-left px-4 py-3 font-semibold">Reason</th>
                    <th className="text-left px-4 py-3 font-semibold">Qty</th>
                    <th className="text-right px-4 py-3 font-semibold">Cost</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {records.map((r) => (
                    <tr key={r.wastageId || r.id} className="hover:bg-gray-50/60">
                      <td className="px-4 py-3 text-gray-600">{formatDate(r.wastageDate)}</td>
                      <td className="px-4 py-3 font-mono text-xs">
                        {r.bloodUnitBarcode || (r.bloodUnitId ? `Unit #${r.bloodUnitId}` : `Component #${r.componentId}`)}
                      </td>
                      <td className="px-4 py-3">
                        <span className={`text-[11px] font-semibold px-2 py-0.5 rounded-full ${REASON_TONE[r.wastageReason] || 'bg-gray-100 text-gray-700'}`}>
                          {String(r.wastageReason || '').replace(/_/g, ' ')}
                        </span>
                      </td>
                      <td className="px-4 py-3 text-gray-600">{r.quantityMl} ml</td>
                      <td className="px-4 py-3 text-right text-gray-700">
                        {r.costValue ? `₹ ${Number(r.costValue).toLocaleString('en-IN')}` : '—'}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card>
      </div>

      {/* Record wastage modal */}
      {showForm && (
        <div className="fixed inset-0 bg-black/40 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-xl max-h-[90vh] overflow-y-auto">
            <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100">
              <h3 className="font-bold text-gray-900">Record Wastage</h3>
              <button onClick={() => setShowForm(false)} className="p-1 text-gray-400 hover:text-gray-600 rounded-lg">
                <X className="w-5 h-5" />
              </button>
            </div>
            <form onSubmit={handleSubmit} className="p-6 space-y-4">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <Input label="Blood Unit ID" type="number" value={form.bloodUnitId} onChange={e => setForm(f => ({ ...f, bloodUnitId: e.target.value }))} placeholder="Optional if component" />
                <Input label="Component ID" type="number" value={form.componentId} onChange={e => setForm(f => ({ ...f, componentId: e.target.value }))} placeholder="Optional if blood unit" />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Reason</label>
                <select className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white" value={form.wastageReason} onChange={e => setForm(f => ({ ...f, wastageReason: e.target.value }))}>
                  {REASONS.map(r => <option key={r} value={r}>{r.replace(/_/g, ' ')}</option>)}
                </select>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <Input label="Wastage Date" type="date" value={form.wastageDate} onChange={e => setForm(f => ({ ...f, wastageDate: e.target.value }))} />
                <Input label="Quantity (ml)" type="number" value={form.quantityMl} onChange={e => setForm(f => ({ ...f, quantityMl: e.target.value }))} required />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Disposal Method</label>
                <select className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white" value={form.disposalMethod} onChange={e => setForm(f => ({ ...f, disposalMethod: e.target.value }))}>
                  {DISPOSAL_METHODS.map(d => <option key={d} value={d}>{d.replace(/_/g, ' ')}</option>)}
                </select>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <Input label="Disposal Date" type="date" value={form.disposalDate} onChange={e => setForm(f => ({ ...f, disposalDate: e.target.value }))} />
                <Input label="Cost Value (₹, optional)" type="number" step="0.01" value={form.costValue} onChange={e => setForm(f => ({ ...f, costValue: e.target.value }))} />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Notes</label>
                <textarea rows={2} className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white" value={form.notes} onChange={e => setForm(f => ({ ...f, notes: e.target.value }))} />
              </div>
              <div className="flex items-center justify-end gap-3 pt-2">
                <Button type="button" variant="ghost" onClick={() => setShowForm(false)}>Cancel</Button>
                <Button type="submit" variant="primary" disabled={submitting} className="flex items-center gap-2">
                  {submitting ? <Loader2 className="w-4 h-4 animate-spin" /> : <Check className="w-4 h-4" />}
                  {submitting ? 'Saving…' : 'Record'}
                </Button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
