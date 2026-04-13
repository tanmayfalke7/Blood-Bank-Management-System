import React, { useEffect, useState } from 'react';
import { Search, UserCheck, UserX, ShieldCheck, Loader2 } from 'lucide-react';
import Card from '../../components/ui/Card';
import apiClient from '../../utils/apiClient';

const ROLE_STYLES = {
  ADMIN:      'bg-violet-100 text-violet-700',
  BLOOD_BANK: 'bg-blue-100 text-blue-700',
  DONOR:      'bg-emerald-100 text-emerald-700',
  HOSPITAL:   'bg-orange-100 text-orange-700',
};

const ROLES = ['ADMIN', 'BLOOD_BANK', 'DONOR', 'HOSPITAL'];

export default function UserManagement() {
  const [users, setUsers] = useState([]);
  const [filtered, setFiltered] = useState([]);
  const [search, setSearch] = useState('');
  const [roleFilter, setRoleFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(null);

  useEffect(() => {
    apiClient.get('/api/admin/users')
      .then(res => { setUsers(res.data?.data || []); setFiltered(res.data?.data || []); })
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    let result = users;
    if (roleFilter !== 'ALL') result = result.filter(u => (u.role || u.roles) === roleFilter);
    if (search) result = result.filter(u =>
      u.name?.toLowerCase().includes(search.toLowerCase()) ||
      u.username?.toLowerCase().includes(search.toLowerCase()) ||
      u.email?.toLowerCase().includes(search.toLowerCase())
    );
    setFiltered(result);
  }, [search, roleFilter, users]);

  const toggleStatus = async (id, currentActive) => {
    setActionLoading(id + '_status');
    try {
      await apiClient.put(`/api/admin/users/${id}/status`,
        { active: !currentActive }
      );
      setUsers(prev => prev.map(u => u.id === id ? { ...u, active: !currentActive } : u));
    } catch (e) { console.error(e); }
    finally { setActionLoading(null); }
  };

  const changeRole = async (id, newRole) => {
    setActionLoading(id + '_role');
    try {
      await apiClient.put(`/api/admin/users/${id}/role`,
        { role: newRole }
      );
      setUsers(prev => prev.map(u => u.id === id ? { ...u, role: newRole } : u));
    } catch (e) { console.error(e); }
    finally { setActionLoading(null); }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-gray-900">User Management</h1>
        <p className="text-sm text-gray-500 mt-1">Manage all platform users, roles, and access</p>
      </div>

      {/* Filters */}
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
          value={roleFilter}
          onChange={e => setRoleFilter(e.target.value)}
        >
          <option value="ALL">All Roles</option>
          {ROLES.map(r => <option key={r} value={r}>{r.replace('_', ' ')}</option>)}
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
                  <th className="px-5 py-3 text-left">User</th>
                  <th className="px-5 py-3 text-left">Role</th>
                  <th className="px-5 py-3 text-left">Status</th>
                  <th className="px-5 py-3 text-left">Change Role</th>
                  <th className="px-5 py-3 text-left">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {filtered.length === 0 && (
                  <tr><td colSpan={5} className="text-center text-gray-400 py-10">No users found</td></tr>
                )}
                {filtered.map(user => (
                  <tr key={user.id || user.userId} className="hover:bg-gray-50 transition-colors">
                    <td className="px-5 py-4">
                      <div className="flex items-center gap-3">
                        <div className="w-9 h-9 rounded-full bg-primary flex items-center justify-center text-white font-bold text-sm shrink-0">
                          {(user.name?.[0] || user.email?.[0] || user.username?.[0] || 'U').toUpperCase()}
                        </div>
                        <div>
                          <p className="font-semibold text-gray-800">{user.name || user.username || '—'}</p>
                          <p className="text-xs text-gray-400">{user.email || 'N/A'}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-5 py-4">
                      <span className={`px-2.5 py-1 rounded-full text-xs font-semibold ${ROLE_STYLES[user.role] || ROLE_STYLES[user.roles] || 'bg-gray-100 text-gray-600'}`}>
                        {(user.role || user.roles)?.replace('_', ' ') || '—'}
                      </span>
                    </td>
                    <td className="px-5 py-4">
                      <span className={`px-2.5 py-1 rounded-full text-xs font-semibold ${user.active ? 'bg-emerald-100 text-emerald-700' : 'bg-red-100 text-red-600'}`}>
                        {user.active ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                    <td className="px-5 py-4">
                      <select
                        value={user.role || user.roles || 'DONOR'}
                        onChange={e => changeRole(user.id || user.userId, e.target.value)}
                        disabled={actionLoading === `${user.id || user.userId}_role`}
                        className="text-xs border border-gray-200 rounded-lg px-2 py-1 bg-white focus:outline-none focus:ring-2 focus:ring-primary/20"
                      >
                        {ROLES.map(r => <option key={r} value={r}>{r.replace('_', ' ')}</option>)}
                      </select>
                    </td>
                    <td className="px-5 py-4">
                      <button
                        onClick={() => toggleStatus(user.id || user.userId, user.active)}
                        disabled={actionLoading === `${user.id || user.userId}_status`}
                        className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors ${
                          user.active
                            ? 'bg-red-50 text-red-600 hover:bg-red-100'
                            : 'bg-emerald-50 text-emerald-700 hover:bg-emerald-100'
                        }`}
                      >
                        {actionLoading === `${user.id || user.userId}_status`
                          ? <Loader2 className="w-3.5 h-3.5 animate-spin" />
                          : user.active ? <><UserX className="w-3.5 h-3.5" />Deactivate</> : <><UserCheck className="w-3.5 h-3.5" />Activate</>
                        }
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
