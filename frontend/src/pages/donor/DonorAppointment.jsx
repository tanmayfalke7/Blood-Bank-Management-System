import React, { useEffect, useState } from 'react';
import { CalendarCheck, Send, CheckCircle2, AlertCircle, ArrowRight, Loader2, Clock3, MapPin } from 'lucide-react';
import { Link } from 'react-router-dom';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import useMyDonor, { computeEligibility, BLOOD_GROUP_LABEL } from '../../hooks/useMyDonor';
import apiClient from '../../utils/apiClient';

const TIME_SLOTS = [
  { value: 'MORNING', label: 'Morning', hint: '9am - 12pm' },
  { value: 'AFTERNOON', label: 'Afternoon', hint: '12pm - 4pm' },
  { value: 'EVENING', label: 'Evening', hint: '4pm - 7pm' },
];

const LOCATIONS = [
  'RedCatalyst Central (Bengaluru)',
  'RedCatalyst North Branch',
  'RedCatalyst South Branch',
  'Mobile Collection Unit',
];

const STATUS_TONE = {
  REQUESTED: 'bg-amber-100 text-amber-700 border-amber-200',
  CONFIRMED: 'bg-sky-100 text-sky-700 border-sky-200',
  COMPLETED: 'bg-emerald-100 text-emerald-700 border-emerald-200',
  CANCELLED: 'bg-red-100 text-red-600 border-red-200',
};

const formatDate = (v) => {
  if (!v) return '-';
  const d = new Date(v);
  return Number.isNaN(d.getTime())
    ? String(v)
    : d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
};

const earliestPickDate = (nextEligibleIso) => {
  const tomorrow = new Date();
  tomorrow.setDate(tomorrow.getDate() + 1);
  const tIso = tomorrow.toISOString().slice(0, 10);
  return nextEligibleIso && nextEligibleIso > tIso ? nextEligibleIso : tIso;
};

