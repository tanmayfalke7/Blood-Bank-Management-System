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
 * JWT claim structure: { role: "ADMIN", ... }
 * Returns the clean role string: "ADMIN", "BLOOD_BANK", "DONOR", "HOSPITAL", "RECEPTIONIST"
 * SAFE: Always returns a valid string or null, never undefined
 */
export const getUserRole = () => {
  const payload = decodeToken();
  if (!payload) return null;
  
  // Backend stores role as a single claim (not an array)
  if (payload.role) {
    const role = String(payload.role).toUpperCase().replace('ROLE_', '');
    // Validate it's a known role
    const validRoles = ['ADMIN', 'BLOOD_BANK', 'DONOR', 'HOSPITAL', 'RECEPTIONIST'];
    return validRoles.includes(role) ? role : null;
  }
  
  // Fallback: check for roles array (Spring Security standard)
  const roles = payload.roles || payload.authorities || [];
  if (Array.isArray(roles) && roles.length > 0) {
    const role = roles[0];
    let roleStr;
    if (typeof role === 'string') {
      roleStr = role;
    } else if (role && role.authority) {
      roleStr = role.authority;
    } else {
      return null;
    }
    roleStr = String(roleStr).toUpperCase().replace('ROLE_', '');
    const validRoles = ['ADMIN', 'BLOOD_BANK', 'DONOR', 'HOSPITAL', 'RECEPTIONIST'];
    return validRoles.includes(roleStr) ? roleStr : null;
  }
  
  return null;
};

/** Get user email from token */
export const getUserEmail = () => {
  const payload = decodeToken();
  return payload?.email || null;
};

/** Get username (JWT subject) from token */
export const getUsername = () => {
  const payload = decodeToken();
  return payload?.sub || null;
};

/** Returns the dashboard path for a given role */
export const getDashboardPath = (role) => {
  switch (role) {
    case 'ADMIN':           return '/dashboard/admin';
    case 'BLOOD_BANK':  
    case 'RECEPTIONIST':    return '/dashboard/receptionist';
    case 'DONOR':           return '/dashboard/donor';
    case 'HOSPITAL':        return '/dashboard/donor'; // Hospital uses donor dashboard
    default:                return '/'; // Fallback to home if role unknown
  }
};

/** Returns axios-compatible Authorization header object */
export const getAuthHeaders = () => ({
  Authorization: `Bearer ${getToken()}`,
});
