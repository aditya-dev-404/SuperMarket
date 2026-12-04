import { FiCheckCircle, FiClock, FiCreditCard, FiPercent, FiTrendingUp } from 'react-icons/fi';
import { Link } from 'react-router-dom';
import QueryBoundary from '../../components/common/QueryBoundary';
import StatCard from '../../components/common/StatCard';
import StatusPill from '../../components/common/StatusPill';
import { formatPrice } from '../catalog/storefront/priceFormat';
import { formatDateTime, subOrderStatusInfo } from '../payouts/payoutUi';
import OrderStatusBreakdown from './OrderStatusBreakdown';
import { useVendorDashboard } from './useDashboard';

/**
 * The numbers part of the vendor dashboard: sales, earnings, order counts, recent orders and
 * best sellers. Rendered at the top of VendorDashboardPage, above the action cards.
 */
export default function VendorDashboardOverview() {
  const { data, isLoading, isError, error, refetch } = useVendorDashboard();

  return (
    <QueryBoundary isLoading={isLoading} isError={isError} error={error} onRetry={refetch}>
      {data ? (
        <div className="space-y-8">
          <section aria-label="Sales and earnings" className="grid grid-cols-2 gap-4 lg:grid-cols-4">
            <StatCard label="Total sales" value={formatPrice(data.totalSales)} hint="Delivered orders" icon={FiTrendingUp} />
            <StatCard
              label="Available balance"
              value={formatPrice(data.earnings.availableBalance)}
              hint="Waiting for payout"
              icon={FiClock}
            />
            <StatCard
              label="Paid out"
              value={formatPrice(data.earnings.paidOutAmount)}
              hint="Transferred to you"
              icon={FiCheckCircle}
            />
            <StatCard
              label="Commission paid"
              value={formatPrice(data.earnings.totalCommission)}
              hint="Kept by the platform"
              icon={FiPercent}
            />
          </section>

          <section aria-label="Orders by status">
            <h2 className="mb-3 text-lg font-semibold text-gray-900">Orders</h2>
            <OrderStatusBreakdown counts={data.ordersByStatus} />
          </section>

          <div className="grid gap-8 lg:grid-cols-2">
            <section aria-label="Recent orders">
              <h2 className="mb-3 text-lg font-semibold text-gray-900">Recent orders</h2>
              {data.recentOrders.length === 0 ? (
                <p className="rounded-lg border border-dashed border-gray-300 p-4 text-sm text-gray-500">
                  No orders yet. They will show up here as customers buy your products.
                </p>
              ) : (
                <ul className="divide-y divide-gray-200 rounded-lg border border-gray-200 bg-white">
                  {data.recentOrders.map((order) => {
                    const { label, tone } = subOrderStatusInfo(order.status);
                    return (
                      <li key={order.subOrderId}>
                        <Link
                          to={`/vendor/orders/${order.subOrderId}`}
                          className="flex items-center justify-between gap-3 p-3 hover:bg-gray-50"
                        >
                          <span>
                            <span className="block text-sm font-medium text-gray-900">{order.orderNumber}</span>
                            <span className="block text-xs text-gray-500">{formatDateTime(order.orderedAt)}</span>
                          </span>
                          <span className="flex items-center gap-3">
                            <StatusPill tone={tone}>{label}</StatusPill>
                            <span className="text-sm font-medium text-gray-900">{formatPrice(order.subtotal)}</span>
                          </span>
                        </Link>
                      </li>
                    );
                  })}
                </ul>
              )}
            </section>

            <section aria-label="Top products">
              <h2 className="mb-3 text-lg font-semibold text-gray-900">Top products</h2>
              {data.topProducts.length === 0 ? (
                <p className="rounded-lg border border-dashed border-gray-300 p-4 text-sm text-gray-500">
                  Best sellers appear here once your first order is delivered.
                </p>
              ) : (
                <ol className="divide-y divide-gray-200 rounded-lg border border-gray-200 bg-white">
                  {data.topProducts.map((product, index) => (
                    <li
                      key={`${product.productId ?? 'deleted'}-${product.productName}`}
                      className="flex items-center justify-between gap-3 p-3"
                    >
                      <span className="text-sm text-gray-900">
                        <span className="mr-2 text-gray-400">{index + 1}.</span>
                        {product.productName}
                      </span>
                      <span className="text-right text-sm text-gray-600">
                        {product.unitsSold} sold
                        <span className="block text-xs text-gray-500">{formatPrice(product.revenue)}</span>
                      </span>
                    </li>
                  ))}
                </ol>
              )}
            </section>
          </div>

          <p className="text-sm text-gray-600">
            <FiCreditCard aria-hidden="true" className="mr-1 inline h-4 w-4" />
            See every delivered order under <Link className="text-indigo-600 hover:underline" to="/vendor/earnings">Earnings</Link>{' '}
            and your transfers under <Link className="text-indigo-600 hover:underline" to="/vendor/payouts">Payouts</Link>.
          </p>
        </div>
      ) : null}
    </QueryBoundary>
  );
}