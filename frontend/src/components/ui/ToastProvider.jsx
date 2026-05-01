import React, { createContext, useCallback, useContext, useMemo, useState } from 'react';
import { CheckCircle2, AlertCircle, Info, X } from 'lucide-react';

const ToastContext = createContext(null);

const STYLES = {
  success: {
    wrap: 'bg-emerald-50 border-emerald-200 text-emerald-800',
    icon: CheckCircle2,
    iconColor: 'text-emerald-600',
  },
  error: {
    wrap: 'bg-red-50 border-red-200 text-red-700',
    icon: AlertCircle,
    iconColor: 'text-red-600',
  },
  info: {
    wrap: 'bg-sky-50 border-sky-200 text-sky-800',
    icon: Info,
    iconColor: 'text-sky-600',
  },
};

let nextId = 1;

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([]);

  const dismiss = useCallback((id) => {
    setToasts((prev) => prev.filter((t) => t.id !== id));
  }, []);

  const show = useCallback((type, text, duration = 4000) => {
    const id = nextId++;
    setToasts((prev) => [...prev, { id, type, text }]);
    if (duration > 0) {
      setTimeout(() => dismiss(id), duration);
    }
    return id;
  }, [dismiss]);

  const value = useMemo(() => ({
    success: (text, duration) => show('success', text, duration),
    error: (text, duration) => show('error', text, duration),
    info: (text, duration) => show('info', text, duration),
    dismiss,
  }), [dismiss, show]);

  return (
    <ToastContext.Provider value={value}>
      {children}
      <div
        aria-live="polite"
        className="fixed bottom-6 right-6 z-[100] flex flex-col gap-3 w-full max-w-sm pointer-events-none"
      >
        {toasts.map(({ id, type, text }) => {
          const style = STYLES[type] || STYLES.info;
          const Icon = style.icon;
          return (
            <div
              key={id}
              role="status"
              className={`flex items-start gap-3 rounded-xl border shadow-lg px-4 py-3 pointer-events-auto animate-[fadeIn_0.2s_ease-out] ${style.wrap}`}
            >
              <Icon className={`h-5 w-5 flex-shrink-0 mt-0.5 ${style.iconColor}`} />
              <p className="flex-1 text-sm leading-snug">{text}</p>
              <button
                onClick={() => dismiss(id)}
                className="flex-shrink-0 text-current opacity-60 hover:opacity-100 transition-opacity"
                aria-label="Dismiss notification"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
          );
        })}
      </div>
    </ToastContext.Provider>
  );
}

// eslint-disable-next-line react-refresh/only-export-components
export function useToast() {
  const ctx = useContext(ToastContext);
  if (!ctx) {
    throw new Error('useToast must be used within a ToastProvider');
  }
  return ctx;
}
