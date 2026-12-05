import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useUserScope } from '../../hooks/useUserScope';
import * as reviewApi from './reviewApi';
import { REVIEWS_PAGE_SIZE } from './reviewUi';

export const reviewKeys = {
  all: ['reviews'],
  summary: (productId) => ['reviews', 'summary', productId],
  list: (productId, page) => ['reviews', 'list', productId, page],
  eligibility: (scope, productId) => ['reviews', 'eligibility', scope, productId],
  own: (scope, productId) => ['reviews', 'own', scope, productId],
};

export function useReviewSummary(productId) {
  return useQuery({
    queryKey: reviewKeys.summary(productId),
    queryFn: () => reviewApi.fetchReviewSummary(productId),
    enabled: Boolean(productId),
  });
}

export function useProductReviews(productId, page) {
  return useQuery({
    queryKey: reviewKeys.list(productId, page),
    queryFn: () => reviewApi.fetchProductReviews(productId, { page, size: REVIEWS_PAGE_SIZE }),
    enabled: Boolean(productId),
    placeholderData: keepPreviousData,
  });
}

export function useReviewEligibility(productId) {
  const { isAuthenticated, scope } = useUserScope();
  return useQuery({
    queryKey: reviewKeys.eligibility(scope, productId),
    queryFn: () => reviewApi.fetchReviewEligibility(productId),
    enabled: isAuthenticated && Boolean(productId),
  });
}

export function useOwnReview(productId, enabled) {
  const { isAuthenticated, scope } = useUserScope();
  return useQuery({
    queryKey: reviewKeys.own(scope, productId),
    queryFn: () => reviewApi.fetchOwnReview(productId),
    enabled: enabled && isAuthenticated && Boolean(productId),
  });
}

/** Create, edit and delete share one rule: after any change, every review query is refreshed. */
export function useReviewMutations(productId) {
  const queryClient = useQueryClient();
  const refresh = () => queryClient.invalidateQueries({ queryKey: reviewKeys.all });

  const create = useMutation({
    mutationFn: (payload) => reviewApi.createReview(productId, payload),
    onSuccess: refresh,
  });
  const update = useMutation({
    mutationFn: (payload) => reviewApi.updateReview(productId, payload),
    onSuccess: refresh,
  });
  const remove = useMutation({
    mutationFn: () => reviewApi.deleteReview(productId),
    onSuccess: refresh,
  });

  return { create, update, remove };
}
