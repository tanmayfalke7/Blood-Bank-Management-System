import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { CheckCircle, XCircle, MessageSquare, Filter } from 'lucide-react';
import Card from '../../components/ui/Card';
import { getAuthHeaders } from '../../utils/auth';

const BASE = 'http://localhost:8081';

export default function RequestQueue() {
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [rejectModal, setRejectModal] = useState(null); // requestId
  const [rejectReason, setRejectReason] = useState('');

  const fetchRequests = () => {
    setLoading(true);
    axios.get(`${BASE}/api/bloodbank/requests`, { headers: getAuthHeaders() })
      .then(res => setRequests(res.data?.data || []))
      .catch(console.error)
      .finally(() => setLoading(false));
  };

  useEffect(fetchRequests, []);

  const approve = async (id) => {
    try {
      await axios.post(`${BASE}/api/bloodbank/approve/${id}`, {}, { headers: getAuthHeaders() });
      setRequests(prev => prev.filter(r => r.requestId !== id));
    } catch (e) { console.error(e); }
  };

  const reject = async () => {
    if (!rejectModal) return;
    try {
      await axios.post(
        `${BASE}/api/bloodbank/reject/${rejectModal}`,
        {},
        { headers: getAuthHeaders(), params: { reason: rejectReason || 'Insufficient stock' } }
      );
      setRequests(prev => prev.filter(r => r.requestId !== rejectModal));
      setRejectModal(null);
      setRejectReason('');
    } catch (e) { console.error(e); }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-extrabold text-gray-900">Request Queue</h1>
          <p className="text-sm text-gray-500 mt-1">All blood requests awaiting your approval</p>
        </div>
        <span className="px-3 py-1.5 bg-amber-100 text-amber-800 rounded-full text-sm font-semibold">
          {requests.length} pending
        </span>
      </div>

      {loading ? (
        <div className="flex items-center justify-center py-20">
          <div className="animate-spin rounded-full h-10 w-10 border-4 border-primary border-t-transparent" />
        </div>
      ) : requests.length === 0 ? (
        <div className="text-center py-20 bg-white rounded-xl border border-gray-200">
          <CheckCircle className="w-12 h-12 text-emerald-400 mx-auto mb-3" />
          <p className="font-semibold text-gray-600">All caught up!</p>
          <p className="text-sm text-gray-400">No pending requests at the moment.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
          {requests.map(req => (
            <Card key={req.requestId} hoverable>
              <div className="p-5">
                <div className="flex items-start justify-between mb-4">
                  <div className="flex items-center gap-3">
                    <div className="w-12 h-12 rounded-2xl bg-primary flex items-center justify-center shrink-0">
                      <span className="text-lg font-extrabold text-white">{req.bloodGroup}</span>
                    </div>
                    <div>
                      <p className="font-bold text-gray-900">{req.hospital?.name || `Hospital #${req.requestId}`}</p>
                      <p className="text-xs text-gray-500">Request #{req.requestId}</p>
                    </div>
                  </div>
                  <span className="px-2 py-1 bg-amber-100 text-amber-700 rounded-full text-xs font-semibold">Pending</span>
                </div>

                <div className="flex items-center gap-4 p-3 bg-secondary rounded-xl mb-4">
                  <div className="text-center flex-1">
                    <p className="text-xs text-gray-500">Blood Group</p>
                    <p className="text-lg font-bold text-primary">{req.bloodGroup}</p>
                  </div>
                  <div className="w-px h-8 bg-gray-200" />
                  <div className="text-center flex-1">
                    <p className="text-xs text-gray-500">Units Needed</p>
                    <p className="text-lg font-bold text-gray-900">{req.units}</p>
                  </div>
                </div>

                <div className="flex gap-2">
                  <button
                    onClick={() => approve(req.requestId)}
                    className="flex-1 flex items-center justify-center gap-1.5 py-2 bg-emerald-50 text-emerald-700 rounded-lg text-sm font-semibold hover:bg-emerald-100 transition-colors"
                  >
                    <CheckCircle className="w-4 h-4" /> Approve
                  </button>
                  <button
                    onClick={() => { setRejectModal(req.requestId); setRejectReason(''); }}
                    className="flex-1 flex items-center justify-center gap-1.5 py-2 bg-red-50 text-red-600 rounded-lg text-sm font-semibold hover:bg-red-100 transition-colors"
                  >
                    <XCircle className="w-4 h-4" /> Reject
                  </button>
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}

      {/* Reject Modal */}
      {rejectModal && (
        <div className="fixed inset-0 bg-black/40 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-sm p-6">
            <h3 className="font-bold text-gray-900 mb-2">Reject Request</h3>
            <p className="text-sm text-gray-500 mb-4">Optionally enter a reason for rejection.</p>
            <div className="relative mb-4">
              <MessageSquare className="absolute left-3 top-3 w-4 h-4 text-gray-400" />
              <textarea
                className="w-full pl-9 pr-3 py-2.5 text-sm border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300 resize-none"
                rows={3}
                placeholder="Insufficient stock (default)"
                value={rejectReason}
                onChange={e => setRejectReason(e.target.value)}
              />
            </div>
            <div className="flex gap-2">
              <button onClick={() => setRejectModal(null)} className="flex-1 py-2 text-sm font-medium text-gray-600 hover:bg-gray-100 rounded-lg transition-colors">
                Cancel
              </button>
              <button onClick={reject} className="flex-1 py-2 bg-red-600 text-white rounded-lg text-sm font-semibold hover:bg-red-700 transition-colors">
                Confirm Reject
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
