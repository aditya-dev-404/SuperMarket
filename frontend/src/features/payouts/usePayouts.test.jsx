import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { act, cleanup, renderHook, waitFor } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { useCreatePayout, useMarkPayoutPaid } from './usePayouts';
import { createPayout, markPayoutPaid } from './payoutApi';

vi.mock('./payoutApi', () => ({
  createPayout: vi.fn(),
  markPayoutPaid: vi.fn(),
  getAdminPayouts: vi.fn(),
  getEarningsSummary: vi.fn(),
  getPayoutBalances: vi.fn(),
  getVendorEarnings: vi.fn(),
  getVendorPayouts: vi.fn(),
}));
vi.mock('../../hooks/useUserScope', () => ({
  useUserScope: () => ({ isAuthenticated: true, scope: 'admin-1' }),
}));

afterEach(cleanup);

function setup(hook) {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  const invalidate = vi.spyOn(queryClient, 'invalidateQueries');
  const wrapper = ({ children }) => <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>;
  return { invalidate, ...renderHook(hook, { wrapper }) };
}

function invalidatedKeys(invalidate) {
  return invalidate.mock.calls.map(([filters]) => filters.queryKey[0]);
}

describe('payout mutations', () => {
  it('refreshes balances, payouts and the admin dashboard after creating a payout', async () => {
    createPayout.mockResolvedValue({ id: 1 });
    const { result, invalidate } = setup(() => useCreatePayout());

    await act(async () => {
      result.current.mutate(7);
    });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(createPayout.mock.calls[0][0]).toBe(7);
    expect(invalidatedKeys(invalidate)).toEqual(['admin-payout-balances', 'admin-payouts', 'admin-dashboard']);
  });

  it('refreshes the same data after marking a payout as paid', async () => {
    markPayoutPaid.mockResolvedValue({ id: 1 });
    const { result, invalidate } = setup(() => useMarkPayoutPaid());

    await act(async () => {
      result.current.mutate({ id: 1, reference: 'UTR1' });
    });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(markPayoutPaid.mock.calls[0][0]).toEqual({ id: 1, reference: 'UTR1' });
    expect(invalidatedKeys(invalidate)).toEqual(['admin-payout-balances', 'admin-payouts', 'admin-dashboard']);
  });

  it('does not refresh anything when the request fails', async () => {
    createPayout.mockRejectedValue(new Error('Vendor has no available earnings to pay out'));
    const { result, invalidate } = setup(() => useCreatePayout());

    await act(async () => {
      result.current.mutate(7);
    });

    await waitFor(() => expect(result.current.isError).toBe(true));
    expect(result.current.error.message).toMatch(/no available earnings/);
    expect(invalidate).not.toHaveBeenCalled();
  });
});