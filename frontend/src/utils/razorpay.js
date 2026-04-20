/**
 * Razorpay helpers for the Hospital portal.
 * Flow:
 *   1. Backend creates an order via POST /api/hospital/razorpay/{requestId}
 *   2. We open Razorpay Checkout in the browser with the returned order id
 *   3. On success, we POST /api/hospital/payment-success to mark the payment paid
 */

const RAZORPAY_SCRIPT = 'https://checkout.razorpay.com/v1/checkout.js';

let scriptPromise = null;

/** Lazily load the Razorpay Checkout script. Resolves to true on success. */
export function loadRazorpayScript() {
  if (typeof window === 'undefined') return Promise.resolve(false);
  if (window.Razorpay) return Promise.resolve(true);
  if (scriptPromise) return scriptPromise;

  scriptPromise = new Promise((resolve) => {
    const script = document.createElement('script');
    script.src = RAZORPAY_SCRIPT;
    script.async = true;
    script.onload = () => resolve(true);
    script.onerror = () => {
      scriptPromise = null;
      resolve(false);
    };
    document.body.appendChild(script);
  });
  return scriptPromise;
}

/**
 * Open the Razorpay checkout modal.
 * @param {object} opts
 * @param {string} opts.key               Razorpay public key
 * @param {string} opts.orderId           Order id from the backend
 * @param {number} opts.amountPaise       Amount in paise (rupees * 100)
 * @param {string} opts.name              Merchant/organisation name
 * @param {string} opts.description       Short payment description
 * @param {string} [opts.prefillName]
 * @param {string} [opts.prefillEmail]
 * @param {string} [opts.prefillContact]
 * @param {(resp: object) => void} opts.onSuccess  Called with the Razorpay success payload
 * @param {(err: Error) => void} [opts.onDismiss]  Called if the user closes the modal
 */
export async function openCheckout(opts) {
  const ok = await loadRazorpayScript();
  if (!ok) {
    throw new Error('Could not load the Razorpay checkout script. Check your connection and try again.');
  }

  const rzp = new window.Razorpay({
    key: opts.key,
    order_id: opts.orderId,
    amount: opts.amountPaise,
    currency: 'INR',
    name: opts.name || 'RedCatalyst Blood Bank',
    description: opts.description || 'Blood request payment',
    prefill: {
      name: opts.prefillName || '',
      email: opts.prefillEmail || '',
      contact: opts.prefillContact || '',
    },
    theme: { color: '#DC2626' },
    handler: (resp) => opts.onSuccess?.(resp),
    modal: {
      ondismiss: () => opts.onDismiss?.(new Error('Payment cancelled')),
    },
  });
  rzp.open();
}
