import React from 'react';
import { Mail, ShieldCheck, UserCircle } from 'lucide-react';
import Card, { CardContent } from '../../components/ui/Card';
import { getUserEmail, getUsername } from '../../utils/auth';

export default function AdminProfile() {
  const email = getUserEmail();
  const username = getUsername();

  return (
    <div className="space-y-6 max-w-3xl">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">Admin Profile</h1>
        <p className="text-sm text-gray-500 mt-1">View administrator account details</p>
      </div>

      <Card>
        <CardContent className="p-6">
          <div className="flex flex-col sm:flex-row sm:items-center gap-5">
            <div className="w-20 h-20 rounded-2xl bg-primary flex items-center justify-center text-white shrink-0">
              <UserCircle className="w-11 h-11" />
            </div>
            <div className="min-w-0">
              <p className="text-xl font-extrabold text-gray-900 truncate">
                {username || 'Administrator'}
              </p>
              <div className="mt-2 flex flex-wrap items-center gap-2">
                <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-violet-100 text-violet-700 text-xs font-semibold">
                  <ShieldCheck className="w-3.5 h-3.5" /> ADMIN
                </span>
                <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-emerald-100 text-emerald-700 text-xs font-semibold">
                  Read Only
                </span>
              </div>
            </div>
          </div>
        </CardContent>
      </Card>

      <Card>
        <div className="px-6 py-4 border-b border-gray-100">
          <h2 className="font-bold text-gray-800">Account Information</h2>
        </div>
        <CardContent className="p-6">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <ReadOnlyField label="Username" value={username || 'N/A'} />
            <ReadOnlyField label="Role" value="Administrator" />
            <ReadOnlyField label="Email" value={email || 'N/A'} icon={Mail} />
            <ReadOnlyField label="Profile Access" value="View only" />
          </div>
        </CardContent>
      </Card>
    </div>
  );
}

const ReadOnlyField = ({ label, value, icon: Icon }) => (
  <div>
    <label className="block text-xs font-semibold uppercase tracking-wide text-gray-500 mb-1">
      {label}
    </label>
    <div className="flex items-center gap-2 rounded-lg border border-gray-200 bg-gray-50 px-3 py-2.5 text-sm text-gray-800">
      {Icon && <Icon className="w-4 h-4 text-gray-400 shrink-0" />}
      <span className="truncate">{value}</span>
    </div>
  </div>
);
