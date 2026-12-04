const dateTimeFormat = new Intl.DateTimeFormat('en-IN', {
  day: '2-digit',
  month: 'short',
  year: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
});

export function formatDateTime(value) {
  if (!value) {
    return '-';
  }
  return dateTimeFormat.format(new Date(value));
}

// The API names its page fields after Spring's Page; fall back to counting when totalPages is absent.
export function totalPagesOf(pageData) {
  if (!pageData) {
    return 0;
  }
  if (typeof pageData.totalPages === 'number') {
    return pageData.totalPages;
  }
  const total = pageData.totalElements ?? pageData.total ?? 0;
  return Math.ceil(total / (pageData.size || 1));
}

export const SUB_ORDER_STATUSES = ['PLACED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED'];

const SUB_ORDER_STATUS_INFO = {
  PLACED: { label: 'Placed', tone: 'blue' },
  PROCESSING: { label: 'Processing', tone: 'amber' },
  SHIPPED: { label: 'Shipped', tone: 'blue' },
  DELIVERED: { label: 'Delivered', tone: 'green' },
  CANCELLED: { label: 'Cancelled', tone: 'red' },
};

const PAYOUT_STATUS_INFO = {
  CREATED: { label: 'Awaiting transfer', tone: 'amber' },
  PAID: { label: 'Paid', tone: 'green' },
};

const EARNING_STATUS_INFO = {
  AVAILABLE: { label: 'Available', tone: 'blue' },
  IN_PAYOUT: { label: 'In payout', tone: 'amber' },
};

const UNKNOWN = { tone: 'gray' };

export function subOrderStatusInfo(status) {
  return SUB_ORDER_STATUS_INFO[status] ?? { ...UNKNOWN, label: status };
}

export function payoutStatusInfo(status) {
  return PAYOUT_STATUS_INFO[status] ?? { ...UNKNOWN, label: status };
}

export function earningStatusInfo(status) {
  return EARNING_STATUS_INFO[status] ?? { ...UNKNOWN, label: status };
}