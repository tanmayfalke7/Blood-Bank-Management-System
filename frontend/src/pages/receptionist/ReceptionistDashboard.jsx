import React, { useEffect, useState } from 'react';
import { ClipboardList, Users, CheckCircle, Clock } from 'lucide-react';
import Card, { CardContent } from '../../components/ui/Card';
import apiClient from '../../utils/apiClient';

const STATUS_CFG = {
  WAITING_APPROVAL: { cls: 'bg-amber-100 text-amber-800', label: 'Pending' },
  READY_FOR_PAYMENT: { cls: 'bg-blue-100 text-blue-800', label: 'Ready for Payment' },
  REJECTED: { cls: 'bg-red-100 text-red-700', label: 'Rejected' },
  COMPLETED: { cls: 'bg-emerald-100 text-emerald-800', label: 'Completed' },
  PAID: { cls: 'bg-indigo-100 text-indigo-700', label: 'Paid' },
};

const getUnits = (req) => Number(req.unitsRequested ?? req.units ?? 0);
const getHospitalName = (req) => req.hospital?.hospitalName || req.hospitalName || `Hospital #${req.requestId}`;

export default function ReceptionistDashboard() {
  const [pending, setPending] = useState([]);
  const [all, setAll] = useState([]);
  const [donors, setDonors] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      apiClient.get('/api/bloodbank/requests'),
      apiClient.get('/api/bloodbank/all-requests'),
      apiClient.get('/api/donors/getAllDonors'),
    ])
      .then(([pRes, aRes, dRes]) => {
        setPending(pRes.data?.data || []);
        setAll(aRes.data?.data || []);
        setDonors(Array.isArray(dRes.data?.data) ? dRes.data.data : Array.isArray(dRes.data) ? dRes.data : []);
      })
      .catch((err) => console.error(err))
      .finally(() => setLoading(false));
  }, []);

  const approve = async (id) => {
    try {
      await apiClient.post(`/api/bloodbank/approve/${id}`, {});
      setPending((prev) => prev.filter((r) => r.requestId !== id));
      setAll((prev) => prev.map((r) => (r.requestId === id ? { ...r, status: 'READY_FOR_PAYMENT' } : r)));
    } catch (e) {
      console.error(e);
    }
  };

  const reject = async (id) => {
    try {
      await apiClient.post(`/api/bloodbank/reject/${id}`, {});
      setPending((prev) => prev.filter((r) => r.requestId !== id));
      setAll((prev) => prev.map((r) => (r.requestId === id ? { ...r, status: 'REJECTED' } : r)));
    } catch (e) {
      console.error(e);
    }
  };

  const eligibleDonors = donors.filter((d) => d.eligible !== false);
  const approvedToday = all.filter((r) => r.status === 'READY_FOR_PAYMENT').length;
  const recentActivity = [...all].slice(0, 8);

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin rounded-full h-10 w-10 border-4 border-primary border-t-transparent" />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">Receptionist Dashboard</h1>
        <p className="text-sm text-gray-500 mt-1">Manage blood requests and donor oversight</p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        {[
          { label: 'Pending Requests', value: pending.length, icon: Clock, color: 'text-amber-600', bg: 'bg-amber-100' },
          { label: 'Ready for Payment', value: approvedToday, icon: CheckCircle, color: 'text-blue-600', bg: 'bg-blue-100' },
          { label: 'Eligible Donors', value: eligibleDonors.length, icon: Users, color: 'text-emerald-600', bg: 'bg-emerald-100' },
        ].map(({ label, value, icon: IconComp, color, bg }) => (
          <Card key={label} hoverable>
            <CardContent className="flex items-center gap-4 p-5">
              <div className={`p-3 rounded-xl ${bg} ${color} shrink-0`}>
                <IconComp className="w-6 h-6" />
              </div>
              <div>
                <p className="text-xs font-medium text-gray-500">{label}</p>
                <p className="text-2xl font-bold text-gray-900">{value}</p>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-5 gap-6">
        <div className="lg:col-span-3">
          <Card>
            <div className="px-5 py-4 border-b border-gray-100 flex items-center justify-between">
              <h2 className="font-bold text-gray-800 flex items-center gap-2">
                <ClipboardList className="w-4 h-4 text-primary" /> Pending Approvals
              </h2>
              <span className="text-xs bg-amber-100 text-amber-700 px-2 py-0.5 rounded-full font-semibold">{pending.length} waiting</span>
            </div>
            <div className="divide-y divide-gray-50">
              {pending.length === 0 && (
                <p className="text-center text-sm text-gray-400 py-10">All requests are handled</p>
              )}
              {pending.slice(0, 6).map((req) => (
                <div key={req.requestId} className="flex items-center justify-between px-5 py-3 hover:bg-gray-50">
                  <div>
                    <p className="text-sm font-semibold text-gray-800">
                      {getHospitalName(req)}
                    </p>
                    <p className="text-xs text-gray-500">
                      <span className="font-bold text-primary">{req.bloodGroup}</span> · {getUnits(req)} units
                    </p>
                  </div>
                  <div className="flex gap-2">
                    <button
                      onClick={() => approve(req.requestId)}
                      className="flex items-center gap-1 px-3 py-1.5 bg-emerald-50 text-emerald-700 rounded-lg text-xs font-semibold hover:bg-emerald-100 transition-colors"
                    >
                      <CheckCircle className="w-3.5 h-3.5" /> Approve
                    </button>
                    <button
                      onClick={() => reject(req.requestId)}
                      className="px-3 py-1.5 bg-red-50 text-red-600 rounded-lg text-xs font-semibold hover:bg-red-100 transition-colors"
                    >
                      Reject
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </Card>
        </div>

        <div className="lg:col-span-2">
          <Card>
            <div className="px-5 py-4 border-b border-gray-100">
              <h2 className="font-bold text-gray-800">Recent Activity</h2>
            </div>
            <div className="divide-y divide-gray-50">
              {recentActivity.map((req) => {
                const s = STATUS_CFG[req.status] || { cls: 'bg-gray-100 text-gray-600', label: req.status };
                return (
                  <div key={req.requestId} className="flex items-center justify-between px-5 py-3">
                    <div className="flex items-center gap-3">
                      <div className="w-8 h-8 rounded-full bg-primary flex items-center justify-center shrink-0">
                        <span className="text-xs font-bold text-white">{req.bloodGroup}</span>
                      </div>
                      <div>
                        <p className="text-xs font-semibold text-gray-700">Request #{req.requestId}</p>
                        <p className="text-xs text-gray-400">{getUnits(req)} units</p>
                      </div>
                    </div>
                    <span className={`text-xs px-2 py-0.5 rounded-full font-semibold ${s.cls}`}>{s.label}</span>
                  </div>
                );
              })}
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
}
