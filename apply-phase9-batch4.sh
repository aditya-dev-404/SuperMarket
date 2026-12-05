#!/usr/bin/env bash
# Phase 9 Batch 4: writes the review pages, components, tests and docs.
# Run from the SuperMarket repo root:   bash apply-phase9-batch4.sh
# Existing files with the same names are overwritten. Delete this script afterwards.
set -euo pipefail
ROOT="${1:-.}"

mkdir -p "$ROOT/frontend/src/features/reviews"
cat > "$ROOT/frontend/src/features/reviews/reviewListApi.js" <<'__P9_EOF__'
import { apiClient } from '../../api/axiosClient';

// List endpoints for the "My reviews", vendor and admin pages. Every function returns data.

function withProduct(params, productId) {
  return productId ? { ...params, productId } : params;
}

export async function fetchMyReviews({ page = 0, size = 10 } = {}) {
  const { data } = await apiClient.get('/reviews/me', { params: { page, size } });
  return data;
}

export async function fetchVendorReviews({ productId, page = 0, size = 20 } = {}) {
  const { data } = await apiClient.get('/vendor/reviews', {
    params: withProduct({ page, size }, productId),
  });
  return data;
}

export async function fetchAdminReviews({
  productId,
  visibility = 'ALL',
  page = 0,
  size = 20,
} = {}) {
  const { data } = await apiClient.get('/admin/reviews', {
    params: withProduct({ visibility, page, size }, productId),
  });
  return data;
}

export async function removeReview(reviewId, reason) {
  await apiClient.patch(`/admin/reviews/${reviewId}/remove`, { reason });
}
__P9_EOF__

mkdir -p "$ROOT/frontend/src/features/reviews"
cat > "$ROOT/frontend/src/features/reviews/useReviewLists.js" <<'__P9_EOF__'
import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useUserScope } from '../../hooks/useUserScope';
import * as reviewListApi from './reviewListApi';
import { reviewKeys } from './useReviews';

export function useMyReviews(page) {
  const { isAuthenticated, scope } = useUserScope();
  return useQuery({
    queryKey: ['reviews', 'mine', scope, page],
    queryFn: () => reviewListApi.fetchMyReviews({ page }),
    enabled: isAuthenticated,
    placeholderData: keepPreviousData,
  });
}

export function useVendorReviews({ productId, page }) {
  const { isAuthenticated, scope } = useUserScope();
  return useQuery({
    queryKey: ['reviews', 'vendor', scope, productId ?? null, page],
    queryFn: () => reviewListApi.fetchVendorReviews({ productId, page }),
    enabled: isAuthenticated,
    placeholderData: keepPreviousData,
  });
}

export function useAdminReviews({ productId, visibility, page }) {
  const { isAuthenticated, scope } = useUserScope();
  return useQuery({
    queryKey: ['reviews', 'admin', scope, productId ?? null, visibility, page],
    queryFn: () => reviewListApi.fetchAdminReviews({ productId, visibility, page }),
    enabled: isAuthenticated,
    placeholderData: keepPreviousData,
  });
}

export function useRemoveReview() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ reviewId, reason }) => reviewListApi.removeReview(reviewId, reason),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: reviewKeys.all }),
  });
}
__P9_EOF__

mkdir -p "$ROOT/frontend/src/features/reviews"
cat > "$ROOT/frontend/src/features/reviews/ReviewPager.jsx" <<'__P9_EOF__'
const buttonClasses =
  'rounded-md border border-gray-300 px-3 py-1.5 text-sm text-gray-700 hover:bg-gray-50 disabled:opacity-50';

/** Previous / Next controls for 0-based pages; renders nothing for a single page. */
export default function ReviewPager({ page, totalPages, onChange }) {
  if (!totalPages || totalPages <= 1) return null;

  return (
    <nav aria-label="Pages" className="flex items-center justify-between">
      <button
        type="button"
        onClick={() => onChange(page - 1)}
        disabled={page === 0}
        className={buttonClasses}
      >
        Previous
      </button>
      <span className="text-sm text-gray-600">
        Page {page + 1} of {totalPages}
      </span>
      <button
        type="button"
        onClick={() => onChange(page + 1)}
        disabled={page + 1 >= totalPages}
        className={buttonClasses}
      >
        Next
      </button>
    </nav>
  );
}
__P9_EOF__

