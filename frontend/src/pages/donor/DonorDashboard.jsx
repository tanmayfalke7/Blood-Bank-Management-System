import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Droplets, Heart, Activity, Users, ChevronRight, CalendarCheck,
  History, CalendarClock, CheckCircle2, XCircle, Clock,
} from 'lucide-react';
import Card, { CardContent } from '../../components/ui/Card';
import apiClient from '../../utils/apiClient';
import useMyDonor, { computeEligibility, BLOOD_GROUP_LABEL } from '../../hooks/useMyDonor';

const formatDate = (v) => {
  if (!v) return '—';
  const d = new Date(v);
  return Number.isNaN(d.getTime()) ? String(v) : d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
};

const EligibilityPill = ({ eligibility }) => {
  if (eligibility.status === 'eligible') {
    return (
      <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-emerald-400/30 text-emerald-100">
        <CheckCircle2 className="w-3.5 h-3.5" /> Eligible now
      </span>
    );
  }
  if (eligibility.status === 'cooldown') {
    return (
      <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-amber-400/30 text-amber-100">
        <Clock className="w-3.5 h-3.5" /> {eligibility.daysRemaining}d to go
      </span>
    );
  }
  return (
    <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-red-400/30 text-red-100">
      <XCircle className="w-3.5 h-3.5" /> Not eligible
    </span>
  );
};

