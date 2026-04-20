import React from 'react';

const Section = ({ title, children }) => (
  <section className="mb-8">
    <h2 className="text-xl font-bold text-gray-900 mb-3">{title}</h2>
    <div className="text-gray-700 leading-relaxed space-y-3">{children}</div>
  </section>
);

const TermsOfServicePage = () => (
  <div className="flex-grow py-16 px-4 sm:px-6 lg:px-8 bg-secondary w-full">
    <div className="max-w-3xl mx-auto bg-white rounded-2xl shadow-sm border border-gray-100 p-8 sm:p-12">
      <h1 className="text-4xl font-extrabold text-gray-900 tracking-tight mb-2">Terms of Service</h1>
      <p className="text-sm text-gray-500 mb-10">Last updated: January 2026</p>

      <Section title="1. Acceptance of Terms">
        <p>
          By creating an account or using RedCatalyst, you agree to these Terms of Service. If you do not agree, please do not use the service.
        </p>
      </Section>

      <Section title="2. Eligibility">
        <p>
          To donate blood through RedCatalyst you must meet medical eligibility criteria defined by applicable health authorities and confirmed by our clinical staff. The platform is intended for users who are at least 18 years old.
        </p>
      </Section>

      <Section title="3. Account Responsibilities">
        <p>You are responsible for:</p>
        <ul className="list-disc list-inside space-y-1">
          <li>Providing accurate and truthful information, including medical disclosures.</li>
          <li>Keeping your login credentials confidential.</li>
          <li>Notifying us promptly of any unauthorized account use.</li>
        </ul>
      </Section>

      <Section title="4. Medical Disclaimer">
        <p>
          RedCatalyst facilitates coordination between donors, hospitals, and blood banks. It is not a substitute for medical advice, diagnosis, or treatment. Final eligibility and clinical decisions are made by qualified medical professionals at the point of donation or transfusion.
        </p>
      </Section>

      <Section title="5. Hospital Requests and Payments">
        <p>
          Registered hospitals may submit blood requests subject to availability, approval, and applicable processing fees. Fees cover collection, testing, screening, storage, and administrative costs associated with blood components.
        </p>
      </Section>

      <Section title="6. Acceptable Use">
        <p>You agree not to:</p>
        <ul className="list-disc list-inside space-y-1">
          <li>Misrepresent your identity or medical information.</li>
          <li>Use the platform for any unlawful purpose.</li>
          <li>Interfere with the platform's operation or security.</li>
          <li>Attempt to access accounts or data that are not your own.</li>
        </ul>
      </Section>

      <Section title="7. Service Availability">
        <p>
          We strive to keep RedCatalyst available at all times but do not guarantee uninterrupted service. We may modify or discontinue features with reasonable notice.
        </p>
      </Section>

      <Section title="8. Limitation of Liability">
        <p>
          To the extent permitted by law, RedCatalyst is not liable for indirect, incidental, or consequential damages arising from your use of the service. Clinical outcomes remain the responsibility of the treating medical facility.
        </p>
      </Section>

      <Section title="9. Changes to These Terms">
        <p>
          We may update these Terms from time to time. Continued use of the service after changes indicates acceptance of the updated Terms.
        </p>
      </Section>

      <Section title="10. Contact">
        <p>
          Questions about these Terms? Email{' '}
          <a href="mailto:legal@redcatalyst.com" className="text-primary font-medium hover:underline">
            legal@redcatalyst.com
          </a>
          .
        </p>
      </Section>
    </div>
  </div>
);

export default TermsOfServicePage;
