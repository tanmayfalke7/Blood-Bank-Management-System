import React from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import MainLayout from './components/layout/MainLayout';
import DashboardLayout from './components/layout/DashboardLayout';
import { AdminRoute, UnauthorizedPage } from './components/ProtectedRoute';

// Public pages
import HomePage from './pages/HomePage';
import LoginPage from './pages/LoginPage';
import SignUpPage from './pages/SignUpPage';
import ForgotPasswordPage from './pages/ForgotPasswordPage';
import AboutPage from './pages/AboutPage';
import ContactPage from './pages/ContactPage';
import InventoryPage from './pages/InventoryPage';
import ResetPasswordPage from './pages/ResetPasswordPage';

// Admin pages
import AdminDashboard from './pages/admin/AdminDashboard';
import UserManagement from './pages/admin/UserManagement';
import RequestManagement from './pages/admin/RequestManagement';
import InventoryManagement from './pages/admin/InventoryManagement';

// Receptionist pages
import ReceptionistDashboard from './pages/receptionist/ReceptionistDashboard';
import RequestQueue from './pages/receptionist/RequestQueue';
import DonorList from './pages/receptionist/DonorList';
import ReceptionistSettings from './pages/receptionist/Settings';

// Donor pages
import DonorDashboard from './pages/donor/DonorDashboard';
import DonorProfile from './pages/donor/DonorProfile';
import DonorSettings from './pages/donor/DonorSettings';

function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* ── Public routes (with Navbar + Footer) ── */}
        <Route path="/" element={<MainLayout />}>
          <Route index element={<HomePage />} />
          <Route path="login" element={<LoginPage />} />
          <Route path="signup" element={<SignUpPage />} />
          <Route path="forgot-password" element={<ForgotPasswordPage />} />
          <Route path="reset-password" element={<ResetPasswordPage />} />
          <Route path="about" element={<AboutPage />} />
          <Route path="contact" element={<ContactPage />} />
          <Route path="inventory" element={<InventoryPage />} />
        </Route>

        {/* ── Unauthorized Page ── */}
        <Route path="/unauthorized" element={<UnauthorizedPage />} />

        {/* ── Dashboard routes (sidebar layout, no Navbar/Footer) ── */}
        <Route path="/dashboard" element={<DashboardLayout />}>
          {/* Admin - PROTECTED */}
          <Route 
            path="admin" 
            element={<AdminRoute><AdminDashboard /></AdminRoute>} 
          />
          <Route 
            path="admin/users" 
            element={<AdminRoute><UserManagement /></AdminRoute>} 
          />
          <Route 
            path="admin/requests" 
            element={<AdminRoute><RequestManagement /></AdminRoute>} 
          />
          <Route 
            path="admin/inventory" 
            element={<AdminRoute><InventoryManagement /></AdminRoute>} 
          />

          {/* Receptionist / Blood Bank */}
          <Route path="receptionist" element={<ReceptionistDashboard />} />
          <Route path="receptionist/queue" element={<RequestQueue />} />
          <Route path="receptionist/donors" element={<DonorList />} />
          <Route path="receptionist/settings" element={<ReceptionistSettings />} />

          {/* Donor */}
          <Route path="donor" element={<DonorDashboard />} />
          <Route path="donor/profile" element={<DonorProfile />} />
          <Route path="donor/settings" element={<DonorSettings />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
