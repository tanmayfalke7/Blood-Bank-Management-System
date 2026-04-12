import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Eye, EyeOff, Mail, Lock, HeartPulse } from 'lucide-react';
import Button from '../components/ui/Button';
import Input from '../components/ui/Input';
import Card, { CardContent } from '../components/ui/Card';
import { getUserRole, getDashboardPath } from '../utils/auth';
import apiClient from '../utils/apiClient';

const LoginPage = () => {
  const [showPassword, setShowPassword] = useState(false);
  const [formData, setFormData] = useState({ email: '', password: '', rememberMe: false });
  const [message, setMessage] = useState({ type: '', text: '' });
  const [isLoading, setIsLoading] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage({ type: '', text: '' });
    setIsLoading(true);

    try {
      const response = await apiClient.post('/api/auth/login', {
        email: formData.email,
        password: formData.password
      });

      if (response.data?.data?.accessToken) {
        // Store tokens - apiClient interceptor will use them
        localStorage.setItem('accessToken', response.data.data.accessToken);
        localStorage.setItem('refreshToken', response.data.data.refreshToken);

        // Decode role and redirect to correct dashboard
        const role = getUserRole();
        console.log("ROLE:", role);

        const dashboardPath = getDashboardPath(role);
        console.log("PATH:", dashboardPath);

        setMessage({ type: 'success', text: 'Login successful! Redirecting...' });
        setTimeout(() => {
          navigate(dashboardPath);
        }, 1000);
      }
    } catch (error) {
      console.error('Login error:', error);
      if (!error.response) {
        setMessage({ type: 'error', text: 'Network error: Server is unreachable.' });
      } else if (error.response?.status === 401) {
        setMessage({ type: 'error', text: 'Invalid email or password.' });
      } else {
        setMessage({ type: 'error', text: error.response?.data?.message || 'Login failed. Please try again.' });
      }
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="flex-grow flex items-center justify-center py-12 px-4 sm:px-6 lg:px-8 bg-secondary">
      <div className="max-w-5xl w-full flex bg-white rounded-2xl shadow-xl overflow-hidden min-h-[600px]">
        {/* Left Side - Illustration/Branding (Hidden on mobile) */}
        <div className="hidden md:flex md:w-1/2 bg-primary flex-col items-center justify-center p-12 text-center relative overflow-hidden">
          <div className="absolute top-0 left-0 w-full h-full opacity-10 bg-[radial-gradient(ellipse_at_center,_var(--tw-gradient-stops))] from-white to-transparent" />
          <HeartPulse className="w-32 h-32 text-white mb-8 animate-pulse" />
          <h2 className="text-3xl font-bold text-white mb-4 z-10">Connecting Donors, Saving Lives</h2>
          <p className="text-primary-100 mb-8 z-10 text-highlight">
            Join the RedCatalyst network of healthcare professionals and life-saving donors today.
          </p>
        </div>

        {/* Right Side - Login Form */}
        <div className="w-full md:w-1/2 flex flex-col justify-center p-8 sm:p-12">
          <div className="text-center mb-10">
            <h2 className="text-3xl font-extrabold text-gray-900">Welcome Back</h2>
            <p className="mt-2 text-sm text-gray-600">
              Login to RedCatalyst
            </p>
          </div>

          {message.text && (
            <div className={`mb-6 p-4 rounded-md ${message.type === 'success' ? 'bg-emerald-50 text-emerald-800 border border-emerald-200' : 'bg-red-50 text-red-800 border border-red-200'}`}>
              {message.text}
            </div>
          )}

          <form className="space-y-6" onSubmit={handleSubmit}>
            <Input
              label="Email Address"
              id="email"
              type="email"
              icon={Mail}
              placeholder="Enter your email"
              required
              value={formData.email}
              onChange={(e) => setFormData({...formData, email: e.target.value})}
            />

            <div className="relative">
              <Input
                label="Password"
                id="password"
                type={showPassword ? "text" : "password"}
                icon={Lock}
                placeholder="Enter your password"
                required
                value={formData.password}
                onChange={(e) => setFormData({...formData, password: e.target.value})}
              />
              <button
                type="button"
                className="absolute right-3 top-9 text-gray-400 hover:text-gray-500 focus:outline-none"
                onClick={() => setShowPassword(!showPassword)}
              >
                {showPassword ? <EyeOff className="h-5 w-5" /> : <Eye className="h-5 w-5" />}
              </button>
            </div>

            <div className="flex items-center justify-between">
              <div className="flex items-center">
                <input
                  id="remember-me"
                  name="remember-me"
                  type="checkbox"
                  className="h-4 w-4 text-primary focus:ring-primary border-gray-300 rounded cursor-pointer"
                  checked={formData.rememberMe}
                  onChange={(e) => setFormData({...formData, rememberMe: e.target.checked})}
                />
                <label htmlFor="remember-me" className="ml-2 block text-sm text-gray-900 cursor-pointer">
                  Remember Me
                </label>
              </div>

              <div className="text-sm">
                <Link to="/forgot-password" className="font-medium text-primary hover:text-primary-hover transition-colors">
                  Forgot Password?
                </Link>
              </div>
            </div>

            <Button type="submit" variant="primary" fullWidth size="lg" className="mt-4" disabled={isLoading}>
              {isLoading ? 'Logging In...' : 'Login'}
            </Button>
          </form>

          <p className="mt-8 text-center text-sm text-gray-600">
            Don't have an account?{' '}
            <Link to="/signup" className="font-medium text-primary hover:text-primary-hover transition-colors">
              Sign Up
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
