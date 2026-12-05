import { useState } from 'react';
import ReviewItem from './ReviewItem';
import { useProductReviews } from './useReviews';

const pagerButtonClasses =
  'rounded-md border border-gray-300 px-3 py-1.5 text-sm text-gray-700 hover:bg-gray-50 disabled:opacity-50';

/** Paginated reviews of a product, newest first. */
export default function ReviewList({ productId, ownReviewId = null }) {
  const [page, setPage] = useState(0);
  const { data, isLoading, isError, refetch, isFetching } = useProductReviews(productId, page);

  if (isLoading) {
    return (
      <div className="flex flex-col gap-3" aria-busy="true">
        {[0, 1, 2].map((key) => (
          <div key={key} className="h-16 animate-pulse rounded bg-gray-100" />
        ))}
      </div>
    );
  }

  if (isError) {
    return (
      <div role="alert" className="flex items-center gap-3 text-sm text-red-600">
        <span>Could not load reviews.</span>
        <button type="button" onClick={() => refetch()} className={pagerButtonClasses}>
          Retry
        </button>
      </div>
    );
  }

  const reviews = data?.content ?? [];
  const totalPages = data?.totalPages ?? 1;

  if (reviews.length === 0) {
    return <p className="text-sm text-gray-500">No reviews to show yet.</p>;
  }

  return (
    <div className="flex flex-col gap-3">
      <ul className={isFetching ? 'opacity-70' : ''}>
        {reviews.map((review) => (
          <ReviewItem key={review.id} review={review} isOwn={review.id === ownReviewId} />
        ))}
      </ul>

      {totalPages > 1 && (
        <nav aria-label="Review pages" className="flex items-center justify-between">
          <button
            type="button"
            onClick={() => setPage((current) => current - 1)}
            disabled={page === 0}
            className={pagerButtonClasses}
          >
            Previous
          </button>
          <span className="text-sm text-gray-600">
            Page {page + 1} of {totalPages}
          </span>
          <button
            type="button"
            onClick={() => setPage((current) => current + 1)}
            disabled={page + 1 >= totalPages}
            className={pagerButtonClasses}
          >
            Next
          </button>
        </nav>
      )}
    </div>
  );
}
