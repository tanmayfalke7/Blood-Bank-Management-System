import React from 'react';

const Section = ({ title, children }) => (
  <section className="mb-8">
    <h2 className="text-xl font-bold text-gray-900 mb-3">{title}</h2>
    <div className="text-gray-700 leading-relaxed space-y-3">{children}</div>
  </section>
);

const PrivacyPolicyPage = () => (
  <div className="flex-grow py-16 px-4 sm:px-6 lg:px-8 bg-secondary w-full">
    <div className="max-w-3xl mx-auto bg-white rounded-2xl shadow-sm border border-gray-100 p-8 sm:p-12">
      <h1 className="text-4xl font-extrabold text-gray-900 tracking-tight mb-2">Privacy Policy</h1>
      <p className="text-sm text-gray-500 mb-10">Last updated: January 2026</p>

      <Section title="1. Information We Collect">
        <p>We collect information you provide when you register, donate, or request blood:</p>
        <ul className="list-disc list-inside space-y-1">
          <li>Identity and contact details: name, email, phone number, date of birth, address.</li>
          <li>Donor medical information: blood group, donation history, eligibility indicators.</li>
          <li>Hospital and request records: blood units requested, approval status, payments.</li>
          <li>Technical data: log files, device information, session tokens.</li>
        </ul>
      </Section>

      <Section title="2. How We Use Your Information">
        <p>We use your information to:</p>
        <ul className="list-disc list-inside space-y-1">
          <li>Operate the blood donation and matching service.</li>
          <li>Verify donor eligibility and maintain accurate inventory.</li>
          <li>Process hospital requests and facilitate transfers.</li>
          <li>Send account-related notifications and donation reminders.</li>
          <li>Comply with legal and regulatory obligations.</li>
        </ul>
      </Section>

      <Section title="3. Information Sharing">
        <p>We do not sell your personal data. We share information only:</p>
        <ul className="list-disc list-inside space-y-1">
          <li>With partner hospitals in the course of fulfilling verified blood requests.</li>
          <li>With service providers (hosting, email, payment) under confidentiality obligations.</li>
          <li>When required by law or to protect health and safety.</li>
        </ul>
      </Section>

      <Section title="4. Data Security">
        <p>
          We use industry-standard practices to protect your data: encrypted connections, hashed passwords, role-based access control, and audit logging. No system is perfectly secure, and we encourage you to use a strong, unique password.
        </p>
      </Section>

      <Section title="5. Your Rights">
        <p>You have the right to:</p>
        <ul className="list-disc list-inside space-y-1">
          <li>Access and export your personal data.</li>
          <li>Correct inaccurate information.</li>
          <li>Request deletion of your account and associated records, subject to legal retention requirements for medical records.</li>
          <li>Withdraw consent for optional communications at any time.</li>
        </ul>
      </Section>

      <Section title="6. Data Retention">
        <p>
          Account data is retained while your account is active. Donation and transfusion records are retained for the period required by applicable health regulations, after which they are anonymized or deleted.
        </p>
      </Section>

      <Section title="7. Contact">
        <p>
          For privacy questions or data requests, email{' '}
          <a href="mailto:privacy@redcatalyst.com" className="text-primary font-medium hover:underline">
            privacy@redcatalyst.com
          </a>
          .
        </p>
      </Section>
    </div>
  </div>
);

export default PrivacyPolicyPage;
