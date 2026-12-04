/**
 * Shows a skeleton while a query loads for the first time and an error with a retry button
 * when it fails; renders its children once there is data.
 */
export default function QueryBoundary({ isLoading, isError, error, onRetry, children }) {
  if (isLoading) {
    return (
      <div className="animate-pulse space-y-3" aria-busy="true" aria-label="Loading">
        <div className="h-24 rounded-lg bg-gray-200" />
        <div className="h-40 rounded-lg bg-gray-200" />
      </div>
    );
  }
  if (isError) {
    return (
      <div role="alert" className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-800">
        <p>{error?.message || 'Something went wrong while loading this page.'}</p>
        <button
          type="button"
          onClick={onRetry}
          className="mt-3 rounded-md bg-red-700 px-3 py-1.5 text-white hover:bg-red-800"
        >
          Try again
        </button>
      </div>
    );
  }
  return children;
}