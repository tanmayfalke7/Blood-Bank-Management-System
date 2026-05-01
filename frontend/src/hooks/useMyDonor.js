import { useCallback, useEffect, useState } from 'react';
import apiClient from '../utils/apiClient';
import { getUserEmail } from '../utils/auth';

/**
 * Fetches the Donor record linked to the logged-in user.
 * The backend has no `/api/donors/me` yet, so we call `getAllDonors`
 * and pick the one whose email matches the JWT. Not ideal, but safe
 * (users can only see donors via this endpoint; we just filter client-side).
 *
 * Returns { donor, loading, error, refetch }.
 */
export default function useMyDonor() {
  const email = getUserEmail();
  const [donor, setDonor] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchDonor = useCallback(() => {
    setLoading(true);
    setError(null);
    return apiClient
      .get('/api/donors/getAllDonors')
      .then((res) => {
        const payload = Array.isArray(res.data?.data)
          ? res.data.data
          : Array.isArray(res.data)
            ? res.data
            : [];
        const me = payload.find(
          (d) => d.email === email || d.user?.email === email || d.user?.username === email
        ) || null;
        setDonor(me);
        return me;
      })
      .catch((err) => {
        setError(err);
        return null;
      })
      .finally(() => setLoading(false));
  }, [email]);

  useEffect(() => {
    const timer = setTimeout(() => {
      fetchDonor();
    }, 0);
    return () => clearTimeout(timer);
  }, [fetchDonor]);

  return { donor, loading, error, refetch: fetchDonor };
}

/**
 * Donor eligibility helper.
 * Whole-blood donors become eligible 56 days after their last donation.
 * Backend also stores an `eligible` boolean which we respect (it may be
 * false for medical reasons beyond the 56-day rule).
 */
export function computeEligibility(donor) {
  const DAYS_BETWEEN = 56;
  const flaggedEligible = donor?.eligible !== false;

  if (!donor?.lastDonationDate) {
    return {
      status: flaggedEligible ? 'eligible' : 'ineligible',
      nextEligibleDate: null,
      daysRemaining: 0,
      lastDonationDate: null,
      reason: flaggedEligible ? null : 'Marked ineligible by blood bank staff.',
    };
  }

  const last = new Date(donor.lastDonationDate);
  if (Number.isNaN(last.getTime())) {
    return { status: flaggedEligible ? 'eligible' : 'ineligible', nextEligibleDate: null, daysRemaining: 0, lastDonationDate: null, reason: null };
  }

  const next = new Date(last);
  next.setDate(next.getDate() + DAYS_BETWEEN);
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const diffMs = next.getTime() - today.getTime();
  const daysRemaining = Math.max(0, Math.ceil(diffMs / (1000 * 60 * 60 * 24)));

  const clockSaysEligible = daysRemaining === 0;
  const status =
    flaggedEligible && clockSaysEligible ? 'eligible' :
    !flaggedEligible                    ? 'ineligible'
                                        : 'cooldown';

  return {
    status,
    nextEligibleDate: next.toISOString().slice(0, 10),
    daysRemaining,
    lastDonationDate: donor.lastDonationDate,
    reason: !flaggedEligible ? 'Marked ineligible by blood bank staff.' : null,
  };
}

export const BLOOD_GROUP_LABEL = {
  A_POSITIVE: 'A+', A_NEGATIVE: 'A-',
  B_POSITIVE: 'B+', B_NEGATIVE: 'B-',
  O_POSITIVE: 'O+', O_NEGATIVE: 'O-',
  AB_POSITIVE: 'AB+', AB_NEGATIVE: 'AB-',
};
