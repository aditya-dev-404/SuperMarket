import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useUserScope } from '../../hooks/useUserScope';
import {
  createPayout,
  getAdminPayouts,
  getEarningsSummary,
  getPayoutBalances,
  getVendorEarnings,
  getVendorPayouts,
  markPayoutPaid,
} from './payoutApi';

// Vendor side

export function useEarningsSummary() {
  const { isAuthenticated, scope } = useUserScope();
  return useQuery({
    queryKey: ['vendor-earnings-summary', scope],
    queryFn: getEarningsSummary,
    enabled: isAuthenticated,
  });
}

export function useVendorEarnings(page) {
  const { isAuthenticated, scope } = useUserScope();
  return useQuery({
    queryKey: ['vendor-earnings', scope, page],
    queryFn: () => getVendorEarnings(page),
    enabled: isAuthenticated,
    placeholderData: keepPreviousData,
  });
}

export function useVendorPayouts(page) {
  const { isAuthenticated, scope } = useUserScope();
  return useQuery({
    queryKey: ['vendor-payouts', scope, page],
    queryFn: () => getVendorPayouts(page),
    enabled: isAuthenticated,
    placeholderData: keepPreviousData,
  });
}

// Admin side

export function useAdminBalances(page) {
  const { isAuthenticated, scope } = useUserScope();
  return useQuery({
    queryKey: ['admin-payout-balances', scope, page],
    queryFn: () => getPayoutBalances(page),
    enabled: isAuthenticated,
    placeholderData: keepPreviousData,
  });
}

export function useAdminPayouts(status, page) {
  const { isAuthenticated, scope } = useUserScope();
  return useQuery({
    queryKey: ['admin-payouts', scope, status, page],
    queryFn: () => getAdminPayouts({ status, page }),
    enabled: isAuthenticated,
    placeholderData: keepPreviousData,
  });
}

// Creating or paying a payout changes the balances, the payout list and the dashboard figures,
// so all three are refetched instead of patched by hand.
function useRefreshAfterPayoutChange() {
  const queryClient = useQueryClient();
  return () =>
    Promise.all([
      queryClient.invalidateQueries({ queryKey: ['admin-payout-balances'] }),
      queryClient.invalidateQueries({ queryKey: ['admin-payouts'] }),
      queryClient.invalidateQueries({ queryKey: ['admin-dashboard'] }),
    ]);
}

export function useCreatePayout() {
  const refresh = useRefreshAfterPayoutChange();
  return useMutation({ mutationFn: createPayout, onSuccess: refresh });
}

export function useMarkPayoutPaid() {
  const refresh = useRefreshAfterPayoutChange();
  return useMutation({ mutationFn: markPayoutPaid, onSuccess: refresh });
}