mkdir -p "$ROOT/frontend/src/features/reviews"
cat > "$ROOT/frontend/src/features/reviews/ReviewsPageState.jsx" <<'__P9_EOF__'
/** Loading skeleton, error with retry and empty message shared by the review list pages. */
export default function ReviewsPageState({
  isLoading,
  isError,
  onRetry,
  isEmpty,
  emptyMessage,
  emptyAction = null,
  children,
}) {
  if (isLoading) {
    return (
      <div className="mt-6 flex flex-col gap-3" aria-busy="true">
        {[0, 1, 2].map((key) => (
          <div key={key} className="h-24 animate-pulse rounded bg-gray-100" />
        ))}
      </div>
    );
  }

  if (isError) {
    return (
      <div role="alert" className="mt-6 flex items-center gap-3 text-sm text-red-600">
        <span>Could not load reviews.</span>
        <button
          type="button"
          onClick={onRetry}
          className="rounded-md border border-gray-300 px-3 py-1.5 text-gray-700 hover:bg-gray-50"
        >
          Retry
        </button>
      </div>
    );
  }

  if (isEmpty) {
    return (
      <div className="mt-6 flex flex-col items-start gap-3 text-sm text-gray-500">
        <p>{emptyMessage}</p>
        {emptyAction}
      </div>
    );
  }

  return children;
}
__P9_EOF__

mkdir -p "$ROOT/frontend/src/features/reviews"
cat > "$ROOT/frontend/src/features/reviews/ProductFilterChip.jsx" <<'__P9_EOF__'
/** "Showing reviews of <product> [Show all]" chip used by the vendor and admin pages. */
export default function ProductFilterChip({ product, onClear }) {
  if (!product) return null;

  return (
    <p className="inline-flex items-center gap-2 rounded-full bg-blue-50 px-3 py-1 text-sm text-blue-800">
      <span>
        Showing reviews of <strong>{product.name}</strong>
      </span>
      <button type="button" onClick={onClear} className="font-medium underline">
        Show all
      </button>
    </p>
  );
}
__P9_EOF__

mkdir -p "$ROOT/frontend/src/features/reviews"
cat > "$ROOT/frontend/src/features/reviews/AdminReviewRow.jsx" <<'__P9_EOF__'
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
__P9_EOF__

mkdir -p "$ROOT/frontend/src/pages"
cat > "$ROOT/frontend/src/pages/MyReviewsPage.jsx" <<'__P9_EOF__'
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
__P9_EOF__

mkdir -p "$ROOT/frontend/src/pages"
cat > "$ROOT/frontend/src/pages/VendorReviewsPage.jsx" <<'__P9_EOF__'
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
__P9_EOF__

mkdir -p "$ROOT/frontend/src/pages"
cat > "$ROOT/frontend/src/pages/AdminReviewsPage.jsx" <<'__P9_EOF__'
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
__P9_EOF__

mkdir -p "$ROOT/frontend/src/pages"
cat > "$ROOT/frontend/src/pages/MyReviewsPage.test.jsx" <<'__P9_EOF__'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import * as reviewListApi from '../features/reviews/reviewListApi';
import MyReviewsPage from './MyReviewsPage';

vi.mock('../features/reviews/reviewListApi');
vi.mock('../hooks/useUserScope', () => ({
  useUserScope: () => ({ isAuthenticated: true, scope: 'user-1' }),
}));

const review = {
  id: 3,
  productId: 10,
  productName: 'Cotton Shirt',
  productSlug: 'cotton-shirt',
  rating: 4,
  title: 'Good',
  comment: 'Works well',
  edited: false,
  createdAt: '2026-12-05T10:00:00Z',
};

