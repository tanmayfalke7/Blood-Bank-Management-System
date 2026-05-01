import React, { useCallback, useEffect, useMemo, useState } from 'react';
import {
  Plus, Loader2, X, Check, ArrowDownRight, ArrowUpRight, Truck,
  PackageCheck, XCircle, Clock, Trash2,
} from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';

const TRANSFER_TYPES = ['OUTGOING', 'INCOMING'];
const TRANSFER_STATUSES = ['PENDING', 'IN_TRANSIT', 'RECEIVED', 'REJECTED'];
const CENTRAL_BANK = 'RedCatalyst Central';

const STATUS_TONE = {
  PENDING:    { tone: 'bg-amber-100 text-amber-700 border-amber-200', Icon: Clock },
  IN_TRANSIT: { tone: 'bg-sky-100 text-sky-700 border-sky-200',       Icon: Truck },
  RECEIVED:   { tone: 'bg-emerald-100 text-emerald-700 border-emerald-200', Icon: PackageCheck },
  REJECTED:   { tone: 'bg-red-100 text-red-700 border-red-200',       Icon: XCircle },
};

const formatDate = (v) => {
  if (!v) return '—';
  const d = new Date(v);
  return Number.isNaN(d.getTime()) ? String(v) : d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
};

const EMPTY_ITEM = { bloodUnitId: '', componentId: '', quantity: 1, notes: '' };
const createEmptyTransferForm = () => ({
  transferType: 'OUTGOING',
  sourceBloodBank: CENTRAL_BANK,
  destinationBloodBank: '',
  transferDate: new Date().toISOString().slice(0, 10),
  transferTime: new Date().toTimeString().slice(0, 5),
  transportConditions: '',
  notes: '',
  transferItems: [{ ...EMPTY_ITEM }],
});

const FILTERS = [
  { key: 'ALL',        label: 'All' },
  { key: 'PENDING',    label: 'Pending' },
  { key: 'IN_TRANSIT', label: 'In Transit' },
  { key: 'RECEIVED',   label: 'Received' },
  { key: 'REJECTED',   label: 'Rejected' },
];

const StatusBadge = ({ status }) => {
  const meta = STATUS_TONE[status] || STATUS_TONE.PENDING;
  const Icon = meta.Icon;
  return (
    <span className={`inline-flex items-center gap-1 text-[11px] font-semibold px-2 py-0.5 rounded-full border ${meta.tone}`}>
      <Icon className="w-3 h-3" /> {String(status).replace(/_/g, ' ')}
    </span>
  );
};

