export default function PageControls({ page, totalPages, onPageChange }) {
  if (totalPages <= 1) {
    return null;
  }
  const buttonClass =
    'rounded-md border border-gray-300 px-3 py-1.5 text-sm hover:bg-gray-50 disabled:cursor-not-allowed disabled:opacity-50';
  return (
    <nav className="mt-4 flex items-center justify-between" aria-label="Pagination">
      <button type="button" className={buttonClass} disabled={page === 0} onClick={() => onPageChange(page - 1)}>
        Previous
      </button>
      <span className="text-sm text-gray-600">
        Page {page + 1} of {totalPages}
      </span>
      <button
        type="button"
        className={buttonClass}
        disabled={page + 1 >= totalPages}
        onClick={() => onPageChange(page + 1)}
      >
        Next
      </button>
    </nav>
  );
}