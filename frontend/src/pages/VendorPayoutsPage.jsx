import { useState } from 'react';
import PageControls from '../components/common/PageControls';
import QueryBoundary from '../components/common/QueryBoundary';
import StatusPill from '../components/common/StatusPill';
import { formatPrice } from '../features/catalog/storefront/priceFormat';
import { formatDateTime, payoutStatusInfo, totalPagesOf } from '../features/payouts/payoutUi';
import { useVendorPayouts } from '../features/payouts/usePayouts';

export default function VendorPayoutsPage() {
  const [page, setPage] = useState(0);
  const payouts = useVendorPayouts(page);

  return (
    <div className="mx-auto max-w-5xl px-4 py-8">
      <h1 className="text-2xl font-semibold text-gray-900">Payouts</h1>
      <p className="mt-1 text-sm text-gray-600">
        The platform transfers your available balance in payouts. A payout is final once it shows as paid.
      </p>

      <div className="mt-6">
        <QueryBoundary
          isLoading={payouts.isLoading}
          isError={payouts.isError}
          error={payouts.error}
          onRetry={payouts.refetch}
        >
          {payouts.data && payouts.data.content.length === 0 ? (
            <p className="rounded-lg border border-dashed border-gray-300 p-6 text-center text-sm text-gray-500">
              No payouts yet. Your delivered orders are paid out in batches by the platform.
            </p>
          ) : null}
          {payouts.data && payouts.data.content.length > 0 ? (
            <>
              <div className="overflow-x-auto rounded-lg border border-gray-200 bg-white">
                <table className="min-w-full divide-y divide-gray-200 text-sm">
                  <thead className="bg-gray-50 text-left text-xs uppercase tracking-wide text-gray-500">
                    <tr>
                      <th className="px-4 py-3">Payout</th>
                      <th className="px-4 py-3">Created</th>
                      <th className="px-4 py-3 text-right">Amount</th>
                      <th className="px-4 py-3">Status</th>
                      <th className="px-4 py-3">Paid on</th>
                      <th className="px-4 py-3">Reference</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-100">
                    {payouts.data.content.map((payout) => {
                      const { label, tone } = payoutStatusInfo(payout.status);
                      return (
                        <tr key={payout.id}>
                          <td className="px-4 py-3 font-medium text-gray-900">#{payout.id}</td>
                          <td className="px-4 py-3 text-gray-600">{formatDateTime(payout.createdAt)}</td>
                          <td className="px-4 py-3 text-right font-medium">{formatPrice(payout.amount)}</td>
                          <td className="px-4 py-3">
                            <StatusPill tone={tone}>{label}</StatusPill>
                          </td>
                          <td className="px-4 py-3 text-gray-600">{formatDateTime(payout.paidAt)}</td>
                          <td className="px-4 py-3 text-gray-600">{payout.reference ?? '-'}</td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
              <PageControls page={page} totalPages={totalPagesOf(payouts.data)} onPageChange={setPage} />
            </>
          ) : null}
        </QueryBoundary>
      </div>
    </div>
  );
}