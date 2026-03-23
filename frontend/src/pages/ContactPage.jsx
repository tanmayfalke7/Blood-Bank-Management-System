import React from 'react';
import { Mail, Phone, MapPin } from 'lucide-react';
import Button from '../components/ui/Button';
import Input from '../components/ui/Input';

const ContactPage = () => {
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
                <p className="mt-2 text-gray-600">+1 (234) 567-890</p>
                <p className="text-gray-500 text-sm">Mon-Fri from 8am to 8pm.</p>
              </div>
            </div>

            <div className="flex items-start">
              <div className="flex-shrink-0 h-12 w-12 rounded-full bg-highlight flex items-center justify-center text-primary">
                <Mail className="h-6 w-6" />
              </div>
              <div className="ml-6">
                <h3 className="text-lg font-medium text-gray-900">Email</h3>
                <p className="mt-2 text-gray-600">support@redcatalyst.com</p>
                <p className="text-gray-500 text-sm">We'll respond within 24 hours.</p>
              </div>
            </div>

            <div className="flex items-start">
              <div className="flex-shrink-0 h-12 w-12 rounded-full bg-highlight flex items-center justify-center text-primary">
                <MapPin className="h-6 w-6" />
              </div>
              <div className="ml-6">
                <h3 className="text-lg font-medium text-gray-900">Office</h3>
                <p className="mt-2 text-gray-600">123 Medical Center Blvd<br/>Healthcare District<br/>City, ST 12345</p>
              </div>
            </div>
          </div>
        </div>

        {/* Contact Form */}
        <div className="bg-white rounded-2xl shadow-xl p-8 sm:p-10">
          <h2 className="text-2xl font-bold text-gray-900 mb-8">Send us a Message</h2>
          <form className="space-y-6" onSubmit={(e) => e.preventDefault()}>
            <div className="grid grid-cols-1 gap-y-6 gap-x-4 sm:grid-cols-2">
              <div className="sm:col-span-2">
                <label htmlFor="name" className="block text-sm font-medium text-gray-700 mb-1">Full Name</label>
                <input type="text" id="name" className="block w-full rounded-lg border-gray-300 px-4 py-3 focus:border-primary focus:ring-primary/20 border transition-colors bg-white shadow-sm" placeholder="John Doe" />
              </div>
              <div className="sm:col-span-2">
                <label htmlFor="email" className="block text-sm font-medium text-gray-700 mb-1">Email Address</label>
                <input type="email" id="email" className="block w-full rounded-lg border-gray-300 px-4 py-3 focus:border-primary focus:ring-primary/20 border transition-colors bg-white shadow-sm" placeholder="john@example.com" />
              </div>
              <div className="sm:col-span-2">
                <label htmlFor="message" className="block text-sm font-medium text-gray-700 mb-1">Message</label>
                <textarea id="message" rows={4} className="block w-full rounded-lg border-gray-300 px-4 py-3 focus:border-primary focus:ring-primary/20 border transition-colors bg-white shadow-sm" placeholder="How can we help you?"></textarea>
              </div>
            </div>
            <Button type="submit" variant="primary" fullWidth size="lg" className="mt-4">
              Send Message
            </Button>
          </form>
        </div>

      </div>
    </div>
  );
};

export default ContactPage;
