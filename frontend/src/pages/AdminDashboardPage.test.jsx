import { cleanup, render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { afterEach, describe, expect, it, vi } from 'vitest';
import AdminDashboardPage from './AdminDashboardPage';
import { useAdminDashboard } from '../features/dashboard/useDashboard';

vi.mock('../features/dashboard/useDashboard', () => ({ useAdminDashboard: vi.fn() }));

afterEach(cleanup);

const dashboard = {
  totalSales: 10000,
  commissionEarned: 1000,
  ordersByStatus: { PLACED: 4, PROCESSING: 1, SHIPPED: 3, DELIVERED: 20, CANCELLED: 2 },
  customerCount: 40,
  approvedVendorCount: 6,
  pendingVendorApplications: 2,
  payouts: { availableToPayOut: 4500, inPayoutAmount: 900, paidOutAmount: 3600, pendingPayouts: 2 },
};

function renderPage(queryResult) {
  useAdminDashboard.mockReturnValue(queryResult);
  return render(
    <MemoryRouter>
      <AdminDashboardPage />
    </MemoryRouter>,
  );
}

describe('AdminDashboardPage', () => {
  it('shows platform figures and links to payout management', () => {
    renderPage({ data: dashboard });

    expect(screen.getByText('Commission earned')).toBeTruthy();
    expect(screen.getByText('40')).toBeTruthy();
    expect(screen.getByText('2 payouts')).toBeTruthy();
    expect(screen.getByRole('link', { name: 'Manage payouts' }).getAttribute('href')).toBe('/admin/payouts');
  });

  it('warns about pending vendor applications with correct plural', () => {
    renderPage({ data: dashboard });
    expect(screen.getByText(/2 vendor applications waiting/)).toBeTruthy();
    cleanup();

    renderPage({ data: { ...dashboard, pendingVendorApplications: 1 } });
    expect(screen.getByText(/1 vendor application waiting/)).toBeTruthy();
  });

  it('hides the warning when nothing is pending', () => {
    renderPage({ data: { ...dashboard, pendingVendorApplications: 0 } });

    expect(screen.queryByText(/waiting for your review/)).toBeNull();
  });

  it('shows a retryable error', () => {
    renderPage({ isError: true, error: new Error('Forbidden'), refetch: vi.fn() });

    expect(screen.getByText('Forbidden')).toBeTruthy();
  });
});