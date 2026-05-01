import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { CheckCircle2, Loader2, XCircle } from 'lucide-react';
import apiClient from '../utils/apiClient';

const VerifyEmailPage = () => {
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token');
  const [status, setStatus] = useState(token ? 'loading' : 'error');
  const [message, setMessage] = useState(token ? 'Verifying your email...' : 'Verification token is missing.');

  useEffect(() => {
    const timer = setTimeout(async () => {
      if (!token) return;

      try {
        const response = await apiClient.get(`/api/auth/verify-email?token=${encodeURIComponent(token)}`);
        setStatus('success');
        setMessage(response.data?.message || 'Email verified successfully.');
      } catch (error) {
        setStatus('error');
        setMessage(error.response?.data?.message || 'Verification link is invalid or expired.');
      }
    }, 0);

    return () => clearTimeout(timer);
  }, [token]);

  const Icon = status === 'loading' ? Loader2 : status === 'success' ? CheckCircle2 : XCircle;

  return (
    <div className="flex-grow flex items-center justify-center py-16 px-4 bg-secondary">
      <div className="w-full max-w-md bg-white rounded-2xl shadow-xl p-8 text-center">
        <Icon
          className={`mx-auto h-14 w-14 ${
            status === 'loading' ? 'text-primary animate-spin' : status === 'success' ? 'text-emerald-600' : 'text-red-600'
          }`}
        />
        <h1 className="mt-5 text-2xl font-extrabold text-gray-900">Email Verification</h1>
        <p className="mt-3 text-sm text-gray-600">{message}</p>
        <div className="mt-8">
          <Link
            to="/login"
            className="inline-flex items-center justify-center rounded-lg bg-primary px-5 py-2.5 text-sm font-semibold text-white hover:bg-primary-hover transition-colors"
          >
            Go to Login
          </Link>
        </div>
      </div>
    </div>
  );
};

export default VerifyEmailPage;
