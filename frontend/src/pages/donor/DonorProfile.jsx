import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { Save, Loader2 } from 'lucide-react';
import Card, { CardContent } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import { getAuthHeaders, getUserEmail } from '../../utils/auth';

const BASE = 'http://localhost:8081';

const BLOOD_GROUPS_ENUM = [
  { value: 'A_POSITIVE', label: 'A+' }, { value: 'A_NEGATIVE', label: 'A-' },
  { value: 'B_POSITIVE', label: 'B+' }, { value: 'B_NEGATIVE', label: 'B-' },
  { value: 'O_POSITIVE', label: 'O+' }, { value: 'O_NEGATIVE', label: 'O-' },
  { value: 'AB_POSITIVE', label: 'AB+' }, { value: 'AB_NEGATIVE', label: 'AB-' },
];

export default function DonorProfile() {
  const email = getUserEmail();
  const [donor, setDonor] = useState(null);
  const [form, setForm] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState(null);

  useEffect(() => {
    axios.get(`${BASE}/api/donors/getAllDonors`, { headers: getAuthHeaders() })
      .then(res => {
        const me = (res.data || []).find(d => d.email === email || d.user?.email === email);
        if (me) {
          setDonor(me);
          setForm({
            name: me.name || '', bloodGroup: me.bloodGroup || 'A_POSITIVE',
            phone: me.phone || me.contact || '', address: me.address || '',
            dateOfBirth: me.dateOfBirth || '',
          });
        }
      })
      .catch(console.error)
      .finally(() => setLoading(false));
  }, [email]);

  const handleSave = async (e) => {
    e.preventDefault();
    if (!donor?.id) return;
    setSaving(true);
    setMessage(null);
    try {
      await axios.put(`${BASE}/api/donors/updateDonor/${donor.id}`, form, { headers: getAuthHeaders() });
      setMessage({ type: 'success', text: 'Profile updated successfully!' });
    } catch (err) {
      setMessage({ type: 'error', text: err.response?.data?.message || 'Failed to update profile.' });
    } finally {
      setSaving(false);
    }
  };

  if (loading) return (
    <div className="flex items-center justify-center h-64">
      <div className="animate-spin rounded-full h-10 w-10 border-4 border-primary border-t-transparent" />
    </div>
  );

  if (!donor) return (
    <div className="text-center py-20 bg-white rounded-xl border border-gray-200 max-w-xl mx-auto">
      <p className="text-gray-600 font-semibold">No donor profile found.</p>
      <p className="text-sm text-gray-400 mt-1">Your account may not be linked to a donor record yet.</p>
    </div>
  );

  return (
    <div className="space-y-6 max-w-2xl">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">My Profile</h1>
        <p className="text-sm text-gray-500 mt-1">View and manage your donor information</p>
      </div>

      {/* Avatar Banner */}
      <div className="flex items-center gap-4 bg-white p-5 rounded-2xl border border-gray-200">
        <div className="w-20 h-20 rounded-2xl bg-primary flex items-center justify-center text-white text-3xl font-extrabold shrink-0">
          {form?.name ? form.name[0].toUpperCase() : email?.[0]?.toUpperCase() || 'D'}
        </div>
        <div>
          <p className="text-lg font-bold text-gray-900">{form?.name || 'Donor'}</p>
          <p className="text-sm text-gray-500">{email}</p>
          <span className={`mt-1 inline-block px-2.5 py-0.5 rounded-full text-xs font-semibold ${
            donor.eligible !== false ? 'bg-emerald-100 text-emerald-700' : 'bg-red-100 text-red-600'
          }`}>
            {donor.eligible !== false ? '✓ Eligible to Donate' : '✗ Not Currently Eligible'}
          </span>
        </div>
      </div>

      {/* Edit Form */}
      <Card>
        <div className="px-6 py-4 border-b border-gray-100">
          <h2 className="font-bold text-gray-800">Edit Information</h2>
        </div>
        <CardContent className="p-6">
          {message && (
            <div className={`mb-4 p-3 rounded-lg text-sm font-medium ${
              message.type === 'success' ? 'bg-emerald-50 text-emerald-800 border border-emerald-200' : 'bg-red-50 text-red-700 border border-red-200'
            }`}>
              {message.text}
            </div>
          )}
          <form onSubmit={handleSave} className="space-y-4">
            <Input
              label="Full Name"
              value={form.name}
              placeholder="Enter your full name"
              onChange={e => setForm(f => ({ ...f, name: e.target.value }))}
            />
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Blood Group</label>
              <select
                className="w-full px-3 py-2.5 text-sm border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary/30 bg-white"
                value={form.bloodGroup}
                onChange={e => setForm(f => ({ ...f, bloodGroup: e.target.value }))}
              >
                {BLOOD_GROUPS_ENUM.map(g => <option key={g.value} value={g.value}>{g.label}</option>)}
              </select>
            </div>
            <Input
              label="Phone / Contact"
              value={form.phone}
              placeholder="Enter contact number"
              onChange={e => setForm(f => ({ ...f, phone: e.target.value }))}
            />
            <Input
              label="Address"
              value={form.address}
              placeholder="Enter your address"
              onChange={e => setForm(f => ({ ...f, address: e.target.value }))}
            />
            <Input
              label="Date of Birth"
              type="date"
              value={form.dateOfBirth}
              onChange={e => setForm(f => ({ ...f, dateOfBirth: e.target.value }))}
            />
            <Button type="submit" variant="primary" disabled={saving} className="flex items-center gap-2">
              {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />}
              {saving ? 'Saving...' : 'Save Changes'}
            </Button>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}
