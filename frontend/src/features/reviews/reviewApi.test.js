import { beforeEach, describe, expect, it, vi } from 'vitest';
import { apiClient } from '../../api/axiosClient';
import * as reviewApi from './reviewApi';

vi.mock('../../api/axiosClient', () => ({
  apiClient: { get: vi.fn(), post: vi.fn(), put: vi.fn(), delete: vi.fn() },
}));

describe('reviewApi', () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it('loads a page of reviews and returns the data', async () => {
    apiClient.get.mockResolvedValue({ data: { content: [] } });

    const result = await reviewApi.fetchProductReviews(10, { page: 2, size: 10 });

    expect(apiClient.get).toHaveBeenCalledWith('/products/10/reviews', {
      params: { page: 2, size: 10 },
    });
    expect(result).toEqual({ content: [] });
  });

  it('loads summary, eligibility and the own review from their endpoints', async () => {
    apiClient.get.mockResolvedValue({ data: {} });

    await reviewApi.fetchReviewSummary(10);
    await reviewApi.fetchReviewEligibility(10);
    await reviewApi.fetchOwnReview(10);

    expect(apiClient.get).toHaveBeenNthCalledWith(1, '/products/10/reviews/summary');
    expect(apiClient.get).toHaveBeenNthCalledWith(2, '/reviews/me/products/10/eligibility');
    expect(apiClient.get).toHaveBeenNthCalledWith(3, '/reviews/me/products/10');
  });

  it('creates, updates and deletes a review', async () => {
    apiClient.post.mockResolvedValue({ data: { id: 1 } });
    apiClient.put.mockResolvedValue({ data: { id: 1 } });
    apiClient.delete.mockResolvedValue({});
    const payload = { rating: 5, title: 'Great', comment: 'Loved it' };

    await reviewApi.createReview(10, payload);
    await reviewApi.updateReview(10, payload);
    await reviewApi.deleteReview(10);

    expect(apiClient.post).toHaveBeenCalledWith('/products/10/reviews', payload);
    expect(apiClient.put).toHaveBeenCalledWith('/products/10/reviews/me', payload);
    expect(apiClient.delete).toHaveBeenCalledWith('/products/10/reviews/me');
  });
});
