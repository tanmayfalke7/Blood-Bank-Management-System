import React, { useCallback, useEffect, useMemo, useState } from 'react';
import {
  BarChart3, Download, Loader2, Droplets, PackageCheck, Archive, Trash2,
  ArrowLeftRight, TrendingUp, CalendarClock, AlertTriangle,
} from 'lucide-react';
import Card, { CardContent, CardHeader } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';

const todayISO = () => new Date().toISOString().slice(0, 10);
const daysAgoISO = (n) => new Date(Date.now() - n * 86400000).toISOString().slice(0, 10);

const TABS = [
  { key: 'collection',   label: 'Collection',    icon: Droplets },
  { key: 'issue',        label: 'Issue',         icon: PackageCheck },
  { key: 'stockSummary', label: 'Stock Summary', icon: Archive },
  { key: 'utilization',  label: 'Utilization',   icon: TrendingUp },
  { key: 'trends',       label: 'Trends',        icon: BarChart3 },
];

const PERIODS = ['DAILY', 'WEEKLY', 'MONTHLY', 'YEARLY'];

/* ---------- utilities ---------- */

const downloadCSV = (rows, filename) => {
  const csv = rows
    .map((row) =>
      row.map((cell) => {
        const s = cell == null ? '' : String(cell);
        return /[",\n]/.test(s) ? `"${s.replace(/"/g, '""')}"` : s;
      }).join(',')
    ).join('\n');
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 500);
};

const StatTile = ({ icon: Icon, label, value, tone = 'bg-highlight text-primary', hint }) => (
  <Card>
    <CardContent>
      <div className="flex items-center gap-3 mb-2">
        <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${tone}`}>
          <Icon className="w-5 h-5" />
        </div>
        <span className="text-xs font-semibold uppercase tracking-wide text-gray-500">{label}</span>
      </div>
      <p className="text-2xl font-bold text-gray-900">{value ?? '—'}</p>
      {hint && <p className="text-xs text-gray-500 mt-1">{hint}</p>}
    </CardContent>
  </Card>
);

const CategoryBar = ({ label, count, max }) => {
  const pct = max > 0 ? Math.round((count / max) * 100) : 0;
  return (
    <li>
      <div className="flex items-center justify-between text-sm">
        <span className="font-medium text-gray-700">{String(label).replace(/_/g, ' ')}</span>
        <span className="font-semibold text-gray-800">{count}</span>
      </div>
      <div className="mt-1 h-1.5 bg-gray-100 rounded-full overflow-hidden">
        <div className="h-full bg-primary" style={{ width: `${pct}%` }} />
      </div>
    </li>
  );
};

/** Minimal inline SVG line chart. */
const LineChart = ({ points, height = 80, color = '#DC2626', fill = 'rgba(220,38,38,0.1)' }) => {
  if (!points || points.length === 0) {
    return <div className="text-xs text-gray-400 py-6 text-center">No data.</div>;
  }
  const width = 300;
  const max = Math.max(...points.map((p) => p.value), 1);
  const step = points.length > 1 ? width / (points.length - 1) : 0;
  const coords = points.map((p, i) => [i * step, height - (p.value / max) * (height - 8) - 4]);
  const poly = coords.map(([x, y]) => `${x},${y}`).join(' ');
  const area = `0,${height} ${poly} ${width},${height}`;
  return (
    <svg viewBox={`0 0 ${width} ${height}`} className="w-full" preserveAspectRatio="none">
      <polyline points={area} fill={fill} stroke="none" />
      <polyline points={poly} fill="none" stroke={color} strokeWidth={2} strokeLinecap="round" strokeLinejoin="round" />
      {coords.map(([x, y], i) => (
        <circle key={i} cx={x} cy={y} r={2.5} fill={color} />
      ))}
    </svg>
  );
};

/* ---------- tab components ---------- */

const CollectionTab = ({ data, date, setDate, loading }) => {
  if (loading) return <LoadingRow />;
  if (!data) return <EmptyRow />;
  const byGroup = Object.entries(data.collectionsByBloodGroup || {});
  const byType = Object.entries(data.collectionsByDonorType || {});
  const maxG = Math.max(...byGroup.map(([, v]) => v), 1);
  const maxT = Math.max(...byType.map(([, v]) => v), 1);

  return (
    <div className="space-y-6">
      <DateBar>
        <DateInput label="Report Date" value={date} onChange={setDate} />
      </DateBar>
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatTile icon={Droplets}     label="Units Collected" value={data.totalUnitsCollected} />
        <StatTile icon={PackageCheck} label="Total Volume (ml)" value={data.totalVolumeMl} tone="bg-sky-100 text-sky-700" />
        <StatTile icon={TrendingUp}   label="Avg Vol / Unit" value={data.averageVolumePerUnit != null ? Math.round(data.averageVolumePerUnit) : '—'} tone="bg-indigo-100 text-indigo-700" />
        <StatTile icon={BarChart3}    label="Donors" value={`${data.actualDonations ?? 0} / ${data.eligibleDonors ?? 0}`} hint="Actual / Eligible" tone="bg-emerald-100 text-emerald-700" />
      </div>
      <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
        <BarCard title="By Blood Group" rows={byGroup} max={maxG} empty="No collections by group." />
        <BarCard title="By Donor Type"   rows={byType}  max={maxT} empty="No donor-type data." />
      </div>
    </div>
  );
};

const IssueTab = ({ data, date, setDate, loading }) => {
  if (loading) return <LoadingRow />;
  if (!data) return <EmptyRow />;
  const byGroup = Object.entries(data.issuesByBloodGroup || {});
  const byComp  = Object.entries(data.issuesByComponentType || {});
  const maxG = Math.max(...byGroup.map(([, v]) => v), 1);
  const maxC = Math.max(...byComp.map(([, v]) => v), 1);

  return (
    <div className="space-y-6">
      <DateBar>
        <DateInput label="Report Date" value={date} onChange={setDate} />
      </DateBar>
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatTile icon={PackageCheck} label="Units Issued"       value={data.totalUnitsIssued} />
        <StatTile icon={Droplets}     label="Components Issued"  value={data.totalComponentsIssued} tone="bg-sky-100 text-sky-700" />
        <StatTile icon={ArrowLeftRight} label="Total Volume (ml)" value={data.totalVolumeMl} tone="bg-indigo-100 text-indigo-700" />
        <StatTile icon={AlertTriangle} label="Emergency / Scheduled" value={`${data.emergencyIssues ?? 0} / ${data.scheduledIssues ?? 0}`} tone="bg-red-100 text-red-700" />
      </div>
      <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
        <BarCard title="By Blood Group"    rows={byGroup} max={maxG} empty="Nothing issued for this date." />
        <BarCard title="By Component Type" rows={byComp}  max={maxC} empty="No component-type issues." />
      </div>
    </div>
  );
};

const StockSummaryTab = ({ data, loading }) => {
  if (loading) return <LoadingRow />;
  if (!data) return <EmptyRow />;
  const byGroup = Object.entries(data.stockByBloodGroup || {});
  const byComp  = Object.entries(data.stockByComponentType || {});
  const maxG = Math.max(...byGroup.map(([, v]) => v), 1);
  const maxC = Math.max(...byComp.map(([, v]) => v), 1);

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-2 lg:grid-cols-5 gap-4">
        <StatTile icon={Archive}       label="Total Units"     value={data.totalBloodUnits} />
        <StatTile icon={Droplets}      label="Components"      value={data.totalComponents} tone="bg-sky-100 text-sky-700" />
        <StatTile icon={PackageCheck}  label="Available"       value={data.availableUnits} tone="bg-emerald-100 text-emerald-700" />
        <StatTile icon={CalendarClock} label="Reserved"        value={data.reservedUnits} tone="bg-indigo-100 text-indigo-700" />
        <StatTile icon={TrendingUp}    label="Issued"          value={data.issuedUnits} tone="bg-blue-100 text-blue-700" />
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
        <BarCard title="Stock by Blood Group"    rows={byGroup} max={maxG} empty="No stock data." />
        <BarCard title="Stock by Component Type" rows={byComp}  max={maxC} empty="No component data." />
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
        <Card>
          <CardHeader>
            <div className="flex items-center gap-2">
              <AlertTriangle className="h-4 w-4 text-amber-600" />
              <h3 className="font-bold text-gray-800">Low Stock Items</h3>
              <span className="text-xs font-semibold px-2 py-0.5 rounded-full bg-amber-100 text-amber-700">{(data.lowStockItems || []).length}</span>
            </div>
          </CardHeader>
          <CardContent>
            {(data.lowStockItems || []).length === 0 ? (
              <p className="text-sm text-gray-500">No items below threshold.</p>
            ) : (
              <ul className="space-y-2 text-sm">
                {data.lowStockItems.map((it, i) => (
                  <li key={i} className="flex items-center justify-between border border-amber-100 bg-amber-50/40 rounded-lg px-3 py-2">
                    <span className="font-semibold text-gray-800">{it.bloodGroup || it.componentTypeName || '—'}</span>
                    <span className="text-xs text-amber-700">
                      {it.currentQuantity ?? 0} / threshold {it.minThreshold ?? '—'}
                    </span>
                  </li>
                ))}
              </ul>
            )}
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <div className="flex items-center gap-2">
              <CalendarClock className="h-4 w-4 text-red-600" />
              <h3 className="font-bold text-gray-800">Expiring Soon</h3>
              <span className="text-xs font-semibold px-2 py-0.5 rounded-full bg-red-100 text-red-700">{(data.expiringItems || []).length}</span>
            </div>
          </CardHeader>
          <CardContent>
            {(data.expiringItems || []).length === 0 ? (
              <p className="text-sm text-gray-500">Nothing about to expire.</p>
            ) : (
              <ul className="space-y-2 text-sm">
                {data.expiringItems.slice(0, 8).map((it, i) => (
                  <li key={i} className="flex items-center justify-between border border-red-100 bg-red-50/40 rounded-lg px-3 py-2">
                    <div className="min-w-0">
                      <p className="font-mono text-xs text-gray-800">{it.barcode || it.componentCode || '—'}</p>
                      <p className="text-xs text-gray-500 truncate">{it.bloodGroup || it.componentType || ''}</p>
                    </div>
                    <span className="text-xs font-semibold text-red-700 shrink-0">{it.daysUntilExpiry ?? '?'}d left</span>
                  </li>
                ))}
              </ul>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  );
};

const UtilizationTab = ({ data, range, setRange, loading }) => {
  if (loading) return <LoadingRow />;
  if (!data) return <EmptyRow />;
  const totalIO = Math.max(
    (data.totalCollected || 0) + (data.totalIssued || 0) + (data.totalWasted || 0) + (data.totalTransferredOut || 0) + (data.totalTransferredIn || 0),
    1
  );
  const flowRows = [
    ['Collected',       data.totalCollected || 0,       'bg-emerald-500'],
    ['Issued',          data.totalIssued || 0,          'bg-blue-500'],
    ['Wasted',          data.totalWasted || 0,          'bg-red-500'],
    ['Transferred In',  data.totalTransferredIn || 0,   'bg-sky-500'],
    ['Transferred Out', data.totalTransferredOut || 0,  'bg-violet-500'],
  ];

  return (
    <div className="space-y-6">
      <DateBar>
        <DateInput label="From" value={range.start} onChange={v => setRange(r => ({ ...r, start: v }))} />
        <DateInput label="To"   value={range.end}   onChange={v => setRange(r => ({ ...r, end: v }))} />
      </DateBar>
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatTile icon={TrendingUp}    label="Utilization Rate" value={data.utilizationRate != null ? `${Math.round(Number(data.utilizationRate))}%` : '—'} tone="bg-emerald-100 text-emerald-700" />
        <StatTile icon={Trash2}        label="Wastage Rate"     value={data.wastageRate != null ? `${Math.round(Number(data.wastageRate))}%` : '—'} tone="bg-red-100 text-red-700" />
        <StatTile icon={Archive}       label="Current Stock"    value={data.currentStock} />
        <StatTile icon={CalendarClock} label="Expired"          value={data.expiredUnits} tone="bg-amber-100 text-amber-700" />
      </div>

      <Card>
        <CardHeader>
          <h3 className="font-bold text-gray-800">Flow during the period</h3>
        </CardHeader>
        <CardContent>
          <ul className="space-y-3">
            {flowRows.map(([label, val, color]) => {
              const pct = Math.round((val / totalIO) * 100);
              return (
                <li key={label}>
                  <div className="flex items-center justify-between text-sm">
                    <span className="font-medium text-gray-700">{label}</span>
                    <span className="font-semibold text-gray-800">{val} <span className="text-gray-400 font-normal">({pct}%)</span></span>
                  </div>
                  <div className="mt-1 h-2 bg-gray-100 rounded-full overflow-hidden">
                    <div className={`h-full ${color}`} style={{ width: `${pct}%` }} />
                  </div>
                </li>
              );
            })}
          </ul>
        </CardContent>
      </Card>
    </div>
  );
};

const TrendsTab = ({ data, range, setRange, period, setPeriod, loading }) => {
  const normalize = (list) =>
    (Array.isArray(list) ? list : []).map((p) => ({
      label: p.label ?? p.date ?? '',
      value: Number(p.value ?? p.count ?? 0),
    }));

  return (
    <div className="space-y-6">
      <DateBar>
        <DateInput label="From" value={range.start} onChange={v => setRange(r => ({ ...r, start: v }))} />
        <DateInput label="To"   value={range.end}   onChange={v => setRange(r => ({ ...r, end: v }))} />
        <div>
          <label className="block text-xs font-semibold text-gray-500 uppercase tracking-wide mb-1">Period</label>
          <select className="px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white" value={period} onChange={e => setPeriod(e.target.value)}>
            {PERIODS.map(p => <option key={p} value={p}>{p}</option>)}
          </select>
        </div>
      </DateBar>

      {loading ? <LoadingRow /> : !data ? <EmptyRow /> : (
        <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
          <TrendCard title="Collections" color="#10B981" fill="rgba(16,185,129,0.12)" points={normalize(data.collectionTrend)} />
          <TrendCard title="Issues"      color="#2563EB" fill="rgba(37,99,235,0.12)"  points={normalize(data.issueTrend)} />
          <TrendCard title="Wastage"     color="#DC2626" fill="rgba(220,38,38,0.12)"  points={normalize(data.wastageTrend)} />
          <TrendCard title="Stock"       color="#7C3AED" fill="rgba(124,58,237,0.12)" points={normalize(data.stockTrend)} />
        </div>
      )}
    </div>
  );
};

/* ---------- small shared bits ---------- */

const DateBar = ({ children }) => (
  <div className="bg-white border border-gray-200 rounded-xl px-4 py-3 flex flex-wrap items-end gap-4">
    {children}
  </div>
);

const DateInput = ({ label, value, onChange }) => (
  <div>
    <label className="block text-xs font-semibold text-gray-500 uppercase tracking-wide mb-1">{label}</label>
    <input type="date" value={value} onChange={(e) => onChange(e.target.value)} className="px-3 py-2 text-sm border border-gray-200 rounded-lg" />
  </div>
);

const BarCard = ({ title, rows, max, empty }) => (
  <Card>
    <CardHeader><h3 className="font-bold text-gray-800">{title}</h3></CardHeader>
    <CardContent>
      {rows.length === 0 ? (
        <p className="text-sm text-gray-500">{empty}</p>
      ) : (
        <ul className="space-y-3">
          {rows.map(([k, v]) => <CategoryBar key={k} label={k} count={v} max={max} />)}
        </ul>
      )}
    </CardContent>
  </Card>
);

const TrendCard = ({ title, points, color, fill }) => (
  <Card>
    <CardHeader className="flex items-center justify-between">
      <h3 className="font-bold text-gray-800">{title}</h3>
      <span className="text-xs text-gray-400">{points.length} points</span>
    </CardHeader>
    <CardContent>
      <LineChart points={points} color={color} fill={fill} />
      <div className="mt-3 grid grid-cols-3 sm:grid-cols-6 gap-1 text-[10px] text-gray-400 text-center">
        {points.slice(0, 6).map((p, i) => <span key={i} className="truncate">{p.label}</span>)}
      </div>
    </CardContent>
  </Card>
);

const LoadingRow = () => (
  <div className="py-20 flex items-center justify-center">
    <Loader2 className="h-10 w-10 text-primary animate-spin" />
  </div>
);
const EmptyRow = () => (
  <Card><CardContent className="py-16 text-center text-sm text-gray-500">No data for this selection.</CardContent></Card>
);

/* ---------- main page ---------- */

export default function Reports() {
  const toast = useToast();
  const [tab, setTab] = useState('collection');

  // Per-tab state
  const [collectionDate, setCollectionDate] = useState(todayISO());
  const [issueDate, setIssueDate]           = useState(todayISO());
  const [utilRange, setUtilRange]           = useState({ start: daysAgoISO(30), end: todayISO() });
  const [trendsRange, setTrendsRange]       = useState({ start: daysAgoISO(90), end: todayISO() });
  const [trendsPeriod, setTrendsPeriod]     = useState('WEEKLY');

  // Per-tab data
  const [collection, setCollection] = useState(null);
  const [issue, setIssue] = useState(null);
  const [stockSummary, setStockSummary] = useState(null);
  const [utilization, setUtilization] = useState(null);
  const [trends, setTrends] = useState(null);
  const [loading, setLoading] = useState(false);

  const loadTab = useCallback(() => {
    setLoading(true);
    const done = (setter) => (res) => setter(res.data?.data ?? res.data);
    const fail = () => toast.error('Could not load report.');

    let req;
    if (tab === 'collection')   req = apiClient.get(`/api/bloodbank/reports/daily-collection?reportDate=${collectionDate}`).then(done(setCollection), fail);
    else if (tab === 'issue')   req = apiClient.get(`/api/bloodbank/reports/daily-issue?reportDate=${issueDate}`).then(done(setIssue), fail);
    else if (tab === 'stockSummary') req = apiClient.get('/api/bloodbank/reports/stock-summary').then(done(setStockSummary), fail);
    else if (tab === 'utilization')  req = apiClient.get(`/api/bloodbank/reports/utilization?startDate=${utilRange.start}&endDate=${utilRange.end}`).then(done(setUtilization), fail);
    else if (tab === 'trends')       req = apiClient.get(`/api/bloodbank/reports/trends?startDate=${trendsRange.start}&endDate=${trendsRange.end}&period=${trendsPeriod}`).then(done(setTrends), fail);
    Promise.resolve(req).finally(() => setLoading(false));
  }, [tab, collectionDate, issueDate, utilRange, trendsRange, trendsPeriod, toast]);

  useEffect(() => {
    const timer = setTimeout(() => {
      loadTab();
    }, 0);
    return () => clearTimeout(timer);
  }, [loadTab]);

  const handleExport = () => {
    try {
      if (tab === 'collection' && collection) {
        const rows = [['Report Date', 'Total Units Collected', 'Total Volume (ml)', 'Avg Vol/Unit', 'Eligible Donors', 'Actual Donations']];
        rows.push([collection.reportDate, collection.totalUnitsCollected, collection.totalVolumeMl, collection.averageVolumePerUnit, collection.eligibleDonors, collection.actualDonations]);
        rows.push([]); rows.push(['By Blood Group', 'Count']);
        Object.entries(collection.collectionsByBloodGroup || {}).forEach(([k, v]) => rows.push([k, v]));
        rows.push([]); rows.push(['By Donor Type', 'Count']);
        Object.entries(collection.collectionsByDonorType || {}).forEach(([k, v]) => rows.push([k, v]));
        downloadCSV(rows, `collection-report-${collectionDate}.csv`);
      } else if (tab === 'issue' && issue) {
        const rows = [['Report Date', 'Units Issued', 'Components Issued', 'Total Volume (ml)', 'Emergency', 'Scheduled']];
        rows.push([issue.reportDate, issue.totalUnitsIssued, issue.totalComponentsIssued, issue.totalVolumeMl, issue.emergencyIssues, issue.scheduledIssues]);
        rows.push([]); rows.push(['By Blood Group', 'Count']);
        Object.entries(issue.issuesByBloodGroup || {}).forEach(([k, v]) => rows.push([k, v]));
        rows.push([]); rows.push(['By Component Type', 'Count']);
        Object.entries(issue.issuesByComponentType || {}).forEach(([k, v]) => rows.push([k, v]));
        downloadCSV(rows, `issue-report-${issueDate}.csv`);
      } else if (tab === 'stockSummary' && stockSummary) {
        const rows = [['Metric', 'Value']];
        rows.push(['Total Units', stockSummary.totalBloodUnits], ['Components', stockSummary.totalComponents],
                  ['Available', stockSummary.availableUnits], ['Reserved', stockSummary.reservedUnits], ['Issued', stockSummary.issuedUnits]);
        rows.push([]); rows.push(['Blood Group', 'Stock']);
        Object.entries(stockSummary.stockByBloodGroup || {}).forEach(([k, v]) => rows.push([k, v]));
        rows.push([]); rows.push(['Component Type', 'Stock']);
        Object.entries(stockSummary.stockByComponentType || {}).forEach(([k, v]) => rows.push([k, v]));
        downloadCSV(rows, `stock-summary-${todayISO()}.csv`);
      } else if (tab === 'utilization' && utilization) {
        const rows = [['Metric', 'Value']];
        Object.entries(utilization).forEach(([k, v]) => rows.push([k, typeof v === 'object' ? JSON.stringify(v) : v]));
        downloadCSV(rows, `utilization-${utilRange.start}_to_${utilRange.end}.csv`);
      } else if (tab === 'trends' && trends) {
        const rows = [['Series', 'Label', 'Value', 'Category']];
        ['collectionTrend', 'issueTrend', 'wastageTrend', 'stockTrend'].forEach((series) => {
          (trends[series] || []).forEach((p) => rows.push([series, p.label, p.value, p.category ?? '']));
        });
        downloadCSV(rows, `trends-${trendsRange.start}_to_${trendsRange.end}.csv`);
      } else {
        toast.info?.('Nothing to export yet — wait for data to load.');
        return;
      }
      toast.success('Report exported.');
    } catch {
      toast.error('Could not export report.');
    }
  };

  const canExport = useMemo(() => {
    if (tab === 'collection')   return !!collection;
    if (tab === 'issue')        return !!issue;
    if (tab === 'stockSummary') return !!stockSummary;
    if (tab === 'utilization')  return !!utilization;
    if (tab === 'trends')       return !!trends;
    return false;
  }, [tab, collection, issue, stockSummary, utilization, trends]);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold text-gray-900">Reports & Analytics</h1>
          <p className="text-sm text-gray-500 mt-1">
            Operational dashboards for collection, issue, stock, utilisation and long-term trends.
          </p>
        </div>
        <Button variant="outline" onClick={handleExport} disabled={!canExport} className="flex items-center gap-2">
          <Download className="w-4 h-4" /> Export CSV
        </Button>
      </div>

      {/* Tabs */}
      <div className="flex flex-wrap gap-2 border-b border-gray-100 pb-2">
        {TABS.map((t) => {
          const Icon = t.icon;
          const active = tab === t.key;
          return (
            <button
              key={t.key}
              onClick={() => setTab(t.key)}
              className={`inline-flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-semibold transition-colors ${
                active ? 'bg-primary text-white' : 'bg-white text-gray-600 border border-gray-200 hover:border-primary/40'
              }`}
            >
              <Icon className="w-4 h-4" /> {t.label}
            </button>
          );
        })}
      </div>

      {/* Tab content */}
      {tab === 'collection'   && <CollectionTab data={collection} date={collectionDate} setDate={setCollectionDate} loading={loading} />}
      {tab === 'issue'        && <IssueTab      data={issue}      date={issueDate}      setDate={setIssueDate}      loading={loading} />}
      {tab === 'stockSummary' && <StockSummaryTab data={stockSummary} loading={loading} />}
      {tab === 'utilization'  && <UtilizationTab  data={utilization} range={utilRange}     setRange={setUtilRange}    loading={loading} />}
      {tab === 'trends'       && <TrendsTab       data={trends}      range={trendsRange}   setRange={setTrendsRange}  period={trendsPeriod} setPeriod={setTrendsPeriod} loading={loading} />}
    </div>
  );
}
