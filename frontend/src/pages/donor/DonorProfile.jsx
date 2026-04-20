import React, { useEffect, useState } from 'react';
import { Save, Loader2, ShieldCheck, CalendarCheck, Clock, Info, Stethoscope } from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import { getUserEmail } from '../../utils/auth';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';
import useMyDonor, { computeEligibility, BLOOD_GROUP_LABEL } from '../../hooks/useMyDonor';

const BLOOD_GROUPS_ENUM = [
  { value: 'A_POSITIVE', label: 'A+' }, { value: 'A_NEGATIVE', label: 'A-' },
  { value: 'B_POSITIVE', label: 'B+' }, { value: 'B_NEGATIVE', label: 'B-' },
  { value: 'O_POSITIVE', label: 'O+' }, { value: 'O_NEGATIVE', label: 'O-' },
  { value: 'AB_POSITIVE', label: 'AB+' }, { value: 'AB_NEGATIVE', label: 'AB-' },
];

const GENDERS = [
  { value: '',       label: 'Prefer not to say' },
  { value: 'MALE',   label: 'Male' },
  { value: 'FEMALE', label: 'Female' },
  { value: 'OTHER',  label: 'Other' },
];

const formatDate = (v) => {
  if (!v) return '—';
  const d = new Date(v);
  return Number.isNaN(d.getTime()) ? String(v) : d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
};

