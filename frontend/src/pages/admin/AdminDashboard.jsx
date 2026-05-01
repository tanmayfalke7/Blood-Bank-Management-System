import React, { useEffect, useState } from 'react';
import { Users, Droplets, ClipboardList, CheckCircle, XCircle } from 'lucide-react';
import Card, { CardContent } from '../../components/ui/Card';
import apiClient from '../../utils/apiClient';

const STATUS_STYLES = {
  WAITING_APPROVAL: { cls: 'bg-amber-100 text-amber-800', label: 'Pending' },
  READY_FOR_PAYMENT: { cls: 'bg-blue-100 text-blue-800', label: 'Ready for Payment' },
  REJECTED: { cls: 'bg-red-100 text-red-800', label: 'Rejected' },
  COMPLETED: { cls: 'bg-emerald-100 text-emerald-800', label: 'Completed' },
  PAID: { cls: 'bg-indigo-100 text-indigo-800', label: 'Paid' },
};

const getUnits = (req) => Number(req.unitsRequested ?? req.units ?? 0);

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [requests, setRequests] = useState([]);
  const [inventory, setInventory] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      apiClient.get('/api/admin/dashboard'),
      apiClient.get('/api/admin/requests'),
      apiClient.get('/api/admin/inventory'),
    ])
      .then(([statsRes, reqRes, invRes]) => {
        setStats(statsRes.data?.data || {});
        setRequests((reqRes.data?.data || []).slice(0, 5));
        setInventory(invRes.data?.data || []);
      })
      .catch((err) => {
        console.error('Failed to load admin dashboard:', err);
        setStats({});
        setRequests([]);
        setInventory([]);
      })
      .finally(() => setLoading(false));
  }, []);

  const statCards = stats
    ? [
        { label: 'Total Users', value: stats.totalUsers ?? 0, icon: Users, color: 'text-blue-600', bg: 'bg-blue-100' },
        { label: 'Total Donors', value: stats.totalDonors ?? 0, icon: Users, color: 'text-violet-600', bg: 'bg-violet-100' },
        { label: 'Blood Units', value: stats.totalBloodUnits ?? 0, icon: Droplets, color: 'text-primary', bg: 'bg-highlight' },
        { label: 'Pending Requests', value: stats.totalPendingRequests ?? 0, icon: ClipboardList, color: 'text-amber-600', bg: 'bg-amber-100' },
      ]
    : [];

  const handleApprove = async (id) => {
    try {
      await apiClient.put(`/api/admin/requests/${id}/approve`, {});
      setRequests((prev) => prev.map((r) => (r.requestId === id ? { ...r, status: 'READY_FOR_PAYMENT' } : r)));
    } catch (e) {
      console.error('Failed to approve request:', e);
    }
  };

  const handleReject = async (id) => {
    try {
      await apiClient.put(`/api/admin/requests/${id}/reject`, {});
      setRequests((prev) => prev.map((r) => (r.requestId === id ? { ...r, status: 'REJECTED' } : r)));
    } catch (e) {
      console.error('Failed to reject request:', e);
    }
  };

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
        <h1 className="text-2xl font-extrabold text-gray-900">Admin Dashboard</h1>
        <p className="text-sm text-gray-500 mt-1">System-wide overview for RedCatalyst</p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {statCards.map(({ label, value, icon: IconComp, color, bg }) => (
          <Card key={label}>
            <CardContent className="flex items-center gap-4 p-5">
              <div className={`p-3 rounded-xl ${bg} ${color} shrink-0`}>
                <IconComp className="w-6 h-6" />
              </div>
              <div>
                <p className="text-xs font-medium text-gray-500">{label}</p>
                <p className="text-2xl font-bold text-gray-900">
                  {Number(value || 0).toLocaleString()}
                </p>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-5 gap-6">
        <div className="lg:col-span-3">
          <Card>
            <div className="px-5 py-4 border-b border-gray-100 flex items-center justify-between">
              <h2 className="font-bold text-gray-800">Recent Blood Requests</h2>
              <span className="text-xs text-gray-400">Last 5</span>
            </div>
            <div className="divide-y divide-gray-50">
              {requests.length === 0 && (
                <p className="text-center text-sm text-gray-400 py-8">No requests found</p>
              )}
              {requests.map((req) => {
                const s = STATUS_STYLES[req.status] || { cls: 'bg-gray-100 text-gray-600', label: req.status };
                return (
                  <div key={req.requestId} className="flex items-center justify-between px-5 py-3 hover:bg-gray-50">
                    <div>
                      <p className="text-sm font-semibold text-gray-800">Request #{req.requestId}</p>
                      <p className="text-xs text-gray-500">{req.bloodGroup} · {getUnits(req)} units</p>
                    </div>
                    <div className="flex items-center gap-2">
                      <span className={`px-2.5 py-0.5 rounded-full text-xs font-medium ${s.cls}`}>{s.label}</span>
                      {req.status === 'WAITING_APPROVAL' && (
                        <>
                          <button onClick={() => handleApprove(req.requestId)} className="p-1 text-emerald-600 hover:bg-emerald-50 rounded-lg transition-colors">
                            <CheckCircle className="w-4 h-4" />
                          </button>
                          <button onClick={() => handleReject(req.requestId)} className="p-1 text-red-600 hover:bg-red-50 rounded-lg transition-colors">
                            <XCircle className="w-4 h-4" />
                          </button>
                        </>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
          </Card>
        </div>

        <div className="lg:col-span-2">
          <Card>
            <div className="px-5 py-4 border-b border-gray-100">
              <h2 className="font-bold text-gray-800">Blood Inventory</h2>
            </div>
            <div className="p-4 grid grid-cols-2 gap-3">
              {inventory.length === 0 && (
                <p className="col-span-2 text-center text-sm text-gray-400 py-6">No inventory data</p>
              )}
              {inventory.map((inv) => {
                const units = inv.quantityUnits ?? 0;
                const statusCls = units > 10 ? 'bg-emerald-100 text-emerald-700'
                  : units > 0 ? 'bg-amber-100 text-amber-700'
                  : 'bg-red-100 text-red-700';
                return (
                  <div key={inv.inventoryId} className="flex items-center gap-3 p-3 rounded-xl bg-gray-50 hover:bg-highlight/40 transition-colors">
                    <div className="w-10 h-10 rounded-full bg-primary flex items-center justify-center shrink-0">
                      <span className="text-xs font-bold text-white">{inv.bloodGroup}</span>
                    </div>
                    <div>
                      <p className="text-sm font-bold text-gray-800">{units} units</p>
                      <span className={`text-xs px-1.5 py-0.5 rounded-full font-medium ${statusCls}`}>
                        {units > 10 ? 'OK' : units > 0 ? 'Low' : 'Critical'}
                      </span>
                    </div>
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
