import { useState } from 'react';
import { Link } from 'react-router-dom';
import OwnReviewCard from '../features/reviews/OwnReviewCard';
import ReviewForm from '../features/reviews/ReviewForm';
import ReviewPager from '../features/reviews/ReviewPager';
import ReviewsPageState from '../features/reviews/ReviewsPageState';
import { useMyReviews } from '../features/reviews/useReviewLists';

export default function MyReviewsPage() {
  const [page, setPage] = useState(0);
  const [editingId, setEditingId] = useState(null);
  const { data, isLoading, isError, refetch } = useMyReviews(page);

  const reviews = data?.content ?? [];
  const totalPages = data?.totalPages ?? 1;

  return (
    <div className="mx-auto max-w-5xl px-4 py-8">
      <h1 className="text-2xl font-semibold text-gray-900">My reviews</h1>
      <p className="mt-1 text-sm text-gray-600">
        Reviews you have written for products you bought. You can edit or delete them any time.
      </p>

      <ReviewsPageState
        isLoading={isLoading}
        isError={isError}
        onRetry={refetch}
        isEmpty={reviews.length === 0}
        emptyMessage={
          page > 0
            ? 'There are no reviews on this page.'
            : 'You have not written any reviews yet. Once an order is delivered you can review its products.'
        }
        emptyAction={
          page > 0 ? (
            <button
              type="button"
              onClick={() => setPage(0)}
              className="rounded-md border border-gray-300 px-3 py-1.5 text-gray-700 hover:bg-gray-50"
            >
              Back to the first page
            </button>
          ) : null
        }
      >
        <ul className="mt-6 flex flex-col gap-6">
          {reviews.map((review) => (
            <li key={review.id} className="flex flex-col gap-2">
              <Link
                to={`/products/${review.productSlug}`}
                className="text-sm font-medium text-blue-600 hover:underline"
              >
                {review.productName}
              </Link>
              {editingId === review.id ? (
                <ReviewForm
                  productId={review.productId}
                  review={review}
                  onDone={() => setEditingId(null)}
                  onCancel={() => setEditingId(null)}
                />
              ) : (
                <OwnReviewCard
                  productId={review.productId}
                  review={review}
                  onEdit={() => setEditingId(review.id)}
                />
              )}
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
