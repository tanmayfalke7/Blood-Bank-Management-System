import React, { useState } from 'react';
import { CalendarCheck, Send, CheckCircle2, AlertCircle, Info, ArrowRight, Loader2 } from 'lucide-react';
import { Link } from 'react-router-dom';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import useMyDonor, { computeEligibility, BLOOD_GROUP_LABEL } from '../../hooks/useMyDonor';
import { getUserEmail } from '../../utils/auth';

const APPOINTMENTS_EMAIL = 'appointments@redcatalyst.com';

const TIME_SLOTS = [
  { value: 'MORNING',   label: 'Morning',   hint: '9am – 12pm' },
  { value: 'AFTERNOON', label: 'Afternoon', hint: '12pm – 4pm' },
  { value: 'EVENING',   label: 'Evening',   hint: '4pm – 7pm' },
];

const LOCATIONS = [
  'RedCatalyst Central (Bengaluru)',
  'RedCatalyst North Branch',
  'RedCatalyst South Branch',
  'Mobile Collection Unit',
];

const formatDate = (v) => {
  if (!v) return '—';
  const d = new Date(v);
  return Number.isNaN(d.getTime()) ? String(v) : d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
};

const earliestPickDate = (nextEligibleIso) => {
  const tomorrow = new Date();
  tomorrow.setDate(tomorrow.getDate() + 1);
  const tIso = tomorrow.toISOString().slice(0, 10);
  return nextEligibleIso && nextEligibleIso > tIso ? nextEligibleIso : tIso;
};

export default function DonorAppointment() {
  const email = getUserEmail();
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

  // Refresh earliest date once donor loads
  React.useEffect(() => {
    if (eligibility.nextEligibleDate && eligibility.nextEligibleDate > form.preferredDate) {
      setForm((f) => ({ ...f, preferredDate: eligibility.nextEligibleDate }));
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [eligibility.nextEligibleDate]);

  const update = (field) => (e) => setForm((f) => ({ ...f, [field]: e.target.value }));

  const handleSubmit = (e) => {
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
    const bloodGroup = BLOOD_GROUP_LABEL[donor?.bloodGroup] || donor?.bloodGroup || '—';
    const subject = `Appointment request — ${donor?.name || email} (${bloodGroup})`;
    const body = [
      `Donor: ${donor?.name || '—'}`,
      `Email: ${email}`,
      `Blood group: ${bloodGroup}`,
      `Donor ID: ${donor?.donorId ?? '—'}`,
      `Last donation: ${formatDate(donor?.lastDonationDate)}`,
      '',
      `Preferred date: ${formatDate(form.preferredDate)}`,
      `Time slot: ${form.timeSlot}`,
      `Location: ${form.location}`,
      '',
      'Notes:',
      form.notes?.trim() || '(none)',
      '',
      '— Sent from the RedCatalyst donor portal',
    ].join('\n');

    const mailto = `mailto:${APPOINTMENTS_EMAIL}?subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(body)}`;
    window.location.href = mailto;

    setStatus({
      type: 'success',
      text: `Opening your email client. If nothing happens, email us directly at ${APPOINTMENTS_EMAIL}.`,
    });
    setSubmitting(false);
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
    <div className="space-y-6 max-w-3xl">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">Book an Appointment</h1>
        <p className="text-sm text-gray-500 mt-1">
          Tell us when you'd like to donate. Our team will confirm your slot by email.
        </p>
      </div>

      {/* Backend note */}
      <div className="rounded-lg border border-sky-200 bg-sky-50 p-4 flex items-start gap-3 text-sm">
        <Info className="h-5 w-5 text-sky-600 flex-shrink-0 mt-0.5" />
        <div>
          <p className="font-semibold text-sky-900">Appointment requests go to our coordinator.</p>
          <p className="text-sky-800 mt-1">
            Online self-booking is rolling out soon. For now, submitting this form opens your email client with a pre-filled request to{' '}
            <span className="font-semibold">{APPOINTMENTS_EMAIL}</span>. You'll get a confirmation within 24 hours.
          </p>
        </div>
      </div>

      {/* Eligibility summary */}
      <Card>
        <CardContent className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className={`p-3 rounded-xl ${
              eligibility.status === 'eligible' ? 'bg-emerald-100 text-emerald-700' :
              eligibility.status === 'cooldown' ? 'bg-amber-100 text-amber-700'     :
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

      {/* Form */}
      <Card>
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
                {submitting ? 'Sending…' : 'Request Appointment'}
              </Button>
            </div>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}
