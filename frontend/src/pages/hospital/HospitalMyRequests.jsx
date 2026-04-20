import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { Plus, Droplets, Loader2, Wallet, CheckCircle2, Clock, AlertTriangle, XCircle, CreditCard } from 'lucide-react';
import Button from '../../components/ui/Button';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import useMyHospital from '../../hooks/useMyHospital';
import apiClient from '../../utils/apiClient';
import { openCheckout } from '../../utils/razorpay';
import { useToast } from '../../components/ui/ToastProvider';
import { getUserEmail } from '../../utils/auth';

// Public Razorpay key — safe to embed (secret stays server-side).
const RAZORPAY_KEY = import.meta.env.VITE_RAZORPAY_KEY || 'rzp_test_STPlLg7Rq7gYlj';

const STATUS_META = {
  PENDING:           { label: 'Pending',            tone: 'bg-gray-100 text-gray-700 border-gray-200',         icon: Clock },
  WAITING_APPROVAL:  { label: 'Waiting Approval',   tone: 'bg-amber-100 text-amber-700 border-amber-200',      icon: Clock },
  READY_FOR_PAYMENT: { label: 'Ready for Payment',  tone: 'bg-sky-100 text-sky-700 border-sky-200',            icon: Wallet },
  PAID:              { label: 'Paid',               tone: 'bg-indigo-100 text-indigo-700 border-indigo-200',   icon: CheckCircle2 },
  COMPLETED:         { label: 'Completed',          tone: 'bg-emerald-100 text-emerald-700 border-emerald-200',icon: CheckCircle2 },
  REJECTED:          { label: 'Rejected',           tone: 'bg-red-100 text-red-600 border-red-200',            icon: XCircle },
};

const FILTERS = [
  { key: 'ALL', label: 'All' },
  { key: 'WAITING_APPROVAL', label: 'Waiting' },
  { key: 'READY_FOR_PAYMENT', label: 'Ready to Pay' },
  { key: 'COMPLETED', label: 'Completed' },
  { key: 'REJECTED', label: 'Rejected' },
];

const formatDate = (v) => {
  if (!v) return '—';
  const d = new Date(v);
  if (Number.isNaN(d.getTime())) return String(v);
  return d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
};

const pickStatus = (r) => r.status || r.requestStatus || 'PENDING';

const StatusBadge = ({ status }) => {
  const meta = STATUS_META[status] || STATUS_META.PENDING;
  const Icon = meta.icon;
  return (
    <span className={`inline-flex items-center gap-1 text-xs font-semibold px-2.5 py-1 rounded-full border ${meta.tone}`}>
      <Icon className="h-3.5 w-3.5" />
      {meta.label}
    </span>
  );
};

