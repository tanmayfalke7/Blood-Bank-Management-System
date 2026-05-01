import React from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import MainLayout from './components/layout/MainLayout';
import DashboardLayout from './components/layout/DashboardLayout';
import { AdminRoute, ReceptionistRoute, DonorRoute, HospitalRoute, ProtectedRoute, UnauthorizedPage } from './components/ProtectedRoute';

// Public pages
import HomePage from './pages/HomePage';
import LoginPage from './pages/LoginPage';
import SignUpPage from './pages/SignUpPage';
import ForgotPasswordPage from './pages/ForgotPasswordPage';
import AboutPage from './pages/AboutPage';
import ContactPage from './pages/ContactPage';
import InventoryPage from './pages/InventoryPage';
import ResetPasswordPage from './pages/ResetPasswordPage';
import VerifyEmailPage from './pages/VerifyEmailPage';
import FAQPage from './pages/FAQPage';
import PrivacyPolicyPage from './pages/PrivacyPolicyPage';
import TermsOfServicePage from './pages/TermsOfServicePage';
import NotFoundPage from './pages/NotFoundPage';

// Admin pages
import AdminDashboard from './pages/admin/AdminDashboard';
import UserManagement from './pages/admin/UserManagement';
import RequestManagement from './pages/admin/RequestManagement';
import InventoryManagement from './pages/admin/InventoryManagement';
import Reports from './pages/admin/Reports';
import AdminProfile from './pages/admin/AdminProfile';

// Receptionist pages
import ReceptionistDashboard from './pages/receptionist/ReceptionistDashboard';
import RequestQueue from './pages/receptionist/RequestQueue';
import DonorList from './pages/receptionist/DonorList';
import ReceptionistSettings from './pages/receptionist/Settings';
import BloodUnits from './pages/receptionist/BloodUnits';
import BloodComponents from './pages/receptionist/BloodComponents';
import ExpiryDashboard from './pages/receptionist/ExpiryDashboard';
import WastageManagement from './pages/receptionist/WastageManagement';
import TemperatureMonitoring from './pages/receptionist/TemperatureMonitoring';
import StorageLocations from './pages/receptionist/StorageLocations';
import BloodTransfers from './pages/receptionist/BloodTransfers';
import StockMovements from './pages/receptionist/StockMovements';

// Donor pages
import DonorDashboard from './pages/donor/DonorDashboard';
import DonorProfile from './pages/donor/DonorProfile';
import DonorSettings from './pages/donor/DonorSettings';
import DonorDonationHistory from './pages/donor/DonorDonationHistory';
import DonorAppointment from './pages/donor/DonorAppointment';

// Hospital pages
import HospitalDashboard from './pages/hospital/HospitalDashboard';
import HospitalRequestBlood from './pages/hospital/HospitalRequestBlood';
import HospitalMyRequests from './pages/hospital/HospitalMyRequests';
import HospitalProfile from './pages/hospital/HospitalProfile';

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
          <Route path="verify-email" element={<VerifyEmailPage />} />
          <Route path="about" element={<AboutPage />} />
          <Route path="contact" element={<ContactPage />} />
          <Route path="inventory" element={<InventoryPage />} />
          <Route path="faq" element={<FAQPage />} />
          <Route path="privacy" element={<PrivacyPolicyPage />} />
          <Route path="terms" element={<TermsOfServicePage />} />
          <Route path="*" element={<NotFoundPage />} />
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
          <Route
            path="admin/storage"
            element={<AdminRoute><StorageLocations /></AdminRoute>}
          />
          <Route
            path="admin/reports"
            element={<ProtectedRoute allowedRoles={['ADMIN', 'BLOOD_BANK']}><Reports /></ProtectedRoute>}
          />
          <Route
            path="admin/profile"
            element={<AdminRoute><AdminProfile /></AdminRoute>}
          />

          {/* Receptionist / Blood Bank - PROTECTED */}
          <Route path="receptionist" element={<ReceptionistRoute><ReceptionistDashboard /></ReceptionistRoute>} />
          <Route path="receptionist/queue" element={<ReceptionistRoute><RequestQueue /></ReceptionistRoute>} />
          <Route path="receptionist/units" element={<ReceptionistRoute><BloodUnits /></ReceptionistRoute>} />
          <Route path="receptionist/components" element={<ReceptionistRoute><BloodComponents /></ReceptionistRoute>} />
          <Route path="receptionist/expiry" element={<ReceptionistRoute><ExpiryDashboard /></ReceptionistRoute>} />
          <Route path="receptionist/wastage" element={<ReceptionistRoute><WastageManagement /></ReceptionistRoute>} />
          <Route path="receptionist/temperature" element={<ReceptionistRoute><TemperatureMonitoring /></ReceptionistRoute>} />
          <Route path="receptionist/storage" element={<ReceptionistRoute><StorageLocations /></ReceptionistRoute>} />
          <Route path="receptionist/transfers" element={<ReceptionistRoute><BloodTransfers /></ReceptionistRoute>} />
          <Route path="receptionist/stock" element={<ReceptionistRoute><StockMovements /></ReceptionistRoute>} />
          <Route path="receptionist/donors" element={<ReceptionistRoute><DonorList /></ReceptionistRoute>} />
          <Route path="receptionist/settings" element={<ReceptionistRoute><ReceptionistSettings /></ReceptionistRoute>} />

          {/* Donor - PROTECTED */}
          <Route path="donor" element={<DonorRoute><DonorDashboard /></DonorRoute>} />
          <Route path="donor/profile" element={<DonorRoute><DonorProfile /></DonorRoute>} />
          <Route path="donor/donations" element={<DonorRoute><DonorDonationHistory /></DonorRoute>} />
          <Route path="donor/appointment" element={<DonorRoute><DonorAppointment /></DonorRoute>} />
          <Route path="donor/settings" element={<DonorRoute><DonorSettings /></DonorRoute>} />

          {/* Hospital - PROTECTED */}
          <Route path="hospital" element={<HospitalRoute><HospitalDashboard /></HospitalRoute>} />
          <Route path="hospital/requests" element={<HospitalRoute><HospitalMyRequests /></HospitalRoute>} />
          <Route path="hospital/requests/new" element={<HospitalRoute><HospitalRequestBlood /></HospitalRoute>} />
          <Route path="hospital/profile" element={<HospitalRoute><HospitalProfile /></HospitalRoute>} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
