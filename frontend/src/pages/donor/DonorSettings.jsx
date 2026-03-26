import React, { useState } from 'react';
import axios from 'axios';
import { Lock, Eye, EyeOff, Check } from 'lucide-react';
import Card, { CardContent } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import { getAuthHeaders, getUserEmail } from '../../utils/auth';

const BASE = 'http://localhost:8081';

export default function DonorSettings() {
  const email = getUserEmail();
  const [form, setForm] = useState({ currentPassword: '', newPassword: '', confirmPassword: '' });
  const [show, setShow] = useState({ current: false, next: false, confirm: false });
  const [message, setMessage] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage(null);
    if (form.newPassword !== form.confirmPassword) {
      setMessage({ type: 'error', text: 'New passwords do not match.' });
      return;
    }
    if (form.newPassword.length < 6) {
      setMessage({ type: 'error', text: 'Password must be at least 6 characters.' });
      return;
    }
    setLoading(true);
    try {
      await axios.post(
        `${BASE}/api/auth/change-password`,
        { currentPassword: form.currentPassword, newPassword: form.newPassword },
        { headers: getAuthHeaders() }
      );
      setMessage({ type: 'success', text: 'Password updated successfully!' });
      setForm({ currentPassword: '', newPassword: '', confirmPassword: '' });
    } catch (err) {
      setMessage({ type: 'error', text: err.response?.data?.message || 'Failed to change password.' });
    } finally {
      setLoading(false);
    }
  };

  const Field = ({ label, field, showKey }) => (
    <div>
      <label className="block text-sm font-medium text-gray-700 mb-1">{label}</label>
      <div className="relative">
        <Lock className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
        <input
          type={show[showKey] ? 'text' : 'password'}
          className="w-full pl-9 pr-10 py-2.5 text-sm border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary/30"
          placeholder={`Enter ${label.toLowerCase()}`}
          value={form[field]}
          onChange={e => setForm(f => ({ ...f, [field]: e.target.value }))}
          required
        />
        <button type="button" onClick={() => setShow(s => ({ ...s, [showKey]: !s[showKey] }))} className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600">
          {show[showKey] ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
        </button>
      </div>
    </div>
  );

  return (
    <div className="space-y-6 max-w-2xl">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">Settings</h1>
        <p className="text-sm text-gray-500 mt-1">Manage your account security</p>
      </div>

      {/* Account */}
      <Card>
        <div className="px-6 py-4 border-b border-gray-100">
          <h2 className="font-bold text-gray-800">Account</h2>
        </div>
        <CardContent className="p-6">
          <div className="flex items-center gap-4">
            <div className="w-14 h-14 rounded-2xl bg-primary flex items-center justify-center text-white text-xl font-extrabold shrink-0">
              {email?.[0]?.toUpperCase() || 'D'}
            </div>
            <div>
              <p className="font-bold text-gray-900">{email}</p>
              <span className="mt-1 inline-block px-2.5 py-0.5 bg-emerald-100 text-emerald-700 rounded-full text-xs font-semibold">DONOR</span>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Password */}
      <Card>
        <div className="px-6 py-4 border-b border-gray-100">
          <h2 className="font-bold text-gray-800">Change Password</h2>
        </div>
        <CardContent className="p-6">
          {message && (
            <div className={`mb-4 p-3 rounded-lg text-sm font-medium ${
              message.type === 'success'
                ? 'bg-emerald-50 text-emerald-800 border border-emerald-200'
                : 'bg-red-50 text-red-700 border border-red-200'
            }`}>
              {message.text}
            </div>
          )}
          <form onSubmit={handleSubmit} className="space-y-4">
            <Field label="Current Password" field="currentPassword" showKey="current" />
            <Field label="New Password" field="newPassword" showKey="next" />
            <Field label="Confirm New Password" field="confirmPassword" showKey="confirm" />
            <Button type="submit" variant="primary" disabled={loading} className="flex items-center gap-2 mt-2">
              <Check className="w-4 h-4" /> {loading ? 'Updating...' : 'Update Password'}
            </Button>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}
