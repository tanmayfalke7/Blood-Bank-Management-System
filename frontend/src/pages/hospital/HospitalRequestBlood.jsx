import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Droplets, Send, Loader2, AlertTriangle } from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import useMyHospital from '../../hooks/useMyHospital';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';

const BLOOD_GROUPS = ['O-', 'O+', 'A-', 'A+', 'B-', 'B+', 'AB-', 'AB+'];
const COMPONENT_TYPES = [
  { value: 'WHOLE_BLOOD', label: 'Whole Blood' },
  { value: 'RBC', label: 'Packed Red Cells (RBC)' },
  { value: 'PLASMA', label: 'Plasma (FFP)' },
];
const URGENCY_LEVELS = [
  { value: 'ROUTINE', label: 'Routine', hint: 'Within a few days' },
  { value: 'URGENT', label: 'Urgent', hint: 'Within 24 hours' },
  { value: 'EMERGENCY', label: 'Emergency', hint: 'Needed now' },
];

const EMPTY_FORM = {
  bloodGroup: 'O+',
  units: 1,
  componentType: 'WHOLE_BLOOD',
  urgency: 'ROUTINE',
  notes: '',
};

const statusBadge = (status) => {
  const s = String(status || '').toLowerCase();
  if (s === 'sufficient') return 'bg-emerald-100 text-emerald-700 border-emerald-200';
  if (s === 'low') return 'bg-amber-100 text-amber-700 border-amber-200';
  return 'bg-red-100 text-red-600 border-red-200';
};

export default function HospitalRequestBlood() {
  const toast = useToast();
  const navigate = useNavigate();
  const { hospital, loading: hospitalLoading, error: hospitalError } = useMyHospital();
  const [form, setForm] = useState(EMPTY_FORM);
  const [submitting, setSubmitting] = useState(false);
  const [stock, setStock] = useState([]);

  useEffect(() => {
    apiClient
      .get('/api/public/home-stats')
      .then((res) => {
        const payload = res.data?.data ?? res.data;
        const groups = payload?.bloodGroups || payload?.availability || [];
        setStock(Array.isArray(groups) ? groups : []);
      })
      .catch(() => setStock([]));
  }, []);

  const update = (field) => (e) =>
    setForm((f) => ({ ...f, [field]: e.target.value }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!hospital?.hospitalId) {
      toast.error('Hospital profile unavailable. Please refresh and try again.');
      return;
    }
    const units = Number(form.units);
    if (!units || units < 1) {
      toast.error('Enter at least 1 unit.');
      return;
    }

    setSubmitting(true);
    try {
      await apiClient.post('/api/hospital/request', {
        hospitalId: hospital.hospitalId,
        bloodGroup: form.bloodGroup,
        units,
        componentType: form.componentType,
        urgency: form.urgency,
        notes: form.notes?.trim() || null,
      });
      toast.success('Request submitted. We will review it shortly.');
      navigate('/dashboard/hospital/requests');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not submit request.');
    } finally {
      setSubmitting(false);
    }
  };

  if (hospitalLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Loader2 className="h-10 w-10 text-primary animate-spin" />
      </div>
    );
  }

  if (hospitalError || !hospital) {
    return (
      <div className="max-w-xl mx-auto bg-white rounded-xl border border-gray-200 p-10 text-center">
        <AlertTriangle className="mx-auto h-10 w-10 text-amber-500 mb-3" />
        <p className="text-gray-800 font-semibold">Hospital profile not found</p>
        <p className="text-sm text-gray-500 mt-2">
          Your account is not linked to a hospital record. Contact the administrator before submitting requests.
        </p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">Request Blood</h1>
        <p className="text-sm text-gray-500 mt-1">
          Submit a new blood request. Our team reviews each request before fulfilment.
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Form */}
        <Card className="lg:col-span-2">
          <CardHeader>
            <h2 className="font-bold text-gray-800">Request Details</h2>
          </CardHeader>
          <CardContent>
            <form onSubmit={handleSubmit} className="space-y-5">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Blood Group</label>
                  <select
                    className="block w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm focus:border-primary focus:outline-none focus:ring-2 focus:ring-primary/20"
                    value={form.bloodGroup}
                    onChange={update('bloodGroup')}
                  >
                    {BLOOD_GROUPS.map((g) => (
                      <option key={g} value={g}>{g}</option>
                    ))}
                  </select>
                </div>
                <Input
                  label="Units Needed"
                  type="number"
                  min={1}
                  value={form.units}
                  onChange={update('units')}
                  required
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Component Type</label>
                <select
                  className="block w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm focus:border-primary focus:outline-none focus:ring-2 focus:ring-primary/20"
                  value={form.componentType}
                  onChange={update('componentType')}
                >
                  {COMPONENT_TYPES.map((c) => (
                    <option key={c.value} value={c.value}>{c.label}</option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Urgency</label>
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-2">
                  {URGENCY_LEVELS.map((level) => (
                    <button
                      type="button"
                      key={level.value}
                      onClick={() => setForm((f) => ({ ...f, urgency: level.value }))}
                      className={`text-left px-3 py-3 rounded-lg border transition-colors ${
                        form.urgency === level.value
                          ? 'border-primary bg-highlight text-primary'
                          : 'border-gray-200 hover:border-primary/50 text-gray-700'
                      }`}
                    >
                      <div className="text-sm font-semibold">{level.label}</div>
                      <div className="text-xs text-gray-500 mt-0.5">{level.hint}</div>
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Notes <span className="text-gray-400 font-normal">(optional)</span>
                </label>
                <textarea
                  rows={3}
                  className="block w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm focus:border-primary focus:outline-none focus:ring-2 focus:ring-primary/20"
                  value={form.notes}
                  onChange={update('notes')}
                  placeholder="Patient case, surgery schedule, delivery instructions…"
                />
              </div>

              <div className="flex items-center justify-end gap-3 pt-2">
                <Button
                  type="button"
                  variant="ghost"
                  onClick={() => navigate('/dashboard/hospital')}
                >
                  Cancel
                </Button>
                <Button type="submit" variant="primary" disabled={submitting} className="flex items-center gap-2">
                  {submitting ? <Loader2 className="w-4 h-4 animate-spin" /> : <Send className="w-4 h-4" />}
                  {submitting ? 'Submitting…' : 'Submit Request'}
                </Button>
              </div>
            </form>
          </CardContent>
        </Card>

        {/* Availability sidebar */}
        <Card>
          <CardHeader>
            <div className="flex items-center gap-2">
              <Droplets className="h-4 w-4 text-primary" />
              <h2 className="font-bold text-gray-800">Current Availability</h2>
            </div>
          </CardHeader>
          <CardContent>
            {stock.length === 0 ? (
              <p className="text-sm text-gray-500">Availability data is unavailable right now.</p>
            ) : (
              <ul className="space-y-2">
                {stock.map((s) => (
                  <li
                    key={s.type}
                    className="flex items-center justify-between text-sm border border-gray-100 rounded-lg px-3 py-2"
                  >
                    <span className="font-semibold text-gray-900">{s.type}</span>
                    <div className="flex items-center gap-2">
                      <span className="text-gray-600">{s.units ?? 0} units</span>
                      <span className={`text-[10px] uppercase tracking-wide px-2 py-0.5 rounded-full border ${statusBadge(s.status)}`}>
                        {s.status || '—'}
                      </span>
                    </div>
                  </li>
                ))}
              </ul>
            )}
            <p className="mt-4 text-xs text-gray-400">
              Availability updates in real time across our network.
            </p>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
