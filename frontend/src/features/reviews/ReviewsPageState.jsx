/** Loading skeleton, error with retry and empty message shared by the review list pages. */
export default function ReviewsPageState({
  isLoading,
  isError,
  onRetry,
  isEmpty,
  emptyMessage,
  emptyAction = null,
  children,
}) {
  if (isLoading) {
    return (
      <div className="mt-6 flex flex-col gap-3" aria-busy="true">
        {[0, 1, 2].map((key) => (
          <div key={key} className="h-24 animate-pulse rounded bg-gray-100" />
        ))}
      </div>
    );
  }

  if (isError) {
    return (
      <div role="alert" className="mt-6 flex items-center gap-3 text-sm text-red-600">
        <span>Could not load reviews.</span>
        <button
          type="button"
          onClick={onRetry}
          className="rounded-md border border-gray-300 px-3 py-1.5 text-gray-700 hover:bg-gray-50"
        >
          Retry
        </button>
      </div>
    );
  }

  if (isEmpty) {
    return (
      <div className="mt-6 flex flex-col items-start gap-3 text-sm text-gray-500">
        <p>{emptyMessage}</p>
        {emptyAction}
      </div>
    );
  }

  return children;
}
