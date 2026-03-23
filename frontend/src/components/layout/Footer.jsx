import React from 'react';
import { Link } from 'react-router-dom';
import { Droplet, Mail, Phone, MapPin } from 'lucide-react';

const Footer = () => {
  const currentYear = new Date().getFullYear();

  return (
    <footer className="bg-gray-900 border-t border-gray-200 text-gray-300">
      <div className="w-full mx-auto py-12 px-4 sm:px-6 lg:py-16 lg:px-8 xl:px-16">
        <div className="xl:grid xl:grid-cols-3 xl:gap-8">
          <div className="space-y-8 xl:col-span-1">
            <Link to="/" className="flex items-center gap-2">
              <img src="/logo.png" alt="RedCatalyst Logo" className="h-8 w-8 object-contain" />
              <span className="font-bold text-xl text-white">RedCatalyst</span>
            </Link>
            <p className="text-gray-400 text-sm max-w-xs">
              Connecting donors with those in need. A digital platform to manage blood donations, donors, and hospital requests efficiently.
            </p>
            <div className="flex space-x-6">
              {/* Social icons could go here */}
            </div>
          </div>
          <div className="mt-12 grid grid-cols-2 gap-8 xl:mt-0 xl:col-span-2">
            <div className="md:grid md:grid-cols-2 md:gap-8">
              <div>
                <h3 className="text-sm font-semibold text-white tracking-wider uppercase">Quick Links</h3>
                <ul className="mt-4 space-y-4">
                  <li><Link to="/" className="text-sm hover:text-white transition-colors">Home</Link></li>
                  <li><Link to="/about" className="text-sm hover:text-white transition-colors">About Us</Link></li>
                  <li><Link to="/inventory" className="text-sm hover:text-white transition-colors">Blood Inventory</Link></li>
                  <li><Link to="/faq" className="text-sm hover:text-white transition-colors">FAQ</Link></li>
                </ul>
              </div>
              <div className="mt-12 md:mt-0">
                <h3 className="text-sm font-semibold text-white tracking-wider uppercase">Legal</h3>
                <ul className="mt-4 space-y-4">
                  <li><Link to="/privacy" className="text-sm hover:text-white transition-colors">Privacy Policy</Link></li>
                  <li><Link to="/terms" className="text-sm hover:text-white transition-colors">Terms of Service</Link></li>
                </ul>
              </div>
            </div>
            <div className="md:grid md:grid-cols-1 md:gap-8">
              <div>
                <h3 className="text-sm font-semibold text-white tracking-wider uppercase">Contact</h3>
                <ul className="mt-4 space-y-4">
                  <li className="flex items-center gap-2 text-sm">
                    <Mail className="h-4 w-4 text-primary" />
                    <a href="mailto:support@redcatalyst.com" className="hover:text-white transition-colors">support@redcatalyst.com</a>
                  </li>
                  <li className="flex items-center gap-2 text-sm">
                    <Phone className="h-4 w-4 text-primary" />
                    <a href="tel:+1234567890" className="hover:text-white transition-colors">+1 234 567 890</a>
                  </li>
                  <li className="flex items-start gap-2 text-sm mt-2">
                    <MapPin className="h-4 w-4 text-primary mt-0.5" />
                    <span>123 Medical Center Blvd<br/>Healthcare District<br/>City, ST 12345</span>
                  </li>
                </ul>
              </div>
            </div>
          </div>
        </div>
        <div className="mt-12 border-t border-gray-800 pt-8 flex flex-col md:flex-row justify-between items-center">
          <p className="text-base text-gray-400 xl:text-center">
            &copy; {currentYear} RedCatalyst. All rights reserved.
          </p>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
