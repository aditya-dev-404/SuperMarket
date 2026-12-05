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
