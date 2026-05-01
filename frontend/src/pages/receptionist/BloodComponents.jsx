import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { Beaker, Loader2, Plus, X, Check, FlaskConical } from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';

const componentDefaults = (type) => {
  const name = String(type.name || '').toUpperCase();
  if (name.includes('RED') || name.includes('PRBC') || name.includes('RBC')) {
    return { code: 'RBC', label: type.name || 'Packed Red Cells', defaultMl: 250 };
  }
  if (name.includes('PLASMA') || name.includes('FFP')) {
    return { code: 'FFP', label: type.name || 'Fresh Frozen Plasma', defaultMl: 200 };
  }
  if (name.includes('PLATELET') || name.includes('PLT')) {
    return { code: 'PLATELETS', label: type.name || 'Platelet Concentrate', defaultMl: 50 };
  }
  if (name.includes('CRYO')) {
    return { code: 'CRYO', label: type.name || 'Cryoprecipitate', defaultMl: 15 };
  }
  return { code: 'COMP', label: type.name || 'Component', defaultMl: 100 };
};

const STATUS_TONE = {
  AVAILABLE: 'bg-emerald-100 text-emerald-700 border-emerald-200',
  RESERVED: 'bg-indigo-100 text-indigo-700 border-indigo-200',
  ISSUED: 'bg-blue-100 text-blue-700 border-blue-200',
  EXPIRED: 'bg-red-100 text-red-600 border-red-200',
  DISCARDED: 'bg-red-100 text-red-700 border-red-200',
};

const formatDate = (v) => {
  if (!v) return '—';
  const d = new Date(v);
  return Number.isNaN(d.getTime()) ? String(v) : d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
};

