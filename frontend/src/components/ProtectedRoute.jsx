import React from 'react';
import { Navigate, Link } from 'react-router-dom';
import { isAuthenticated, getUserRole } from '../utils/auth';

/**
 * ProtectedRoute - Ensures:
 * 1. User is authenticated
 * 2. User has required role
 * 3. Safe rendering with no crashes
 */
export function ProtectedRoute({ children, requiredRole = null }) {
  // Not authenticated → redirect to login
  if (!isAuthenticated()) {
    return <Navigate to="/login" replace />;
  }

  // Role check required and user doesn't have required role
  if (requiredRole) {
    const userRole = getUserRole();
    if (!userRole || userRole !== requiredRole) {
      return <Navigate to="/unauthorized" replace />;
    }
  }

  // All checks passed → render children
  return children;
}

/**
 * AdminRoute - Specifically for ADMIN role protection
 */
export function AdminRoute({ children }) {
  return <ProtectedRoute requiredRole="ADMIN">{children}</ProtectedRoute>;
}

/**
 * Unauthorized Page - Shows when user lacks required role
 */
export function UnauthorizedPage() {
  return (
    <div className="flex-grow flex items-center justify-center bg-secondary">
      <div className="max-w-md w-full text-center">
        <div className="mb-6">
          <div className="w-16 h-16 bg-red-100 rounded-full flex items-center justify-center mx-auto mb-4">
            <span className="text-3xl">🚫</span>
          </div>
          <h1 className="text-2xl font-bold text-gray-900 mb-2">Access Denied</h1>
          <p className="text-gray-600">You don't have permission to access this page.</p>
        </div>
        <Link
          to="/"
          className="inline-block px-6 py-2 bg-primary text-white font-medium rounded-lg hover:bg-primary/80 transition-colors"
        >
          Go Home
        </Link>
      </div>
    </div>
  );
}
