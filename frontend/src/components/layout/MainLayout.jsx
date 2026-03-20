import React from 'react';
import { Outlet } from 'react-router-dom';
import Navbar from './Navbar';
import Footer from './Footer';

const MainLayout = () => {
  return (
    <div className="min-h-screen flex flex-col">
      <Navbar />
      <main className="flex-grow flex flex-col bg-secondary">
        <Outlet />
      </main>
      <Footer />
    </div>
  );
};

export default MainLayout;
