import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import AdminPayoutsPage from './AdminPayoutsPage';
import {
  useAdminBalances,
  useAdminPayouts,
  useCreatePayout,
  useMarkPayoutPaid,
} from '../features/payouts/usePayouts';

vi.mock('../features/payouts/usePayouts', () => ({
  useAdminBalances: vi.fn(),
  useAdminPayouts: vi.fn(),
  useCreatePayout: vi.fn(),
  useMarkPayoutPaid: vi.fn(),
}));

afterEach(cleanup);

const createMutate = vi.fn();
const markPaidMutate = vi.fn();

function mutation(mutate, extra = {}) {
  return { mutate, reset: vi.fn(), isPending: false, error: null, variables: undefined, ...extra };
}

beforeEach(() => {
  createMutate.mockReset();
  markPaidMutate.mockReset();
  useAdminBalances.mockReturnValue({
    data: { content: [{ vendorId: 7, storeName: 'Fresh Mart', availableAmount: 1350, earningsCount: 2 }], totalPages: 1 },
  });
  useAdminPayouts.mockReturnValue({
    data: {
      content: [
        { id: 5, vendorId: 7, storeName: 'Fresh Mart', amount: 900, status: 'CREATED', createdAt: '2026-11-10T10:00:00Z', paidAt: null, reference: null },
        { id: 4, vendorId: 7, storeName: 'Fresh Mart', amount: 450, status: 'PAID', createdAt: '2026-11-09T10:00:00Z', paidAt: '2026-11-09T12:00:00Z', reference: 'UTR-9' },
      ],
      totalPages: 1,
    },
  });
  useCreatePayout.mockReturnValue(mutation(createMutate));
  useMarkPayoutPaid.mockReturnValue(mutation(markPaidMutate));
});

describe('AdminPayoutsPage', () => {
  it('creates a payout only after the second click', () => {
    render(<AdminPayoutsPage />);

    fireEvent.click(screen.getByRole('button', { name: 'Create payout' }));
    expect(createMutate).not.toHaveBeenCalled();

    fireEvent.click(screen.getByRole('button', { name: /^Confirm/ }));
    expect(createMutate).toHaveBeenCalledWith(7);
  });

  it('marks a created payout as paid with a reference', () => {
    render(<AdminPayoutsPage />);

    fireEvent.click(screen.getByRole('button', { name: 'Mark as paid' }));
    fireEvent.change(screen.getByLabelText('Transfer reference'), { target: { value: 'MOCK-001' } });
    fireEvent.click(screen.getByRole('button', { name: 'Confirm' }));

    expect(markPaidMutate).toHaveBeenCalledWith({ id: 5, reference: 'MOCK-001' });
  });

  it('shows the reference of a paid payout instead of an action', () => {
    render(<AdminPayoutsPage />);

    expect(screen.getByText('UTR-9')).toBeTruthy();
    expect(screen.getAllByRole('button', { name: 'Mark as paid' })).toHaveLength(1);
  });

  it('asks for payouts of the chosen status', () => {
    render(<AdminPayoutsPage />);

    fireEvent.click(screen.getByRole('button', { name: 'Paid' }));

    expect(useAdminPayouts).toHaveBeenLastCalledWith('PAID', 0);
  });

  it('shows a server error from a failed action', () => {
    useCreatePayout.mockReturnValue(mutation(createMutate, { error: new Error('Vendor has no available earnings to pay out') }));
    render(<AdminPayoutsPage />);

    expect(screen.getByRole('alert').textContent).toMatch(/no available earnings/);
  });

  it('shows empty states when there is nothing to pay or list', () => {
    useAdminBalances.mockReturnValue({ data: { content: [], totalPages: 0 } });
    useAdminPayouts.mockReturnValue({ data: { content: [], totalPages: 0 } });
    render(<AdminPayoutsPage />);

    expect(screen.getByText(/Nothing to pay out right now/)).toBeTruthy();
    expect(screen.getByText(/No payouts match this filter/)).toBeTruthy();
  });
});