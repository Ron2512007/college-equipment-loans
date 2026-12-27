import { useEffect } from 'react';

export default function Toast({ toast, onDone }) {
  useEffect(() => {
    if (!toast) return undefined;
    const timer = setTimeout(onDone, 5000);
    return () => clearTimeout(timer);
  }, [toast, onDone]);

  return (
    <div className="toast-area" role="status">
      {toast && <p key={toast.key} className={toast.isError ? 'toast error' : 'toast'}>{toast.text}</p>}
    </div>
  );
}
