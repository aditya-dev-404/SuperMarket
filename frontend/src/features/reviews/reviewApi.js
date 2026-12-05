import { apiClient } from '../../api/axiosClient';

// apiClient's baseURL already includes /api/v1. Every function returns response data.

export async function fetchReviewSummary(productId) {
  const { data } = await apiClient.get(`/products/${productId}/reviews/summary`);
  return data;
}

export async function fetchProductReviews(productId, { page = 0, size = 10 } = {}) {
  const { data } = await apiClient.get(`/products/${productId}/reviews`, {
    params: { page, size },
  });
  return data;
}

export async function fetchReviewEligibility(productId) {
  const { data } = await apiClient.get(`/reviews/me/products/${productId}/eligibility`);
  return data;
}

export async function fetchOwnReview(productId) {
  const { data } = await apiClient.get(`/reviews/me/products/${productId}`);
  return data;
}

export async function createReview(productId, payload) {
  const { data } = await apiClient.post(`/products/${productId}/reviews`, payload);
  return data;
}

export async function updateReview(productId, payload) {
  const { data } = await apiClient.put(`/products/${productId}/reviews/me`, payload);
  return data;
}

export async function deleteReview(productId) {
  await apiClient.delete(`/products/${productId}/reviews/me`);
}
