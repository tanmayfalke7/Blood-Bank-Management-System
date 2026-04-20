import React, { useCallback, useEffect, useState } from 'react';
import {
  Plus, Loader2, X, Check, Pencil, Trash2, Refrigerator, Snowflake,
  Thermometer, AlertTriangle, Wrench, PowerOff, Zap,
} from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';
import { getUserRole } from '../../utils/auth';

const LOCATION_TYPES = ['REFRIGERATOR', 'FREEZER', 'ROOM_TEMP', 'PLATELET_INCUBATOR'];
const EQUIPMENT_STATUSES = ['OPERATIONAL', 'MAINTENANCE', 'FAULTY'];

const TYPE_ICONS = {
  REFRIGERATOR: Refrigerator,
  FREEZER: Snowflake,
  ROOM_TEMP: Thermometer,
  PLATELET_INCUBATOR: Zap,
};

const STATUS_TONE = {
  OPERATIONAL: 'bg-emerald-100 text-emerald-700 border-emerald-200',
  MAINTENANCE: 'bg-amber-100 text-amber-700 border-amber-200',
  FAULTY:      'bg-red-100 text-red-700 border-red-200',
};
const STATUS_ICONS = { OPERATIONAL: Check, MAINTENANCE: Wrench, FAULTY: AlertTriangle };

const occupancyTone = (pct) => {
  if (pct >= 90) return { bar: 'bg-red-500', label: 'bg-red-100 text-red-700 border-red-200' };
  if (pct >= 70) return { bar: 'bg-amber-500', label: 'bg-amber-100 text-amber-700 border-amber-200' };
  return { bar: 'bg-emerald-500', label: 'bg-emerald-100 text-emerald-700 border-emerald-200' };
};

const EMPTY_FORM = {
  locationCode: '',
  locationName: '',
  locationType: 'REFRIGERATOR',
  temperatureMin: 2,
  temperatureMax: 6,
  capacityUnits: 100,
  notes: '',
};

