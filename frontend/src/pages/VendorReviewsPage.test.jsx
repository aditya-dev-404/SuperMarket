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
