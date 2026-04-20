import React from 'react';
import { Navigate, Link } from 'react-router-dom';
import { isAuthenticated, getUserRole } from '../utils/auth';

/**
 * ProtectedRoute - Ensures:
 * 1. User is authenticated
 * 2. User has required role (single or multiple allowed)
 * 3. Safe rendering with no crashes
 */
export function ProtectedRoute({ children, requiredRole = null, allowedRoles = null }) {
  if (!isAuthenticated()) {
    return <Navigate to="/login" replace />;
  }

  const userRole = getUserRole();

  if (allowedRoles) {
    if (!userRole || !allowedRoles.includes(userRole)) {
      return <Navigate to="/unauthorized" replace />;
    }
  } else if (requiredRole) {
    if (!userRole || userRole !== requiredRole) {
      return <Navigate to="/unauthorized" replace />;
    }
  }

  return children;
}

export function AdminRoute({ children }) {
  return <ProtectedRoute requiredRole="ADMIN">{children}</ProtectedRoute>;
}

export function ReceptionistRoute({ children }) {
  return <ProtectedRoute allowedRoles={['BLOOD_BANK', 'RECEPTIONIST']}>{children}</ProtectedRoute>;
}

export function DonorRoute({ children }) {
  return <ProtectedRoute requiredRole="DONOR">{children}</ProtectedRoute>;
}

export function HospitalRoute({ children }) {
  return <ProtectedRoute requiredRole="HOSPITAL">{children}</ProtectedRoute>;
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
            <span className="sr-only">Access denied</span>
            <span className="text-3xl" aria-hidden="true">🚫</span>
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
