import { useState } from 'react';
import StarRating from './StarRating';
import { formatReviewDate, reviewErrorMessage } from './reviewUi';
import { useRemoveReview } from './useReviewLists';

const REASON_MAX = 255;

const buttonClasses =
  'rounded-md border border-gray-300 px-3 py-1.5 text-sm font-medium text-gray-700 hover:bg-gray-50 disabled:opacity-60';

/** One review in the admin list, with the "remove with a reason" flow. */
export default function AdminReviewRow({ review, onFilterProduct }) {
  const remove = useRemoveReview();
  const [open, setOpen] = useState(false);
  const [reason, setReason] = useState('');
  const [reasonError, setReasonError] = useState('');

  const handleConfirm = () => {
    const trimmed = reason.trim();
    if (!trimmed) {
      setReasonError('A reason is required.');
      return;
    }
    setReasonError('');
    remove.mutate({ reviewId: review.id, reason: trimmed }, { onSuccess: () => setOpen(false) });
  };

  const handleCancel = () => {
    setOpen(false);
    setReason('');
    setReasonError('');
    remove.reset();
  };

  return (
    <li className="flex flex-col gap-2 rounded-lg border border-gray-200 p-4">
      <div className="flex flex-wrap items-center gap-2">
        <StarRating value={review.rating} sizeClass="text-sm" />
        {review.title && <h3 className="text-sm font-semibold text-gray-900">{review.title}</h3>}
        {review.removed && (
          <span className="rounded bg-red-50 px-1.5 py-0.5 text-xs font-medium text-red-700">
            Removed
          </span>
        )}
      </div>

      {review.comment && (
        <p className="whitespace-pre-line text-sm text-gray-700">{review.comment}</p>
      )}

      <p className="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-gray-500">
        <span>
          {review.reviewerName} ({review.reviewerEmail})
        </span>
        <button
          type="button"
          onClick={() => onFilterProduct({ id: review.productId, name: review.productName })}
          className="font-medium text-blue-600 hover:underline"
        >
          {review.productName}
        </button>
        <span>{formatReviewDate(review.createdAt)}</span>
        {review.edited && <span>(edited)</span>}
      </p>

      {review.removed ? (
        <p className="text-xs text-red-700">
          Removed on {formatReviewDate(review.removedAt)}: {review.removalReason}
        </p>
      ) : open ? (
        <div className="flex flex-col gap-2">
          <label
            htmlFor={`remove-reason-${review.id}`}
            className="text-sm font-medium text-gray-700"
          >
            Reason for removal
          </label>
          <textarea
            id={`remove-reason-${review.id}`}
            rows={2}
            value={reason}
            maxLength={REASON_MAX}
            onChange={(event) => setReason(event.target.value)}
            disabled={remove.isPending}
            className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
          />
          {reasonError && (
            <p role="alert" className="text-sm text-red-600">
              {reasonError}
            </p>
          )}
          {remove.isError && (
            <p role="alert" className="text-sm text-red-600">
              {reviewErrorMessage(remove.error)}
            </p>
          )}
          <div className="flex gap-3">
            <button
              type="button"
              onClick={handleConfirm}
              disabled={remove.isPending}
              className="rounded-md bg-red-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-red-700 disabled:opacity-60"
            >
              {remove.isPending ? 'Removing…' : 'Confirm removal'}
            </button>
            <button
              type="button"
              onClick={handleCancel}
              disabled={remove.isPending}
              className={buttonClasses}
            >
              Cancel
            </button>
          </div>
        </div>
      ) : (
        <div>
          <button type="button" onClick={() => setOpen(true)} className={buttonClasses}>
            Remove review
          </button>
        </div>
      )}
    </li>
  );
}