export default function DonorAppointment() {
  const { donor, loading } = useMyDonor();
  const eligibility = computeEligibility(donor);
  const earliest = earliestPickDate(eligibility.nextEligibleDate);

  const [form, setForm] = useState({
    preferredDate: earliest,
    timeSlot: 'MORNING',
    location: LOCATIONS[0],
    notes: '',
  });
  const [status, setStatus] = useState({ type: null, text: '' });
  const [submitting, setSubmitting] = useState(false);
  const [appointments, setAppointments] = useState([]);
  const [historyLoading, setHistoryLoading] = useState(true);

  useEffect(() => {
    if (eligibility.nextEligibleDate && eligibility.nextEligibleDate > form.preferredDate) {
      setForm((f) => ({ ...f, preferredDate: eligibility.nextEligibleDate }));
    }
  }, [eligibility.nextEligibleDate, form.preferredDate]);

  useEffect(() => {
    setHistoryLoading(true);
    apiClient
      .get('/api/appointments/my')
      .then((res) => {
        const payload = res.data?.data ?? res.data;
        setAppointments(Array.isArray(payload) ? payload : []);
      })
      .catch(() => setAppointments([]))
      .finally(() => setHistoryLoading(false));
  }, []);

  const update = (field) => (e) => setForm((f) => ({ ...f, [field]: e.target.value }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.preferredDate) {
      setStatus({ type: 'error', text: 'Pick a preferred date.' });
      return;
    }
    if (eligibility.nextEligibleDate && form.preferredDate < eligibility.nextEligibleDate) {
      setStatus({ type: 'error', text: `Earliest eligible date is ${formatDate(eligibility.nextEligibleDate)}.` });
      return;
    }

    setSubmitting(true);
    setStatus({ type: null, text: '' });

    try {
      const res = await apiClient.post('/api/appointments', {
        preferredDate: form.preferredDate,
        timeSlot: form.timeSlot,
        location: form.location,
        notes: form.notes?.trim() || null,
      });
      const created = res.data?.data ?? res.data;
      setAppointments((prev) => [created, ...prev]);
      setStatus({ type: 'success', text: 'Appointment request submitted. Our team will confirm it shortly.' });
      setForm({
        preferredDate: earliestPickDate(eligibility.nextEligibleDate),
        timeSlot: 'MORNING',
        location: LOCATIONS[0],
        notes: '',
      });
    } catch (err) {
      setStatus({
        type: 'error',
        text: err.response?.data?.message || 'Could not submit your appointment request.',
      });
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Loader2 className="h-10 w-10 text-primary animate-spin" />
      </div>
    );
  }

  if (!donor) {
    return (
      <div className="max-w-xl mx-auto bg-white rounded-xl border border-gray-200 p-10 text-center">
        <AlertCircle className="mx-auto h-10 w-10 text-amber-500 mb-3" />
        <p className="text-gray-800 font-semibold">No donor record found</p>
        <p className="text-sm text-gray-500 mt-2">Complete your donor profile before booking an appointment.</p>
      </div>
    );
  }

  return (
    <div className="space-y-6 max-w-4xl">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">Book an Appointment</h1>
        <p className="text-sm text-gray-500 mt-1">
          Request your preferred donation slot and track its confirmation here.
        </p>
      </div>

      <Card>
        <CardContent className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className={`p-3 rounded-xl ${
              eligibility.status === 'eligible' ? 'bg-emerald-100 text-emerald-700' :
              eligibility.status === 'cooldown' ? 'bg-amber-100 text-amber-700' :
              'bg-red-100 text-red-700'
            }`}>
              <CalendarCheck className="w-5 h-5" />
            </div>
            <div>
              <p className="text-sm font-bold text-gray-900">
                {eligibility.status === 'eligible' && 'You are eligible to donate'}
                {eligibility.status === 'cooldown' && `Eligible from ${formatDate(eligibility.nextEligibleDate)}`}
                {eligibility.status === 'ineligible' && 'Currently not eligible'}
              </p>
              <p className="text-xs text-gray-500 mt-0.5">
                Blood group {BLOOD_GROUP_LABEL[donor.bloodGroup] || donor.bloodGroup} · Donor ID {donor.donorId}
              </p>
            </div>
          </div>
          <Link to="/dashboard/donor/donations" className="text-sm text-primary font-medium hover:underline flex items-center gap-1">
            My donations <ArrowRight className="w-4 h-4" />
          </Link>
        </CardContent>
      </Card>

      <div className="grid grid-cols-1 xl:grid-cols-5 gap-6">
        <Card className="xl:col-span-3">
          <CardHeader>
            <h2 className="font-bold text-gray-800">Your preferences</h2>
          </CardHeader>
          <CardContent>
            {status.type === 'success' && (
              <div className="mb-5 flex items-start gap-3 rounded-lg border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-800">
                <CheckCircle2 className="h-5 w-5 flex-shrink-0 mt-0.5" />
                <span>{status.text}</span>
              </div>
            )}
            {status.type === 'error' && (
              <div className="mb-5 flex items-start gap-3 rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">
                <AlertCircle className="h-5 w-5 flex-shrink-0 mt-0.5" />
                <span>{status.text}</span>
              </div>
            )}

            <form onSubmit={handleSubmit} className="space-y-5">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <Input
                  label="Preferred Date"
                  type="date"
                  value={form.preferredDate}
                  min={earliest}
                  onChange={update('preferredDate')}
                  required
                />
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Location</label>
                  <select className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-primary/30" value={form.location} onChange={update('location')}>
                    {LOCATIONS.map((l) => <option key={l} value={l}>{l}</option>)}
                  </select>
                </div>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Time Slot</label>
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-2">
                  {TIME_SLOTS.map((slot) => (
                    <button
                      type="button"
                      key={slot.value}
                      onClick={() => setForm((f) => ({ ...f, timeSlot: slot.value }))}
                      className={`text-left px-3 py-3 rounded-lg border transition-colors ${
                        form.timeSlot === slot.value
                          ? 'border-primary bg-highlight text-primary'
                          : 'border-gray-200 hover:border-primary/50 text-gray-700'
                      }`}
                    >
                      <div className="text-sm font-semibold">{slot.label}</div>
                      <div className="text-xs text-gray-500 mt-0.5">{slot.hint}</div>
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
                  value={form.notes}
                  onChange={update('notes')}
                  className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-primary/30"
                  placeholder="Any medical updates, accessibility needs, or alternate dates that would work."
                />
              </div>

              <div className="flex items-center justify-end gap-3 pt-2">
                <Button type="submit" variant="primary" disabled={submitting} className="flex items-center gap-2">
                  {submitting ? <Loader2 className="w-4 h-4 animate-spin" /> : <Send className="w-4 h-4" />}
                  {submitting ? 'Submitting...' : 'Request Appointment'}
                </Button>
              </div>
            </form>
          </CardContent>
        </Card>

        <Card className="xl:col-span-2">
          <CardHeader>
            <h2 className="font-bold text-gray-800">Recent Requests</h2>
          </CardHeader>
          <CardContent>
            {historyLoading ? (
              <div className="py-10 flex justify-center">
                <Loader2 className="h-8 w-8 text-primary animate-spin" />
              </div>
            ) : appointments.length === 0 ? (
              <p className="text-sm text-gray-500">No appointment requests yet.</p>
            ) : (
              <ul className="space-y-3">
                {appointments.slice(0, 5).map((appointment) => (
                  <li key={appointment.appointmentId} className="rounded-xl border border-gray-100 p-3">
                    <div className="flex items-center justify-between gap-3">
                      <p className="font-semibold text-gray-900">{formatDate(appointment.preferredDate)}</p>
                      <span className={`text-[11px] font-semibold px-2 py-0.5 rounded-full border ${STATUS_TONE[appointment.status] || STATUS_TONE.REQUESTED}`}>
                        {String(appointment.status || 'REQUESTED').replace(/_/g, ' ')}
                      </span>
                    </div>
                    <p className="mt-2 text-xs text-gray-500 flex items-center gap-1">
                      <Clock3 className="w-3.5 h-3.5" /> {String(appointment.timeSlot || '').replace(/_/g, ' ')}
                    </p>
                    <p className="mt-1 text-xs text-gray-500 flex items-center gap-1">
                      <MapPin className="w-3.5 h-3.5" /> {appointment.location}
                    </p>
                  </li>
                ))}
              </ul>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
