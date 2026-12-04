import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import VendorEarningsPage from './VendorEarningsPage';
import { useEarningsSummary, useVendorEarnings } from '../features/payouts/usePayouts';

vi.mock('../features/payouts/usePayouts', () => ({
  useEarningsSummary: vi.fn(),
  useVendorEarnings: vi.fn(),
}));

afterEach(cleanup);

const summary = {
  totalGross: 2000,
  totalCommission: 200,
  totalNet: 1800,
  availableBalance: 900,
  inPayoutAmount: 450,
  paidOutAmount: 450,
};

const earning = {
  id: 1,
  subOrderId: 11,
  orderNumber: 'SM-20261110-ABC123',
  deliveredAt: '2026-11-10T10:00:00Z',
  grossAmount: 500,
  commissionRate: 10,
  commissionAmount: 50,
  netAmount: 450,
  status: 'AVAILABLE',
  payoutId: null,
};

beforeEach(() => {
  useEarningsSummary.mockReturnValue({ data: summary });
  useVendorEarnings.mockReturnValue({ data: { content: [earning], totalPages: 1 } });
});

describe('VendorEarningsPage', () => {
  it('shows the summary and one row per delivered order', () => {
    render(<VendorEarningsPage />);

    expect(screen.getByText('Available balance')).toBeTruthy();
    expect(screen.getByText('SM-20261110-ABC123')).toBeTruthy();
    expect(screen.getByText('10%')).toBeTruthy();
    expect(screen.getByText('Available', { selector: 'span' })).toBeTruthy();
  });

  it('shows an empty state before the first delivery', () => {
    useVendorEarnings.mockReturnValue({ data: { content: [], totalPages: 0 } });
    render(<VendorEarningsPage />);

    expect(screen.getByText(/No earnings yet/)).toBeTruthy();
  });

  it('moves to the next page', () => {
    useVendorEarnings.mockReturnValue({ data: { content: [earning], totalPages: 3 } });
    render(<VendorEarningsPage />);
    expect(useVendorEarnings).toHaveBeenLastCalledWith(0);

    fireEvent.click(screen.getByRole('button', { name: 'Next' }));

    expect(useVendorEarnings).toHaveBeenLastCalledWith(1);
  });

  it('shows a retryable error when the summary fails', () => {
    const refetch = vi.fn();
    useEarningsSummary.mockReturnValue({ isError: true, error: new Error('Boom'), refetch });
    render(<VendorEarningsPage />);

    fireEvent.click(screen.getByRole('button', { name: 'Try again' }));

    expect(screen.getByText('Boom')).toBeTruthy();
    expect(refetch).toHaveBeenCalled();
  });
});