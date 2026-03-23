import React from 'react';
import { Target, Heart, Shield, Users } from 'lucide-react';
import Card, { CardContent } from '../components/ui/Card';

const AboutPage = () => {
  return (
    <div className="flex-grow flex flex-col items-center bg-secondary py-16 px-4 sm:px-6 lg:px-8 xl:px-16 w-full">
      <div className="max-w-7xl mx-auto w-full">
        <div className="text-center mb-16">
          <h1 className="text-4xl font-extrabold text-gray-900 tracking-tight sm:text-5xl">About RedCatalyst</h1>
          <p className="mt-4 max-w-2xl text-xl text-gray-500 mx-auto">
            Our mission is to bridge the gap between blood donors and patients in critical need, ensuring a safe and continuous supply.
          </p>
        </div>

        <div className="mt-12 bg-white rounded-2xl shadow-lg p-8 sm:p-12 mb-16">
          <h2 className="text-2xl font-bold text-gray-900 mb-6">Who We Are</h2>
          <p className="text-gray-600 text-lg leading-relaxed mb-6">
            RedCatalyst is a digital platform designed to seamlessly manage blood inventory, donations, and hospital requests. Established with the vision of making blood donation accessible, transparent, and efficient, we leverage modern technology to save lives.
          </p>
          <p className="text-gray-600 text-lg leading-relaxed">
            We partner with certified blood banks, dedicated donors, and established hospitals. Our platform ensures that every drop is accounted for, tracking blood from donation to transfusion with strict adherence to safety protocol.
          </p>
        </div>

        <div className="grid grid-cols-1 gap-8 md:grid-cols-2 lg:grid-cols-4">
          <Card hoverable className="text-center">
            <CardContent className="p-8">
              <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-full bg-red-100 mb-6">
                <Heart className="h-8 w-8 text-primary" />
              </div>
              <h3 className="text-xl font-bold text-gray-900">Compassion</h3>
              <p className="mt-4 text-gray-500">Driven by a deep commitment to human life and health equity.</p>
            </CardContent>
          </Card>
          
          <Card hoverable className="text-center">
            <CardContent className="p-8">
              <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-full bg-blue-100 mb-6">
                <Target className="h-8 w-8 text-blue-600" />
              </div>
              <h3 className="text-xl font-bold text-gray-900">Efficiency</h3>
              <p className="mt-4 text-gray-500">Streamlining the process of donation and request fulfillment.</p>
            </CardContent>
          </Card>

          <Card hoverable className="text-center">
            <CardContent className="p-8">
              <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-full bg-emerald-100 mb-6">
                <Shield className="h-8 w-8 text-emerald-600" />
              </div>
              <h3 className="text-xl font-bold text-gray-900">Safety</h3>
              <p className="mt-4 text-gray-500">Uncompromising standards in blood testing and storage.</p>
            </CardContent>
          </Card>

          <Card hoverable className="text-center">
            <CardContent className="p-8">
              <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-full bg-purple-100 mb-6">
                <Users className="h-8 w-8 text-purple-600" />
              </div>
              <h3 className="text-xl font-bold text-gray-900">Community</h3>
              <p className="mt-4 text-gray-500">Building a robust network of heroes to support each other.</p>
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
};

export default AboutPage;
