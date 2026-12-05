import { useState } from 'react';
import StarInput from './StarInput';
import { COMMENT_MAX, TITLE_MAX, reviewErrorMessage } from './reviewUi';
import { useReviewMutations } from './useReviews';

const inputClasses =
  'w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500';

/** Create form, or edit form when an existing `review` is passed. */
export default function ReviewForm({ productId, review = null, onDone, onCancel }) {
  const isEdit = Boolean(review);
  const { create, update } = useReviewMutations(productId);
  const mutation = isEdit ? update : create;

  const [rating, setRating] = useState(review?.rating ?? 0);
  const [title, setTitle] = useState(review?.title ?? '');
  const [comment, setComment] = useState(review?.comment ?? '');
  const [ratingError, setRatingError] = useState('');

  const fieldErrors = mutation.error?.fieldErrors ?? {};

  const handleSubmit = (event) => {
    event.preventDefault();
    if (rating < 1) {
      setRatingError('Please select a rating.');
      return;
    }
    setRatingError('');
    mutation.mutate(
      { rating, title: title.trim(), comment: comment.trim() },
      { onSuccess: () => onDone?.() },
    );
  };

  return (
    <form
      onSubmit={handleSubmit}
      noValidate
      className="flex flex-col gap-4 rounded-lg border border-gray-200 p-4"
    >
      <h3 className="text-base font-semibold text-gray-900">
        {isEdit ? 'Edit your review' : 'Write a review'}
      </h3>

      <div className="flex flex-col gap-1">
        <StarInput
          value={rating}
          onChange={(value) => {
            setRating(value);
            setRatingError('');
          }}
          disabled={mutation.isPending}
        />
        {(ratingError || fieldErrors.rating) && (
          <p role="alert" className="text-sm text-red-600">
            {ratingError || fieldErrors.rating}
          </p>
        )}
      </div>

      <div className="flex flex-col gap-1">
        <label htmlFor="review-title" className="text-sm font-medium text-gray-700">
          Title <span className="font-normal text-gray-400">(optional)</span>
        </label>
        <input
          id="review-title"
          type="text"
          value={title}
          maxLength={TITLE_MAX}
          onChange={(event) => setTitle(event.target.value)}
          disabled={mutation.isPending}
          className={inputClasses}
        />
        <p className="text-right text-xs text-gray-400">
          {title.length}/{TITLE_MAX}
        </p>
        {fieldErrors.title && <p className="text-sm text-red-600">{fieldErrors.title}</p>}
      </div>

      <div className="flex flex-col gap-1">
        <label htmlFor="review-comment" className="text-sm font-medium text-gray-700">
          Your review <span className="font-normal text-gray-400">(optional)</span>
        </label>
        <textarea
          id="review-comment"
          rows={4}
          value={comment}
          maxLength={COMMENT_MAX}
          onChange={(event) => setComment(event.target.value)}
          disabled={mutation.isPending}
          className={inputClasses}
        />
        <p className="text-right text-xs text-gray-400">
          {comment.length}/{COMMENT_MAX}
        </p>
        {fieldErrors.comment && <p className="text-sm text-red-600">{fieldErrors.comment}</p>}
      </div>

      {mutation.isError && (
        <p role="alert" className="text-sm text-red-600">
          {reviewErrorMessage(mutation.error)}
        </p>
      )}

      <div className="flex gap-3">
        <button
          type="submit"
          disabled={mutation.isPending}
          className="rounded-md bg-blue-600 px-4 py-2 text-sm font-medium text-white hover:bg-blue-700 disabled:opacity-60"
        >
          {mutation.isPending ? 'Saving…' : isEdit ? 'Save changes' : 'Submit review'}
        </button>
        <button
          type="button"
          onClick={onCancel}
          disabled={mutation.isPending}
          className="rounded-md border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50"
        >
          Cancel
        </button>
      </div>
    </form>
  );
}
