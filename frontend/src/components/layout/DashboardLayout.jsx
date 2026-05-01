import React, { useState } from 'react';
import { Outlet, NavLink, useNavigate, Navigate } from 'react-router-dom';
import {
  LayoutDashboard, Users, Droplets, ClipboardList, Settings,
  LogOut, Menu, X, ChevronDown, Building2, PlusSquare,
  Package, Beaker, CalendarClock, Trash2, Thermometer,
  Refrigerator, Truck, ArrowLeftRight, BarChart3,
  History, CalendarCheck, UserCircle
} from 'lucide-react';
import { isAuthenticated, getUserRole, getUserEmail, logout } from '../../utils/auth';
import Logo from '../ui/Logo';

const NAV_CONFIG = {
  ADMIN: [
    { label: 'Dashboard',   to: '/dashboard/admin',             icon: LayoutDashboard },
    { label: 'Users',       to: '/dashboard/admin/users',       icon: Users },
    { label: 'Requests',    to: '/dashboard/admin/requests',    icon: ClipboardList },
    { label: 'Inventory',   to: '/dashboard/admin/inventory',   icon: Droplets },
    { label: 'Storage',     to: '/dashboard/admin/storage',     icon: Refrigerator },
    { label: 'Reports',     to: '/dashboard/admin/reports',     icon: BarChart3 },
    { label: 'Profile',     to: '/dashboard/admin/profile',     icon: UserCircle },
  ],
  BLOOD_BANK: [
    { label: 'Dashboard',     to: '/dashboard/receptionist',              icon: LayoutDashboard },
    { label: 'Request Queue', to: '/dashboard/receptionist/queue',        icon: ClipboardList },
    { label: 'Blood Units',   to: '/dashboard/receptionist/units',        icon: Package },
    { label: 'Components',    to: '/dashboard/receptionist/components',   icon: Beaker },
    { label: 'Stock',         to: '/dashboard/receptionist/stock',        icon: ArrowLeftRight },
    { label: 'Expiry',        to: '/dashboard/receptionist/expiry',       icon: CalendarClock },
    { label: 'Wastage',       to: '/dashboard/receptionist/wastage',      icon: Trash2 },
    { label: 'Storage',       to: '/dashboard/receptionist/storage',      icon: Refrigerator },
    { label: 'Temperature',   to: '/dashboard/receptionist/temperature',  icon: Thermometer },
    { label: 'Transfers',     to: '/dashboard/receptionist/transfers',    icon: Truck },
    { label: 'Reports',       to: '/dashboard/admin/reports',             icon: BarChart3 },
    { label: 'Donors',        to: '/dashboard/receptionist/donors',       icon: Users },
    { label: 'Settings',      to: '/dashboard/receptionist/settings',     icon: Settings },
  ],
  RECEPTIONIST: [
    { label: 'Dashboard',     to: '/dashboard/receptionist',              icon: LayoutDashboard },
    { label: 'Request Queue', to: '/dashboard/receptionist/queue',        icon: ClipboardList },
    { label: 'Blood Units',   to: '/dashboard/receptionist/units',        icon: Package },
    { label: 'Components',    to: '/dashboard/receptionist/components',   icon: Beaker },
    { label: 'Stock',         to: '/dashboard/receptionist/stock',        icon: ArrowLeftRight },
    { label: 'Expiry',        to: '/dashboard/receptionist/expiry',       icon: CalendarClock },
    { label: 'Wastage',       to: '/dashboard/receptionist/wastage',      icon: Trash2 },
    { label: 'Storage',       to: '/dashboard/receptionist/storage',      icon: Refrigerator },
    { label: 'Temperature',   to: '/dashboard/receptionist/temperature',  icon: Thermometer },
    { label: 'Transfers',     to: '/dashboard/receptionist/transfers',    icon: Truck },
    { label: 'Donors',        to: '/dashboard/receptionist/donors',       icon: Users },
    { label: 'Settings',      to: '/dashboard/receptionist/settings',     icon: Settings },
  ],
  DONOR: [
    { label: 'Dashboard',   to: '/dashboard/donor',             icon: LayoutDashboard },
    { label: 'Appointment', to: '/dashboard/donor/appointment', icon: CalendarCheck },
    { label: 'Donations',   to: '/dashboard/donor/donations',   icon: History },
    { label: 'My Profile',  to: '/dashboard/donor/profile',     icon: Users },
    { label: 'Settings',    to: '/dashboard/donor/settings',    icon: Settings },
  ],
  HOSPITAL: [
    { label: 'Dashboard',    to: '/dashboard/hospital',              icon: LayoutDashboard },
    { label: 'New Request',  to: '/dashboard/hospital/requests/new', icon: PlusSquare },
    { label: 'My Requests',  to: '/dashboard/hospital/requests',     icon: ClipboardList },
    { label: 'Profile',      to: '/dashboard/hospital/profile',      icon: Building2 },
  ],
};

