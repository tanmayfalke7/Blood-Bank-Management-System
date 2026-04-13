import React, { useState, useEffect } from 'react';
import { Database, AlertCircle } from 'lucide-react';
import apiClient from '../utils/apiClient';

const InventoryPage = () => {
  const [inventory, setInventory] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    // Attempt to fetch public stats or inventory
    // Currently relying on home-stats as placeholder
    const fetchInventory = async () => {
      try {
        const response = await apiClient.get('/api/public/home-stats');
        if (response.data && response.data.data) {
          setInventory(response.data.data.bloodGroups || []);
        }
      } catch (err) {
        console.error(err);
        setError('Unable to load inventory data at this time.');
      } finally {
        setIsLoading(false);
      }
    };
    fetchInventory();
  }, []);

  return (
    <div className="flex-grow bg-secondary py-12 px-4 sm:px-6 lg:px-8 xl:px-16 w-full">
      <div className="max-w-7xl mx-auto w-full">
        <div className="text-center mb-12">
          <Database className="w-12 h-12 text-primary mx-auto mb-4" />
          <h1 className="text-4xl font-extrabold text-gray-900">Blood Inventory</h1>
          <p className="mt-4 text-xl text-gray-500">
            Current public snapshot of available blood units.
          </p>
        </div>

        {error && (
          <div className="mb-8 p-4 bg-red-50 rounded-lg flex items-center text-red-800 border border-red-200">
            <AlertCircle className="w-5 h-5 mr-3" />
            {error}
          </div>
        )}

        {isLoading ? (
          <div className="text-center py-20 text-gray-500">Loading inventory...</div>
        ) : (
          <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
            {inventory.map((item, idx) => (
              <div key={idx} className="bg-white rounded-xl shadow p-6 text-center border-t-4 border-primary">
                <div className="text-2xl font-bold text-gray-900 mb-2">{item.type}</div>
                <div className="text-4xl font-extrabold text-primary mb-2">{item.units} <span className="text-sm font-normal text-gray-500">units</span></div>
                <div className={`mt-3 inline-flex px-3 py-1 rounded-full text-xs font-medium capitalize ${
                  item.status === 'sufficient' ? 'bg-emerald-100 text-emerald-800' :
                  item.status === 'low' ? 'bg-amber-100 text-amber-800' :
                  'bg-red-100 text-red-800'
                }`}>
                  {item.status}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default InventoryPage;
