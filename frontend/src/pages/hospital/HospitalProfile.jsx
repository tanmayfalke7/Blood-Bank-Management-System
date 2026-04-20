import React, { useEffect, useState } from 'react';
import { Save, Loader2, Building2 } from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import useMyHospital from '../../hooks/useMyHospital';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';
import { getUserEmail } from '../../utils/auth';

export default function HospitalProfile() {
  const toast = useToast();
  const email = getUserEmail();
  const { hospital, loading, error, refetch } = useMyHospital();
  const [form, setForm] = useState(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (hospital) {
      setForm({
        hospitalName: hospital.hospitalName || '',
        contactPerson: hospital.contactPerson || '',
        phone: hospital.phone || hospital.user?.phone || '',
        address: hospital.address || '',
      });
    }
  }, [hospital]);

  const handleSave = async (e) => {
    e.preventDefault();
    if (!hospital?.hospitalId || !form) return;
    setSaving(true);
    try {
      await apiClient.put(`/api/hospitals/updateHospital/${hospital.hospitalId}`, form);
      toast.success('Hospital profile updated.');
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

  if (error || !hospital) {
    return (
      <div className="text-center py-20 bg-white rounded-xl border border-gray-200 max-w-xl mx-auto">
        <Building2 className="mx-auto h-10 w-10 text-gray-300 mb-3" />
        <p className="text-gray-700 font-semibold">No hospital profile found.</p>
        <p className="text-sm text-gray-500 mt-1">
          Your account is not linked to a hospital record yet. Contact the administrator.
        </p>
      </div>
    );
  }

  return (
    <div className="space-y-6 max-w-2xl">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">Hospital Profile</h1>
        <p className="text-sm text-gray-500 mt-1">Manage the details the blood bank uses to reach you.</p>
      </div>

      <div className="flex items-center gap-4 bg-white p-5 rounded-2xl border border-gray-200">
        <div className="w-16 h-16 rounded-2xl bg-primary flex items-center justify-center text-white shrink-0">
          <Building2 className="h-7 w-7" />
        </div>
        <div className="min-w-0">
          <p className="text-lg font-bold text-gray-900 truncate">
            {hospital.hospitalName || 'Unnamed Hospital'}
          </p>
          <p className="text-sm text-gray-500 truncate">{email}</p>
          <p className="text-xs text-gray-400 mt-0.5">Hospital ID: {hospital.hospitalId}</p>
        </div>
      </div>

      <Card>
        <CardHeader>
          <h2 className="font-bold text-gray-800">Edit Details</h2>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSave} className="space-y-4">
            <Input
              label="Hospital Name"
              value={form?.hospitalName || ''}
              placeholder="City General Hospital"
              onChange={(e) => setForm((f) => ({ ...f, hospitalName: e.target.value }))}
              required
            />
            <Input
              label="Contact Person"
              value={form?.contactPerson || ''}
              placeholder="Dr. Ananya Rao"
              onChange={(e) => setForm((f) => ({ ...f, contactPerson: e.target.value }))}
            />
            <Input
              label="Phone"
              value={form?.phone || ''}
              placeholder="+91 80 1234 5678"
              onChange={(e) => setForm((f) => ({ ...f, phone: e.target.value }))}
            />
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Address</label>
              <textarea
                rows={3}
                className="block w-full rounded-lg border border-gray-300 bg-white px-4 py-2 text-gray-900 focus:border-primary focus:outline-none focus:ring-2 focus:ring-primary/20 text-sm transition-colors"
                value={form?.address || ''}
                placeholder="Street, area, city, PIN"
                onChange={(e) => setForm((f) => ({ ...f, address: e.target.value }))}
              />
            </div>
            <Button type="submit" variant="primary" disabled={saving} className="flex items-center gap-2">
              {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />}
              {saving ? 'Saving…' : 'Save Changes'}
            </Button>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}
