import { apiClient } from '../../api/axiosClient';

export const PAYOUT_PAGE_SIZE = 10;

// Vendor side

export async function getEarningsSummary() {
  const { data } = await apiClient.get('/vendor/earnings/summary');
  return data;
}

export async function getVendorEarnings(page) {
  const { data } = await apiClient.get('/vendor/earnings', {
    params: { page, size: PAYOUT_PAGE_SIZE },
  });
  return data;
}

export async function getVendorPayouts(page) {
  const { data } = await apiClient.get('/vendor/payouts', {
    params: { page, size: PAYOUT_PAGE_SIZE },
  });
  return data;
}

// Admin side

export async function getPayoutBalances(page) {
  const { data } = await apiClient.get('/admin/payouts/balances', {
    params: { page, size: PAYOUT_PAGE_SIZE },
  });
  return data;
}

export async function getAdminPayouts({ status, page }) {
  const { data } = await apiClient.get('/admin/payouts', {
    params: { status: status || undefined, page, size: PAYOUT_PAGE_SIZE },
  });
  return data;
}

export async function createPayout(vendorId) {
  const { data } = await apiClient.post('/admin/payouts', { vendorId });
  return data;
}

export async function markPayoutPaid({ id, reference }) {
  const { data } = await apiClient.patch(`/admin/payouts/${id}/paid`, { reference });
  return data;
}