import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import * as reviewApi from './reviewApi';
import ProductReviews from './ProductReviews';

vi.mock('./reviewApi');

const scope = vi.hoisted(() => ({ isAuthenticated: true }));
vi.mock('../../hooks/useUserScope', () => ({
  useUserScope: () => ({ isAuthenticated: scope.isAuthenticated, scope: 'user-1' }),
}));

const summary = { averageRating: 4, reviewCount: 1, breakdown: { 5: 0, 4: 1, 3: 0, 2: 0, 1: 0 } };
const review = {
  id: 3,
  productId: 10,
  rating: 4,
  title: 'Good',
  comment: 'Works well',
  reviewerName: 'Aditya K.',
  verifiedPurchase: true,
  edited: false,
  createdAt: '2026-12-05T10:00:00Z',
};
const page = { content: [review], page: 0, size: 10, totalElements: 1, totalPages: 1 };

function renderSection(initialEntry = '/products/10') {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter initialEntries={[initialEntry]}>
        <ProductReviews productId={10} />
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

describe('ProductReviews', () => {
  beforeEach(() => {
    vi.resetAllMocks();
    scope.isAuthenticated = true;
    reviewApi.fetchReviewSummary.mockResolvedValue(summary);
    reviewApi.fetchProductReviews.mockResolvedValue(page);
  });

  it('lists reviews with a verified purchase badge', async () => {
    reviewApi.fetchReviewEligibility.mockResolvedValue({
      canReview: false,
      status: 'NOT_PURCHASED',
      reviewId: null,
    });
    renderSection();

    expect(await screen.findByText('Works well')).toBeInTheDocument();
    expect(screen.getByText('Verified purchase')).toBeInTheDocument();
    expect(screen.getByText('Aditya K.')).toBeInTheDocument();
  });

  it('asks guests to log in and does not check eligibility', async () => {
    scope.isAuthenticated = false;
    renderSection();

    expect(await screen.findByRole('link', { name: 'Log in' })).toBeInTheDocument();
    expect(reviewApi.fetchReviewEligibility).not.toHaveBeenCalled();
  });

  it('explains that only buyers can review', async () => {
    reviewApi.fetchReviewEligibility.mockResolvedValue({
      canReview: false,
      status: 'NOT_PURCHASED',
      reviewId: null,
    });
    renderSection();

    expect(
      await screen.findByText('Only customers who have received this product can review it.'),
    ).toBeInTheDocument();
  });

  it('offers the write button to eligible customers', async () => {
    reviewApi.fetchReviewEligibility.mockResolvedValue({
      canReview: true,
      status: 'CAN_REVIEW',
      reviewId: null,
    });
    renderSection();

    expect(await screen.findByRole('button', { name: 'Write a review' })).toBeInTheDocument();
  });

  it('opens the form straight away when the link carries #write-review', async () => {
    reviewApi.fetchReviewEligibility.mockResolvedValue({
      canReview: true,
      status: 'CAN_REVIEW',
      reviewId: null,
    });
    renderSection('/products/10#write-review');

    expect(await screen.findByRole('button', { name: 'Submit review' })).toBeInTheDocument();
  });

  it('shows the customers own review with edit and delete', async () => {
    reviewApi.fetchReviewEligibility.mockResolvedValue({
      canReview: false,
      status: 'ALREADY_REVIEWED',
      reviewId: 3,
    });
    reviewApi.fetchOwnReview.mockResolvedValue(review);
    renderSection();

    expect(await screen.findByRole('button', { name: 'Edit' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Delete' })).toBeInTheDocument();
  });

  it('tells the customer when a moderator removed their review', async () => {
    reviewApi.fetchReviewEligibility.mockResolvedValue({
      canReview: false,
      status: 'REVIEW_REMOVED',
      reviewId: null,
    });
    renderSection();

    expect(
      await screen.findByText('Your review of this product was removed by a moderator.'),
    ).toBeInTheDocument();
  });
});
