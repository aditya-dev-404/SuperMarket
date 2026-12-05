import { FaCheckCircle } from 'react-icons/fa';
import StarRating from './StarRating';
import { formatReviewDate } from './reviewUi';

export default function ReviewItem({ review, isOwn = false }) {
  return (
    <li className="flex flex-col gap-1.5 border-b border-gray-100 py-4 last:border-b-0">
      <div className="flex flex-wrap items-center gap-2">
        <StarRating value={review.rating} sizeClass="text-sm" />
        {review.title && <h4 className="text-sm font-semibold text-gray-900">{review.title}</h4>}
        {isOwn && (
          <span className="rounded bg-blue-50 px-1.5 py-0.5 text-xs font-medium text-blue-700">
            Your review
          </span>
        )}
      </div>

      {review.comment && (
        <p className="whitespace-pre-line text-sm text-gray-700">{review.comment}</p>
      )}

      <p className="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-gray-500">
        <span>{review.reviewerName}</span>
        {review.verifiedPurchase && (
          <span className="inline-flex items-center gap-1 text-green-700">
            <FaCheckCircle aria-hidden="true" />
            Verified purchase
          </span>
        )}
        <span>{formatReviewDate(review.createdAt)}</span>
        {review.edited && <span>(edited)</span>}
      </p>
    </li>
  );
}
