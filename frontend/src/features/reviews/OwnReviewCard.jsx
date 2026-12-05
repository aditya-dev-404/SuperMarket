import { useState } from 'react';
import StarRating from './StarRating';
import { formatReviewDate, reviewErrorMessage } from './reviewUi';
import { useReviewMutations } from './useReviews';

const buttonClasses =
  'rounded-md border border-gray-300 px-3 py-1.5 text-sm font-medium text-gray-700 hover:bg-gray-50 disabled:opacity-60';

/** The customer's own review with edit and delete (delete asks for confirmation inline). */
export default function OwnReviewCard({ productId, review, onEdit }) {
  const { remove } = useReviewMutations(productId);
  const [confirming, setConfirming] = useState(false);

  return (
    <div className="flex flex-col gap-2 rounded-lg border border-blue-100 bg-blue-50/40 p-4">
      <p className="text-sm font-semibold text-gray-900">Your review</p>
      <div className="flex flex-wrap items-center gap-2">
        <StarRating value={review.rating} sizeClass="text-sm" />
        {review.title && <span className="text-sm font-medium text-gray-900">{review.title}</span>}
      </div>
      {review.comment && (
        <p className="whitespace-pre-line text-sm text-gray-700">{review.comment}</p>
      )}
      <p className="text-xs text-gray-500">
        {formatReviewDate(review.createdAt)}
        {review.edited ? ' (edited)' : ''}
      </p>

      {remove.isError && (
        <p role="alert" className="text-sm text-red-600">
          {reviewErrorMessage(remove.error)}
        </p>
      )}

      {confirming ? (
        <div className="flex flex-wrap items-center gap-3">
          <span className="text-sm text-gray-700">Delete your review?</span>
          <button
            type="button"
            onClick={() => remove.mutate()}
            disabled={remove.isPending}
            className="rounded-md bg-red-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-red-700 disabled:opacity-60"
          >
            {remove.isPending ? 'Deleting…' : 'Yes, delete'}
          </button>
          <button
            type="button"
            onClick={() => setConfirming(false)}
            disabled={remove.isPending}
            className={buttonClasses}
          >
            Keep it
          </button>
        </div>
      ) : (
        <div className="flex gap-3">
          <button type="button" onClick={onEdit} className={buttonClasses}>
            Edit
          </button>
          <button type="button" onClick={() => setConfirming(true)} className={buttonClasses}>
            Delete
          </button>
        </div>
      )}
    </div>
  );
}
