import { useState } from 'react';
import ProductFilterChip from '../features/reviews/ProductFilterChip';
import ReviewPager from '../features/reviews/ReviewPager';
import ReviewsPageState from '../features/reviews/ReviewsPageState';
import StarRating from '../features/reviews/StarRating';
import { formatReviewDate } from '../features/reviews/reviewUi';
import { useVendorReviews } from '../features/reviews/useReviewLists';

export default function VendorReviewsPage() {
  const [page, setPage] = useState(0);
  const [product, setProduct] = useState(null);
  const { data, isLoading, isError, refetch } = useVendorReviews({
    productId: product?.id,
    page,
  });

  const reviews = data?.content ?? [];
  const totalPages = data?.totalPages ?? 1;

  const filterByProduct = (selected) => {
    setProduct(selected);
    setPage(0);
  };

  return (
    <div className="mx-auto max-w-5xl px-4 py-8">
      <h1 className="text-2xl font-semibold text-gray-900">Reviews on my products</h1>
      <p className="mt-1 text-sm text-gray-600">
        What customers say about your products. Reviews are read-only; only an admin can remove one.
      </p>

      <div className="mt-4">
        <ProductFilterChip product={product} onClear={() => filterByProduct(null)} />
      </div>

      <ReviewsPageState
        isLoading={isLoading}
        isError={isError}
        onRetry={refetch}
        isEmpty={reviews.length === 0}
        emptyMessage="No reviews yet."
      >
        <ul className="mt-6 flex flex-col gap-4">
          {reviews.map((review) => (
            <li key={review.id} className="flex flex-col gap-2 rounded-lg border border-gray-200 p-4">
              <button
                type="button"
                onClick={() => filterByProduct({ id: review.productId, name: review.productName })}
                className="self-start text-sm font-medium text-blue-600 hover:underline"
              >
                {review.productName}
              </button>
              <div className="flex flex-wrap items-center gap-2">
                <StarRating value={review.rating} sizeClass="text-sm" />
                {review.title && (
                  <h3 className="text-sm font-semibold text-gray-900">{review.title}</h3>
                )}
              </div>
              {review.comment && (
                <p className="whitespace-pre-line text-sm text-gray-700">{review.comment}</p>
              )}
              <p className="text-xs text-gray-500">
                {review.reviewerName} · {formatReviewDate(review.createdAt)}
                {review.edited ? ' (edited)' : ''}
              </p>
            </li>
          ))}
        </ul>
        <div className="mt-6">
          <ReviewPager page={page} totalPages={totalPages} onChange={setPage} />
        </div>
      </ReviewsPageState>
    </div>
  );
}
