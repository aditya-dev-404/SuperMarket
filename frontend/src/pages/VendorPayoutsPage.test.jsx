import { cleanup, render, screen } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import VendorPayoutsPage from './VendorPayoutsPage';
import { useVendorPayouts } from '../features/payouts/usePayouts';

vi.mock('../features/payouts/usePayouts', () => ({ useVendorPayouts: vi.fn() }));

afterEach(cleanup);

describe('VendorPayoutsPage', () => {
  it('lists payouts with their reference once paid', () => {
    useVendorPayouts.mockReturnValue({
      data: {
        content: [
          { id: 4, vendorId: 7, storeName: 'Fresh Mart', amount: 450, status: 'PAID', createdAt: '2026-11-09T10:00:00Z', paidAt: '2026-11-09T12:00:00Z', reference: 'UTR-9' },
          { id: 5, vendorId: 7, storeName: 'Fresh Mart', amount: 900, status: 'CREATED', createdAt: '2026-11-10T10:00:00Z', paidAt: null, reference: null },
        ],
        totalPages: 1,
      },
    });
    render(<VendorPayoutsPage />);

    expect(screen.getByText('UTR-9')).toBeTruthy();
    expect(screen.getByText('Paid', { selector: 'span' })).toBeTruthy();
    expect(screen.getByText('Awaiting transfer')).toBeTruthy();
  });

  it('shows an empty state when there are no payouts', () => {
    useVendorPayouts.mockReturnValue({ data: { content: [], totalPages: 0 } });
    render(<VendorPayoutsPage />);

    expect(screen.getByText(/No payouts yet/)).toBeTruthy();
  });

  it('shows the loading state', () => {
    useVendorPayouts.mockReturnValue({ isLoading: true });
    render(<VendorPayoutsPage />);

    expect(screen.getByLabelText('Loading')).toBeTruthy();
  });
});