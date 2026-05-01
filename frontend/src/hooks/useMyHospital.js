import { useEffect, useState, useCallback } from 'react';
import apiClient from '../utils/apiClient';

/**
 * Fetches the Hospital record linked to the logged-in user.
 * Backend endpoint: GET /api/hospitals/my-hospital (HOSPITAL role).
 *
 * Returns { hospital, loading, error, refetch }.
 * `hospital` shape: { hospitalId, hospitalName, contactPerson, phone, address, user: {...} }
 */
export default function useMyHospital() {
  const [hospital, setHospital] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchHospital = useCallback(() => {
    setLoading(true);
    setError(null);
    return apiClient
      .get('/api/hospitals/my-hospital')
      .then((res) => {
        const payload = res.data?.data ?? res.data;
        setHospital(payload || null);
        return payload;
      })
      .catch((err) => {
        setError(err);
        return null;
      })
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    const timer = setTimeout(() => {
      fetchHospital();
    }, 0);
    return () => clearTimeout(timer);
  }, [fetchHospital]);

  return { hospital, loading, error, refetch: fetchHospital };
}
