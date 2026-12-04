import { FiCheckCircle, FiClock, FiInbox, FiPercent, FiShoppingBag, FiTrendingUp, FiUserCheck, FiUsers } from 'react-icons/fi';
import { Link } from 'react-router-dom';
import QueryBoundary from '../components/common/QueryBoundary';
import StatCard from '../components/common/StatCard';
import OrderStatusBreakdown from '../features/dashboard/OrderStatusBreakdown';
import { useAdminDashboard } from '../features/dashboard/useDashboard';
import { formatPrice } from '../features/catalog/storefront/priceFormat';

export default function AdminDashboardPage() {
  const { data, isLoading, isError, error, refetch } = useAdminDashboard();

  return (
    <div className="mx-auto max-w-5xl px-4 py-8">
      <h1 className="text-2xl font-semibold text-gray-900">Admin dashboard</h1>

      <div className="mt-6">
        <QueryBoundary isLoading={isLoading} isError={isError} error={error} onRetry={refetch}>
          {data ? (
            <div className="space-y-8">
              <section aria-label="Platform sales" className="grid grid-cols-2 gap-4 lg:grid-cols-4">
                <StatCard label="Total sales" value={formatPrice(data.totalSales)} hint="Delivered orders" icon={FiTrendingUp} />
                <StatCard
                  label="Commission earned"
                  value={formatPrice(data.commissionEarned)}
                  hint="Platform revenue"
                  icon={FiPercent}
                />
                <StatCard label="Customers" value={data.customerCount} icon={FiUsers} />
                <StatCard label="Approved vendors" value={data.approvedVendorCount} icon={FiUserCheck} />
              </section>

              {data.pendingVendorApplications > 0 ? (
                <p className="rounded-lg border border-amber-200 bg-amber-50 p-3 text-sm text-amber-900">
                  <FiInbox aria-hidden="true" className="mr-1 inline h-4 w-4" />
                  {data.pendingVendorApplications} vendor application
                  {data.pendingVendorApplications === 1 ? '' : 's'} waiting for your review.
                </p>
              ) : null}

              <section aria-label="Orders by status">
                <h2 className="mb-3 text-lg font-semibold text-gray-900">Orders</h2>
                <OrderStatusBreakdown counts={data.ordersByStatus} />
              </section>

              <section aria-label="Vendor payouts">
                <div className="mb-3 flex items-center justify-between">
                  <h2 className="text-lg font-semibold text-gray-900">Vendor payouts</h2>
                  <Link to="/admin/payouts" className="text-sm text-indigo-600 hover:underline">
                    Manage payouts
                  </Link>
                </div>
                <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
                  <StatCard
                    label="Ready to pay out"
                    value={formatPrice(data.payouts.availableToPayOut)}
                    hint="Earned, not in a payout"
                    icon={FiShoppingBag}
                  />
                  <StatCard
                    label="Awaiting transfer"
                    value={formatPrice(data.payouts.inPayoutAmount)}
                    hint={`${data.payouts.pendingPayouts} payout${data.payouts.pendingPayouts === 1 ? '' : 's'}`}
                    icon={FiClock}
                  />
                  <StatCard
                    label="Paid out"
                    value={formatPrice(data.payouts.paidOutAmount)}
                    hint="Transferred to vendors"
                    icon={FiCheckCircle}
                  />
                </div>
              </section>
            </div>
          ) : null}
        </QueryBoundary>
      </div>
    </div>
  );
}