import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  History, Droplets, Loader2, CalendarCheck, Heart, CheckCircle2, AlertCircle, ArrowRight,
} from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import useMyDonor, { computeEligibility, BLOOD_GROUP_LABEL } from '../../hooks/useMyDonor';
import apiClient from '../../utils/apiClient';

const formatDate = (v) => {
  if (!v) return '—';
  const d = new Date(v);
  return Number.isNaN(d.getTime()) ? String(v) : d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
};

const STATUS_TONE = {
  COLLECTED:       'bg-gray-100 text-gray-700 border-gray-200',
  TESTING:         'bg-amber-100 text-amber-700 border-amber-200',
  TESTED_POSITIVE: 'bg-red-100 text-red-700 border-red-200',
  TESTED_NEGATIVE: 'bg-sky-100 text-sky-700 border-sky-200',
  PROCESSING:     'bg-violet-100 text-violet-700 border-violet-200',
  AVAILABLE:      'bg-emerald-100 text-emerald-700 border-emerald-200',
  RESERVED:       'bg-indigo-100 text-indigo-700 border-indigo-200',
  ISSUED:         'bg-blue-100 text-blue-700 border-blue-200',
  EXPIRED:        'bg-red-100 text-red-600 border-red-200',
  DISCARDED:      'bg-red-100 text-red-700 border-red-200',
};

const humanStatus = (s) => String(s || '').replace(/_/g, ' ');

