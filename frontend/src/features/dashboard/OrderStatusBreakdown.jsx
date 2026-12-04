import StatusPill from '../../components/common/StatusPill';
import { SUB_ORDER_STATUSES, subOrderStatusInfo } from '../payouts/payoutUi';

/**
 * Sub-order counts per status. The API always sends every status, but a missing one is treated as zero.
 */
export default function OrderStatusBreakdown({ counts }) {
  return (
    <ul className="grid grid-cols-2 gap-3 sm:grid-cols-5">
      {SUB_ORDER_STATUSES.map((status) => {
        const { label, tone } = subOrderStatusInfo(status);
        return (
          <li key={status} className="rounded-lg border border-gray-200 bg-white p-3 text-center">
            <p className="text-2xl font-semibold text-gray-900">{counts?.[status] ?? 0}</p>
            <div className="mt-1">
              <StatusPill tone={tone}>{label}</StatusPill>
            </div>
          </li>
        );
      })}
    </ul>
  );
}