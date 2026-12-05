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
