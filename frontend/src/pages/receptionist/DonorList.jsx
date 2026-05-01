import React, { useEffect, useState } from 'react';
import { CheckCircle2, Search, XCircle } from 'lucide-react';
import Card from '../../components/ui/Card';
import apiClient from '../../utils/apiClient';

const BLOOD_GROUPS = ['ALL', 'A+', 'A-', 'B+', 'B-', 'O+', 'O-', 'AB+', 'AB-'];

export default function DonorList() {
  const [donors, setDonors] = useState([]);
  const [search, setSearch] = useState('');
  const [bgFilter, setBgFilter] = useState('ALL');
  const [eligFilter, setEligFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [updatingId, setUpdatingId] = useState(null);

  useEffect(() => {
    apiClient.get('/api/donors/getAllDonors')
      .then(res => setDonors(Array.isArray(res.data) ? res.data : []))
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  let filtered = donors;
  if (bgFilter !== 'ALL') filtered = filtered.filter(d => d.bloodGroup === bgFilter);
  if (eligFilter === 'ELIGIBLE') filtered = filtered.filter(d => d.eligible !== false);
  if (eligFilter === 'INELIGIBLE') filtered = filtered.filter(d => d.eligible === false);
  if (search) filtered = filtered.filter(d =>
    (d.name || d.user?.username || '').toLowerCase().includes(search.toLowerCase()) ||
    (d.user?.email || '').toLowerCase().includes(search.toLowerCase())
  );

  const updateEligibility = async (donor, eligible) => {
    setUpdatingId(donor.donorId);
    try {
      const res = await apiClient.put(`/api/donors/updateDonor/${donor.donorId}`, { eligible });
      const updated = res.data?.data ?? res.data;
      setDonors(prev => prev.map(item => item.donorId === donor.donorId ? updated : item));
    } catch (err) {
      console.error(err);
    } finally {
      setUpdatingId(null);
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">Donor List</h1>
        <p className="text-sm text-gray-500 mt-1">All registered donors and eligibility status</p>
      </div>

      <div className="flex flex-col sm:flex-row gap-3">
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
          <input
            className="w-full pl-9 pr-4 py-2 text-sm border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary/30 bg-white"
            placeholder="Search by name or email..."
            value={search}
            onChange={e => setSearch(e.target.value)}
          />
        </div>
        <select
          className="px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-primary/30"
          value={bgFilter}
          onChange={e => setBgFilter(e.target.value)}
        >
          {BLOOD_GROUPS.map(g => <option key={g} value={g}>{g === 'ALL' ? 'All Blood Groups' : g}</option>)}
        </select>
        <select
          className="px-3 py-2 text-sm border border-gray-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-primary/30"
          value={eligFilter}
          onChange={e => setEligFilter(e.target.value)}
        >
          <option value="ALL">All Eligibility</option>
          <option value="ELIGIBLE">Eligible</option>
          <option value="INELIGIBLE">Ineligible</option>
        </select>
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
                  <th className="px-5 py-3 text-left">Donor</th>
                  <th className="px-5 py-3 text-left">Blood Group</th>
                  <th className="px-5 py-3 text-left">Eligibility</th>
                  <th className="px-5 py-3 text-left">Contact</th>
                  <th className="px-5 py-3 text-left">Last Donation</th>
                  <th className="px-5 py-3 text-left">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {filtered.length === 0 && (
                  <tr><td colSpan={6} className="text-center text-gray-400 py-10">No donors found</td></tr>
                )}
                {filtered.map((donor, idx) => (
                  <tr key={donor.donorId ?? idx} className="hover:bg-gray-50 transition-colors">
                    <td className="px-5 py-4">
                      <div className="flex items-center gap-3">
                        <div className="w-9 h-9 rounded-full bg-primary flex items-center justify-center text-white font-bold text-sm shrink-0">
                          {(donor.name || donor.user?.username || '?')[0].toUpperCase()}
                        </div>
                        <div>
                          <p className="font-semibold text-gray-800">{donor.name || donor.user?.username || '-'}</p>
                          <p className="text-xs text-gray-400">{donor.user?.email || '-'}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-5 py-4">
                      <div className="w-8 h-8 rounded-full bg-primary flex items-center justify-center">
                        <span className="text-xs font-bold text-white">{donor.bloodGroup || '-'}</span>
                      </div>
                    </td>
                    <td className="px-5 py-4">
                      <span className={`px-2.5 py-1 rounded-full text-xs font-semibold ${
                        donor.eligible !== false
                          ? 'bg-emerald-100 text-emerald-700'
                          : 'bg-red-100 text-red-600'
                      }`}>
                        {donor.eligible !== false ? 'Eligible' : 'Ineligible'}
                      </span>
                    </td>
                    <td className="px-5 py-4 text-gray-600">{donor.user?.phone || '-'}</td>
                    <td className="px-5 py-4 text-gray-500 text-xs">{donor.lastDonationDate || '-'}</td>
                    <td className="px-5 py-4">
                      <button
                        type="button"
                        disabled={updatingId === donor.donorId}
                        onClick={() => updateEligibility(donor, donor.eligible === false)}
                        className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors ${
                          donor.eligible !== false
                            ? 'bg-red-50 text-red-600 hover:bg-red-100'
                            : 'bg-emerald-50 text-emerald-700 hover:bg-emerald-100'
                        } disabled:opacity-60`}
                      >
                        {donor.eligible !== false ? (
                          <><XCircle className="w-3.5 h-3.5" /> Mark Ineligible</>
                        ) : (
                          <><CheckCircle2 className="w-3.5 h-3.5" /> Mark Eligible</>
                        )}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>
    </div>
  );
}
