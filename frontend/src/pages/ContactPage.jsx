import React, { useState } from 'react';
import { Mail, Phone, MapPin, CheckCircle2, AlertCircle } from 'lucide-react';
import Button from '../components/ui/Button';

const SUPPORT_EMAIL = 'support@redcatalyst.com';

const ContactPage = () => {
  const [form, setForm] = useState({ name: '', email: '', message: '' });
  const [status, setStatus] = useState({ type: null, text: '' });
  const [submitting, setSubmitting] = useState(false);

  const handleChange = (field) => (e) =>
    setForm((f) => ({ ...f, [field]: e.target.value }));

  const validate = () => {
    if (!form.name.trim()) return 'Please enter your full name.';
    if (!form.email.trim()) return 'Please enter your email address.';
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim()))
      return 'Please enter a valid email address.';
    if (form.message.trim().length < 10)
      return 'Please share a message with at least 10 characters.';
    return null;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const error = validate();
    if (error) {
      setStatus({ type: 'error', text: error });
      return;
    }

    setSubmitting(true);
    const subject = `RedCatalyst contact from ${form.name.trim()}`;
    const body = `From: ${form.name.trim()} <${form.email.trim()}>\n\n${form.message.trim()}`;
    const mailto = `mailto:${SUPPORT_EMAIL}?subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(body)}`;

    window.location.href = mailto;
    setStatus({
      type: 'success',
      text: "Opening your email client. If nothing happens, email us directly at " + SUPPORT_EMAIL + ".",
    });
    setForm({ name: '', email: '', message: '' });
    setSubmitting(false);
  };

  return (
    <div className="flex-grow flex items-center justify-center py-16 px-4 sm:px-6 lg:px-8 xl:px-16 bg-secondary w-full">
      <div className="max-w-7xl mx-auto w-full grid grid-cols-1 lg:grid-cols-2 gap-12">

        {/* Contact Information */}
        <div className="flex flex-col justify-center">
          <h1 className="text-4xl font-extrabold text-gray-900 tracking-tight sm:text-5xl mb-6">
            Get in Touch
          </h1>
          <p className="text-lg text-gray-600 mb-10">
            Have questions about donating, or need support with your account? Our team is available to assist you.
          </p>

          <div className="space-y-8">
            <div className="flex items-start">
              <div className="flex-shrink-0 h-12 w-12 rounded-full bg-highlight flex items-center justify-center text-primary">
                <Phone className="h-6 w-6" />
              </div>
              <div className="ml-6">
                <h3 className="text-lg font-medium text-gray-900">Phone</h3>
                <p className="mt-2 text-gray-600">+91 80 4000 0000</p>
                <p className="text-gray-500 text-sm">Mon&ndash;Fri, 9am to 6pm IST.</p>
              </div>
            </div>

            <div className="flex items-start">
              <div className="flex-shrink-0 h-12 w-12 rounded-full bg-highlight flex items-center justify-center text-primary">
                <Mail className="h-6 w-6" />
              </div>
              <div className="ml-6">
                <h3 className="text-lg font-medium text-gray-900">Email</h3>
                <p className="mt-2 text-gray-600">{SUPPORT_EMAIL}</p>
                <p className="text-gray-500 text-sm">We'll respond within 24 hours.</p>
              </div>
            </div>

            <div className="flex items-start">
              <div className="flex-shrink-0 h-12 w-12 rounded-full bg-highlight flex items-center justify-center text-primary">
                <MapPin className="h-6 w-6" />
              </div>
              <div className="ml-6">
                <h3 className="text-lg font-medium text-gray-900">Office</h3>
                <p className="mt-2 text-gray-600">RedCatalyst Blood Bank<br/>Healthcare Plaza<br/>Bengaluru, Karnataka 560001</p>
              </div>
            </div>
          </div>
        </div>

        {/* Contact Form */}
        <div className="bg-white rounded-2xl shadow-xl p-8 sm:p-10">
          <h2 className="text-2xl font-bold text-gray-900 mb-8">Send us a Message</h2>

          {status.type === 'success' && (
            <div className="mb-6 flex items-start gap-3 rounded-lg border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-800">
              <CheckCircle2 className="h-5 w-5 flex-shrink-0 mt-0.5" />
              <span>{status.text}</span>
            </div>
          )}
          {status.type === 'error' && (
            <div className="mb-6 flex items-start gap-3 rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">
              <AlertCircle className="h-5 w-5 flex-shrink-0 mt-0.5" />
              <span>{status.text}</span>
            </div>
          )}

          <form className="space-y-6" onSubmit={handleSubmit} noValidate>
            <div className="grid grid-cols-1 gap-y-6 gap-x-4 sm:grid-cols-2">
              <div className="sm:col-span-2">
                <label htmlFor="name" className="block text-sm font-medium text-gray-700 mb-1">Full Name</label>
                <input
                  type="text"
                  id="name"
                  value={form.name}
                  onChange={handleChange('name')}
                  className="block w-full rounded-lg border-gray-300 px-4 py-3 focus:border-primary focus:ring-primary/20 border transition-colors bg-white shadow-sm"
                  placeholder="Jane Doe"
                  autoComplete="name"
                />
              </div>
              <div className="sm:col-span-2">
                <label htmlFor="email" className="block text-sm font-medium text-gray-700 mb-1">Email Address</label>
                <input
                  type="email"
                  id="email"
                  value={form.email}
                  onChange={handleChange('email')}
                  className="block w-full rounded-lg border-gray-300 px-4 py-3 focus:border-primary focus:ring-primary/20 border transition-colors bg-white shadow-sm"
                  placeholder="jane@example.com"
                  autoComplete="email"
                />
              </div>
              <div className="sm:col-span-2">
                <label htmlFor="message" className="block text-sm font-medium text-gray-700 mb-1">Message</label>
                <textarea
                  id="message"
                  rows={4}
                  value={form.message}
                  onChange={handleChange('message')}
                  className="block w-full rounded-lg border-gray-300 px-4 py-3 focus:border-primary focus:ring-primary/20 border transition-colors bg-white shadow-sm"
                  placeholder="How can we help you?"
                />
              </div>
            </div>
            <Button type="submit" variant="primary" fullWidth size="lg" className="mt-4" disabled={submitting}>
              {submitting ? 'Sending…' : 'Send Message'}
            </Button>
          </form>
        </div>

      </div>
    </div>
  );
};

export default ContactPage;