export default function DonorDashboard() {
  const { donor, loading } = useMyDonor();
  const [publicStats, setPublicStats] = useState(null);

  useEffect(() => {
    apiClient
      .get('/api/public/home-stats')
      .then((res) => setPublicStats(res.data?.data?.stats || null))
      .catch(() => setPublicStats(null));
  }, []);

  const eligibility = computeEligibility(donor);
  const bloodGroupDisplay = donor ? (BLOOD_GROUP_LABEL[donor.bloodGroup] || donor.bloodGroup) : '—';

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin rounded-full h-10 w-10 border-4 border-primary border-t-transparent" />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Welcome banner */}
      <div className="bg-primary rounded-2xl p-6 text-white relative overflow-hidden">
        <div className="absolute -top-6 -right-6 w-32 h-32 bg-white/10 rounded-full" />
        <div className="absolute -bottom-8 -right-2 w-24 h-24 bg-white/10 rounded-full" />
        <div className="relative z-10 flex items-start justify-between gap-4">
          <div className="min-w-0">
            <p className="text-white/70 text-sm">Welcome back,</p>
            <h1 className="text-2xl font-extrabold mt-1 truncate">{donor?.name || 'Donor'}</h1>
            <p className="text-white/80 text-sm mt-1">
              {eligibility.status === 'eligible' && 'You are eligible to donate — book a slot when you\'re ready.'}
              {eligibility.status === 'cooldown' && `You can donate again on ${formatDate(eligibility.nextEligibleDate)}.`}
              {eligibility.status === 'ineligible' && (eligibility.reason || 'Your account is currently marked ineligible.')}
            </p>
          </div>
          <div className="text-right shrink-0">
            <div className="w-16 h-16 rounded-2xl bg-white/20 flex items-center justify-center">
              <span className="text-xl font-extrabold">{bloodGroupDisplay}</span>
            </div>
            <div className="mt-2"><EligibilityPill eligibility={eligibility} /></div>
          </div>
        </div>
      </div>

      {/* Quick Actions */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <Link to="/dashboard/donor/appointment">
          <Card hoverable>
            <CardContent className="flex items-center gap-4 p-5">
              <div className="p-3 rounded-xl bg-highlight shrink-0">
                <CalendarCheck className="w-6 h-6 text-primary" />
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-xs text-gray-500">Next step</p>
                <p className="font-bold text-gray-800 truncate">Book Appointment</p>
              </div>
              <ChevronRight className="w-4 h-4 text-gray-400 shrink-0" />
            </CardContent>
          </Card>
        </Link>
        <Link to="/dashboard/donor/donations">
          <Card hoverable>
            <CardContent className="flex items-center gap-4 p-5">
              <div className="p-3 rounded-xl bg-blue-100 shrink-0">
                <History className="w-6 h-6 text-blue-600" />
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-xs text-gray-500">History</p>
                <p className="font-bold text-gray-800 truncate">My Donations</p>
              </div>
              <ChevronRight className="w-4 h-4 text-gray-400 shrink-0" />
            </CardContent>
          </Card>
        </Link>
        <Link to="/dashboard/donor/profile">
          <Card hoverable>
            <CardContent className="flex items-center gap-4 p-5">
              <div className="p-3 rounded-xl bg-violet-100 shrink-0">
                <Heart className="w-6 h-6 text-violet-600" />
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-xs text-gray-500">Profile</p>
                <p className="font-bold text-gray-800 truncate">View & Edit</p>
              </div>
              <ChevronRight className="w-4 h-4 text-gray-400 shrink-0" />
            </CardContent>
          </Card>
        </Link>
        <Link to="/contact">
          <Card hoverable>
            <CardContent className="flex items-center gap-4 p-5">
              <div className="p-3 rounded-xl bg-emerald-100 shrink-0">
                <Activity className="w-6 h-6 text-emerald-600" />
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-xs text-gray-500">Need help?</p>
                <p className="font-bold text-gray-800 truncate">Contact Us</p>
              </div>
              <ChevronRight className="w-4 h-4 text-gray-400 shrink-0" />
            </CardContent>
          </Card>
        </Link>
      </div>

      {/* Eligibility detail card */}
      {donor && (
        <Card>
          <div className="px-5 py-4 border-b border-gray-100 flex items-center justify-between">
            <h2 className="font-bold text-gray-800">Eligibility</h2>
            <EligibilityStatusBadge eligibility={eligibility} />
          </div>
          <CardContent className="p-5 grid grid-cols-1 sm:grid-cols-3 gap-4">
            <DetailBlock
              icon={History}
              label="Last donation"
              value={formatDate(donor.lastDonationDate)}
              hint={donor.lastDonationDate ? null : 'Not yet recorded'}
            />
            <DetailBlock
              icon={CalendarClock}
              label="Next eligible"
              value={eligibility.nextEligibleDate ? formatDate(eligibility.nextEligibleDate) : 'Eligible immediately'}
              hint={eligibility.status === 'cooldown' ? `In ${eligibility.daysRemaining} days` : null}
            />
            <DetailBlock
              icon={CheckCircle2}
              label="Rule"
              value="56 days"
              hint="Between whole-blood donations"
            />
          </CardContent>
        </Card>
      )}

      {/* My Details */}
      {donor && (
        <Card>
          <div className="px-5 py-4 border-b border-gray-100">
            <h2 className="font-bold text-gray-800">My Details</h2>
          </div>
          <CardContent className="p-5 grid grid-cols-2 sm:grid-cols-3 gap-4">
            {[
              { label: 'Blood Group',   value: bloodGroupDisplay },
              { label: 'Contact',       value: donor.user?.phone || donor.phone || '—' },
              { label: 'Date of Birth', value: formatDate(donor.dateOfBirth) },
              { label: 'Age',           value: donor.age ?? '—' },
              { label: 'Gender',        value: donor.gender ? String(donor.gender).toLowerCase() : '—' },
              { label: 'Address',       value: donor.address || '—' },
            ].map(({ label, value }) => (
              <div key={label}>
                <p className="text-xs text-gray-400 mb-0.5">{label}</p>
                <p className="text-sm font-semibold text-gray-800 break-words">{value}</p>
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
              { label: 'Total Donors',     value: publicStats.totalDonors,           icon: Users,    color: 'text-blue-600',   bg: 'bg-blue-100' },
              { label: 'Blood Units',      value: publicStats.totalBloodUnits,       icon: Droplets, color: 'text-primary',    bg: 'bg-highlight' },
              { label: 'Platform Users',   value: publicStats.totalUsers,            icon: Users,    color: 'text-violet-600', bg: 'bg-violet-100' },
              { label: 'Pending Requests', value: publicStats.totalPendingRequests,  icon: Activity, color: 'text-amber-600',  bg: 'bg-amber-100' },
            ].map(({ label, value, icon: Icon, color, bg }) => (
              <Card key={label}>
                <CardContent className="flex items-center gap-3 p-4">
                  <div className={`p-2.5 rounded-xl ${bg} ${color} shrink-0`}>
                    <Icon className="w-5 h-5" />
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

const EligibilityStatusBadge = ({ eligibility }) => {
  if (eligibility.status === 'eligible')
    return <span className="inline-flex items-center gap-1 text-xs font-semibold px-2.5 py-1 rounded-full border bg-emerald-100 text-emerald-700 border-emerald-200"><CheckCircle2 className="w-3.5 h-3.5" /> Eligible</span>;
  if (eligibility.status === 'cooldown')
    return <span className="inline-flex items-center gap-1 text-xs font-semibold px-2.5 py-1 rounded-full border bg-amber-100 text-amber-700 border-amber-200"><Clock className="w-3.5 h-3.5" /> Cooldown</span>;
  return <span className="inline-flex items-center gap-1 text-xs font-semibold px-2.5 py-1 rounded-full border bg-red-100 text-red-700 border-red-200"><XCircle className="w-3.5 h-3.5" /> Ineligible</span>;
};

const DetailBlock = ({ icon: Icon, label, value, hint }) => (
  <div className="flex items-start gap-3">
    <div className="p-2 rounded-lg bg-gray-50 text-gray-500 shrink-0">
      <Icon className="w-4 h-4" />
    </div>
    <div className="min-w-0">
      <p className="text-xs text-gray-400">{label}</p>
      <p className="text-sm font-semibold text-gray-900">{value}</p>
      {hint && <p className="text-xs text-gray-500 mt-0.5">{hint}</p>}
    </div>
  </div>
);
