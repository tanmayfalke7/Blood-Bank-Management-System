import React, { useCallback, useEffect, useState } from 'react';
import { Plus, Pencil, Trash2, X, Check } from 'lucide-react';
import Card from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import apiClient from '../../utils/apiClient';
import { useToast } from '../../components/ui/ToastProvider';

const BLOOD_GROUPS = ['A+', 'A-', 'B+', 'B-', 'O+', 'O-', 'AB+', 'AB-'];

const EMPTY_FORM = { bloodGroup: 'A+', units: '', expiryDate: '' };

export default function InventoryManagement() {
  const toast = useToast();
  const [inventory, setInventory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(null); // null | 'add' | 'edit'
  const [editTarget, setEditTarget] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [deleteId, setDeleteId] = useState(null);

  const fetchInventory = useCallback(() => {
    setLoading(true);
    apiClient.get('/api/admin/inventory?page=0&size=10')
      .then(res => { setInventory(res.data?.data || []); })
      .catch(() => toast.error('Failed to load inventory.'))
      .finally(() => setLoading(false));
  }, [toast]);

  useEffect(() => {
    const timer = setTimeout(() => {
      fetchInventory();
    }, 0);
    return () => clearTimeout(timer);
  }, [fetchInventory]);

  const openAdd = () => { setForm(EMPTY_FORM); setEditTarget(null); setModal('add'); };
  const openEdit = (inv) => {
      setForm({
    bloodGroup: inv.bloodGroup,
    units: inv.quantityUnits ?? '',
    expiryDate: inv.expiryDate || ''
  });
    setEditTarget(inv.inventoryId);
    setModal('edit');
  };
  const closeModal = () => { setModal(null); setEditTarget(null); setSaving(false); };

const handleSave = async () => {
  if (!form.expiryDate) {
    toast.error('Expiry date is required.');
    return;
  }
  if (!form.units || Number(form.units) <= 0) {
    toast.error('Please enter a valid number of units.');
    return;
  }

  setSaving(true);
  try {
    const payload = {
      bloodGroup: form.bloodGroup,
      quantityUnits: Number(form.units),
      expiryDate: form.expiryDate,
    };

    if (modal === 'add') {
      await apiClient.post('/api/admin/inventory', payload);
      toast.success('Inventory added.');
    } else {
      await apiClient.put(`/api/admin/inventory/${editTarget}`, payload);
      toast.success('Inventory updated.');
    }

    closeModal();
    fetchInventory();
  } catch (e) {
    console.error(e);
    toast.error('Could not save inventory. Please try again.');
    setSaving(false);
  }
};

  const handleDelete = async (id) => {
    setDeleteId(id);
    try {
      await apiClient.delete(`/api/admin/inventory/${id}`);
      setInventory(prev => prev.filter(i => i.inventoryId !== id));
      toast.success('Inventory record deleted.');
    } catch (e) {
      console.error(e);
      toast.error('Could not delete record.');
    }
    finally { setDeleteId(null); }
  };

  const getStatusColor = (units) =>
    units > 10 ? 'bg-emerald-100 text-emerald-700 border-emerald-200'
    : units > 0 ? 'bg-amber-100 text-amber-700 border-amber-200'
    : 'bg-red-100 text-red-600 border-red-200';

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-extrabold text-gray-900">Inventory Management</h1>
          <p className="text-sm text-gray-500 mt-1">Track and manage blood unit inventory</p>
        </div>
        <Button variant="primary" onClick={openAdd} className="flex items-center gap-2">
          <Plus className="w-4 h-4" /> Add Inventory
        </Button>
      </div>

      {/* Blood Group Grid Cards */}
      {loading ? (
        <div className="flex items-center justify-center py-20">
          <div className="animate-spin rounded-full h-10 w-10 border-4 border-primary border-t-transparent" />
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          {inventory.length === 0 && (
            <div className="col-span-4 text-center text-gray-400 py-16 bg-white rounded-xl border border-gray-200">
              No inventory records found. Add one to get started.
            </div>
          )}
          {inventory.map(inv => {
            const units = inv.quantityUnits ?? 0;
            return (
              <Card key={inv.inventoryId} hoverable>
                <div className="p-5">
                  <div className="flex items-start justify-between mb-4">
                    <div className="w-14 h-14 rounded-2xl bg-primary flex items-center justify-center">
                      <span className="text-xl font-extrabold text-white">{inv.bloodGroup}</span>
                    </div>
                    <div className="flex gap-1">
                      <button onClick={() => openEdit(inv)} className="p-1.5 text-gray-400 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition-colors">
                        <Pencil className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => handleDelete(inv.inventoryId)}
                        disabled={deleteId === inv.inventoryId}
                        className="p-1.5 text-gray-400 hover:text-red-600 hover:bg-red-50 rounded-lg transition-colors"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  </div>
                  <p className="text-3xl font-bold text-gray-900">{units}</p>
                  <p className="text-xs text-gray-500 mb-3">Units Available</p>
                  <span className={`text-xs px-2.5 py-1 rounded-full font-semibold border ${getStatusColor(units)}`}>
                    {units > 10 ? 'Sufficient' : units > 0 ? 'Low Stock' : 'Critical'}
                  </span>
                  {inv.expiryDate && (
                    <p className="mt-2 text-xs text-gray-400">Exp: {inv.expiryDate}</p>
                  )}
                </div>
              </Card>
            );
          })}
        </div>
      )}

      {/* Modal */}
      {modal && (
        <div className="fixed inset-0 bg-black/40 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-md">
            <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100">
              <h3 className="font-bold text-gray-900">{modal === 'add' ? 'Add Inventory' : 'Edit Inventory'}</h3>
              <button onClick={closeModal} className="p-1 text-gray-400 hover:text-gray-600 rounded-lg">
                <X className="w-5 h-5" />
              </button>
            </div>
            <div className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Blood Group</label>
                <select
                  className="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary/30 bg-white"
                  value={form.bloodGroup}
                  onChange={e => setForm(f => ({ ...f, bloodGroup: e.target.value }))}
                >
                  {BLOOD_GROUPS.map(g => <option key={g} value={g}>{g}</option>)}
                </select>
              </div>
              <Input
                label="Units"
                type="number"
                value={form.units}
                placeholder="Enter number of units"
                onChange={e => setForm(f => ({ ...f, units: e.target.value }))}
              />
              <Input
                label="Expiry Date"
                type="date"
                value={form.expiryDate}
                onChange={e => setForm(f => ({ ...f, expiryDate: e.target.value }))}
              />
            </div>
            <div className="px-6 py-4 border-t border-gray-100 flex justify-end gap-3">
              <button onClick={closeModal} className="px-4 py-2 text-sm font-medium text-gray-600 hover:bg-gray-100 rounded-lg transition-colors">
                Cancel
              </button>
              <Button variant="primary" onClick={handleSave} disabled={saving} className="flex items-center gap-2">
                <Check className="w-4 h-4" /> {saving ? 'Saving...' : 'Save'}
              </Button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
