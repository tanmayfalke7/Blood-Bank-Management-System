import React, { useCallback, useEffect, useState } from 'react';
import { Clock, AlertTriangle, Loader2, CalendarX, TrendingDown, Zap } from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';

const TABS = [
  { key: 'today',   label: 'Today',      path: '/api/bloodbank/expiry/today' },
  { key: 'week',    label: 'This Week',  path: '/api/bloodbank/expiry/week' },
  { key: 'month',   label: 'This Month', path: '/api/bloodbank/expiry/month' },
  { key: 'expired', label: 'Expired',    path: '/api/bloodbank/expiry/expired' },
];

const PRIORITY_TONE = {
  CRITICAL: 'bg-red-100 text-red-700 border-red-200',
  HIGH:     'bg-amber-100 text-amber-700 border-amber-200',
  MEDIUM:   'bg-sky-100 text-sky-700 border-sky-200',
  LOW:      'bg-emerald-100 text-emerald-700 border-emerald-200',
};

const formatDate = (v) => {
  if (!v) return '—';
  const d = new Date(v);
  return Number.isNaN(d.getTime()) ? String(v) : d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
};

const SummaryCard = ({ icon: Icon, label, value, tone = 'bg-highlight text-primary' }) => (
  <Card>
    <CardContent>
      <div className="flex items-center gap-3">
        <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${tone}`}>
          <Icon className="w-5 h-5" />
        </div>
        <div>
          <p className="text-xs font-semibold uppercase tracking-wide text-gray-500">{label}</p>
          <p className="text-2xl font-bold text-gray-900">{value}</p>
        </div>
      </div>
    </CardContent>
  </Card>
);

export default function ExpiryDashboard() {
  const toast = useToast();
  const [tab, setTab] = useState('week');
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const [fefo, setFefo] = useState([]);
  const [fefoLoading, setFefoLoading] = useState(true);

  const fetchReport = useCallback((tabKey) => {
    setLoading(true);
    const def = TABS.find(t => t.key === tabKey);
    apiClient.get(def.path)
      .then(res => setReport(res.data?.data ?? res.data))
      .catch(() => toast.error('Could not load expiry report.'))
      .finally(() => setLoading(false));
  }, [toast]);

  useEffect(() => {
    const timer = setTimeout(() => {
      fetchReport(tab);
    }, 0);
    return () => clearTimeout(timer);
  }, [tab, fetchReport]);

  useEffect(() => {
    const timer = setTimeout(() => {
      setFefoLoading(true);
      apiClient.get('/api/bloodbank/expiry/fefo?limit=8')
        .then(res => {
          const payload = res.data?.data ?? res.data;
          setFefo(Array.isArray(payload) ? payload : []);
        })
        .catch(() => setFefo([]))
        .finally(() => setFefoLoading(false));
    }, 0);
    return () => clearTimeout(timer);
  }, []);

  const items = report?.items || [];

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">Expiry Management</h1>
        <p className="text-sm text-gray-500 mt-1">
          Monitor stock approaching expiry and act on FEFO (First Expire, First Out) recommendations.
        </p>
      </div>

      {/* Summary cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <SummaryCard icon={AlertTriangle} label="Critical" value={report?.criticalCount ?? 0} tone="bg-red-100 text-red-700" />
        <SummaryCard icon={Clock}         label="High"     value={report?.highCount ?? 0}     tone="bg-amber-100 text-amber-700" />
        <SummaryCard icon={TrendingDown}  label="Medium"   value={report?.mediumCount ?? 0}   tone="bg-sky-100 text-sky-700" />
        <SummaryCard icon={CalendarX}     label="Total"    value={report?.totalItems ?? 0} />
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
        {/* Expiry list */}
        <Card className="xl:col-span-2">
          <CardHeader className="flex items-center justify-between">
            <h2 className="font-bold text-gray-800">Expiring Stock</h2>
            <div className="flex flex-wrap gap-1">
              {TABS.map(t => (
                <button
                  key={t.key}
                  onClick={() => setTab(t.key)}
                  className={`px-3 py-1.5 rounded-full text-xs font-semibold border transition-colors ${
                    tab === t.key
                      ? 'bg-primary text-white border-primary'
                      : 'bg-white text-gray-600 border-gray-200 hover:border-primary/40'
                  }`}
                >
                  {t.label}
                </button>
              ))}
            </div>
          </CardHeader>
          {loading ? (
            <div className="py-20 flex items-center justify-center">
              <Loader2 className="h-10 w-10 text-primary animate-spin" />
            </div>
          ) : items.length === 0 ? (
            <div className="py-16 text-center">
              <CalendarX className="mx-auto h-10 w-10 text-gray-300 mb-3" />
              <p className="text-gray-700 font-semibold">Nothing here</p>
              <p className="text-sm text-gray-500 mt-1">No items match this period. Good job.</p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="bg-gray-50 border-b border-gray-100 text-xs uppercase tracking-wide text-gray-500">
                    <th className="text-left px-4 py-3 font-semibold">Item</th>
                    <th className="text-left px-4 py-3 font-semibold">Blood Group</th>
                    <th className="text-left px-4 py-3 font-semibold">Expires</th>
                    <th className="text-left px-4 py-3 font-semibold">Days</th>
                    <th className="text-left px-4 py-3 font-semibold">Priority</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {items.map((it, i) => (
                    <tr key={it.id || i} className="hover:bg-gray-50/60">
                      <td className="px-4 py-3">
                        <p className="font-mono text-xs text-gray-800">{it.barcode || it.componentCode || '—'}</p>
                        <p className="text-xs text-gray-500">{it.itemType}</p>
                      </td>
                      <td className="px-4 py-3 font-semibold">{it.bloodGroupLabel || it.bloodGroup}</td>
                      <td className="px-4 py-3 text-gray-600">{formatDate(it.expiryDate)}</td>
                      <td className="px-4 py-3 text-gray-600">{it.daysUntilExpiry}</td>
                      <td className="px-4 py-3">
                        <span className={`text-[11px] font-semibold px-2 py-0.5 rounded-full border ${PRIORITY_TONE[it.priorityLevel] || PRIORITY_TONE.LOW}`}>
                          {it.priorityLevel}
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card>

        {/* FEFO recommendations */}
        <Card>
          <CardHeader>
            <div className="flex items-center gap-2">
              <Zap className="h-4 w-4 text-primary" />
              <h2 className="font-bold text-gray-800">FEFO Recommendations</h2>
            </div>
            <p className="text-xs text-gray-500 mt-1">Issue these units first.</p>
          </CardHeader>
          <CardContent>
            {fefoLoading ? (
              <div className="py-10 flex justify-center"><Loader2 className="h-8 w-8 text-primary animate-spin" /></div>
            ) : fefo.length === 0 ? (
              <p className="text-sm text-gray-500">No recommendations available right now.</p>
            ) : (
              <ul className="space-y-3">
                {fefo.map((f) => (
                  <li key={f.id} className="border border-gray-100 rounded-lg p-3">
                    <div className="flex items-start justify-between gap-2">
                      <div className="min-w-0">
                        <p className="font-mono text-xs text-gray-800 truncate">{f.barcode || `#${f.id}`}</p>
                        <p className="text-xs text-gray-500 mt-0.5">{f.itemType} · {f.bloodGroupLabel || f.bloodGroup}</p>
                      </div>
                      <span className={`text-[10px] font-semibold px-2 py-0.5 rounded-full border shrink-0 ${PRIORITY_TONE[f.priorityLevel] || PRIORITY_TONE.LOW}`}>
                        {f.priorityLevel}
                      </span>
                    </div>
                    <div className="flex items-center justify-between text-xs text-gray-600 mt-2">
                      <span>Expires {formatDate(f.expiryDate)}</span>
                      <span className="font-semibold">{f.daysUntilExpiry}d left</span>
                    </div>
                    {f.recommendation && (
                      <p className="text-xs text-gray-500 mt-1 italic">{f.recommendation}</p>
                    )}
                  </li>
                ))}
              </ul>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
