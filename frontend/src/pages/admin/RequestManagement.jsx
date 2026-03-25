import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { CheckCircle, XCircle, Filter } from 'lucide-react';
import Card from '../../components/ui/Card';
import { getAuthHeaders } from '../../utils/auth';

const BASE = 'http://localhost:8081';

const STATUS_CONFIG = {
  WAITING_APPROVAL: { cls: 'bg-amber-100 text-amber-800',     label: 'Pending' },
  APPROVED:         { cls: 'bg-blue-100 text-blue-800',       label: 'Approved' },
  REJECTED:         { cls: 'bg-red-100 text-red-700',         label: 'Rejected' },
  COMPLETED:        { cls: 'bg-emerald-100 text-emerald-800', label: 'Completed' },
};

const STATUSES = ['ALL', 'WAITING_APPROVAL', 'APPROVED', 'REJECTED', 'COMPLETED'];

export default function RequestManagement() {
  const [requests, setRequests] = useState([]);
  const [filtered, setFiltered] = useState([]);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    axios.get(`${BASE}/api/admin/requests`, { headers: getAuthHeaders() })
      .then(res => { setRequests(res.data?.data || []); setFiltered(res.data?.data || []); })
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    setFiltered(statusFilter === 'ALL' ? requests : requests.filter(r => r.status === statusFilter));
  }, [statusFilter, requests]);

  const approve = async (id) => {
    try {
      await axios.put(`${BASE}/api/admin/requests/${id}/approve`, {}, { headers: getAuthHeaders() });
      setRequests(prev => prev.map(r => r.requestId === id ? { ...r, status: 'APPROVED' } : r));
    } catch (e) { console.error(e); }
  };

  const reject = async (id) => {
    try {
      await axios.put(`${BASE}/api/admin/requests/${id}/reject`, {}, { headers: getAuthHeaders() });
      setRequests(prev => prev.map(r => r.requestId === id ? { ...r, status: 'REJECTED' } : r));
    } catch (e) { console.error(e); }
  };

  const counts = STATUSES.slice(1).reduce((acc, s) => {
    acc[s] = requests.filter(r => r.status === s).length;
    return acc;
  }, {});

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">Blood Request Management</h1>
        <p className="text-sm text-gray-500 mt-1">Review and manage all hospital blood requests</p>
      </div>

      {/* Summary badges */}
      <div className="flex flex-wrap gap-3">
        {Object.entries(counts).map(([status, count]) => {
          const cfg = STATUS_CONFIG[status] || { cls: 'bg-gray-100 text-gray-600', label: status };
          return (
            <span key={status} className={`px-3 py-1.5 rounded-full text-xs font-semibold ${cfg.cls}`}>
              {cfg.label}: {count}
            </span>
          );
        })}
      </div>

      {/* Filter */}
      <div className="flex items-center gap-2">
        <Filter className="w-4 h-4 text-gray-400" />
        <div className="flex gap-2 flex-wrap">
          {STATUSES.map(s => (
            <button
              key={s}
              onClick={() => setStatusFilter(s)}
              className={`px-3 py-1.5 text-xs font-semibold rounded-lg transition-colors ${
                statusFilter === s
                  ? 'bg-primary text-white'
                  : 'bg-white text-gray-600 border border-gray-200 hover:bg-gray-50'
              }`}
            >
              {s === 'ALL' ? 'All' : STATUS_CONFIG[s]?.label || s}
            </button>
          ))}
        </div>
      </div>

      <Card>
        {loading ? (
          <div className="flex items-center justify-center py-16">
            <div className="animate-spin rounded-full h-8 w-8 border-4 border-primary border-t-transparent" />
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="bg-secondary text-gray-500 text-xs uppercase tracking-wide">
                  <th className="px-5 py-3 text-left">Request ID</th>
                  <th className="px-5 py-3 text-left">Hospital</th>
                  <th className="px-5 py-3 text-left">Blood Group</th>
                  <th className="px-5 py-3 text-left">Units</th>
                  <th className="px-5 py-3 text-left">Status</th>
                  <th className="px-5 py-3 text-left">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {filtered.length === 0 && (
                  <tr><td colSpan={6} className="text-center text-gray-400 py-10">No requests found</td></tr>
                )}
                {filtered.map(req => {
                  const s = STATUS_CONFIG[req.status] || { cls: 'bg-gray-100 text-gray-600', label: req.status };
                  return (
                    <tr key={req.requestId} className="hover:bg-gray-50 transition-colors">
                      <td className="px-5 py-4 font-mono text-gray-700">#{req.requestId}</td>
                      <td className="px-5 py-4 font-semibold text-gray-800">{req.hospital?.name || req.hospitalName || '—'}</td>
                      <td className="px-5 py-4">
                        <div className="w-8 h-8 rounded-full bg-primary flex items-center justify-center">
                          <span className="text-xs font-bold text-white">{req.bloodGroup}</span>
                        </div>
                      </td>
                      <td className="px-5 py-4 font-bold text-gray-900">{req.units}</td>
                      <td className="px-5 py-4">
                        <span className={`px-2.5 py-1 rounded-full text-xs font-semibold ${s.cls}`}>{s.label}</span>
                      </td>
                      <td className="px-5 py-4">
                        {req.status === 'WAITING_APPROVAL' && (
                          <div className="flex gap-2">
                            <button
                              onClick={() => approve(req.requestId)}
                              className="flex items-center gap-1 px-2.5 py-1.5 bg-emerald-50 text-emerald-700 rounded-lg text-xs font-semibold hover:bg-emerald-100 transition-colors"
                            >
                              <CheckCircle className="w-3.5 h-3.5" /> Approve
                            </button>
                            <button
                              onClick={() => reject(req.requestId)}
                              className="flex items-center gap-1 px-2.5 py-1.5 bg-red-50 text-red-600 rounded-lg text-xs font-semibold hover:bg-red-100 transition-colors"
                            >
                              <XCircle className="w-3.5 h-3.5" /> Reject
                            </button>
                          </div>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </Card>
    </div>
  );
}