const StatTile = ({ icon: Icon, label, value, tone = 'bg-highlight text-primary' }) => (
  <Card>
    <CardContent>
      <div className="flex items-center gap-3">
        <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${tone}`}>
          <Icon className="w-5 h-5" />
        </div>
        <div>
          <p className="text-xs font-semibold uppercase tracking-wide text-gray-500">{label}</p>
          <p className="text-2xl font-bold text-gray-900">{value}</p>
        </div>
      </div>
    </CardContent>
  </Card>
);

export default function StorageLocations() {
  const toast = useToast();
  const role = getUserRole();
  const canEdit = role === 'ADMIN' || role === 'BLOOD_BANK';
  const canDelete = role === 'ADMIN';

  const [locations, setLocations] = useState([]);
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(null); // null | 'create' | {editId, ...form}
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);

  const fetchAll = useCallback(() => {
    setLoading(true);
    Promise.allSettled([
      apiClient.get('/api/bloodbank/storage?page=0&size=50&sortBy=locationCode'),
      apiClient.get('/api/bloodbank/storage/dashboard'),
    ]).then(([listRes, dashRes]) => {
      if (listRes.status === 'fulfilled') {
        const payload = listRes.value.data?.data ?? listRes.value.data;
        setLocations(payload?.content || (Array.isArray(payload) ? payload : []));
      }
      if (dashRes.status === 'fulfilled') {
        setDashboard(dashRes.value.data?.data ?? dashRes.value.data);
      }
    }).finally(() => setLoading(false));
  }, []);

  useEffect(() => { fetchAll(); }, [fetchAll]);

  const openCreate = () => { setForm(EMPTY_FORM); setModal('create'); };
  const openEdit = (loc) => {
    setForm({
      locationCode: loc.locationCode || '',
      locationName: loc.locationName || '',
      locationType: loc.locationType || 'REFRIGERATOR',
      temperatureMin: loc.temperatureMin ?? 2,
      temperatureMax: loc.temperatureMax ?? 6,
      capacityUnits: loc.capacityUnits ?? 100,
      notes: loc.notes || '',
    });
    setModal({ editId: loc.storageLocationId });
  };

  const handleSave = async (e) => {
    e.preventDefault();
    if (!form.locationCode.trim() || !form.locationName.trim()) {
      toast.error('Code and name are required.');
      return;
    }
    setSaving(true);
    try {
      const payload = {
        ...form,
        temperatureMin: Number(form.temperatureMin),
        temperatureMax: Number(form.temperatureMax),
        capacityUnits: Number(form.capacityUnits),
      };
      if (modal === 'create') {
        await apiClient.post('/api/bloodbank/storage', payload);
        toast.success('Storage location created.');
      } else {
        await apiClient.put(`/api/bloodbank/storage/${modal.editId}`, payload);
        toast.success('Storage location updated.');
      }
      setModal(null);
      fetchAll();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not save location.');
    } finally {
      setSaving(false);
    }
  };

  const handleStatusChange = async (loc, newStatus) => {
    try {
      await apiClient.put(`/api/bloodbank/storage/${loc.storageLocationId}/status?status=${newStatus}`);
      toast.success(`Marked ${loc.locationCode} as ${newStatus}.`);
      fetchAll();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not update status.');
    }
  };

  const handleDelete = async (loc) => {
    if (!window.confirm(`Delete storage location ${loc.locationCode}? This cannot be undone.`)) return;
    try {
      await apiClient.delete(`/api/bloodbank/storage/${loc.storageLocationId}`);
      toast.success('Location deleted.');
      fetchAll();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not delete location.');
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold text-gray-900">Storage Locations</h1>
          <p className="text-sm text-gray-500 mt-1">
            Fridges, freezers, and incubators where blood is stored.
          </p>
        </div>
        {canEdit && (
          <Button variant="primary" onClick={openCreate} className="flex items-center gap-2">
            <Plus className="w-4 h-4" /> Add Location
          </Button>
        )}
      </div>

      {/* Dashboard summary */}
      {dashboard && (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          <StatTile icon={Refrigerator} label="Locations" value={dashboard.totalStorageLocations ?? locations.length} />
          <StatTile icon={Check} label="Operational" value={dashboard.operationalLocations ?? '—'} tone="bg-emerald-100 text-emerald-700" />
          <StatTile icon={Wrench} label="Maintenance" value={dashboard.maintenanceLocations ?? 0} tone="bg-amber-100 text-amber-700" />
          <StatTile icon={AlertTriangle} label="Faulty" value={dashboard.faultyLocations ?? 0} tone="bg-red-100 text-red-700" />
        </div>
      )}

      {dashboard?.overallOccupancyPercentage != null && (
        <Card>
          <CardContent>
            <div className="flex items-center justify-between text-sm mb-2">
              <span className="font-semibold text-gray-800">Overall Occupancy</span>
              <span className="text-gray-600">
                {dashboard.totalOccupied ?? 0} / {dashboard.totalCapacity ?? 0} units · {Math.round(Number(dashboard.overallOccupancyPercentage))}%
              </span>
            </div>
            <div className="h-2 bg-gray-100 rounded-full overflow-hidden">
              <div
                className={occupancyTone(Number(dashboard.overallOccupancyPercentage)).bar + ' h-full'}
                style={{ width: `${Math.min(100, Number(dashboard.overallOccupancyPercentage))}%` }}
              />
            </div>
          </CardContent>
        </Card>
      )}

      {/* Location cards */}
      {loading ? (
        <div className="py-20 flex items-center justify-center">
          <Loader2 className="h-10 w-10 text-primary animate-spin" />
        </div>
      ) : locations.length === 0 ? (
        <Card>
          <CardContent className="py-16 text-center">
            <Refrigerator className="mx-auto h-10 w-10 text-gray-300 mb-3" />
            <p className="text-gray-700 font-semibold">No storage locations</p>
            <p className="text-sm text-gray-500 mt-1">
              {canEdit ? 'Add your first location to start tracking.' : 'Ask an administrator to configure locations.'}
            </p>
          </CardContent>
        </Card>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
          {locations.map((loc) => {
            const TypeIcon = TYPE_ICONS[loc.locationType] || Refrigerator;
            const StatusIcon = STATUS_ICONS[loc.equipmentStatus] || PowerOff;
            const pct = Number(loc.occupancyPercentage ?? 0);
            const tone = occupancyTone(pct);
            return (
              <Card key={loc.storageLocationId}>
                <CardContent>
                  <div className="flex items-start justify-between gap-3">
                    <div className="min-w-0">
                      <p className="font-mono text-xs text-gray-500">{loc.locationCode}</p>
                      <h3 className="font-bold text-gray-900 mt-0.5 truncate">{loc.locationName}</h3>
                      <p className="text-xs text-gray-500 mt-0.5">{loc.locationType?.replace(/_/g, ' ')}</p>
                    </div>
                    <div className="w-10 h-10 rounded-lg bg-highlight text-primary flex items-center justify-center shrink-0">
                      <TypeIcon className="w-5 h-5" />
                    </div>
                  </div>

                  <div className="mt-4 text-sm space-y-1.5">
                    <Row label="Range" value={`${loc.temperatureMin ?? '—'} to ${loc.temperatureMax ?? '—'} °C`} />
                    <Row label="Capacity" value={`${loc.currentOccupancy ?? 0} / ${loc.capacityUnits ?? 0}`} />
                    <Row
                      label="Status"
                      value={
                        <span className={`inline-flex items-center gap-1 text-[11px] font-semibold px-2 py-0.5 rounded-full border ${STATUS_TONE[loc.equipmentStatus] || STATUS_TONE.OPERATIONAL}`}>
                          <StatusIcon className="w-3 h-3" /> {loc.equipmentStatus || '—'}
                        </span>
                      }
                    />
                  </div>

                  <div className="mt-3">
                    <div className="flex items-center justify-between text-xs mb-1">
                      <span className="text-gray-500">Occupancy</span>
                      <span className={`px-2 py-0.5 rounded-full border font-semibold ${tone.label}`}>{pct}%</span>
                    </div>
                    <div className="h-1.5 bg-gray-100 rounded-full overflow-hidden">
                      <div className={`${tone.bar} h-full`} style={{ width: `${Math.min(100, pct)}%` }} />
                    </div>
                  </div>

                  {(canEdit || canDelete) && (
                    <div className="mt-4 flex items-center gap-2 flex-wrap">
                      {canEdit && (
                        <button onClick={() => openEdit(loc)} className="text-xs flex items-center gap-1 px-3 py-1.5 rounded-lg border border-gray-200 hover:border-primary/40 text-gray-600 hover:text-primary transition-colors">
                          <Pencil className="w-3.5 h-3.5" /> Edit
                        </button>
                      )}
                      {canEdit && (
                        <select
                          value={loc.equipmentStatus || ''}
                          onChange={(e) => handleStatusChange(loc, e.target.value)}
                          className="text-xs px-2 py-1.5 rounded-lg border border-gray-200 bg-white text-gray-700"
                        >
                          {EQUIPMENT_STATUSES.map((s) => <option key={s} value={s}>{s}</option>)}
                        </select>
                      )}
                      {canDelete && (
                        <button onClick={() => handleDelete(loc)} className="text-xs flex items-center gap-1 px-3 py-1.5 rounded-lg border border-red-200 text-red-600 hover:bg-red-50 transition-colors ml-auto">
                          <Trash2 className="w-3.5 h-3.5" /> Delete
                        </button>
                      )}
                    </div>
                  )}
                </CardContent>
              </Card>
            );
          })}
        </div>
      )}

      {/* Create/Edit modal */}
      {modal && (
        <div className="fixed inset-0 bg-black/40 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-lg max-h-[90vh] overflow-y-auto">
            <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100">
              <h3 className="font-bold text-gray-900">
                {modal === 'create' ? 'Add Storage Location' : 'Edit Storage Location'}
              </h3>
              <button onClick={() => setModal(null)} className="p-1 text-gray-400 hover:text-gray-600 rounded-lg">
                <X className="w-5 h-5" />
              </button>
            </div>
            <form onSubmit={handleSave} className="p-6 space-y-4">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <Input label="Location Code" value={form.locationCode} onChange={e => setForm(f => ({ ...f, locationCode: e.target.value }))} placeholder="FR-001" required />
                <Input label="Name" value={form.locationName} onChange={e => setForm(f => ({ ...f, locationName: e.target.value }))} placeholder="Main Fridge 1" required />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Type</label>
                <select className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white" value={form.locationType} onChange={e => setForm(f => ({ ...f, locationType: e.target.value }))}>
                  {LOCATION_TYPES.map(t => <option key={t} value={t}>{t.replace(/_/g, ' ')}</option>)}
                </select>
              </div>
              <div className="grid grid-cols-3 gap-4">
                <Input label="Min °C" type="number" step="0.1" value={form.temperatureMin} onChange={e => setForm(f => ({ ...f, temperatureMin: e.target.value }))} />
                <Input label="Max °C" type="number" step="0.1" value={form.temperatureMax} onChange={e => setForm(f => ({ ...f, temperatureMax: e.target.value }))} />
                <Input label="Capacity" type="number" value={form.capacityUnits} onChange={e => setForm(f => ({ ...f, capacityUnits: e.target.value }))} />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Notes</label>
                <textarea rows={2} className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white" value={form.notes} onChange={e => setForm(f => ({ ...f, notes: e.target.value }))} />
              </div>
              <div className="flex items-center justify-end gap-3 pt-2">
                <Button type="button" variant="ghost" onClick={() => setModal(null)}>Cancel</Button>
                <Button type="submit" variant="primary" disabled={saving} className="flex items-center gap-2">
                  {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Check className="w-4 h-4" />}
                  {saving ? 'Saving…' : modal === 'create' ? 'Create' : 'Update'}
                </Button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

const Row = ({ label, value }) => (
  <div className="flex items-start justify-between gap-3">
    <span className="text-gray-500">{label}</span>
    <span className="text-gray-800 font-medium text-right">{value}</span>
  </div>
);