function renderPage() {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter>
        <MyReviewsPage />
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

describe('MyReviewsPage', () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it('lists my reviews with a link to the product', async () => {
    reviewListApi.fetchMyReviews.mockResolvedValue({ content: [review], totalPages: 1 });
    renderPage();

    const link = await screen.findByRole('link', { name: 'Cotton Shirt' });
    expect(link).toHaveAttribute('href', '/products/cotton-shirt');
    expect(screen.getByText('Works well')).toBeInTheDocument();
  });

  it('shows an empty message when there are no reviews', async () => {
    reviewListApi.fetchMyReviews.mockResolvedValue({ content: [], totalPages: 0 });
    renderPage();

    expect(await screen.findByText(/You have not written any reviews yet/)).toBeInTheDocument();
  });

  it('opens the edit form with the existing values', async () => {
    reviewListApi.fetchMyReviews.mockResolvedValue({ content: [review], totalPages: 1 });
    renderPage();

    fireEvent.click(await screen.findByRole('button', { name: 'Edit' }));

    expect(screen.getByText('Edit your review')).toBeInTheDocument();
    expect(screen.getByLabelText(/Title/)).toHaveValue('Good');
  });

  it('loads the next page', async () => {
    reviewListApi.fetchMyReviews.mockResolvedValue({ content: [review], totalPages: 2 });
    renderPage();

    fireEvent.click(await screen.findByRole('button', { name: 'Next' }));

    expect(reviewListApi.fetchMyReviews).toHaveBeenLastCalledWith({ page: 1 });
  });

  it('offers a retry when loading fails', async () => {
    reviewListApi.fetchMyReviews.mockRejectedValue(new Error('boom'));
    renderPage();

    expect(await screen.findByText('Could not load reviews.')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Retry' })).toBeInTheDocument();
  });
});
__P9_EOF__

mkdir -p "$ROOT/frontend/src/pages"
cat > "$ROOT/frontend/src/pages/VendorReviewsPage.test.jsx" <<'__P9_EOF__'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import * as reviewListApi from '../features/reviews/reviewListApi';
import VendorReviewsPage from './VendorReviewsPage';

vi.mock('../features/reviews/reviewListApi');
vi.mock('../hooks/useUserScope', () => ({
  useUserScope: () => ({ isAuthenticated: true, scope: 'vendor-1' }),
}));

const review = {
  id: 3,
  productId: 10,
  productName: 'Cotton Shirt',
  reviewerName: 'Aditya K.',
  rating: 5,
  title: 'Great',
  comment: 'Loved it',
  edited: true,
  createdAt: '2026-12-05T10:00:00Z',
};

function renderPage() {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  render(
    <QueryClientProvider client={queryClient}>
      <VendorReviewsPage />
    </QueryClientProvider>,
  );
}

describe('VendorReviewsPage', () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it('lists reviews of my products without any edit or remove action', async () => {
    reviewListApi.fetchVendorReviews.mockResolvedValue({ content: [review], totalPages: 1 });
    renderPage();

    expect(await screen.findByText('Loved it')).toBeInTheDocument();
    expect(screen.getByText(/Aditya K\./)).toHaveTextContent('(edited)');
    expect(screen.queryByRole('button', { name: /remove|delete|edit/i })).not.toBeInTheDocument();
  });

  it('filters by product when its name is clicked, and clears the filter', async () => {
    reviewListApi.fetchVendorReviews.mockResolvedValue({ content: [review], totalPages: 1 });
    renderPage();

    fireEvent.click(await screen.findByRole('button', { name: 'Cotton Shirt' }));

    expect(await screen.findByText('Showing reviews of')).toBeInTheDocument();
    expect(reviewListApi.fetchVendorReviews).toHaveBeenLastCalledWith({ productId: 10, page: 0 });

    fireEvent.click(screen.getByRole('button', { name: 'Show all' }));

    expect(reviewListApi.fetchVendorReviews).toHaveBeenLastCalledWith({
      productId: undefined,
      page: 0,
    });
  });

  it('shows an empty message', async () => {
    reviewListApi.fetchVendorReviews.mockResolvedValue({ content: [], totalPages: 0 });
    renderPage();

    expect(await screen.findByText('No reviews yet.')).toBeInTheDocument();
  });
});
__P9_EOF__

mkdir -p "$ROOT/frontend/src/pages"
cat > "$ROOT/frontend/src/pages/AdminReviewsPage.test.jsx" <<'__P9_EOF__'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import * as reviewListApi from '../features/reviews/reviewListApi';
import AdminReviewsPage from './AdminReviewsPage';

