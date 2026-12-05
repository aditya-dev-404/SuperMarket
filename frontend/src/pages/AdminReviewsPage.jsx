import { useState } from 'react';
import AdminReviewRow from '../features/reviews/AdminReviewRow';
import ProductFilterChip from '../features/reviews/ProductFilterChip';
import ReviewPager from '../features/reviews/ReviewPager';
import ReviewsPageState from '../features/reviews/ReviewsPageState';
import { useAdminReviews } from '../features/reviews/useReviewLists';

const VISIBILITY_OPTIONS = [
  { value: 'ALL', label: 'All reviews' },
  { value: 'VISIBLE', label: 'Visible only' },
  { value: 'REMOVED', label: 'Removed only' },
];

export default function AdminReviewsPage() {
  const [page, setPage] = useState(0);
  const [visibility, setVisibility] = useState('ALL');
  const [product, setProduct] = useState(null);
  const { data, isLoading, isError, refetch } = useAdminReviews({
    productId: product?.id,
    visibility,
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
      <h1 className="text-2xl font-semibold text-gray-900">Review moderation</h1>
      <p className="mt-1 text-sm text-gray-600">
        Removing a review needs a reason. The customer cannot post a new review for that product.
      </p>

      <div className="mt-4 flex flex-wrap items-center gap-3">
        <label htmlFor="review-visibility" className="text-sm font-medium text-gray-700">
          Show
        </label>
        <select
          id="review-visibility"
          value={visibility}
          onChange={(event) => {
            setVisibility(event.target.value);
            setPage(0);
          }}
          className="rounded-md border border-gray-300 px-3 py-1.5 text-sm"
        >
          {VISIBILITY_OPTIONS.map((option) => (
            <option key={option.value} value={option.value}>
              {option.label}
            </option>
          ))}
        </select>
        <ProductFilterChip product={product} onClear={() => filterByProduct(null)} />
      </div>

      <ReviewsPageState
        isLoading={isLoading}
        isError={isError}
        onRetry={refetch}
        isEmpty={reviews.length === 0}
        emptyMessage="No reviews match these filters."
      >
        <ul className="mt-6 flex flex-col gap-4">
          {reviews.map((review) => (
            <AdminReviewRow key={review.id} review={review} onFilterProduct={filterByProduct} />
          ))}
        </ul>
        <div className="mt-6">
          <ReviewPager page={page} totalPages={totalPages} onChange={setPage} />
        </div>
      </ReviewsPageState>
    </div>
  );
}
