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
