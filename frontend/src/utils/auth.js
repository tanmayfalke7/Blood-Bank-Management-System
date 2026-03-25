/**
 * Auth Utilities for RedCatalyst BBMS
 * Helpers for JWT token management and role extraction
 */

/** Read raw access token from localStorage */
export const getToken = () => localStorage.getItem('accessToken');

/** Remove both tokens — effectively logout */
export const logout = () => {
  localStorage.removeItem('accessToken');
  localStorage.removeItem('refreshToken');
};

/** Return true if a token exists (basic check) */
export const isAuthenticated = () => !!getToken();

/**
 * Decode the JWT payload (no signature verification — client-side only).
 * Returns the parsed payload object, or null on failure.
 */
export const decodeToken = () => {
  const token = getToken();
  if (!token) return null;
  try {
    const base64Url = token.split('.')[1];
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    );
    return JSON.parse(jsonPayload);
  } catch {
    return null;
  }
};

/**
 * Extract the user's role from the JWT.
 * Spring Security stores roles as "ROLE_ADMIN", "ROLE_BLOOD_BANK", etc.
 * Returns the clean role string: "ADMIN", "BLOOD_BANK", "DONOR", "HOSPITAL"
 */
export const getUserRole = () => {
  const payload = decodeToken();
  if (!payload) return null;
  // Spring puts roles in "roles" or "authorities" array, or as a claim
  const roles = payload.roles || payload.authorities || [];
  if (Array.isArray(roles) && roles.length > 0) {
    const role = roles[0];
    return typeof role === 'string'
      ? role.replace('ROLE_', '')
      : role.authority?.replace('ROLE_', '') || null;
  }
  // Fallback: role as a string claim
  if (payload.role) return payload.role.replace('ROLE_', '');
  return null;
};

/** Get user email from token */
export const getUserEmail = () => {
  const payload = decodeToken();
  return payload?.sub || payload?.email || null;
};

/** Returns the dashboard path for a given role */
export const getDashboardPath = (role) => {
  switch (role) {
    case 'ADMIN':       return '/dashboard/admin';
    case 'BLOOD_BANK':  return '/dashboard/receptionist';
    case 'DONOR':       return '/dashboard/donor';
    case 'HOSPITAL':    return '/dashboard/hospital';
    default:            return '/';
  }
};

/** Returns axios-compatible Authorization header object */
export const getAuthHeaders = () => ({
  Authorization: `Bearer ${getToken()}`,
});
