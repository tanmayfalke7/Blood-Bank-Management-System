import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { Droplets, Heart, Activity, Users, ChevronRight } from 'lucide-react';
import Card, { CardContent } from '../../components/ui/Card';
import { Link } from 'react-router-dom';
import { getAuthHeaders, getUserEmail } from '../../utils/auth';

const BASE = 'http://localhost:8081';

const BLOOD_GROUP_LABEL = {
  'A_POSITIVE': 'A+', 'A_NEGATIVE': 'A-',
  'B_POSITIVE': 'B+', 'B_NEGATIVE': 'B-',
  'O_POSITIVE': 'O+', 'O_NEGATIVE': 'O-',
  'AB_POSITIVE': 'AB+', 'AB_NEGATIVE': 'AB-',
};

export default function DonorDashboard() {
  const [donor, setDonor] = useState(null);
  const [publicStats, setPublicStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const email = getUserEmail();

  useEffect(() => {
    Promise.all([
      axios.get(`${BASE}/api/donors/getAllDonors`, { headers: getAuthHeaders() }),
      axios.get(`${BASE}/api/public/home-stats`),
    ])
      .then(([donorRes, statsRes]) => {
        const donors = donorRes.data || [];
        const me = donors.find(d => d.email === email || d.user?.email === email);
        setDonor(me || null);
        setPublicStats(statsRes.data?.data?.stats || null);
      })
      .catch(console.error)
      .finally(() => setLoading(false));
  }, [email]);

  const bloodGroupDisplay = donor
    ? (BLOOD_GROUP_LABEL[donor.bloodGroup] || donor.bloodGroup)
    : '—';

  if (loading) return (
    <div className="flex items-center justify-center h-64">
      <div className="animate-spin rounded-full h-10 w-10 border-4 border-primary border-t-transparent" />
    </div>
  );

  return (
    <div className="space-y-6">
      {/* Welcome */}
      <div className="bg-primary rounded-2xl p-6 text-white relative overflow-hidden">
        <div className="absolute -top-6 -right-6 w-32 h-32 bg-white/10 rounded-full" />
        <div className="absolute -bottom-8 -right-2 w-24 h-24 bg-white/10 rounded-full" />
        <div className="relative z-10 flex items-start justify-between">
          <div>
            <p className="text-white/70 text-sm">Welcome back,</p>
            <h1 className="text-2xl font-extrabold mt-1">{donor?.name || email}</h1>
            <p className="text-white/80 text-sm mt-1">Thank you for being a RedCatalyst hero 💉</p>
          </div>
          <div className="text-right shrink-0">
            <div className="w-16 h-16 rounded-2xl bg-white/20 flex items-center justify-center">
              <span className="text-xl font-extrabold">{bloodGroupDisplay}</span>
            </div>
            <span className={`mt-2 inline-block px-2.5 py-0.5 rounded-full text-xs font-semibold ${
              donor?.eligible !== false ? 'bg-emerald-400/30 text-emerald-100' : 'bg-red-400/30 text-red-100'
            }`}>
              {donor?.eligible !== false ? '✓ Eligible' : '✗ Not Eligible'}
            </span>
          </div>
        </div>
      </div>

      {/* Quick Actions */}
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <Link to="/dashboard/donor/profile">
          <Card hoverable>
            <CardContent className="flex items-center gap-4 p-5">
              <div className="p-3 rounded-xl bg-violet-100 shrink-0">
                <Heart className="w-6 h-6 text-violet-600" />
              </div>
              <div className="flex-1">
                <p className="text-xs text-gray-500">My Profile</p>
                <p className="font-bold text-gray-800">View & Edit</p>
              </div>
              <ChevronRight className="w-4 h-4 text-gray-400" />
            </CardContent>
          </Card>
        </Link>
        <Link to="/contact">
          <Card hoverable>
            <CardContent className="flex items-center gap-4 p-5">
              <div className="p-3 rounded-xl bg-blue-100 shrink-0">
                <Activity className="w-6 h-6 text-blue-600" />
              </div>
              <div className="flex-1">
                <p className="text-xs text-gray-500">Need Help?</p>
                <p className="font-bold text-gray-800">Contact Us</p>
              </div>
              <ChevronRight className="w-4 h-4 text-gray-400" />
            </CardContent>
          </Card>
        </Link>
      </div>

      {/* Donor Info Card */}
      {donor && (
        <Card>
          <div className="px-5 py-4 border-b border-gray-100">
            <h2 className="font-bold text-gray-800">My Details</h2>
          </div>
          <CardContent className="p-5 grid grid-cols-2 sm:grid-cols-3 gap-4">
            {[
              { label: 'Blood Group', value: bloodGroupDisplay },
              { label: 'Eligibility', value: donor.eligible !== false ? 'Eligible' : 'Ineligible' },
              { label: 'Contact', value: donor.phone || donor.contact || '—' },
              { label: 'Date of Birth', value: donor.dateOfBirth || '—' },
              { label: 'Last Donation', value: donor.lastDonationDate || '—' },
              { label: 'Address', value: donor.address || '—' },
            ].map(({ label, value }) => (
              <div key={label}>
                <p className="text-xs text-gray-400 mb-0.5">{label}</p>
                <p className="text-sm font-semibold text-gray-800">{value}</p>
              </div>
            ))}
          </CardContent>
        </Card>
      )}

      {/* Platform Stats */}
      {publicStats && (
        <div>
          <h2 className="font-bold text-gray-800 mb-3">Platform Statistics</h2>
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
            {[
              { label: 'Total Donors',    value: publicStats.totalDonors,         icon: Users,    color: 'text-blue-600',    bg: 'bg-blue-100' },
              { label: 'Blood Units',     value: publicStats.totalBloodUnits,      icon: Droplets, color: 'text-primary',     bg: 'bg-highlight' },
              { label: 'Platform Users',  value: publicStats.totalUsers,           icon: Users,    color: 'text-violet-600',  bg: 'bg-violet-100' },
              { label: 'Pending Requests',value: publicStats.totalPendingRequests, icon: Activity, color: 'text-amber-600',   bg: 'bg-amber-100' },
            {/* eslint-disable-next-line no-unused-vars */}
            ].map(({ label, value, icon: IconComp, color, bg }) => (
              <Card key={label}>
                <CardContent className="flex items-center gap-3 p-4">
                  <div className={`p-2.5 rounded-xl ${bg} ${color} shrink-0`}>
                    <IconComp className="w-5 h-5" />
                  </div>
                  <div>
                    <p className="text-xs text-gray-500">{label}</p>
                    <p className="text-xl font-bold text-gray-900">{(value || 0).toLocaleString()}</p>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