export default function DonorDonationHistory() {
  const { donor, loading: donorLoading } = useMyDonor();
  const [donations, setDonations] = useState([]);
  const [loading, setLoading] = useState(false);
  const [historyAvailable, setHistoryAvailable] = useState(true);

  const fetchDonations = useCallback(async () => {
    if (!donor?.donorId) return;
    setLoading(true);
    try {
      const res = await apiClient.get(`/api/bloodbank/units/donor/${donor.donorId}`);
      const payload = res.data?.data ?? res.data;
      const list = Array.isArray(payload) ? payload : payload?.content || [];
      list.sort((a, b) => {
        const da = new Date(a.collectionDate || a.createdAt || 0).getTime();
        const db = new Date(b.collectionDate || b.createdAt || 0).getTime();
        return db - da;
      });
      setDonations(list);
      setHistoryAvailable(true);
    } catch (err) {
      // Backend endpoint may not exist or donor role may not have access.
      // Fall back gracefully — show last-donation-date summary only.
      if (err.response?.status === 403 || err.response?.status === 404) {
        setHistoryAvailable(false);
      }
      setDonations([]);
    } finally {
      setLoading(false);
    }
  }, [donor?.donorId]);

  useEffect(() => { fetchDonations(); }, [fetchDonations]);

  const eligibility = computeEligibility(donor);
  const totalUnits  = donations.length;
  const totalVolume = donations.reduce((sum, d) => sum + (Number(d.volumeMl) || 0), 0);
  const livesImpact = totalUnits * 3; // commonly cited: each donation can save up to 3 lives

  if (donorLoading) {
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
        <p className="text-sm text-gray-500 mt-2">Your account is not linked to a donor profile yet.</p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">My Donations</h1>
        <p className="text-sm text-gray-500 mt-1">Every unit you've given — and the lives they help save.</p>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <Stat icon={Heart}        label="Donations" value={historyAvailable ? totalUnits : (donor.lastDonationDate ? '≥ 1' : 0)} />
        <Stat icon={Droplets}     label="Total Volume" value={historyAvailable ? `${totalVolume} ml` : '—'} tone="bg-sky-100 text-sky-700" />
        <Stat icon={CheckCircle2} label="Lives Potentially Helped" value={historyAvailable ? livesImpact : '—'} tone="bg-emerald-100 text-emerald-700" hint="Approximate (3 per unit)" />
      </div>

      {/* Eligibility banner */}
      <Card>
        <CardContent className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex items-center gap-3 min-w-0">
            <div className={`p-3 rounded-xl shrink-0 ${
              eligibility.status === 'eligible' ? 'bg-emerald-100 text-emerald-700' :
              eligibility.status === 'cooldown' ? 'bg-amber-100 text-amber-700'     :
              'bg-red-100 text-red-700'
            }`}>
              <CalendarCheck className="w-5 h-5" />
            </div>
            <div className="min-w-0">
              <p className="text-sm font-bold text-gray-900">
                {eligibility.status === 'eligible' && 'You can donate today'}
                {eligibility.status === 'cooldown' && `Eligible again in ${eligibility.daysRemaining} days`}
                {eligibility.status === 'ineligible' && 'Currently not eligible'}
              </p>
              <p className="text-xs text-gray-500 mt-0.5">
                {eligibility.status === 'eligible' && 'Book a slot when you\'re ready.'}
                {eligibility.status === 'cooldown' && `Next eligible date: ${formatDate(eligibility.nextEligibleDate)}.`}
                {eligibility.status === 'ineligible' && (eligibility.reason || 'Contact the blood bank for details.')}
              </p>
            </div>
          </div>
          {eligibility.status === 'eligible' && (
            <Link to="/dashboard/donor/appointment">
              <Button variant="primary" className="flex items-center gap-2">
                Book Appointment <ArrowRight className="w-4 h-4" />
              </Button>
            </Link>
          )}
        </CardContent>
      </Card>

      {/* Timeline */}
      <Card>
        <CardHeader>
          <h2 className="font-bold text-gray-800">Donation Timeline</h2>
        </CardHeader>
        <CardContent>
          {loading ? (
            <div className="py-12 flex items-center justify-center">
              <Loader2 className="h-8 w-8 text-primary animate-spin" />
            </div>
          ) : !historyAvailable ? (
            <div className="space-y-4">
              <div className="rounded-lg border border-amber-200 bg-amber-50 p-4 text-sm text-amber-800">
                <p className="font-semibold">Detailed history isn't available for your account yet.</p>
                <p className="mt-1 text-amber-700">
                  We can only show your most recent donation right now. Ask your blood bank staff to enable unit-level history for donors.
                </p>
              </div>
              {donor.lastDonationDate ? (
                <div className="border-l-2 border-primary pl-4 py-2">
                  <p className="text-xs text-gray-500">Latest donation</p>
                  <p className="text-sm font-semibold text-gray-900">{formatDate(donor.lastDonationDate)}</p>
                  <p className="text-xs text-gray-500 mt-1">
                    Blood group {BLOOD_GROUP_LABEL[donor.bloodGroup] || donor.bloodGroup}
                  </p>
                </div>
              ) : (
                <p className="text-sm text-gray-500">You haven't donated yet. Book your first appointment below.</p>
              )}
            </div>
          ) : donations.length === 0 ? (
            <div className="py-12 text-center">
              <Heart className="mx-auto h-10 w-10 text-gray-300 mb-3" />
              <p className="text-gray-700 font-semibold">No donations recorded yet</p>
              <p className="text-sm text-gray-500 mt-1">Book your first appointment to get started.</p>
              <Link to="/dashboard/donor/appointment" className="inline-block mt-4">
                <Button variant="primary" className="flex items-center gap-2">
                  Book Appointment <ArrowRight className="w-4 h-4" />
                </Button>
              </Link>
            </div>
          ) : (
            <ol className="relative border-l-2 border-gray-100 ml-2">
              {donations.map((d) => (
                <li key={d.bloodUnitId} className="mb-6 ml-4">
                  <div className="absolute w-3 h-3 bg-primary rounded-full -left-1.5 mt-1.5 ring-4 ring-white" />
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div className="min-w-0">
                      <p className="text-sm font-semibold text-gray-900">{formatDate(d.collectionDate)}</p>
                      <p className="text-xs text-gray-500 mt-0.5">
                        <span className="font-mono">{d.barcode}</span>
                        {d.volumeMl ? ` · ${d.volumeMl} ml` : ''}
                      </p>
                    </div>
                    <span className={`text-[11px] font-semibold px-2 py-0.5 rounded-full border shrink-0 ${STATUS_TONE[d.status] || STATUS_TONE.COLLECTED}`}>
                      {humanStatus(d.status)}
                    </span>
                  </div>
                  {d.expiryDate && (
                    <p className="text-xs text-gray-400 mt-1">Expires {formatDate(d.expiryDate)}</p>
                  )}
                  {d.notes && <p className="text-xs text-gray-500 mt-1">{d.notes}</p>}
                </li>
              ))}
            </ol>
          )}
        </CardContent>
      </Card>
    </div>
  );
}

const Stat = ({ icon: Icon, label, value, tone = 'bg-highlight text-primary', hint }) => (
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
