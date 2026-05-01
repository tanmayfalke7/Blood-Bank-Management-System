import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Building2, ClipboardList, Droplets, Wallet, CheckCircle2, Plus, ArrowRight, Loader2, Clock,
} from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import useMyHospital from '../../hooks/useMyHospital';
import apiClient from '../../utils/apiClient';

const formatDate = (v) => {
  if (!v) return '-';
  const d = new Date(v);
  if (Number.isNaN(d.getTime())) return String(v);
  return d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
};

const pickStatus = (r) => r.status || r.requestStatus || 'PENDING';
const getUnits = (r) => Number(r.unitsRequested ?? r.units ?? 0);

const STATUS_TONE = {
  PENDING: 'bg-gray-100 text-gray-700 border-gray-200',
  WAITING_APPROVAL: 'bg-amber-100 text-amber-700 border-amber-200',
  READY_FOR_PAYMENT: 'bg-sky-100 text-sky-700 border-sky-200',
  PAID: 'bg-indigo-100 text-indigo-700 border-indigo-200',
  COMPLETED: 'bg-emerald-100 text-emerald-700 border-emerald-200',
  REJECTED: 'bg-red-100 text-red-600 border-red-200',
};

const StatCard = ({ icon: Icon, label, value, hint, accent = 'bg-highlight text-primary' }) => (
  <Card>
    <CardContent>
      <div className="flex items-center gap-3 mb-3">
        <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${accent}`}>
          <Icon className="w-5 h-5" />
        </div>
        <span className="text-sm font-medium text-gray-500">{label}</span>
      </div>
      <p className="text-2xl font-bold text-gray-900">{value}</p>
      {hint && <p className="text-xs text-gray-500 mt-1">{hint}</p>}
    </CardContent>
  </Card>
);

export default function HospitalDashboard() {
  const { hospital, loading: hospitalLoading } = useMyHospital();
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!hospital?.hospitalId) return;
    const timer = setTimeout(() => {
      setLoading(true);
      apiClient
        .get(`/api/hospital/orders/${hospital.hospitalId}`)
        .then((res) => {
          const payload = res.data?.data ?? res.data;
          const list = Array.isArray(payload) ? payload : payload?.content || [];
          list.sort((a, b) => {
            const da = new Date(a.requestDate || a.createdAt || 0).getTime();
            const db = new Date(b.requestDate || b.createdAt || 0).getTime();
            return db - da;
          });
          setRequests(list);
        })
        .catch(() => setRequests([]))
        .finally(() => setLoading(false));
    }, 0);
    return () => clearTimeout(timer);
  }, [hospital?.hospitalId]);

  const counts = requests.reduce(
    (acc, r) => {
      const s = pickStatus(r);
      const units = getUnits(r);
      if (s === 'WAITING_APPROVAL' || s === 'PENDING') acc.open += 1;
      if (s === 'READY_FOR_PAYMENT') acc.awaitingPayment += 1;
      if (s === 'COMPLETED' || s === 'PAID') {
        acc.completed += 1;
        acc.unitsReceived += units;
      }
      return acc;
    },
    { open: 0, awaitingPayment: 0, completed: 0, unitsReceived: 0 }
  );

  if (hospitalLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Loader2 className="h-10 w-10 text-primary animate-spin" />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="bg-gradient-to-r from-primary to-primary-hover text-white rounded-2xl p-8">
        <div className="flex items-center gap-3 mb-2 opacity-90">
          <Building2 className="w-5 h-5" />
          <span className="text-sm font-medium uppercase tracking-wide">Hospital Portal</span>
        </div>
        <h1 className="text-3xl font-extrabold">
          {hospital?.hospitalName || 'Welcome'}
        </h1>
        <p className="mt-1 text-white/90 text-sm">
          {hospital?.contactPerson ? `${hospital.contactPerson} · ` : ''}{hospital?.phone || ''}
        </p>
        <div className="mt-6 flex flex-wrap gap-3">
          <Link to="/dashboard/hospital/requests/new">
            <Button variant="secondary" className="flex items-center gap-2 bg-white text-primary hover:bg-gray-100">
              <Plus className="w-4 h-4" /> Request Blood
            </Button>
          </Link>
          <Link to="/dashboard/hospital/requests">
            <Button variant="outline" className="flex items-center gap-2 bg-transparent text-white border-white hover:bg-white/10 hover:text-white">
              <ClipboardList className="w-4 h-4" /> View Requests
            </Button>
          </Link>
        </div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard icon={ClipboardList} label="Open Requests" value={counts.open} hint="Pending approval" />
        <StatCard icon={Wallet} label="Awaiting Payment" value={counts.awaitingPayment} hint="Approved, payment required" accent="bg-sky-100 text-sky-700" />
        <StatCard icon={CheckCircle2} label="Completed" value={counts.completed} hint="All time" accent="bg-emerald-100 text-emerald-700" />
        <StatCard icon={Droplets} label="Units Received" value={counts.unitsReceived} hint="Total across orders" />
      </div>

      <Card>
        <CardHeader className="flex items-center justify-between">
          <h2 className="font-bold text-gray-800">Recent Requests</h2>
          <Link
            to="/dashboard/hospital/requests"
            className="text-sm text-primary font-medium flex items-center gap-1 hover:underline"
          >
            View all <ArrowRight className="w-4 h-4" />
          </Link>
        </CardHeader>
        <CardContent className="p-0">
          {loading ? (
            <div className="py-16 flex items-center justify-center">
              <Loader2 className="h-8 w-8 text-primary animate-spin" />
            </div>
          ) : requests.length === 0 ? (
            <div className="py-14 text-center">
              <Droplets className="mx-auto h-9 w-9 text-gray-300 mb-3" />
              <p className="text-gray-700 font-semibold">No requests yet</p>
              <p className="text-sm text-gray-500 mt-1">Submit your first blood request to get started.</p>
              <Link to="/dashboard/hospital/requests/new" className="inline-block mt-5">
                <Button variant="primary" className="flex items-center gap-2 mx-auto">
                  <Plus className="w-4 h-4" /> Request Blood
                </Button>
              </Link>
            </div>
          ) : (
            <ul className="divide-y divide-gray-100">
              {requests.slice(0, 5).map((r) => {
                const status = pickStatus(r);
                const requestId = r.requestId || r.id;
                const units = getUnits(r);
                return (
                  <li key={requestId} className="flex items-center justify-between gap-4 px-6 py-4">
                    <div className="flex items-center gap-4 min-w-0">
                      <div className="w-10 h-10 rounded-lg bg-primary flex items-center justify-center text-white text-sm font-extrabold shrink-0">
                        {r.bloodGroup}
                      </div>
                      <div className="min-w-0">
                        <p className="font-semibold text-gray-900 truncate">
                          {units} unit{units !== 1 ? 's' : ''} · Request #{requestId}
                        </p>
                        <p className="text-xs text-gray-500 flex items-center gap-1 mt-0.5">
                          <Clock className="h-3 w-3" /> {formatDate(r.requestDate || r.createdAt)}
                        </p>
                      </div>
                    </div>
                    <span className={`text-xs font-semibold px-2.5 py-1 rounded-full border shrink-0 ${STATUS_TONE[status] || STATUS_TONE.PENDING}`}>
                      {status.replace(/_/g, ' ')}
                    </span>
                  </li>
                );
              })}
            </ul>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