vi.mock('../features/reviews/reviewListApi');
vi.mock('../hooks/useUserScope', () => ({
  useUserScope: () => ({ isAuthenticated: true, scope: 'admin-1' }),
}));

const visible = {
  id: 3,
  productId: 10,
  productName: 'Cotton Shirt',
  reviewerName: 'Aditya K.',
  reviewerEmail: 'aditya@example.com',
  rating: 1,
  title: 'Awful',
  comment: 'Rude words here',
  edited: false,
  createdAt: '2026-12-05T10:00:00Z',
  removed: false,
  removedAt: null,
  removalReason: null,
};
const removed = {
  ...visible,
  id: 4,
  title: 'Spam',
  comment: 'Buy now',
  removed: true,
  removedAt: '2026-12-06T10:00:00Z',
  removalReason: 'Spam link',
};

function renderPage() {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false }, mutations: { retry: false } },
  });
  render(
    <QueryClientProvider client={queryClient}>
      <AdminReviewsPage />
    </QueryClientProvider>,
  );
}

describe('AdminReviewsPage', () => {
  beforeEach(() => {
    vi.resetAllMocks();
    reviewListApi.fetchAdminReviews.mockResolvedValue({
      content: [visible, removed],
      totalPages: 1,
    });
  });

  it('shows reviewer email, and the removal reason of removed reviews', async () => {
    renderPage();

    expect(await screen.findAllByText(/aditya@example.com/)).toHaveLength(2);
    expect(screen.getByText(/Spam link/)).toBeInTheDocument();
    expect(screen.getAllByRole('button', { name: 'Remove review' })).toHaveLength(1);
  });

  it('requires a reason before removing', async () => {
    renderPage();

    fireEvent.click(await screen.findByRole('button', { name: 'Remove review' }));
    fireEvent.click(screen.getByRole('button', { name: 'Confirm removal' }));

    expect(screen.getByText('A reason is required.')).toBeInTheDocument();
    expect(reviewListApi.removeReview).not.toHaveBeenCalled();
  });

  it('removes a review with the trimmed reason', async () => {
    reviewListApi.removeReview.mockResolvedValue(undefined);
    renderPage();

    fireEvent.click(await screen.findByRole('button', { name: 'Remove review' }));
    fireEvent.change(screen.getByLabelText('Reason for removal'), {
      target: { value: '  Abusive language  ' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Confirm removal' }));

    await waitFor(() =>
      expect(reviewListApi.removeReview).toHaveBeenCalledWith(3, 'Abusive language'),
    );
  });

  it('shows the server error when removal fails', async () => {
    reviewListApi.removeReview.mockRejectedValue(new Error('This review has already been removed'));
    renderPage();

    fireEvent.click(await screen.findByRole('button', { name: 'Remove review' }));
    fireEvent.change(screen.getByLabelText('Reason for removal'), { target: { value: 'Spam' } });
    fireEvent.click(screen.getByRole('button', { name: 'Confirm removal' }));

    expect(await screen.findByText('This review has already been removed')).toBeInTheDocument();
  });

  it('reloads with the chosen visibility filter', async () => {
    renderPage();
    await screen.findAllByText(/aditya@example.com/);

    fireEvent.change(screen.getByLabelText('Show'), { target: { value: 'REMOVED' } });

    await waitFor(() =>
      expect(reviewListApi.fetchAdminReviews).toHaveBeenLastCalledWith({
        productId: undefined,
        visibility: 'REMOVED',
        page: 0,
      }),
    );
  });
});
__P9_EOF__

mkdir -p "$ROOT/docs"
cat > "$ROOT/docs/PHASE_9_BATCH_4.md" <<'__P9_EOF__'
# Phase 9 – Batch 4: My reviews, vendor reviews, admin moderation

Run `apply-phase9-batch4.sh` from the repo root; it writes every file below. The only manual work is
the routes, header links and the vendor dashboard card (Part B).

## Part A – files written by the script

`frontend/src/features/reviews/`: `reviewListApi.js`, `useReviewLists.js`, `ReviewPager.jsx`,
`ReviewsPageState.jsx`, `ProductFilterChip.jsx`, `AdminReviewRow.jsx`.
`frontend/src/pages/`: `MyReviewsPage.jsx`, `VendorReviewsPage.jsx`, `AdminReviewsPage.jsx` and a
`.test.jsx` for each.
`docs/`: `PHASE_9_BATCH_4.md` (this file), `PHASE_9_REVIEWS.md`, `PHASE_9_TEST_PLAN.md`.

Also `frontend/src/features/reviews/ProductReviews.jsx` is **not** touched by this script. If you have
not yet replaced it with the lint-fixed copy from the earlier message, do that first.

## Part B – edits in your existing files

1. **`routes/AppRoutes.jsx`** – add three imports and three routes:

   ```jsx
   import MyReviewsPage from '../pages/MyReviewsPage';
   import VendorReviewsPage from '../pages/VendorReviewsPage';
   import AdminReviewsPage from '../pages/AdminReviewsPage';
   ```

   ```jsx
   {/* inside the <ProtectedRoute /> group (any logged-in user) */}
   <Route path="my-reviews" element={<MyReviewsPage />} />

   {/* inside the VENDOR group, next to vendor/earnings */}
   <Route path="vendor/reviews" element={<VendorReviewsPage />} />

   {/* inside the ADMIN group, next to admin/payouts */}
   <Route path="admin/reviews" element={<AdminReviewsPage />} />
   ```

2. **`components/layout/Header.jsx`** – add links the same way your other role links are written:
   - logged-in customer (menu or nav): `My reviews` → `/my-reviews`
   - ADMIN links: `Reviews` → `/admin/reviews`

3. **`pages/VendorDashboardPage.jsx`** – add one card to the `actions` array:

   ```jsx
   import { FaStar } from 'react-icons/fa';
   // ...
   { to: '/vendor/reviews', icon: FaStar, title: 'Reviews', text: 'See what customers say about your products' },
   ```

## Assumptions to verify

- Product pages are at `/products/:slug`. `MyReviewsPage.jsx` links with `/products/${review.productSlug}`;
  change that one line if your route differs.
- Same assumptions as Batch 3 (`useUserScope` named export, `apiClient` named export, paged JSON has
  `content` and `totalPages`).
- Vendor and admin lists filter by product by clicking a product name (there is no product dropdown, so
  no extra product-list API is needed).
__P9_EOF__

mkdir -p "$ROOT/docs"
cat > "$ROOT/docs/PHASE_9_REVIEWS.md" <<'__P9_EOF__'
# Phase 9 – Reviews & ratings (reference)

## Rules

- Only a customer with a DELIVERED sub-order containing the product can review it (verified purchase).
- One review per customer per product. Rating 1-5 required; title up to 100 and comment up to 2000
  characters, both optional. No images.
- The customer can edit their review any time (shown as "edited") and delete it; after deleting they can
  write a new one.
- Vendors can only read reviews of their own products; they cannot hide or change them.
- Only an admin can remove a review, with a required reason (up to 255 characters). Removal is a soft
  delete: who, when and why are stored, the rating is recalculated, and that customer cannot review the
  product again.
- `products.avg_rating` and `products.review_count` count visible reviews only and are recalculated from
  the `reviews` table in the same transaction as every change, after locking the product row.
- Reviews of an archived product are hidden (404) and come back when the product is active again.
- "Top rated" sort ranks products with at least `app.review.top-rated-min-count` (default 3) reviews
  first; products with fewer reviews follow.
- No review emails and no review rows on the dashboards.

## Schema (V11__reviews.sql)

- `products`: `avg_rating DECIMAL(3,2)`, `review_count INT`, index `idx_products_top_rated`.
- `reviews`: `product_id`, `user_id`, `rating`, `title`, `body`, `edited_at`, `deleted_at`, `deleted_by`,
  `deletion_reason`, unique (`user_id`, `product_id`), check constraints on rating and on the
  all-or-nothing deletion columns.

## API

| Method | Path | Access |
|---|---|---|
| GET | `/api/v1/products/{productId}/reviews?page=&size=` | public |
| GET | `/api/v1/products/{productId}/reviews/summary` | public |
| POST | `/api/v1/products/{productId}/reviews` | logged in (verified buyer) |
| PUT | `/api/v1/products/{productId}/reviews/me` | logged in |
| DELETE | `/api/v1/products/{productId}/reviews/me` | logged in |
| GET | `/api/v1/reviews/me?page=&size=` | logged in |
| GET | `/api/v1/reviews/me/products/{productId}` | logged in (own review, 404 if none) |
| GET | `/api/v1/reviews/me/products/{productId}/eligibility` | logged in |
| GET | `/api/v1/vendor/reviews?productId=&page=&size=` | VENDOR |
| GET | `/api/v1/admin/reviews?productId=&visibility=ALL\|VISIBLE\|REMOVED&page=&size=` | ADMIN |
| PATCH | `/api/v1/admin/reviews/{reviewId}/remove` body `{"reason":"..."}` | ADMIN |

Errors: 400 validation, 404 product/review not found, 409 already reviewed, 422 not purchased /
removed by a moderator / already removed.

## Frontend

Routes: `/my-reviews`, `/vendor/reviews`, `/admin/reviews`; the product page embeds
`<ProductReviews productId={...} />`; cards use `RatingBadge`; storefront sort has "Top rated".

## Snippets for your project docs

**docs/API.md** – add a "Reviews" section from the table above.

**docs/PROJECT_CONTEXT.md**

```
Phase 9 (Reviews & ratings): done. Verified-purchase reviews, avg_rating/review_count on products (V11),
admin soft-delete with reason, vendor read-only list, "Top rated" sort (app.review.top-rated-min-count=3).
Next: Phase 10 (real payment gateway). Next migration: V12.
```

**docs/ROADMAP.md** – mark Phase 9 done.
__P9_EOF__

mkdir -p "$ROOT/docs"
cat > "$ROOT/docs/PHASE_9_TEST_PLAN.md" <<'__P9_EOF__'
# Phase 9 – Test plan (reviews & ratings)

Do the sections in order. If something fails, send me the exact error and we fix it one by one.

## 0. Build and start

1. Backend: `cd backend && mvn clean verify` (all tests green). If you see odd Lombok errors on JDK 25:
   `rm -rf target` and run it again.
2. Make sure `application.properties` has `app.review.top-rated-min-count=3`.
3. Start the backend (Docker MySQL + Mailpit running as usual). Flyway should apply V11.
4. Check in MySQL (`mysql -h127.0.0.1 -P3307 -u supermarket -p supermarket`):

   ```sql
   SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 2;
   DESCRIBE reviews;
   SHOW COLUMNS FROM products LIKE '%rating%';
   SHOW COLUMNS FROM products LIKE 'review_count';
   ```

   Expect V11 `reviews` with `success = 1`, the `reviews` table, and the two new product columns.
5. Frontend: `cd frontend && npm test && npm run lint`, then `npm run dev`.

## 1. Test data

You need: a **vendor** with an ACTIVE product, **customer A** with a DELIVERED order containing that
product, **customer B** who never bought it, and the **admin**. Reuse earlier test data where possible.
To get a delivered order: place an order as customer A, then as the vendor move the sub-order
PROCESSING → SHIPPED → DELIVERED.

## 2. Customer flow (UI)

| # | Do | Expect |
|---|---|---|
| 1 | Logged out, open the product | Rating summary shows "No reviews yet.", "Log in to review products you have bought." |
| 2 | Log in as customer B (no purchase), open the product | "Only customers who have received this product can review it." |
| 3 | Log in as customer A, open the product | "Write a review" button |
| 4 | Click it, press Submit without choosing stars | "Please select a rating." |
| 5 | Choose 4 stars, title "Good", comment "Works well", submit | Review appears in the list with "Verified purchase" and "Your review"; summary shows 4.0 and 1 review; form replaced by your review card |
| 6 | Reload the page | Same state (data comes from the server) |
| 7 | Edit: change to 5 stars and the text | List shows "(edited)", summary 5.0 |
| 8 | Edit again without changing anything and save | "(edited)" stays as it was (no change) |
| 9 | Delete → "Yes, delete" | Review gone, summary back to "No reviews yet.", "Write a review" is back |
| 10 | Write a new review again | Works (re-review after own delete is allowed) |
| 11 | In order details, a DELIVERED item shows "Write a review" | Click opens the product with the form already open (if you have no review yet) |
| 12 | Open "My reviews" | Your review with product link, Edit and Delete; edit inline works |

## 3. Storefront

| # | Do | Expect |
|---|---|---|
| 1 | Product listing | Cards show stars, average and count (or "No reviews yet") |
| 2 | Sort by "Top rated" | Products with at least 3 reviews first, ordered by average then count |
| 3 | A product with one 5-star review | Listed after products with 3+ reviews |

(Needs the storefront backend edits from `PHASE_9_BATCH_2.md`, Part B. If you skipped them, skip this
section.)

## 4. Admin moderation

1. Log in as admin, open "Reviews" (`/admin/reviews`): the review of customer A is listed with the email.
2. Click "Remove review", then "Confirm removal" with an empty reason → "A reason is required."
3. Enter "Abusive language" and confirm. The row shows "Removed", the reason and date.
4. Filter "Removed only": only removed reviews. "Visible only": it is gone.
5. Click a product name: list filters to that product; "Show all" clears it.
6. As customer A, open the product: the review is gone, the summary no longer counts it, and the message
   "Your review of this product was removed by a moderator." shows; no "Write a review" button.
7. Try `POST` as customer A with curl (section 6): expect 422. `PUT`/`DELETE .../reviews/me`: expect 404.

## 5. Vendor

1. Log in as the vendor, open "Reviews" from the dashboard card (`/vendor/reviews`).
2. Reviews of the vendor's own products show; no edit/delete/remove buttons.
3. Click a product name to filter, "Show all" to clear.
4. Another vendor's product reviews must not appear.

## 6. API checks (curl)

Log in to get an access token, then `export TOKEN=...` (use the token from the login response).
Replace `10` with a real product id; the backend runs on port 8088.

```bash
# public
curl -s localhost:8088/api/v1/products/10/reviews | head -c 400
curl -s localhost:8088/api/v1/products/10/reviews/summary

# validation: rating 6 -> 400, no token -> 401
curl -s -o /dev/null -w "%{http_code}\n" -X POST localhost:8088/api/v1/products/10/reviews \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"rating":6}'
curl -s -o /dev/null -w "%{http_code}\n" -X POST localhost:8088/api/v1/products/10/reviews \
  -H "Content-Type: application/json" -d '{"rating":5}'

# duplicate review -> 409 (customer A, second POST)
# customer B (no purchase) POST -> 422
# non-existent product -> 404
curl -s -o /dev/null -w "%{http_code}\n" localhost:8088/api/v1/products/999999/reviews/summary
```

Role checks: customer token on `/api/v1/admin/reviews` → 403; customer token on `/api/v1/vendor/reviews`
→ 403.

## 7. Database consistency

After the steps above:

```sql
SELECT p.id, p.avg_rating, p.review_count,
       (SELECT ROUND(AVG(rating), 2) FROM reviews r WHERE r.product_id = p.id AND r.deleted_at IS NULL) AS real_avg,
       (SELECT COUNT(*) FROM reviews r WHERE r.product_id = p.id AND r.deleted_at IS NULL) AS real_count
FROM products p WHERE p.review_count > 0 OR p.id = 10;

SELECT id, user_id, product_id, rating, deleted_at, deleted_by, deletion_reason FROM reviews;
```

`avg_rating`/`review_count` must equal `real_avg`/`real_count`. The admin-removed row has `deleted_*` filled.

## 8. Edge cases

- Archive the product (vendor): its reviews are not shown (404). Reactivate: they return.
- Title of 101 characters or comment of 2001 characters via curl → 400.
- Two browsers submitting the first review for the same product at the same moment: only one succeeds
  (the other gets 409).

## 9. Wrap-up

```bash
git status
git add -A
git commit -m "feat(review): add verified-purchase reviews, ratings and moderation"
git checkout main
git merge --ff-only <your-phase9-branch>
git push origin main
```

(Use your real branch name; if you want a separate commit for docs, commit them first.) Then update
`docs/API.md`, `docs/PROJECT_CONTEXT.md` and `docs/ROADMAP.md` with the snippets from
`PHASE_9_REVIEWS.md`, and start Phase 10 (real payment gateway) in a new chat with "superMarket Phase 10".
Next migration: V12.
__P9_EOF__

echo "Done: 15 files written under $ROOT"