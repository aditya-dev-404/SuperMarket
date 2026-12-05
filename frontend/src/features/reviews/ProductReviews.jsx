import { useEffect, useRef, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { useUserScope } from '../../hooks/useUserScope';
import OwnReviewCard from './OwnReviewCard';
import RatingSummary from './RatingSummary';
import ReviewForm from './ReviewForm';
import ReviewList from './ReviewList';
import { useOwnReview, useReviewEligibility, useReviewSummary } from './useReviews';

const WRITE_HASH = '#write-review';

/**
 * The whole reviews section of the product page: summary, write/edit area and the list.
 * Drop it in with <ProductReviews productId={product.id} />.
 */
export default function ProductReviews({ productId }) {
  const { isAuthenticated } = useUserScope();
  const { hash } = useLocation();
  const sectionRef = useRef(null);
  const [chosenMode, setMode] = useState(null); // null until the customer clicks something

  const summary = useReviewSummary(productId);
  const eligibility = useReviewEligibility(productId);
  const status = eligibility.data?.status;
  const own = useOwnReview(productId, status === 'ALREADY_REVIEWED');

  // The "Write a review" link on delivered order items lands here with #write-review, and the
  // form starts open. Derived while rendering (no setState in an effect); a click overrides it.
  const opensFromLink = hash === WRITE_HASH && status === 'CAN_REVIEW';
  const mode = chosenMode ?? (opensFromLink ? 'write' : 'idle'); // idle | write | edit

  useEffect(() => {
    if (opensFromLink) {
      sectionRef.current?.scrollIntoView?.({ behavior: 'smooth' });
    }
  }, [opensFromLink]);

  const closeForm = () => setMode('idle');

  const renderAction = () => {
    if (!isAuthenticated) {
      return (
        <p className="text-sm text-gray-600">
          <Link to="/login" className="font-medium text-blue-600 hover:underline">
            Log in
          </Link>{' '}
          to review products you have bought.
        </p>
      );
    }

    switch (status) {
      case 'CAN_REVIEW':
        return mode === 'write' ? (
          <ReviewForm productId={productId} onDone={closeForm} onCancel={closeForm} />
        ) : (
          <button
            type="button"
            onClick={() => setMode('write')}
            className="self-start rounded-md bg-blue-600 px-4 py-2 text-sm font-medium text-white hover:bg-blue-700"
          >
            Write a review
          </button>
        );
      case 'ALREADY_REVIEWED':
        if (!own.data) return null;
        return mode === 'edit' ? (
          <ReviewForm
            productId={productId}
            review={own.data}
            onDone={closeForm}
            onCancel={closeForm}
          />
        ) : (
          <OwnReviewCard
            productId={productId}
            review={own.data}
            onEdit={() => setMode('edit')}
          />
        );
      case 'NOT_PURCHASED':
        return (
          <p className="text-sm text-gray-500">
            Only customers who have received this product can review it.
          </p>
        );
      case 'REVIEW_REMOVED':
        return (
          <p className="text-sm text-gray-500">
            Your review of this product was removed by a moderator.
          </p>
        );
      default:
        return null;
    }
  };

  return (
    <section ref={sectionRef} id="write-review" aria-labelledby="reviews-heading" className="flex flex-col gap-6">
      <h2 id="reviews-heading" className="text-xl font-semibold text-gray-900">
        Customer reviews
      </h2>

      {summary.isLoading ? (
        <div className="h-24 animate-pulse rounded bg-gray-100" aria-busy="true" />
      ) : summary.isError ? (
        <p role="alert" className="text-sm text-red-600">
          Could not load the rating summary.
        </p>
      ) : (
        <RatingSummary summary={summary.data} />
      )}

      {renderAction()}

      <ReviewList productId={productId} ownReviewId={eligibility.data?.reviewId ?? null} />
    </section>
  );
}