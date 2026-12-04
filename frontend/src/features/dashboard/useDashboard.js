import { useQuery } from '@tanstack/react-query';
import { useUserScope } from '../../hooks/useUserScope';
import { getAdminDashboard, getVendorDashboard } from './dashboardApi';

export function useVendorDashboard() {
  const { isAuthenticated, scope } = useUserScope();
  return useQuery({
    queryKey: ['vendor-dashboard', scope],
    queryFn: getVendorDashboard,
    enabled: isAuthenticated,
  });
}

export function useAdminDashboard() {
  const { isAuthenticated, scope } = useUserScope();
  return useQuery({
    queryKey: ['admin-dashboard', scope],
    queryFn: getAdminDashboard,
    enabled: isAuthenticated,
  });
}