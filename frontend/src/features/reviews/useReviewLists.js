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
