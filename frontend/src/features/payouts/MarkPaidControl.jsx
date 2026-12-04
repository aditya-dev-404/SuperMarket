import { useState } from 'react';

/**
 * Inline form to record the bank transfer reference and mark a payout as paid.
 */
export default function MarkPaidControl({ onSubmit, pending = false }) {
  const [open, setOpen] = useState(false);
  const [reference, setReference] = useState('');

  if (!open) {
    return (
      <button
        type="button"
        onClick={() => setOpen(true)}
        className="rounded-md bg-indigo-600 px-3 py-1.5 text-sm text-white hover:bg-indigo-700"
      >
        Mark as paid
      </button>
    );
  }

  const trimmed = reference.trim();

  function handleSubmit(event) {
    event.preventDefault();
    if (trimmed) {
      onSubmit(trimmed);
    }
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-wrap items-center gap-2">
      <input
        type="text"
        value={reference}
        onChange={(event) => setReference(event.target.value)}
        maxLength={100}
        placeholder="Transfer reference"
        aria-label="Transfer reference"
        className="w-44 rounded-md border border-gray-300 px-2 py-1.5 text-sm"
      />
      <button
        type="submit"
        disabled={!trimmed || pending}
        className="rounded-md bg-green-600 px-3 py-1.5 text-sm text-white hover:bg-green-700 disabled:opacity-50"
      >
        {pending ? 'Saving...' : 'Confirm'}
      </button>
      <button
        type="button"
        onClick={() => {
          setOpen(false);
          setReference('');
        }}
        className="rounded-md border border-gray-300 px-3 py-1.5 text-sm hover:bg-gray-50"
      >
        Cancel
      </button>
    </form>
  );
}