import React from 'react';
import { Link } from 'react-router-dom';
import { Home, Search } from 'lucide-react';
import Logo from '../components/ui/Logo';

const NotFoundPage = () => (
  <div className="flex-grow flex items-center justify-center bg-secondary py-20 px-4">
    <div className="max-w-lg w-full text-center">
      <Logo className="mx-auto h-20 w-20 text-primary mb-6" />
      <p className="text-7xl font-extrabold text-primary tracking-tight">404</p>
      <h1 className="mt-4 text-3xl font-bold text-gray-900">Page not found</h1>
      <p className="mt-3 text-gray-600">
        The page you are looking for has been moved or no longer exists.
      </p>
      <div className="mt-8 flex flex-col sm:flex-row gap-3 justify-center">
        <Link
          to="/"
          className="inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-lg bg-primary text-white font-medium hover:bg-primary-hover transition-colors"
        >
          <Home className="h-4 w-4" /> Back to Home
        </Link>
        <Link
          to="/inventory"
          className="inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-lg border-2 border-primary text-primary font-medium hover:bg-highlight transition-colors"
        >
          <Search className="h-4 w-4" /> Check Blood Inventory
        </Link>
      </div>
    </div>
  </div>
);

export default NotFoundPage;
