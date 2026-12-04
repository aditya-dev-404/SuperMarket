import { useState } from 'react';

/**
 * A button that needs a second click to confirm, for actions that move money.
 */
export default function ConfirmButton({ label, confirmLabel = 'Confirm', onConfirm, pending = false }) {
  const [confirming, setConfirming] = useState(false);

  if (!confirming) {
    return (
      <button
        type="button"
        disabled={pending}
        onClick={() => setConfirming(true)}
        className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm text-white hover:bg-indigo-700 disabled:opacity-50"
      >
        {pending ? 'Working...' : label}
      </button>
    );
  }
  return (
    <span className="inline-flex gap-2">
      <button
        type="button"
        onClick={() => {
          setConfirming(false);
          onConfirm();
        }}
        className="rounded-md bg-green-600 px-3 py-1.5 text-sm text-white hover:bg-green-700"
      >
        {confirmLabel}
      </button>
      <button
        type="button"
        onClick={() => setConfirming(false)}
        className="rounded-md border border-gray-300 px-3 py-1.5 text-sm hover:bg-gray-50"
      >
        Cancel
      </button>
    </span>
  );
}