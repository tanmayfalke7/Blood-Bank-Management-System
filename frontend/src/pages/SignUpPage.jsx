import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { User, Mail, Phone, Lock, Hash, Activity } from 'lucide-react';
import Button from '../components/ui/Button';
import Input from '../components/ui/Input';
import apiClient from '../utils/apiClient';

const SignUpPage = () => {
  const [formData, setFormData] = useState({
    fullName: '',
    email: '',
    phone: '',
    role: 'Donor',
    password: '',
    confirmPassword: ''
  });

  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState({ type: '', text: '' });
  const [isLoading, setIsLoading] = useState(false);
  const navigate = useNavigate();

  const validatePassword = (pass) => {
    let strength = 0;
    if (pass.length >= 8) strength++;
    if (pass.match(/[A-Z]/)) strength++;
    if (pass.match(/[0-9]/)) strength++;
    if (pass.match(/[^A-Za-z0-9]/)) strength++;
    return strength;
  };

  const passStrength = validatePassword(formData.password);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage({ type: '', text: '' });
    const newErrors = {};
    if (formData.password !== formData.confirmPassword) {
      newErrors.confirmPassword = "Passwords do not match";
    }
    if (Object.keys(newErrors).length > 0) {
      setErrors(newErrors);
      return;
    }

    setIsLoading(true);
    try {
      // Map form data to backend User entity
      const payload = {
        fullName: formData.fullName,
        username: formData.email.split('@')[0], // Generate username from email
        email: formData.email,
        phone: formData.phone,
        password: formData.password,
        roles: formData.role.toUpperCase() === 'HOSPITAL STAFF' ? 'HOSPITAL' : formData.role.toUpperCase(),
        active: true
      };

      await apiClient.post('/api/auth/register', payload);
      
      setMessage({ type: 'success', text: 'Registration successful! Please check your email for the verification link. Redirecting to login...' });
      
      setTimeout(() => {
        navigate('/login');
      }, 2000);
      
    } catch (error) {
      console.error('Registration error:', error);
      if (!error.response) {
        setMessage({ type: 'error', text: 'Network error: Unable to reach the server. Please ensure the backend is running.' });
      } else if (error.response?.status === 409) {
        setMessage({ type: 'error', text: 'Email or phone already registered. Please use different details.' });
      } else {
        setMessage({ type: 'error', text: error.response?.data?.message || error.response?.data?.error || 'Registration failed. Please check your details and try again.' });
      }
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="flex-grow flex items-center justify-center py-12 px-4 sm:px-6 lg:px-8 bg-secondary">
      <div className="max-w-3xl w-full bg-white rounded-2xl shadow-xl overflow-hidden">
        <div className="bg-primary px-8 py-6 text-center">
          <Activity className="w-12 h-12 text-white mx-auto mb-2 opacity-90" />
          <h2 className="text-3xl font-extrabold text-white">Create Your Account</h2>
          <p className="mt-2 text-highlight">Register to access RedCatalyst Management System</p>
        </div>

        <div className="p-8 sm:p-10">
          {message.text && (
            <div className={`mb-6 p-4 rounded-md ${message.type === 'success' ? 'bg-emerald-50 text-emerald-800 border border-emerald-200' : 'bg-red-50 text-red-800 border border-red-200'}`}>
              {message.text}
            </div>
          )}
          <form className="space-y-6" onSubmit={handleSubmit}>
            <div className="grid grid-cols-1 gap-y-6 gap-x-4 sm:grid-cols-2">
              <Input
                label="Full Name"
                id="fullName"
                type="text"
                icon={User}
                placeholder="John Doe"
                required
                value={formData.fullName}
                onChange={(e) => setFormData({...formData, fullName: e.target.value})}
              />

              <Input
                label="Email Address"
                id="email"
                type="email"
                icon={Mail}
                placeholder="john@example.com"
                required
                value={formData.email}
                onChange={(e) => setFormData({...formData, email: e.target.value})}
              />

              <Input
                label="Phone Number"
                id="phone"
                type="tel"
                icon={Phone}
                placeholder="+1 234 567 890"
                required
                value={formData.phone}
                onChange={(e) => setFormData({...formData, phone: e.target.value})}
              />

              <div className="w-full">
                <label htmlFor="role" className="block text-sm font-medium text-gray-700 mb-1">
                  User Role
                </label>
                <div className="relative">
                  <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <Hash className="h-5 w-5 text-gray-400" />
                  </div>
                  <select
                    id="role"
                    className="block w-full rounded-lg border-gray-300 bg-white px-4 py-2 pl-10 text-gray-900 focus:border-primary focus:outline-none focus:ring-2 focus:ring-primary/20 sm:text-sm border transition-colors cursor-pointer appearance-none"
                    value={formData.role}
                    onChange={(e) => setFormData({...formData, role: e.target.value})}
                  >
                    <option value="Donor">Donor</option>
                    <option value="Receptionist">Receptionist</option>
                    <option value="Hospital Staff">Hospital Staff</option>
                  </select>
                </div>
              </div>

              <div className="w-full">
                <Input
                  label="Password"
                  id="password"
                  type="password"
                  icon={Lock}
                  placeholder="Create a password"
                  required
                  value={formData.password}
                  onChange={(e) => setFormData({...formData, password: e.target.value})}
                />
                {formData.password && (
                  <div className="mt-2 flex gap-1">
                    {[1, 2, 3, 4].map(level => (
                      <div 
                        key={level} 
                        className={`h-1.5 w-full rounded-full ${
                          passStrength >= level 
                            ? passStrength <= 2 ? 'bg-amber-400' : 'bg-emerald-500'
                            : 'bg-gray-200'
                        }`} 
                      />
                    ))}
                  </div>
                )}
              </div>

              <Input
                label="Confirm Password"
                id="confirmPassword"
                type="password"
                icon={Lock}
                placeholder="Confirm your password"
                error={errors.confirmPassword}
                required
                value={formData.confirmPassword}
                onChange={(e) => {
                  setFormData({...formData, confirmPassword: e.target.value});
                  if(errors.confirmPassword) setErrors({...errors, confirmPassword: null});
                }}
              />
            </div>

            <Button type="submit" variant="primary" fullWidth size="lg" className="mt-8" disabled={isLoading}>
              {isLoading ? 'Creating Account...' : 'Create Account'}
            </Button>
          </form>

          <p className="mt-8 text-center text-sm text-gray-600">
            Already have an account?{' '}
            <Link to="/login" className="font-medium text-primary hover:text-primary-hover transition-colors">
              Login
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
};

export default SignUpPage;
