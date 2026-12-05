import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import * as reviewApi from './reviewApi';
import ReviewForm from './ReviewForm';

vi.mock('./reviewApi');
vi.mock('../../hooks/useUserScope', () => ({
  useUserScope: () => ({ isAuthenticated: true, scope: 'user-1' }),
}));

function renderForm(props = {}) {
  const queryClient = new QueryClient({ defaultOptions: { mutations: { retry: false } } });
  const onDone = vi.fn();
  const onCancel = vi.fn();
  render(
    <QueryClientProvider client={queryClient}>
      <ReviewForm productId={10} onDone={onDone} onCancel={onCancel} {...props} />
    </QueryClientProvider>,
  );
  return { onDone, onCancel };
}

describe('ReviewForm', () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it('asks for a rating before submitting', () => {
    renderForm();

    fireEvent.click(screen.getByRole('button', { name: 'Submit review' }));

    expect(screen.getByText('Please select a rating.')).toBeInTheDocument();
    expect(reviewApi.createReview).not.toHaveBeenCalled();
  });

  it('creates a review with trimmed text', async () => {
    reviewApi.createReview.mockResolvedValue({ id: 1 });
    const { onDone } = renderForm();

    fireEvent.click(screen.getByLabelText('5 stars'));
    fireEvent.change(screen.getByLabelText(/Title/), { target: { value: '  Great buy  ' } });
    fireEvent.change(screen.getByLabelText(/Your review/), { target: { value: ' Loved it ' } });
    fireEvent.click(screen.getByRole('button', { name: 'Submit review' }));

    await waitFor(() => expect(onDone).toHaveBeenCalled());
    expect(reviewApi.createReview).toHaveBeenCalledWith(10, {
      rating: 5,
      title: 'Great buy',
      comment: 'Loved it',
    });
  });

  it('prefills and updates an existing review', async () => {
    reviewApi.updateReview.mockResolvedValue({ id: 3 });
    const review = { id: 3, rating: 4, title: 'Good', comment: 'Works well' };
    const { onDone } = renderForm({ review });

    expect(screen.getByLabelText(/Title/)).toHaveValue('Good');
    fireEvent.click(screen.getByLabelText('2 stars'));
    fireEvent.click(screen.getByRole('button', { name: 'Save changes' }));

    await waitFor(() => expect(onDone).toHaveBeenCalled());
    expect(reviewApi.updateReview).toHaveBeenCalledWith(10, {
      rating: 2,
      title: 'Good',
      comment: 'Works well',
    });
  });

  it('shows the server error message', async () => {
    reviewApi.createReview.mockRejectedValue(new Error('You have already reviewed this product'));
    renderForm();

    fireEvent.click(screen.getByLabelText('3 stars'));
    fireEvent.click(screen.getByRole('button', { name: 'Submit review' }));

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'You have already reviewed this product',
    );
  });

  it('calls onCancel', () => {
    const { onCancel } = renderForm();

    fireEvent.click(screen.getByRole('button', { name: 'Cancel' }));

    expect(onCancel).toHaveBeenCalled();
  });
});
