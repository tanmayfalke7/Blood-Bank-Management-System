import React, { useCallback, useEffect, useState } from 'react';
import { Thermometer, Plus, Loader2, X, Check, AlertTriangle, Refrigerator } from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';

const formatDateTime = (v) => {
  if (!v) return '—';
  const d = new Date(v);
  if (Number.isNaN(d.getTime())) return String(v);
  return d.toLocaleString(undefined, { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' });
};

const statusToneFor = (pct) => {
  if (pct >= 90) return 'bg-red-100 text-red-700 border-red-200';
  if (pct >= 70) return 'bg-amber-100 text-amber-700 border-amber-200';
  return 'bg-emerald-100 text-emerald-700 border-emerald-200';
};

export default function TemperatureMonitoring() {
  const toast = useToast();
  const [locations, setLocations] = useState([]);
  const [recent, setRecent] = useState([]);
  const [deviationsToday, setDeviationsToday] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showLog, setShowLog] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [form, setForm] = useState({ storageLocationId: '', recordedTemperature: '', notes: '' });

  const fetchAll = useCallback(() => {
    setLoading(true);
    Promise.allSettled([
      apiClient.get('/api/bloodbank/storage?page=0&size=20&sortBy=locationCode'),
      apiClient.get('/api/bloodbank/storage/temperature/recent?limit=20'),
      apiClient.get('/api/bloodbank/storage/temperature/deviations/today'),
    ]).then(([locRes, recentRes, devRes]) => {
      if (locRes.status === 'fulfilled') {
        const payload = locRes.value.data?.data ?? locRes.value.data;
        setLocations(payload?.content || (Array.isArray(payload) ? payload : []));
      }
      if (recentRes.status === 'fulfilled') {
        const payload = recentRes.value.data?.data ?? recentRes.value.data;
        setRecent(Array.isArray(payload) ? payload : []);
      }
      if (devRes.status === 'fulfilled') {
        const payload = devRes.value.data?.data ?? devRes.value.data;
        setDeviationsToday(Array.isArray(payload) ? payload : []);
      }
    }).finally(() => setLoading(false));
  }, []);

  useEffect(() => { fetchAll(); }, [fetchAll]);

  const openLog = (locationId = '') => {
    setForm({ storageLocationId: String(locationId || ''), recordedTemperature: '', notes: '' });
    setShowLog(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.storageLocationId) { toast.error('Select a storage location.'); return; }
    if (form.recordedTemperature === '' || Number.isNaN(Number(form.recordedTemperature))) {
      toast.error('Enter a valid temperature.');
      return;
    }

    setSubmitting(true);
    try {
      await apiClient.post(`/api/bloodbank/storage/${form.storageLocationId}/temperature`, {
        storageLocationId: Number(form.storageLocationId),
        recordedTemperature: Number(form.recordedTemperature),
        notes: form.notes || null,
      });
      toast.success('Temperature logged.');
      setShowLog(false);
      fetchAll();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not record temperature.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold text-gray-900">Temperature Monitoring</h1>
          <p className="text-sm text-gray-500 mt-1">Track cold-chain readings and respond to deviations fast.</p>
        </div>
        <Button variant="primary" onClick={() => openLog()} className="flex items-center gap-2">
          <Plus className="w-4 h-4" /> Log Temperature
        </Button>
      </div>

      {/* Deviation banner */}
      {deviationsToday.length > 0 && (
        <div className="bg-red-50 border border-red-200 rounded-xl p-4 flex items-start gap-3">
          <AlertTriangle className="h-5 w-5 text-red-600 flex-shrink-0 mt-0.5" />
          <div>
            <p className="font-bold text-red-800">
              {deviationsToday.length} temperature deviation{deviationsToday.length === 1 ? '' : 's'} today
            </p>
            <p className="text-sm text-red-700 mt-0.5">
              Review the readings below and inspect affected storage units immediately.
            </p>
          </div>
        </div>
      )}

      {/* Storage locations grid */}
      {loading ? (
        <div className="py-20 flex items-center justify-center">
          <Loader2 className="h-10 w-10 text-primary animate-spin" />
        </div>
      ) : locations.length === 0 ? (
        <Card>
          <CardContent className="py-16 text-center">
            <Refrigerator className="mx-auto h-10 w-10 text-gray-300 mb-3" />
            <p className="text-gray-700 font-semibold">No storage locations configured</p>
            <p className="text-sm text-gray-500 mt-1">Ask an administrator to add fridges and freezers.</p>
          </CardContent>
        </Card>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
          {locations.map((loc) => {
            const pct = Number(loc.occupancyPercentage ?? 0);
            return (
              <Card key={loc.storageLocationId}>
                <CardContent>
                  <div className="flex items-start justify-between gap-3">
                    <div className="min-w-0">
                      <p className="font-mono text-xs text-gray-500">{loc.locationCode}</p>
                      <h3 className="font-bold text-gray-900 mt-0.5 truncate">{loc.locationName}</h3>
                      <p className="text-xs text-gray-500 mt-0.5">{loc.locationType}</p>
                    </div>
                    <div className="w-10 h-10 rounded-lg bg-sky-100 text-sky-700 flex items-center justify-center shrink-0">
                      <Thermometer className="w-5 h-5" />
                    </div>
                  </div>
                  <div className="mt-4 text-sm space-y-1.5">
                    <Row label="Set range" value={`${loc.temperatureMin ?? '—'} to ${loc.temperatureMax ?? '—'} °C`} />
                    <Row label="Capacity" value={`${loc.currentOccupancy ?? 0} / ${loc.capacityUnits ?? 0}`} />
                    <Row label="Status" value={loc.equipmentStatus || '—'} />
                  </div>
                  <div className="mt-3">
                    <div className="flex items-center justify-between text-xs">
                      <span className="text-gray-500">Occupancy</span>
                      <span className={`px-2 py-0.5 rounded-full border font-semibold ${statusToneFor(pct)}`}>
                        {pct}%
                      </span>
                    </div>
                    <div className="mt-1 h-1.5 bg-gray-100 rounded-full overflow-hidden">
                      <div className={`h-full ${pct >= 90 ? 'bg-red-500' : pct >= 70 ? 'bg-amber-500' : 'bg-emerald-500'}`} style={{ width: `${Math.min(100, pct)}%` }} />
                    </div>
                  </div>
                  <Button
                    variant="outline"
                    size="sm"
                    fullWidth
                    onClick={() => openLog(loc.storageLocationId)}
                    className="mt-4 flex items-center justify-center gap-2"
                  >
                    <Thermometer className="w-4 h-4" /> Log Reading
                  </Button>
                </CardContent>
              </Card>
            );
          })}
        </div>
      )}

      {/* Recent readings */}
      <Card>
        <CardHeader>
          <h2 className="font-bold text-gray-800">Recent Readings</h2>
        </CardHeader>
        {recent.length === 0 ? (
          <div className="py-12 text-center text-sm text-gray-500">No readings yet.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="bg-gray-50 border-b border-gray-100 text-xs uppercase tracking-wide text-gray-500">
                  <th className="text-left px-4 py-3 font-semibold">When</th>
                  <th className="text-left px-4 py-3 font-semibold">Location</th>
                  <th className="text-left px-4 py-3 font-semibold">Reading</th>
                  <th className="text-left px-4 py-3 font-semibold">Recorded by</th>
                  <th className="text-left px-4 py-3 font-semibold">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {recent.map((r) => (
                  <tr key={r.tempLogId} className={r.isDeviation ? 'bg-red-50/40' : 'hover:bg-gray-50/60'}>
                    <td className="px-4 py-3 text-gray-600">{formatDateTime(r.recordedAt)}</td>
                    <td className="px-4 py-3">
                      <p className="font-mono text-xs text-gray-800">{r.locationCode}</p>
                      <p className="text-xs text-gray-500">{r.locationName}</p>
                    </td>
                    <td className="px-4 py-3 font-semibold">{r.recordedTemperature}°C</td>
                    <td className="px-4 py-3 text-gray-600">{r.recordedByUsername || r.recordedBy || '—'}</td>
                    <td className="px-4 py-3">
                      {r.isDeviation ? (
                        <span className="inline-flex items-center gap-1 text-[11px] font-semibold px-2 py-0.5 rounded-full border bg-red-100 text-red-700 border-red-200">
                          <AlertTriangle className="w-3 h-3" /> {r.deviationType || 'Deviation'}
                        </span>
                      ) : (
                        <span className="text-[11px] font-semibold px-2 py-0.5 rounded-full border bg-emerald-100 text-emerald-700 border-emerald-200">
                          Normal
                        </span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      {/* Log modal */}
      {showLog && (
        <div className="fixed inset-0 bg-black/40 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-md">
            <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100">
              <h3 className="font-bold text-gray-900">Log Temperature</h3>
              <button onClick={() => setShowLog(false)} className="p-1 text-gray-400 hover:text-gray-600 rounded-lg">
                <X className="w-5 h-5" />
              </button>
            </div>
            <form onSubmit={handleSubmit} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Storage Location</label>
                <select
                  className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white"
                  value={form.storageLocationId}
                  onChange={e => setForm(f => ({ ...f, storageLocationId: e.target.value }))}
                  required
                >
                  <option value="">Select location…</option>
                  {locations.map(l => (
                    <option key={l.storageLocationId} value={l.storageLocationId}>
                      {l.locationCode} — {l.locationName}
                    </option>
                  ))}
                </select>
              </div>
              <Input
                label="Temperature (°C)"
                type="number"
                step="0.1"
                value={form.recordedTemperature}
                onChange={e => setForm(f => ({ ...f, recordedTemperature: e.target.value }))}
                placeholder="e.g. 4.2"
                required
              />
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Notes (optional)</label>
                <textarea rows={2} className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white" value={form.notes} onChange={e => setForm(f => ({ ...f, notes: e.target.value }))} />
              </div>
              <div className="flex items-center justify-end gap-3 pt-2">
                <Button type="button" variant="ghost" onClick={() => setShowLog(false)}>Cancel</Button>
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

const Row = ({ label, value }) => (
  <div className="flex items-start justify-between gap-3">
    <span className="text-gray-500">{label}</span>
    <span className="text-gray-800 font-medium text-right">{value}</span>
  </div>
);
