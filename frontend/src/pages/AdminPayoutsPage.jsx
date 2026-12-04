import { useState } from 'react';
import ConfirmButton from '../components/common/ConfirmButton';
import PageControls from '../components/common/PageControls';
import QueryBoundary from '../components/common/QueryBoundary';
import StatusPill from '../components/common/StatusPill';
import { formatPrice } from '../features/catalog/storefront/priceFormat';
import MarkPaidControl from '../features/payouts/MarkPaidControl';
import { formatDateTime, payoutStatusInfo, totalPagesOf } from '../features/payouts/payoutUi';
import {
  useAdminBalances,
  useAdminPayouts,
  useCreatePayout,
  useMarkPayoutPaid,
} from '../features/payouts/usePayouts';

const STATUS_FILTERS = [
  { value: '', label: 'All' },
  { value: 'CREATED', label: 'Awaiting transfer' },
  { value: 'PAID', label: 'Paid' },
];

function ErrorLine({ error }) {
  if (!error) {
    return null;
  }
  return (
    <p role="alert" className="mb-3 rounded-md border border-red-200 bg-red-50 p-3 text-sm text-red-800">
      {error.message}
    </p>
  );
}

export default function AdminPayoutsPage() {
  const [balancePage, setBalancePage] = useState(0);
  const [payoutPage, setPayoutPage] = useState(0);
  const [status, setStatus] = useState('');

  const balances = useAdminBalances(balancePage);
  const payouts = useAdminPayouts(status, payoutPage);
  const createPayout = useCreatePayout();
  const markPaid = useMarkPayoutPaid();

  function changeStatus(value) {
    setStatus(value);
    setPayoutPage(0);
  }

  return (
    <div className="mx-auto max-w-5xl px-4 py-8">
      <h1 className="text-2xl font-semibold text-gray-900">Vendor payouts</h1>
      <p className="mt-1 text-sm text-gray-600">
        Creating a payout sets aside everything a vendor has earned so far. After you transfer the money, mark the
        payout as paid with the transfer reference.
      </p>

      <section aria-label="Vendor balances" className="mt-8">
        <h2 className="mb-3 text-lg font-semibold text-gray-900">Waiting to be paid out</h2>
        <ErrorLine error={createPayout.error} />
        <QueryBoundary
          isLoading={balances.isLoading}
          isError={balances.isError}
          error={balances.error}
          onRetry={balances.refetch}
        >
          {balances.data && balances.data.content.length === 0 ? (
            <p className="rounded-lg border border-dashed border-gray-300 p-6 text-center text-sm text-gray-500">
              Nothing to pay out right now. Balances appear when vendors deliver orders.
            </p>
          ) : null}
          {balances.data && balances.data.content.length > 0 ? (
            <>
              <div className="overflow-x-auto rounded-lg border border-gray-200 bg-white">
                <table className="min-w-full divide-y divide-gray-200 text-sm">
                  <thead className="bg-gray-50 text-left text-xs uppercase tracking-wide text-gray-500">
                    <tr>
                      <th className="px-4 py-3">Vendor</th>
                      <th className="px-4 py-3 text-right">Delivered orders</th>
                      <th className="px-4 py-3 text-right">Balance</th>
                      <th className="px-4 py-3" />
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-100">
                    {balances.data.content.map((balance) => (
                      <tr key={balance.vendorId}>
                        <td className="px-4 py-3 font-medium text-gray-900">{balance.storeName}</td>
                        <td className="px-4 py-3 text-right text-gray-600">{balance.earningsCount}</td>
                        <td className="px-4 py-3 text-right font-medium">{formatPrice(balance.availableAmount)}</td>
                        <td className="px-4 py-3 text-right">
                          <ConfirmButton
                            label="Create payout"
                            confirmLabel={`Confirm ${formatPrice(balance.availableAmount)}`}
                            pending={createPayout.isPending && createPayout.variables === balance.vendorId}
                            onConfirm={() => {
                              markPaid.reset();
                              createPayout.mutate(balance.vendorId);
                            }}
                          />
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <PageControls
                page={balancePage}
                totalPages={totalPagesOf(balances.data)}
                onPageChange={setBalancePage}
              />
            </>
          ) : null}
        </QueryBoundary>
      </section>

      <section aria-label="Payouts" className="mt-10">
        <div className="mb-3 flex flex-wrap items-center justify-between gap-3">
          <h2 className="text-lg font-semibold text-gray-900">Payouts</h2>
          <div role="group" aria-label="Filter payouts by status" className="flex gap-2">
            {STATUS_FILTERS.map((filter) => (
              <button
                key={filter.value}
                type="button"
                aria-pressed={status === filter.value}
                onClick={() => changeStatus(filter.value)}
                className={`rounded-full border px-3 py-1 text-sm ${
                  status === filter.value
                    ? 'border-indigo-600 bg-indigo-600 text-white'
                    : 'border-gray-300 text-gray-700 hover:bg-gray-50'
                }`}
              >
                {filter.label}
              </button>
            ))}
          </div>
        </div>
        <ErrorLine error={markPaid.error} />
        <QueryBoundary
          isLoading={payouts.isLoading}
          isError={payouts.isError}
          error={payouts.error}
          onRetry={payouts.refetch}
        >
          {payouts.data && payouts.data.content.length === 0 ? (
            <p className="rounded-lg border border-dashed border-gray-300 p-6 text-center text-sm text-gray-500">
              No payouts match this filter.
            </p>
          ) : null}
          {payouts.data && payouts.data.content.length > 0 ? (
            <>
              <div className="overflow-x-auto rounded-lg border border-gray-200 bg-white">
                <table className="min-w-full divide-y divide-gray-200 text-sm">
                  <thead className="bg-gray-50 text-left text-xs uppercase tracking-wide text-gray-500">
                    <tr>
                      <th className="px-4 py-3">Payout</th>
                      <th className="px-4 py-3">Vendor</th>
                      <th className="px-4 py-3 text-right">Amount</th>
                      <th className="px-4 py-3">Status</th>
                      <th className="px-4 py-3">Created</th>
                      <th className="px-4 py-3">Transfer</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-100">
                    {payouts.data.content.map((payout) => {
                      const { label, tone } = payoutStatusInfo(payout.status);
                      return (
                        <tr key={payout.id}>
                          <td className="px-4 py-3 font-medium text-gray-900">#{payout.id}</td>
                          <td className="px-4 py-3">{payout.storeName}</td>
                          <td className="px-4 py-3 text-right font-medium">{formatPrice(payout.amount)}</td>
                          <td className="px-4 py-3">
                            <StatusPill tone={tone}>{label}</StatusPill>
                          </td>
                          <td className="px-4 py-3 text-gray-600">{formatDateTime(payout.createdAt)}</td>
                          <td className="px-4 py-3 text-gray-600">
                            {payout.status === 'CREATED' ? (
                              <MarkPaidControl
                                pending={markPaid.isPending && markPaid.variables?.id === payout.id}
                                onSubmit={(reference) => {
                                  createPayout.reset();
                                  markPaid.mutate({ id: payout.id, reference });
                                }}
                              />
                            ) : (
                              <>
                                {payout.reference}
                                <span className="block text-xs text-gray-400">{formatDateTime(payout.paidAt)}</span>
                              </>
                            )}
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
              <PageControls
                page={payoutPage}
                totalPages={totalPagesOf(payouts.data)}
                onPageChange={setPayoutPage}
              />
            </>
          ) : null}
        </QueryBoundary>
      </section>
    </div>
  );
}