const ROLE_LABEL = {
  ADMIN: 'Administrator',
  BLOOD_BANK: 'Receptionist',
  RECEPTIONIST: 'Receptionist',
  DONOR: 'Donor',
  HOSPITAL: 'Hospital',
};

export default function DashboardLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const [profileOpen, setProfileOpen] = useState(false);
  const navigate = useNavigate();

  if (!isAuthenticated()) return <Navigate to="/login" replace />;

  const role = getUserRole();
  const email = getUserEmail();
  const navItems = NAV_CONFIG[role] || [];
  const roleLabel = ROLE_LABEL[role] || role;

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="flex h-screen bg-secondary overflow-hidden font-sans">
      {/* ══════════════════ SIDEBAR ══════════════════ */}
      <aside
        className={`${
          sidebarOpen ? 'w-64' : 'w-16'
        } bg-white border-r border-gray-200 flex flex-col transition-all duration-300 ease-in-out shrink-0`}
      >
        {/* Logo */}
        <div className="flex items-center h-16 px-4 border-b border-gray-200 gap-3">
          <Logo className="shrink-0 h-9 w-9 text-primary" />
          {sidebarOpen && (
            <span className="text-lg font-extrabold text-primary tracking-tight whitespace-nowrap">
              RedCatalyst
            </span>
          )}
        </div>

        {/* Nav Links */}
        <nav className="flex-1 overflow-y-auto py-4 px-2 space-y-1">
          {navItems.map(({ label, to, icon: IconComp }) => (
            <NavLink
              key={to}
              to={to}
              end={to.split('/').length <= 3}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors group ${
                  isActive
                    ? 'bg-highlight text-primary'
                    : 'text-gray-600 hover:bg-gray-100 hover:text-gray-900'
                }`
              }
            >
              <IconComp className="w-5 h-5 shrink-0" />
              {sidebarOpen && <span className="truncate">{label}</span>}
            </NavLink>
          ))}
        </nav>

        {/* Logout */}
        <div className="p-2 border-t border-gray-200">
          <button
            onClick={handleLogout}
            className="flex items-center gap-3 w-full px-3 py-2.5 rounded-lg text-sm font-medium text-gray-600 hover:bg-red-50 hover:text-red-600 transition-colors"
          >
            <LogOut className="w-5 h-5 shrink-0" />
            {sidebarOpen && <span>Logout</span>}
          </button>
        </div>
      </aside>

      {/* ══════════════════ MAIN AREA ══════════════════ */}
      <div className="flex flex-col flex-1 overflow-hidden">
        {/* Top Bar */}
        <header className="h-16 bg-white border-b border-gray-200 flex items-center justify-between px-4 sm:px-6 shrink-0">
          <button
            onClick={() => setSidebarOpen(!sidebarOpen)}
            className="p-2 rounded-lg text-gray-500 hover:bg-gray-100 transition-colors"
            aria-label="Toggle sidebar"
          >
            {sidebarOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
          </button>

          <div className="flex items-center gap-3">
            {/* Profile dropdown */}
            <div className="relative">
              <button
                onClick={() => setProfileOpen(!profileOpen)}
                className="flex items-center gap-2 px-3 py-1.5 rounded-lg hover:bg-gray-100 transition-colors"
              >
                <div className="w-8 h-8 rounded-full bg-primary flex items-center justify-center text-white text-sm font-bold">
                  {email && email.length > 0 ? email[0].toUpperCase() : 'U'}
                </div>
                <div className="hidden sm:block text-left">
                  <p className="text-sm font-semibold text-gray-800 leading-none">{roleLabel || 'User'}</p>
                  <p className="text-xs text-gray-500 truncate max-w-[140px]">{email || 'user@example.com'}</p>
                </div>
                <ChevronDown className="w-4 h-4 text-gray-400" />
              </button>

              {profileOpen && (
                <div className="absolute right-0 top-12 w-48 bg-white rounded-xl shadow-lg border border-gray-200 py-1 z-50">
                  <div className="px-4 py-2 border-b border-gray-100">
                    <p className="text-xs text-gray-500 truncate">{email}</p>
                    <p className="text-xs font-semibold text-primary">{roleLabel}</p>
                  </div>
                  {role === 'ADMIN' && (
                    <button
                      onClick={() => {
                        setProfileOpen(false);
                        navigate('/dashboard/admin/profile');
                      }}
                      className="flex items-center gap-2 w-full px-4 py-2 text-sm text-gray-700 hover:bg-gray-50 transition-colors"
                    >
                      <UserCircle className="w-4 h-4" />
                      Profile
                    </button>
                  )}
                  <button
                    onClick={handleLogout}
                    className="flex items-center gap-2 w-full px-4 py-2 text-sm text-red-600 hover:bg-red-50 transition-colors"
                  >
                    <LogOut className="w-4 h-4" />
                    Logout
                  </button>
                </div>
              )}
            </div>
          </div>
        </header>

        {/* Page Content */}
        <main className="flex-1 overflow-y-auto p-4 sm:p-6">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