export default function BloodComponents() {
  const toast = useToast();
  const [components, setComponents] = useState([]);
  const [inventory, setInventory] = useState([]);
  const [componentTypes, setComponentTypes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showSeparate, setShowSeparate] = useState(false);
  const [wholeUnits, setWholeUnits] = useState([]);
  const [submitting, setSubmitting] = useState(false);
  const [form, setForm] = useState({
    bloodUnitId: '',
    separationDate: new Date().toISOString().slice(0, 10),
    separationTime: new Date().toTimeString().slice(0, 5),
    selected: {},
    volumes: {},
    codes: {},
  });

  const componentPresets = useMemo(
    () => componentTypes.map(type => ({
      typeId: type.componentTypeId,
      ...componentDefaults(type),
    })),
    [componentTypes]
  );

  const fetchAll = useCallback(() => {
    setLoading(true);
    Promise.allSettled([
      apiClient.get('/api/bloodbank/components?page=0&size=30&sortBy=componentId&sortDir=DESC'),
      apiClient.get('/api/bloodbank/components/inventory'),
      apiClient.get('/api/bloodbank/component-types/active'),
    ]).then(([listRes, invRes, typeRes]) => {
      if (listRes.status === 'fulfilled') {
        const payload = listRes.value.data?.data ?? listRes.value.data;
        setComponents(payload?.content || (Array.isArray(payload) ? payload : []));
      }
      if (invRes.status === 'fulfilled') {
        const payload = invRes.value.data?.data ?? invRes.value.data;
        setInventory(Array.isArray(payload) ? payload : []);
      }
      if (typeRes.status === 'fulfilled') {
        const payload = typeRes.value.data?.data ?? typeRes.value.data;
        setComponentTypes(Array.isArray(payload) ? payload : []);
      }
    }).finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    if (componentPresets.length === 0) return;
    setForm(f => {
      const selected = { ...f.selected };
      const volumes = { ...f.volumes };
      const codes = { ...f.codes };
      componentPresets.forEach((preset, index) => {
        if (selected[preset.typeId] == null) selected[preset.typeId] = index < 2;
        if (volumes[preset.typeId] == null) volumes[preset.typeId] = preset.defaultMl;
        if (codes[preset.typeId] == null) codes[preset.typeId] = '';
      });
      return { ...f, selected, volumes, codes };
    });
  }, [componentPresets]);

  useEffect(() => { fetchAll(); }, [fetchAll]);

  const openSeparate = () => {
    setShowSeparate(true);
    Promise.allSettled([
      apiClient.get('/api/bloodbank/units/status/AVAILABLE'),
      apiClient.get('/api/bloodbank/units/status/TESTED_NEGATIVE'),
    ]).then((results) => {
      const units = results.flatMap(result => {
        if (result.status !== 'fulfilled') return [];
        const payload = result.value.data?.data ?? result.value.data;
        return Array.isArray(payload) ? payload : [];
      });
      const unique = new Map();
      units
        .filter(u => u.isWholeBlood !== false)
        .forEach(u => unique.set(u.bloodUnitId, u));
      setWholeUnits(Array.from(unique.values()));
    }).catch(() => setWholeUnits([]));
  };

  const handleSeparate = async (e) => {
    e.preventDefault();
    if (!form.bloodUnitId) { toast.error('Select a whole-blood unit.'); return; }
    const componentsToCreate = componentPresets
      .filter(p => form.selected[p.typeId])
      .map(p => ({
        componentTypeId: p.typeId,
        componentCode: form.codes[p.typeId]?.trim() || `${p.code}-${Date.now()}-${p.typeId}`,
        volumeMl: Number(form.volumes[p.typeId] || p.defaultMl),
        notes: null,
      }));
    if (componentsToCreate.length === 0) { toast.error('Select at least one component.'); return; }

    setSubmitting(true);
    try {
      await apiClient.post('/api/bloodbank/components/separate', {
        bloodUnitId: Number(form.bloodUnitId),
        separationDate: form.separationDate,
        separationTime: form.separationTime,
        components: componentsToCreate,
      });
      toast.success('Blood unit separated into components.');
      setShowSeparate(false);
      fetchAll();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not separate unit.');
    } finally {
      setSubmitting(false);
    }
  };

  const inventorySummary = useMemo(() => {
    if (!inventory?.length) return [];
    return inventory;
  }, [inventory]);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold text-gray-900">Blood Components</h1>
          <p className="text-sm text-gray-500 mt-1">Track RBC, FFP, Platelets and Cryoprecipitate split from whole blood.</p>
        </div>
        <Button variant="primary" onClick={openSeparate} className="flex items-center gap-2">
          <FlaskConical className="w-4 h-4" /> Separate Whole Blood
        </Button>
      </div>

      {/* Inventory summary */}
      {inventorySummary.length > 0 && (
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
          {inventorySummary.slice(0, 4).map((inv, i) => (
            <Card key={i}>
              <CardContent>
                <p className="text-xs font-semibold text-gray-500 uppercase tracking-wide">
                  {inv.componentTypeName || inv.type || 'Component'}
                </p>
                <p className="text-2xl font-bold text-gray-900 mt-1">{inv.availableCount ?? inv.totalCount ?? inv.count ?? 0}</p>
                <p className="text-xs text-gray-500">{inv.reservedCount ?? 0} reserved</p>
              </CardContent>
            </Card>
          ))}
        </div>
      )}

      {/* Components list */}
      <Card>
        <CardHeader>
          <h2 className="font-bold text-gray-800">Recent Components</h2>
        </CardHeader>
        {loading ? (
          <div className="py-20 flex items-center justify-center">
            <Loader2 className="h-10 w-10 text-primary animate-spin" />
          </div>
        ) : components.length === 0 ? (
          <div className="py-16 text-center">
            <Beaker className="mx-auto h-10 w-10 text-gray-300 mb-3" />
            <p className="text-gray-700 font-semibold">No components yet</p>
            <p className="text-sm text-gray-500 mt-1">Separate a whole-blood unit to generate components.</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="bg-gray-50 border-b border-gray-100 text-xs uppercase tracking-wide text-gray-500">
                  <th className="text-left px-4 py-3 font-semibold">Code</th>
                  <th className="text-left px-4 py-3 font-semibold">Type</th>
                  <th className="text-left px-4 py-3 font-semibold">Blood Group</th>
                  <th className="text-left px-4 py-3 font-semibold">Volume</th>
                  <th className="text-left px-4 py-3 font-semibold">Expires</th>
                  <th className="text-left px-4 py-3 font-semibold">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {components.map((c) => (
                  <tr key={c.componentId} className="hover:bg-gray-50/60">
                    <td className="px-4 py-3 font-mono text-xs">{c.componentCode}</td>
                    <td className="px-4 py-3">{c.componentTypeName || c.componentType}</td>
                    <td className="px-4 py-3 font-semibold">{c.bloodGroupLabel || c.bloodGroup}</td>
                    <td className="px-4 py-3 text-gray-600">{c.volumeMl} ml</td>
                    <td className="px-4 py-3 text-gray-600">{formatDate(c.expiryDate)}</td>
                    <td className="px-4 py-3">
                      <span className={`text-[11px] font-semibold px-2 py-0.5 rounded-full border ${STATUS_TONE[c.status] || STATUS_TONE.AVAILABLE}`}>
                        {c.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      {/* Separation modal */}
      {showSeparate && (
        <div className="fixed inset-0 bg-black/40 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-2xl max-h-[90vh] overflow-y-auto">
            <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100">
              <h3 className="font-bold text-gray-900">Separate Whole Blood into Components</h3>
              <button onClick={() => setShowSeparate(false)} className="p-1 text-gray-400 hover:text-gray-600 rounded-lg">
                <X className="w-5 h-5" />
              </button>
            </div>
            <form onSubmit={handleSeparate} className="p-6 space-y-5">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Source Whole-Blood Unit</label>
                <select
                  className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-primary/30"
                  value={form.bloodUnitId}
                  onChange={e => setForm(f => ({ ...f, bloodUnitId: e.target.value }))}
                  required
                >
                  <option value="">Select an available whole-blood unit…</option>
                  {wholeUnits.map(u => (
                    <option key={u.bloodUnitId} value={u.bloodUnitId}>
                      {u.barcode} — {u.bloodGroupLabel || u.bloodGroup} — {u.volumeMl} ml
                    </option>
                  ))}
                </select>
                {wholeUnits.length === 0 && (
                  <p className="mt-1 text-xs text-amber-600">
                    No AVAILABLE or TESTED NEGATIVE whole-blood units found. Register and test a unit first.
                  </p>
                )}
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <Input label="Separation Date" type="date" value={form.separationDate} onChange={e => setForm(f => ({ ...f, separationDate: e.target.value }))} />
                <Input label="Separation Time" type="time" value={form.separationTime} onChange={e => setForm(f => ({ ...f, separationTime: e.target.value }))} />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Components to Create</label>
                <div className="space-y-2">
                  {componentPresets.length === 0 && (
                    <p className="text-sm text-amber-700 bg-amber-50 border border-amber-100 rounded-lg px-3 py-2">
                      No active component types are configured.
                    </p>
                  )}
                  {componentPresets.map(p => {
                    const on = !!form.selected[p.typeId];
                    return (
                      <div key={p.typeId} className={`border rounded-lg p-3 transition-colors ${on ? 'border-primary bg-highlight/30' : 'border-gray-200'}`}>
                        <div className="flex items-center gap-3">
                          <input
                            type="checkbox"
                            checked={on}
                            onChange={e => setForm(f => ({ ...f, selected: { ...f.selected, [p.typeId]: e.target.checked } }))}
                            className="h-4 w-4 rounded border-gray-300 text-primary focus:ring-primary"
                          />
                          <div className="flex-1">
                            <p className="font-semibold text-sm text-gray-900">{p.label}</p>
                            <p className="text-xs text-gray-500">Code prefix: {p.code}</p>
                          </div>
                        </div>
                        {on && (
                          <div className="mt-3 grid grid-cols-2 gap-3">
                            <Input
                              label="Volume (ml)"
                              type="number"
                              value={form.volumes[p.typeId]}
                              onChange={e => setForm(f => ({ ...f, volumes: { ...f.volumes, [p.typeId]: e.target.value } }))}
                            />
                            <Input
                              label="Component code (optional)"
                              value={form.codes[p.typeId]}
                              placeholder={`${p.code}-auto`}
                              onChange={e => setForm(f => ({ ...f, codes: { ...f.codes, [p.typeId]: e.target.value } }))}
                            />
                          </div>
                        )}
                      </div>
                    );
                  })}
                </div>
              </div>

              <div className="flex items-center justify-end gap-3 pt-2">
                <Button type="button" variant="ghost" onClick={() => setShowSeparate(false)}>Cancel</Button>
                <Button type="submit" variant="primary" disabled={submitting} className="flex items-center gap-2">
                  {submitting ? <Loader2 className="w-4 h-4 animate-spin" /> : <Check className="w-4 h-4" />}
                  {submitting ? 'Separating…' : 'Create Components'}
                </Button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