export default function BloodTransfers() {
  const toast = useToast();
  const [transfers, setTransfers] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('ALL');
  const [typeFilter, setTypeFilter] = useState('ALL');
  const [showCreate, setShowCreate] = useState(false);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState(createEmptyTransferForm);
  const [receiveModal, setReceiveModal] = useState(null); // { transfer }
  const [receiveForm, setReceiveForm] = useState({ receivedDate: '', conditionOnReceipt: '', notes: '' });

  const fetchAll = useCallback(() => {
    setLoading(true);
    Promise.allSettled([
      apiClient.get('/api/bloodbank/transfers?page=0&size=50&sortBy=transferId&sortDir=DESC'),
      apiClient.get('/api/bloodbank/transfers/statistics'),
    ]).then(([listRes, statsRes]) => {
      if (listRes.status === 'fulfilled') {
        const payload = listRes.value.data?.data ?? listRes.value.data;
        setTransfers(payload?.content || (Array.isArray(payload) ? payload : []));
      }
      if (statsRes.status === 'fulfilled') {
        setStats(statsRes.value.data?.data ?? statsRes.value.data);
      }
    }).finally(() => setLoading(false));
  }, []);

  useEffect(() => { fetchAll(); }, [fetchAll]);

  const filtered = useMemo(() => {
    return transfers.filter((t) => {
      if (filter !== 'ALL' && t.status !== filter) return false;
      if (typeFilter !== 'ALL' && t.transferType !== typeFilter) return false;
      return true;
    });
  }, [transfers, filter, typeFilter]);

  const openCreate = () => { setForm(createEmptyTransferForm()); setShowCreate(true); };

  const updateDirection = (transferType) => {
    setForm((f) => ({
      ...f,
      transferType,
      sourceBloodBank: transferType === 'OUTGOING' ? CENTRAL_BANK : '',
      destinationBloodBank: transferType === 'INCOMING' ? CENTRAL_BANK : '',
    }));
  };

  const updateItem = (i, key, value) => {
    setForm((f) => ({
      ...f,
      transferItems: f.transferItems.map((it, idx) => {
        if (idx !== i) return it;
        if (key === 'bloodUnitId') return { ...it, bloodUnitId: value, componentId: value ? '' : it.componentId };
        if (key === 'componentId') return { ...it, componentId: value, bloodUnitId: value ? '' : it.bloodUnitId };
        return { ...it, [key]: value };
      }),
    }));
  };
  const addItem = () => setForm((f) => ({ ...f, transferItems: [...f.transferItems, { ...EMPTY_ITEM }] }));
  const removeItem = (i) => setForm((f) => ({
    ...f,
    transferItems: f.transferItems.filter((_, idx) => idx !== i),
  }));

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!form.sourceBloodBank.trim() || !form.destinationBloodBank.trim()) {
      toast.error('Source and destination are required.'); return;
    }
    const items = form.transferItems.filter(it => (it.bloodUnitId || it.componentId) && it.quantity);
    if (items.length === 0) { toast.error('Add at least one unit or component.'); return; }
    if (items.some(it => it.bloodUnitId && it.componentId)) {
      toast.error('Each transfer item can reference either a blood unit or a component, not both.');
      return;
    }

    setSaving(true);
    try {
      await apiClient.post('/api/bloodbank/transfers', {
        ...form,
        transferItems: items.map(it => ({
          bloodUnitId: it.bloodUnitId ? Number(it.bloodUnitId) : null,
          componentId: it.componentId ? Number(it.componentId) : null,
          quantity: Number(it.quantity),
          notes: it.notes || null,
        })),
      });
      toast.success('Transfer created.');
      setShowCreate(false);
      fetchAll();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not create transfer.');
    } finally {
      setSaving(false);
    }
  };

  const changeStatus = async (t, status) => {
    try {
      await apiClient.put(`/api/bloodbank/transfers/${t.transferId}/status`, { status });
      toast.success(`Transfer marked ${status.replace(/_/g, ' ')}.`);
      fetchAll();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not update status.');
    }
  };

  const openReceive = (t) => {
    setReceiveForm({ receivedDate: new Date().toISOString().slice(0, 10), conditionOnReceipt: '', notes: '' });
    setReceiveModal({ transfer: t });
  };

  const handleReceive = async (e) => {
    e.preventDefault();
    try {
      const itemConditions = (receiveModal.transfer.transferItems || []).map(item => ({
        transferItemId: item.transferItemId,
        conditionOnReceipt: receiveForm.conditionOnReceipt || 'Received in acceptable condition',
        notes: receiveForm.notes || null,
      }));
      await apiClient.post(`/api/bloodbank/transfers/${receiveModal.transfer.transferId}/receive`, {
        receivedDate: receiveForm.receivedDate,
        itemConditions,
        notes: receiveForm.notes || null,
      });
      toast.success('Transfer received.');
      setReceiveModal(null);
      fetchAll();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not record receipt.');
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold text-gray-900">Blood Transfers</h1>
          <p className="text-sm text-gray-500 mt-1">Move blood units and components between banks. Track every leg.</p>
        </div>
        <Button variant="primary" onClick={openCreate} className="flex items-center gap-2">
          <Plus className="w-4 h-4" /> New Transfer
        </Button>
      </div>

      {/* Stats */}
      {stats && (
        <div className="grid grid-cols-2 md:grid-cols-5 gap-3">
          <Stat label="Total"      value={stats.totalTransfers ?? 0} tone="bg-highlight text-primary" />
          <Stat label="Pending"    value={stats.pending ?? 0}        tone="bg-amber-100 text-amber-700" />
          <Stat label="In Transit" value={stats.inTransit ?? 0}      tone="bg-sky-100 text-sky-700" />
          <Stat label="Received"   value={stats.received ?? 0}       tone="bg-emerald-100 text-emerald-700" />
          <Stat label="Rejected"   value={stats.rejected ?? 0}       tone="bg-red-100 text-red-700" />
        </div>
      )}

      {/* Filters */}
      <div className="space-y-2">
        <div className="flex flex-wrap gap-2">
          {FILTERS.map((f) => (
            <button
              key={f.key}
              onClick={() => setFilter(f.key)}
              className={`px-3 py-1.5 rounded-full text-xs font-semibold border transition-colors ${
                filter === f.key ? 'bg-primary text-white border-primary' : 'bg-white text-gray-600 border-gray-200 hover:border-primary/40'
              }`}
            >
              {f.label}
            </button>
          ))}
        </div>
        <div className="flex flex-wrap gap-2">
          <button
            onClick={() => setTypeFilter('ALL')}
            className={`px-3 py-1 rounded-md text-xs border ${typeFilter === 'ALL' ? 'bg-gray-800 text-white border-gray-800' : 'bg-white text-gray-600 border-gray-200'}`}
          >
            All types
          </button>
          <button
            onClick={() => setTypeFilter('OUTGOING')}
            className={`px-3 py-1 rounded-md text-xs border flex items-center gap-1 ${typeFilter === 'OUTGOING' ? 'bg-gray-800 text-white border-gray-800' : 'bg-white text-gray-600 border-gray-200'}`}
          >
            <ArrowUpRight className="w-3 h-3" /> Outgoing
          </button>
          <button
            onClick={() => setTypeFilter('INCOMING')}
            className={`px-3 py-1 rounded-md text-xs border flex items-center gap-1 ${typeFilter === 'INCOMING' ? 'bg-gray-800 text-white border-gray-800' : 'bg-white text-gray-600 border-gray-200'}`}
          >
            <ArrowDownRight className="w-3 h-3" /> Incoming
          </button>
        </div>
      </div>

      {/* List */}
      {loading ? (
        <div className="py-20 flex items-center justify-center">
          <Loader2 className="h-10 w-10 text-primary animate-spin" />
        </div>
      ) : filtered.length === 0 ? (
        <Card>
          <CardContent className="py-16 text-center">
            <Truck className="mx-auto h-10 w-10 text-gray-300 mb-3" />
            <p className="text-gray-700 font-semibold">No transfers</p>
            <p className="text-sm text-gray-500 mt-1">
              {filter === 'ALL' && typeFilter === 'ALL' ? 'Create a transfer to move stock between banks.' : 'Nothing matches this filter.'}
            </p>
          </CardContent>
        </Card>
      ) : (
        <div className="grid grid-cols-1 xl:grid-cols-2 gap-4">
          {filtered.map((t) => {
            const isIncoming = t.transferType === 'INCOMING';
            return (
              <Card key={t.transferId}>
                <CardHeader className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${isIncoming ? 'bg-sky-100 text-sky-700' : 'bg-highlight text-primary'}`}>
                      {isIncoming ? <ArrowDownRight className="w-5 h-5" /> : <ArrowUpRight className="w-5 h-5" />}
                    </div>
                    <div>
                      <p className="font-bold text-gray-900 leading-none">
                        {t.sourceBloodBank} → {t.destinationBloodBank}
                      </p>
                      <p className="text-xs text-gray-500 mt-0.5">
                        {t.transferType} · #{t.transferId} · {formatDate(t.transferDate)}
                      </p>
                    </div>
                  </div>
                  <StatusBadge status={t.status} />
                </CardHeader>
                <CardContent className="text-sm space-y-2">
                  {t.transportConditions && <Row label="Conditions" value={t.transportConditions} />}
                  {t.notes && <Row label="Notes" value={t.notes} />}
                  {Array.isArray(t.transferItems) && t.transferItems.length > 0 && (
                    <div>
                      <p className="text-xs font-semibold text-gray-500 uppercase tracking-wide mt-3 mb-1">Items</p>
                      <ul className="space-y-1 text-xs">
                        {t.transferItems.slice(0, 5).map((it, i) => (
                          <li key={i} className="flex items-center justify-between border border-gray-100 rounded px-2 py-1">
                            <span className="font-mono text-gray-700">
                              {it.bloodUnitBarcode || it.componentCode || `#${it.bloodUnitId || it.componentId}`}
                            </span>
                            <span className="text-gray-500">Qty {it.quantity}</span>
                          </li>
                        ))}
                        {t.transferItems.length > 5 && (
                          <li className="text-xs text-gray-500">+{t.transferItems.length - 5} more</li>
                        )}
                      </ul>
                    </div>
                  )}

                  {/* Action buttons based on status */}
                  <div className="flex flex-wrap items-center gap-2 pt-3 border-t border-gray-100 mt-3">
                    {t.status === 'PENDING' && (
                      <>
                        <Button variant="outline" size="sm" onClick={() => changeStatus(t, 'IN_TRANSIT')}>Mark In Transit</Button>
                        <Button variant="ghost" size="sm" onClick={() => changeStatus(t, 'REJECTED')} className="text-red-600 hover:bg-red-50">Reject</Button>
                      </>
                    )}
                    {t.status === 'IN_TRANSIT' && isIncoming && (
                      <Button variant="primary" size="sm" onClick={() => openReceive(t)} className="flex items-center gap-1">
                        <PackageCheck className="w-4 h-4" /> Receive
                      </Button>
                    )}
                    {t.status === 'IN_TRANSIT' && !isIncoming && (
                      <span className="text-xs text-gray-500">Awaiting destination to confirm receipt.</span>
                    )}
                    {t.status === 'RECEIVED' && t.receivedDate && (
                      <span className="text-xs text-gray-500">Received {formatDate(t.receivedDate)}{t.receivedByName ? ` by ${t.receivedByName}` : ''}.</span>
                    )}
                  </div>
                </CardContent>
              </Card>
            );
          })}
        </div>
      )}

      {/* Create transfer modal */}
      {showCreate && (
        <div className="fixed inset-0 bg-black/40 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-2xl max-h-[90vh] overflow-y-auto">
            <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100">
              <h3 className="font-bold text-gray-900">New Transfer</h3>
              <button onClick={() => setShowCreate(false)} className="p-1 text-gray-400 hover:text-gray-600 rounded-lg">
                <X className="w-5 h-5" />
              </button>
            </div>
            <form onSubmit={handleCreate} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Direction</label>
                <select className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white" value={form.transferType} onChange={e => updateDirection(e.target.value)}>
                  {TRANSFER_TYPES.map(t => <option key={t} value={t}>{t}</option>)}
                </select>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <Input
                  label="Source Bank"
                  value={form.sourceBloodBank}
                  onChange={e => setForm(f => ({ ...f, sourceBloodBank: e.target.value }))}
                  placeholder={form.transferType === 'OUTGOING' ? CENTRAL_BANK : 'External blood bank'}
                  disabled={form.transferType === 'OUTGOING'}
                  required
                />
                <Input
                  label="Destination Bank"
                  value={form.destinationBloodBank}
                  onChange={e => setForm(f => ({ ...f, destinationBloodBank: e.target.value }))}
                  placeholder={form.transferType === 'INCOMING' ? CENTRAL_BANK : 'External blood bank'}
                  disabled={form.transferType === 'INCOMING'}
                  required
                />
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <Input label="Transfer Date" type="date" value={form.transferDate} onChange={e => setForm(f => ({ ...f, transferDate: e.target.value }))} />
                <Input label="Transfer Time" type="time" value={form.transferTime} onChange={e => setForm(f => ({ ...f, transferTime: e.target.value }))} />
              </div>
              <Input label="Transport Conditions" value={form.transportConditions} onChange={e => setForm(f => ({ ...f, transportConditions: e.target.value }))} placeholder="e.g. 2-6 °C cold box" />

              {/* Items */}
              <div>
                <div className="flex items-center justify-between mb-2">
                  <label className="block text-sm font-medium text-gray-700">Items</label>
                  <button type="button" onClick={addItem} className="text-xs text-primary font-medium hover:underline flex items-center gap-1">
                    <Plus className="w-3.5 h-3.5" /> Add item
                  </button>
                </div>
                <div className="space-y-2">
                  {form.transferItems.map((it, i) => (
                    <div key={i} className="grid grid-cols-12 gap-2 items-end border border-gray-100 rounded-lg p-2">
                      <Input className="col-span-4" label={i === 0 ? 'Blood Unit ID' : undefined} type="number" placeholder="Unit #" value={it.bloodUnitId} onChange={e => updateItem(i, 'bloodUnitId', e.target.value)} disabled={Boolean(it.componentId)} />
                      <Input className="col-span-4" label={i === 0 ? 'Component ID' : undefined} type="number" placeholder="Component #" value={it.componentId} onChange={e => updateItem(i, 'componentId', e.target.value)} disabled={Boolean(it.bloodUnitId)} />
                      <Input className="col-span-3" label={i === 0 ? 'Qty' : undefined} type="number" min={1} value={it.quantity} onChange={e => updateItem(i, 'quantity', e.target.value)} />
                      <button type="button" onClick={() => removeItem(i)} className="col-span-1 p-2 text-gray-400 hover:text-red-600 rounded-lg">
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  ))}
                </div>
                <p className="mt-1 text-xs text-gray-500">Provide either a Blood Unit ID or a Component ID per item (not both).</p>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Notes</label>
                <textarea rows={2} className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white" value={form.notes} onChange={e => setForm(f => ({ ...f, notes: e.target.value }))} />
              </div>

              <div className="flex items-center justify-end gap-3 pt-2">
                <Button type="button" variant="ghost" onClick={() => setShowCreate(false)}>Cancel</Button>
                <Button type="submit" variant="primary" disabled={saving} className="flex items-center gap-2">
                  {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Check className="w-4 h-4" />}
                  {saving ? 'Creating…' : 'Create Transfer'}
                </Button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Receive modal */}
      {receiveModal && (
        <div className="fixed inset-0 bg-black/40 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-md">
            <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100">
              <h3 className="font-bold text-gray-900">Receive Transfer #{receiveModal.transfer.transferId}</h3>
              <button onClick={() => setReceiveModal(null)} className="p-1 text-gray-400 hover:text-gray-600 rounded-lg">
                <X className="w-5 h-5" />
              </button>
            </div>
            <form onSubmit={handleReceive} className="p-6 space-y-4">
              <Input label="Received Date" type="date" value={receiveForm.receivedDate} onChange={e => setReceiveForm(f => ({ ...f, receivedDate: e.target.value }))} required />
              <Input label="Item Conditions" value={receiveForm.conditionOnReceipt} onChange={e => setReceiveForm(f => ({ ...f, conditionOnReceipt: e.target.value }))} placeholder="e.g. Seal intact, temperature normal" />
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Notes</label>
                <textarea rows={2} className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white" value={receiveForm.notes} onChange={e => setReceiveForm(f => ({ ...f, notes: e.target.value }))} />
              </div>
              <div className="flex items-center justify-end gap-3 pt-2">
                <Button type="button" variant="ghost" onClick={() => setReceiveModal(null)}>Cancel</Button>
                <Button type="submit" variant="primary" className="flex items-center gap-2">
                  <PackageCheck className="w-4 h-4" /> Mark Received
                </Button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

const Stat = ({ label, value, tone }) => (
  <Card>
    <CardContent>
      <p className={`text-[11px] font-semibold uppercase tracking-wide mb-1 ${tone?.includes('text-') ? tone.split(' ').filter(c => c.startsWith('text-')).join(' ') : 'text-gray-500'}`}>
        {label}
      </p>
      <p className="text-2xl font-bold text-gray-900">{value}</p>
    </CardContent>
  </Card>
);

const Row = ({ label, value }) => (
  <div className="flex items-start justify-between gap-3">
    <span className="text-gray-500 text-xs uppercase tracking-wide">{label}</span>
    <span className="text-gray-800 text-right">{value}</span>
  </div>
);