export default function HospitalMyRequests() {
  const toast = useToast();
  const email = getUserEmail();
  const { hospital, loading: hospitalLoading } = useMyHospital();
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(false);
  const [filter, setFilter] = useState('ALL');
  const [payingId, setPayingId] = useState(null);

  const fetchRequests = useCallback((hospitalId) => {
    if (!hospitalId) return;
    setLoading(true);
    apiClient
      .get(`/api/hospital/orders/${hospitalId}`)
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
      .catch(() => toast.error('Could not load your requests.'))
      .finally(() => setLoading(false));
  }, [toast]);

  useEffect(() => {
    if (hospital?.hospitalId) fetchRequests(hospital.hospitalId);
  }, [hospital?.hospitalId, fetchRequests]);

  const filtered = useMemo(() => {
    if (filter === 'ALL') return requests;
    return requests.filter((r) => pickStatus(r) === filter);
  }, [requests, filter]);

  const counts = useMemo(() => {
    const c = { ALL: requests.length };
    for (const r of requests) {
      const s = pickStatus(r);
      c[s] = (c[s] || 0) + 1;
    }
    return c;
  }, [requests]);

  const handlePay = async (request) => {
    const requestId = request.requestId || request.id;
    setPayingId(requestId);
    try {
      const orderRes = await apiClient.post(`/api/hospital/razorpay/${requestId}`);
      const order = orderRes.data?.data ?? orderRes.data ?? {};
      const orderId = order.razorpayOrderId || order.orderId;
      const paymentId = order.paymentId || order.id;
      const amountRupees = Number(order.amount ?? (request.units ?? 0) * 800);
      if (!orderId || !paymentId) {
        throw new Error('Invalid payment order response.');
      }

      await openCheckout({
        key: RAZORPAY_KEY,
        orderId,
        amountPaise: Math.round(amountRupees * 100),
        description: `Blood request #${requestId} — ${request.bloodGroup} × ${request.units}`,
        prefillEmail: email,
        prefillName: hospital?.hospitalName,
        prefillContact: hospital?.phone,
        onSuccess: async (resp) => {
          try {
            await apiClient.post('/api/hospital/payment-success', {
              paymentId,
              requestId,
              razorpayPaymentId: resp.razorpay_payment_id,
              razorpayOrderId: resp.razorpay_order_id,
              razorpaySignature: resp.razorpay_signature,
            });
            toast.success('Payment received. Your order is being processed.');
            fetchRequests(hospital.hospitalId);
          } catch (err) {
            toast.error(err.response?.data?.message || 'Payment recorded but confirmation failed. Contact support.');
          } finally {
            setPayingId(null);
          }
        },
        onDismiss: () => setPayingId(null),
      });
    } catch (err) {
      toast.error(err.response?.data?.message || err.message || 'Could not start payment.');
      setPayingId(null);
    }
  };

  if (hospitalLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Loader2 className="h-10 w-10 text-primary animate-spin" />
      </div>
    );
  }

  if (!hospital) {
    return (
      <div className="max-w-xl mx-auto bg-white rounded-xl border border-gray-200 p-10 text-center">
        <AlertTriangle className="mx-auto h-10 w-10 text-amber-500 mb-3" />
        <p className="text-gray-800 font-semibold">Hospital profile not found</p>
        <p className="text-sm text-gray-500 mt-2">Your account is not linked to a hospital.</p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold text-gray-900">My Requests</h1>
          <p className="text-sm text-gray-500 mt-1">Track every blood request submitted by your hospital.</p>
        </div>
        <Link to="/dashboard/hospital/requests/new">
          <Button variant="primary" className="flex items-center gap-2">
            <Plus className="w-4 h-4" /> New Request
          </Button>
        </Link>
      </div>

      {/* Filter tabs */}
      <div className="flex flex-wrap gap-2">
        {FILTERS.map((f) => (
          <button
            key={f.key}
            onClick={() => setFilter(f.key)}
            className={`px-3 py-1.5 rounded-full text-sm font-medium border transition-colors ${
              filter === f.key
                ? 'bg-primary text-white border-primary'
                : 'bg-white text-gray-600 border-gray-200 hover:border-primary/40'
            }`}
          >
            {f.label}
            {counts[f.key] != null && (
              <span className={`ml-1.5 text-xs ${filter === f.key ? 'opacity-90' : 'text-gray-400'}`}>
                {counts[f.key]}
              </span>
            )}
          </button>
        ))}
      </div>

      {/* List */}
      {loading ? (
        <div className="flex items-center justify-center py-20">
          <Loader2 className="h-10 w-10 text-primary animate-spin" />
        </div>
      ) : filtered.length === 0 ? (
        <Card>
          <CardContent className="text-center py-14">
            <Droplets className="mx-auto h-10 w-10 text-gray-300 mb-3" />
            <p className="text-gray-700 font-semibold">
              {filter === 'ALL' ? 'No requests yet' : 'No requests in this category'}
            </p>
            <p className="text-sm text-gray-500 mt-1">
              {filter === 'ALL'
                ? 'Submit your first blood request to get started.'
                : 'Try another status filter.'}
            </p>
            {filter === 'ALL' && (
              <Link to="/dashboard/hospital/requests/new" className="inline-block mt-5">
                <Button variant="primary" className="flex items-center gap-2 mx-auto">
                  <Plus className="w-4 h-4" /> Request Blood
                </Button>
              </Link>
            )}
          </CardContent>
        </Card>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
          {filtered.map((r) => {
            const status = pickStatus(r);
            const requestId = r.requestId || r.id;
            const canPay = status === 'READY_FOR_PAYMENT';
            return (
              <Card key={requestId}>
                <CardHeader className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 rounded-lg bg-primary flex items-center justify-center text-white text-sm font-extrabold">
                      {r.bloodGroup}
                    </div>
                    <div>
                      <p className="font-bold text-gray-900 leading-none">{r.units} unit{r.units !== 1 ? 's' : ''}</p>
                      <p className="text-xs text-gray-500 mt-0.5">
                        {COMPONENT_LABEL[r.componentType] || r.componentType || 'Whole blood'}
                      </p>
                    </div>
                  </div>
                  <StatusBadge status={status} />
                </CardHeader>
                <CardContent className="space-y-2 text-sm">
                  <Row label="Urgency" value={URGENCY_LABEL[r.urgency] || r.urgency || 'Routine'} />
                  <Row label="Requested" value={formatDate(r.requestDate || r.createdAt)} />
                  <Row label="Request ID" value={`#${requestId}`} />
                  {r.notes && <Row label="Notes" value={r.notes} />}
                  {r.rejectionReason && (
                    <p className="mt-2 text-xs text-red-600 border-t border-red-100 pt-2">
                      Reason: {r.rejectionReason}
                    </p>
                  )}
                  {canPay && (
                    <div className="pt-3">
                      <Button
                        variant="primary"
                        fullWidth
                        onClick={() => handlePay(r)}
                        disabled={payingId === requestId}
                        className="flex items-center justify-center gap-2"
                      >
                        {payingId === requestId
                          ? <><Loader2 className="w-4 h-4 animate-spin" /> Opening…</>
                          : <><CreditCard className="w-4 h-4" /> Pay Now</>}
                      </Button>
                    </div>
                  )}
                </CardContent>
              </Card>
            );
          })}
        </div>
      )}
    </div>
  );
}

const COMPONENT_LABEL = {
  WHOLE_BLOOD: 'Whole blood',
  RBC: 'Packed red cells',
  PLASMA: 'Plasma (FFP)',
  PLATELETS: 'Platelets',
  CRYO: 'Cryoprecipitate',
};

const URGENCY_LABEL = {
  ROUTINE: 'Routine',
  URGENT: 'Urgent',
  EMERGENCY: 'Emergency',
};

const Row = ({ label, value }) => (
  <div className="flex items-start justify-between gap-3">
    <span className="text-gray-500 shrink-0">{label}</span>
    <span className="text-gray-800 text-right break-words">{value}</span>
  </div>
);
