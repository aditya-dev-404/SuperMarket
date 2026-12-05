const buttonClasses =
  'rounded-md border border-gray-300 px-3 py-1.5 text-sm text-gray-700 hover:bg-gray-50 disabled:opacity-50';

/** Previous / Next controls for 0-based pages; renders nothing for a single page. */
export default function ReviewPager({ page, totalPages, onChange }) {
  if (!totalPages || totalPages <= 1) return null;

  return (
    <nav aria-label="Pages" className="flex items-center justify-between">
      <button
        type="button"
        onClick={() => onChange(page - 1)}
        disabled={page === 0}
        className={buttonClasses}
      >
        Previous
      </button>
      <span className="text-sm text-gray-600">
        Page {page + 1} of {totalPages}
      </span>
      <button
        type="button"
        onClick={() => onChange(page + 1)}
        disabled={page + 1 >= totalPages}
        className={buttonClasses}
      >
        Next
      </button>
    </nav>
  );
}
