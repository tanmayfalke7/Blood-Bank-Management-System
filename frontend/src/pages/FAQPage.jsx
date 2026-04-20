import React, { useState } from 'react';
import { ChevronDown } from 'lucide-react';

const FAQS = [
  {
    q: 'Who can donate blood?',
    a: 'Generally, healthy individuals aged 18 to 65, weighing at least 50 kg, can donate. You should not have donated whole blood within the last 56 days. Our staff will run an eligibility check before every donation.',
  },
  {
    q: 'How often can I donate?',
    a: 'Whole blood can be donated once every 56 days (approximately 8 weeks). Platelet donors may donate more frequently. Your profile shows the next date you are eligible to donate.',
  },
  {
    q: 'How long does a donation take?',
    a: 'The actual donation takes about 8 to 10 minutes. Including registration, screening, and post-donation rest, plan for around 45 to 60 minutes on site.',
  },
  {
    q: 'Is donating blood safe?',
    a: 'Yes. All equipment is sterile and single-use. Blood is screened for blood-borne infections before being released to hospitals.',
  },
  {
    q: 'What should I do before and after donating?',
    a: 'Eat a full meal, drink plenty of water, and carry a photo ID. After donating, rest for 15 minutes, avoid heavy lifting for the rest of the day, and keep hydrated.',
  },
  {
    q: 'How is my blood used?',
    a: 'Donated blood is typed, tested, and stored. It is issued to partner hospitals for patients needing transfusion — trauma, surgery, cancer treatment, childbirth, and chronic illness.',
  },
  {
    q: 'How does a hospital request blood on this platform?',
    a: 'Registered hospitals log in to their dashboard, submit a request specifying blood group and units needed, and track the approval and fulfillment status in real time.',
  },
  {
    q: 'Is my personal information safe?',
    a: 'Yes. We store only the information needed to operate the blood bank, we do not sell personal data, and access is restricted by role. See our Privacy Policy for details.',
  },
];

const FAQItem = ({ item, isOpen, onToggle }) => (
  <div className="border-b border-gray-200">
    <button
      onClick={onToggle}
      className="flex w-full items-center justify-between py-5 text-left"
      aria-expanded={isOpen}
    >
      <span className="text-base font-semibold text-gray-900">{item.q}</span>
      <ChevronDown
        className={`h-5 w-5 text-primary transition-transform duration-200 ${isOpen ? 'rotate-180' : ''}`}
      />
    </button>
    {isOpen && (
      <p className="pb-5 text-gray-600 leading-relaxed">{item.a}</p>
    )}
  </div>
);

const FAQPage = () => {
  const [openIndex, setOpenIndex] = useState(0);

  return (
    <div className="flex-grow py-16 px-4 sm:px-6 lg:px-8 bg-secondary w-full">
      <div className="max-w-3xl mx-auto">
        <h1 className="text-4xl font-extrabold text-gray-900 tracking-tight sm:text-5xl mb-4">
          Frequently Asked Questions
        </h1>
        <p className="text-lg text-gray-600 mb-10">
          Answers to common questions about donating blood and using RedCatalyst.
        </p>

        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 px-6 sm:px-8">
          {FAQS.map((item, i) => (
            <FAQItem
              key={item.q}
              item={item}
              isOpen={openIndex === i}
              onToggle={() => setOpenIndex(openIndex === i ? -1 : i)}
            />
          ))}
        </div>

        <p className="mt-10 text-center text-gray-600">
          Still have questions?{' '}
          <a href="/contact" className="text-primary font-medium hover:underline">
            Get in touch
          </a>
          .
        </p>
      </div>
    </div>
  );
};

export default FAQPage;
