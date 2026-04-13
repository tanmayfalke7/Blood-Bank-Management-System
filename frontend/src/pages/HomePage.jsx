import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Users, Droplets, Activity, Building2, ChevronRight, Heart } from 'lucide-react';
import apiClient from '../utils/apiClient';
import Button from '../components/ui/Button';
import Card, { CardContent } from '../components/ui/Card';

const HomePage = () => {
  const [dashboardData, setDashboardData] = useState({
    stats: {
      totalUsers: 0,
      totalDonors: 0,
      totalBloodUnits: 0,
      totalPendingRequests: 0
    },
    bloodGroups: []
  });

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const response = await apiClient.get('/api/public/home-stats');
        if (response.data && response.data.data) {
          setDashboardData(response.data.data);
        }
      } catch (error) {
        console.error("Error fetching homepage stats:", error);
      }
    };
    fetchStats();
  }, []);

  const stats = [
    { label: 'Total Donors', value: dashboardData.stats.totalDonors.toLocaleString(), icon: Users, color: 'text-blue-600', bg: 'bg-blue-100' },
    { label: 'Available Blood Units', value: dashboardData.stats.totalBloodUnits.toLocaleString(), icon: Droplets, color: 'text-primary', bg: 'bg-highlight' },
    { label: 'Pending Requests', value: dashboardData.stats.totalPendingRequests.toLocaleString(), icon: Activity, color: 'text-amber-600', bg: 'bg-amber-100' },
    { label: 'Platform Users', value: dashboardData.stats.totalUsers.toLocaleString(), icon: Building2, color: 'text-emerald-600', bg: 'bg-emerald-100' }
  ];

  const bloodGroups = dashboardData.bloodGroups && dashboardData.bloodGroups.length > 0 ? dashboardData.bloodGroups : [];

  const getStatusColor = (status) => {
    switch(status) {
      case 'sufficient': return 'bg-emerald-100 text-emerald-800';
      case 'low': return 'bg-amber-100 text-amber-800';
      case 'critical': return 'bg-red-100 text-red-800';
      default: return 'bg-gray-100 text-gray-800';
    }
  };

  return (
    <div className="flex flex-col flex-grow">
      {/* Hero Section */}
      <section className="relative bg-white overflow-hidden">
        <div className="w-full">
          <div className="relative z-10 pb-8 bg-white sm:pb-16 md:pb-20 lg:w-1/2 lg:pb-28 xl:pb-32 pt-20 px-4 sm:px-6 lg:px-8 xl:px-16">
            <main className="mt-10 mx-auto w-full sm:mt-12 md:mt-16 lg:mt-20 xl:mt-28">
              <div className="sm:text-center lg:text-left">
                <h1 className="text-4xl tracking-tight font-extrabold text-gray-900 sm:text-5xl md:text-6xl">
                  <span className="block xl:inline">Save Lives with</span>{' '}
                  <span className="block text-primary xl:inline">RedCatalyst</span>
                </h1>
                <p className="mt-3 text-base text-gray-500 sm:mt-5 sm:text-lg sm:max-w-xl sm:mx-auto md:mt-5 md:text-xl lg:mx-0">
                  A digital platform to seamlessly manage blood donations, donors, and critical hospital requests efficiently. Be a hero today.
                </p>
                <div className="mt-5 sm:mt-8 sm:flex sm:justify-center lg:justify-start gap-3">
                  <Link to="/signup">
                    <Button variant="primary" size="lg" className="w-full sm:w-auto flex items-center gap-2">
                      <Heart className="w-5 h-5" />
                      Donate Blood
                    </Button>
                  </Link>
                  <Link to="/login">
                    <Button variant="outline" size="lg" className="w-full sm:w-auto mt-3 sm:mt-0">
                      Request Blood
                    </Button>
                  </Link>
                </div>
              </div>
            </main>
          </div>
        </div>
        <div className="lg:absolute lg:inset-y-0 lg:right-0 lg:w-1/2 flex justify-center items-center bg-highlight/30">
           {/* Placeholder for Hero Image/Illustration. Since we don't have assets, using a stylized CSS block */}
           <div className="hidden lg:flex flex-col items-center justify-center p-12 text-primary opacity-80">
              <Heart className="w-64 h-64 fill-primary/20 animate-pulse" />
           </div>
        </div>
      </section>

      {/* Statistics Section */}
      <section className="py-16 bg-secondary">
        <div className="w-full px-4 sm:px-6 lg:px-8 xl:px-16">
          <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {stats.map((stat, index) => {
              const Icon = stat.icon;
              return (
                <Card key={index} hoverable>
                  <CardContent className="flex items-center p-6">
                    <div className={`p-3 rounded-full ${stat.bg} ${stat.color} mr-4`}>
                      <Icon className="w-8 h-8" />
                    </div>
                    <div>
                      <p className="text-sm font-medium text-gray-500 truncate">{stat.label}</p>
                      <p className="mt-1 text-3xl font-semibold text-gray-900">{stat.value}</p>
                    </div>
                  </CardContent>
                </Card>
              );
            })}
          </div>
        </div>
      </section>

      {/* Blood Availability Section */}
      <section className="py-16 bg-white">
        <div className="w-full px-4 sm:px-6 lg:px-8 xl:px-16">
          <div className="text-center mb-12">
            <h2 className="text-3xl font-extrabold text-gray-900">Current Blood Availability</h2>
            <p className="mt-4 max-w-2xl text-xl text-gray-500 mx-auto">
              Real-time tracking of blood units available within our network.
            </p>
          </div>

          <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:gap-8">
            {bloodGroups.map((bg, idx) => (
              <Card key={idx} hoverable className="text-center group">
                <CardContent className="p-6">
                  <div className="w-16 h-16 mx-auto bg-highlight rounded-full flex items-center justify-center mb-4 group-hover:bg-primary transition-colors">
                    <span className="text-2xl font-bold text-primary group-hover:text-white">{bg.type}</span>
                  </div>
                  <h3 className="text-sm font-medium text-gray-500 uppercase tracking-wide">Units Available</h3>
                  <p className="mt-2 text-3xl font-bold text-gray-900">{bg.units}</p>
                  <span className={`mt-3 inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${getStatusColor(bg.status)} capitalize`}>
                    {bg.status}
                  </span>
                </CardContent>
              </Card>
            ))}
          </div>
        </div>
      </section>

      {/* Call To Action */}
      <section className="bg-primary pt-16 pb-20 px-4 sm:px-6 lg:pt-20 lg:pb-24 lg:px-8 text-center">
        <h2 className="text-3xl font-extrabold text-white sm:text-4xl">
          <span className="block">Become a Donor Today</span>
        </h2>
        <p className="mt-4 text-lg leading-6 text-primary-100 max-w-2xl mx-auto text-highlight">
          Your single donation can save up to three lives. Join our community of lifesavers.
        </p>
        <div className="mt-8 flex justify-center">
          <Link to="/signup">
            <Button variant="secondary" size="lg" className="w-full sm:w-auto font-bold text-primary px-8 hover:bg-white">
              Register as Donor
            </Button>
          </Link>
        </div>
      </section>
    </div>
  );
};

export default HomePage;
