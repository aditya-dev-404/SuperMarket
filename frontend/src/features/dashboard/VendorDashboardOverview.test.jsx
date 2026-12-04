import { cleanup, render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { afterEach, describe, expect, it, vi } from 'vitest';
import VendorDashboardOverview from './VendorDashboardOverview';
import { useVendorDashboard } from './useDashboard';

vi.mock('./useDashboard', () => ({ useVendorDashboard: vi.fn() }));

afterEach(cleanup);

const dashboard = {
  totalSales: 2000,
  ordersByStatus: { PLACED: 2, PROCESSING: 0, SHIPPED: 1, DELIVERED: 5, CANCELLED: 1 },
  earnings: {
    totalGross: 2000,
    totalCommission: 200,
    totalNet: 1800,
    availableBalance: 900,
    inPayoutAmount: 450,
    paidOutAmount: 450,
  },
  recentOrders: [
    { subOrderId: 11, orderNumber: 'SM-20261110-ABC123', orderedAt: '2026-11-10T10:00:00Z', status: 'PLACED', subtotal: 500 },
  ],
  topProducts: [{ productId: 3, productName: 'Blue T-Shirt', unitsSold: 12, revenue: 6000 }],
};

function renderOverview(queryResult) {
  useVendorDashboard.mockReturnValue(queryResult);
  return render(
    <MemoryRouter>
      <VendorDashboardOverview />
    </MemoryRouter>,
  );
}

describe('VendorDashboardOverview', () => {
  it('shows a loading state', () => {
    renderOverview({ isLoading: true });

    expect(screen.getByLabelText('Loading')).toBeTruthy();
  });

  it('shows the error and retries', () => {
    const refetch = vi.fn();
    renderOverview({ isError: true, error: new Error('Server down'), refetch });

    expect(screen.getByText('Server down')).toBeTruthy();
    screen.getByRole('button', { name: 'Try again' }).click();
    expect(refetch).toHaveBeenCalled();
  });

  it('shows sales, balances, counts, recent orders and top products', () => {
    renderOverview({ data: dashboard });

    expect(screen.getByText('Total sales')).toBeTruthy();
    expect(screen.getByText(/2,000/)).toBeTruthy();
    expect(screen.getByText('SM-20261110-ABC123')).toBeTruthy();
    expect(screen.getByText('Blue T-Shirt')).toBeTruthy();
    expect(screen.getByText('12 sold')).toBeTruthy();
    expect(screen.getByRole('link', { name: /SM-20261110-ABC123/ }).getAttribute('href')).toBe('/vendor/orders/11');
  });

  it('shows friendly empty states for a new vendor', () => {
    renderOverview({
      data: { ...dashboard, totalSales: 0, recentOrders: [], topProducts: [] },
    });

    expect(screen.getByText(/No orders yet/)).toBeTruthy();
    expect(screen.getByText(/Best sellers appear here/)).toBeTruthy();
  });
});