import { FiCheckCircle, FiClock, FiCreditCard, FiPercent, FiTrendingUp } from 'react-icons/fi';
import QueryBoundary from '../components/common/QueryBoundary';
import StatCard from '../components/common/StatCard';
import StatusPill from '../components/common/StatusPill';
import { formatPrice } from '../features/catalog/storefront/priceFormat';
import { earningStatusInfo, formatDateTime, totalPagesOf } from '../features/payouts/payoutUi';
import { useEarningsSummary, useVendorEarnings } from '../features/payouts/usePayouts';
import PageControls from '../components/common/PageControls';
import { useState } from 'react';

export default function VendorEarningsPage() {
  const [page, setPage] = useState(0);
  const summary = useEarningsSummary();
  const earnings = useVendorEarnings(page);

  return (
    <div className="mx-auto max-w-5xl px-4 py-8">
      <h1 className="text-2xl font-semibold text-gray-900">Earnings</h1>
      <p className="mt-1 text-sm text-gray-600">
        You earn when an order is delivered. The platform commission is taken at that moment and does not change later.
      </p>

      <div className="mt-6">
        <QueryBoundary
          isLoading={summary.isLoading}
          isError={summary.isError}
          error={summary.error}
          onRetry={summary.refetch}
        >
          {summary.data ? (
            <section aria-label="Earnings summary" className="grid grid-cols-2 gap-4 lg:grid-cols-3">
              <StatCard label="Total sales" value={formatPrice(summary.data.totalGross)} icon={FiTrendingUp} />
              <StatCard label="Commission" value={formatPrice(summary.data.totalCommission)} icon={FiPercent} />
              <StatCard label="Your earnings" value={formatPrice(summary.data.totalNet)} icon={FiCreditCard} />
              <StatCard
                label="Available balance"
                value={formatPrice(summary.data.availableBalance)}
                hint="Not in any payout yet"
                icon={FiClock}
              />
              <StatCard
                label="In a payout"
                value={formatPrice(summary.data.inPayoutAmount)}
                hint="Waiting for the transfer"
                icon={FiClock}
              />
              <StatCard
                label="Paid out"
                value={formatPrice(summary.data.paidOutAmount)}
                hint="Already transferred"
                icon={FiCheckCircle}
              />
            </section>
          ) : null}
        </QueryBoundary>
      </div>

      <h2 className="mb-3 mt-10 text-lg font-semibold text-gray-900">Delivered orders</h2>
      <QueryBoundary
        isLoading={earnings.isLoading}
        isError={earnings.isError}
        error={earnings.error}
        onRetry={earnings.refetch}
      >
        {earnings.data && earnings.data.content.length === 0 ? (
          <p className="rounded-lg border border-dashed border-gray-300 p-6 text-center text-sm text-gray-500">
            No earnings yet. An order shows up here once it is marked as delivered.
          </p>
        ) : null}
        {earnings.data && earnings.data.content.length > 0 ? (
          <>
            <div className="overflow-x-auto rounded-lg border border-gray-200 bg-white">
              <table className="min-w-full divide-y divide-gray-200 text-sm">
                <thead className="bg-gray-50 text-left text-xs uppercase tracking-wide text-gray-500">
                  <tr>
                    <th className="px-4 py-3">Order</th>
                    <th className="px-4 py-3">Delivered</th>
                    <th className="px-4 py-3 text-right">Sale</th>
                    <th className="px-4 py-3 text-right">Commission</th>
                    <th className="px-4 py-3 text-right">You earn</th>
                    <th className="px-4 py-3">Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {earnings.data.content.map((earning) => {
                    const { label, tone } = earningStatusInfo(earning.status);
                    return (
                      <tr key={earning.id}>
                        <td className="px-4 py-3 font-medium text-gray-900">{earning.orderNumber}</td>
                        <td className="px-4 py-3 text-gray-600">{formatDateTime(earning.deliveredAt)}</td>
                        <td className="px-4 py-3 text-right">{formatPrice(earning.grossAmount)}</td>
                        <td className="px-4 py-3 text-right text-gray-600">
                          {formatPrice(earning.commissionAmount)}
                          <span className="block text-xs text-gray-400">{earning.commissionRate}%</span>
                        </td>
                        <td className="px-4 py-3 text-right font-medium">{formatPrice(earning.netAmount)}</td>
                        <td className="px-4 py-3">
                          <StatusPill tone={tone}>{label}</StatusPill>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
            <PageControls page={page} totalPages={totalPagesOf(earnings.data)} onPageChange={setPage} />
          </>
        ) : null}
      </QueryBoundary>
    </div>
  );
}