export default function DonorProfile() {
  const toast = useToast();
  const email = getUserEmail();
  const { donor, loading, refetch } = useMyDonor();
  const [form, setForm] = useState(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (donor) {
      setForm({
        name: donor.name || '',
        bloodGroup: donor.bloodGroup || 'A_POSITIVE',
        gender: donor.gender || '',
        phone: donor.user?.phone || donor.phone || '',
        address: donor.address || '',
        dateOfBirth: donor.dateOfBirth || '',
      });
    }
  }, [donor]);

  const handleSave = async (e) => {
    e.preventDefault();
    if (!donor?.donorId) return;
    setSaving(true);
    try {
      await apiClient.put(`/api/donors/updateDonor/${donor.donorId}`, form);
      toast.success('Profile updated.');
      refetch();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not update profile.');
    } finally {
      setSaving(false);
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
      <div className="text-center py-20 bg-white rounded-xl border border-gray-200 max-w-xl mx-auto">
        <p className="text-gray-600 font-semibold">No donor profile found.</p>
        <p className="text-sm text-gray-400 mt-1">Your account is not linked to a donor record yet.</p>
      </div>
    );
  }

  const eligibility = computeEligibility(donor);
  const bloodGroupDisplay = BLOOD_GROUP_LABEL[donor.bloodGroup] || donor.bloodGroup;
  const initials = (form?.name || email || '?').slice(0, 1).toUpperCase();

  return (
    <div className="space-y-6 max-w-3xl">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">My Profile</h1>
        <p className="text-sm text-gray-500 mt-1">Your donor record and eligibility at a glance.</p>
      </div>

      {/* Avatar banner */}
      <div className="flex items-center gap-4 bg-white p-5 rounded-2xl border border-gray-200">
        <div className="w-20 h-20 rounded-2xl bg-primary flex items-center justify-center text-white text-3xl font-extrabold shrink-0">
          {initials}
        </div>
        <div className="min-w-0">
          <p className="text-lg font-bold text-gray-900 truncate">{form?.name || 'Donor'}</p>
          <p className="text-sm text-gray-500 truncate">{email}</p>
          <div className="mt-1 flex items-center gap-2 flex-wrap">
            <span className="inline-block px-2 py-0.5 rounded-full text-xs font-semibold bg-highlight text-primary">
              {bloodGroupDisplay}
            </span>
            <span className={`inline-flex items-center gap-1 text-xs font-semibold px-2 py-0.5 rounded-full border ${
              eligibility.status === 'eligible' ? 'bg-emerald-100 text-emerald-700 border-emerald-200' :
              eligibility.status === 'cooldown' ? 'bg-amber-100 text-amber-700 border-amber-200'     :
              'bg-red-100 text-red-700 border-red-200'
            }`}>
              {eligibility.status === 'eligible' && <><ShieldCheck className="w-3.5 h-3.5" /> Eligible</>}
              {eligibility.status === 'cooldown' && <><Clock className="w-3.5 h-3.5" /> {eligibility.daysRemaining}d cooldown</>}
              {eligibility.status === 'ineligible' && <>Ineligible</>}
            </span>
          </div>
        </div>
      </div>

      {/* Eligibility card */}
      <Card>
        <CardHeader>
          <div className="flex items-center gap-2">
            <CalendarCheck className="h-4 w-4 text-primary" />
            <h2 className="font-bold text-gray-800">Eligibility</h2>
          </div>
        </CardHeader>
        <CardContent className="grid grid-cols-1 sm:grid-cols-3 gap-4 text-sm">
          <DetailRow label="Last donation"   value={formatDate(donor.lastDonationDate)} />
          <DetailRow label="Next eligible"   value={eligibility.nextEligibleDate ? formatDate(eligibility.nextEligibleDate) : 'Immediately'} />
          <DetailRow label="Rule"            value="56-day cooldown for whole blood" />
        </CardContent>
      </Card>

      {/* Edit form */}
      <Card>
        <CardHeader>
          <h2 className="font-bold text-gray-800">Edit Information</h2>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSave} className="space-y-4">
            <Input
              label="Full Name"
              value={form?.name || ''}
              placeholder="Enter your full name"
              onChange={(e) => setForm((f) => ({ ...f, name: e.target.value }))}
            />
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Blood Group</label>
                <select
                  className="w-full px-3 py-2.5 text-sm border border-gray-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-primary/30"
                  value={form?.bloodGroup || 'A_POSITIVE'}
                  onChange={(e) => setForm((f) => ({ ...f, bloodGroup: e.target.value }))}
                >
                  {BLOOD_GROUPS_ENUM.map((g) => <option key={g.value} value={g.value}>{g.label}</option>)}
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Gender</label>
                <select
                  className="w-full px-3 py-2.5 text-sm border border-gray-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-primary/30"
                  value={form?.gender || ''}
                  onChange={(e) => setForm((f) => ({ ...f, gender: e.target.value }))}
                >
                  {GENDERS.map((g) => <option key={g.label} value={g.value}>{g.label}</option>)}
                </select>
              </div>
            </div>
            <Input
              label="Phone / Contact"
              value={form?.phone || ''}
              placeholder="Enter contact number"
              onChange={(e) => setForm((f) => ({ ...f, phone: e.target.value }))}
            />
            <Input
              label="Address"
              value={form?.address || ''}
              placeholder="Enter your address"
              onChange={(e) => setForm((f) => ({ ...f, address: e.target.value }))}
            />
            <Input
              label="Date of Birth"
              type="date"
              value={form?.dateOfBirth || ''}
              onChange={(e) => setForm((f) => ({ ...f, dateOfBirth: e.target.value }))}
            />
            <Button type="submit" variant="primary" disabled={saving} className="flex items-center gap-2">
              {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />}
              {saving ? 'Saving…' : 'Save Changes'}
            </Button>
          </form>
        </CardContent>
      </Card>

      {/* Medical info placeholder */}
      <Card>
        <CardHeader>
          <div className="flex items-center gap-2">
            <Stethoscope className="h-4 w-4 text-primary" />
            <h2 className="font-bold text-gray-800">Medical Information</h2>
          </div>
        </CardHeader>
        <CardContent>
          <div className="rounded-lg border border-sky-200 bg-sky-50 p-4 flex items-start gap-3 text-sm">
            <Info className="h-5 w-5 text-sky-600 flex-shrink-0 mt-0.5" />
            <div>
              <p className="font-semibold text-sky-900">Coming in the next release.</p>
              <p className="text-sky-800 mt-1">
                We're adding self-service fields for allergies, chronic conditions, medications and last test results. Until then, please share relevant medical info at your next appointment or by emailing{' '}
                <a href="mailto:medical@redcatalyst.com" className="font-semibold underline">medical@redcatalyst.com</a>.
              </p>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}

const DetailRow = ({ label, value }) => (
  <div>
    <p className="text-xs text-gray-400 mb-0.5">{label}</p>
    <p className="text-sm font-semibold text-gray-800">{value}</p>
  </div>
);
