import { describe, expect, it } from 'vitest';
import {
  earningStatusInfo,
  formatDateTime,
  payoutStatusInfo,
  subOrderStatusInfo,
  totalPagesOf,
} from './payoutUi';

describe('formatDateTime', () => {
  it('shows a dash when there is no date', () => {
    expect(formatDateTime(null)).toBe('-');
    expect(formatDateTime(undefined)).toBe('-');
  });

  it('formats an ISO timestamp', () => {
    expect(formatDateTime('2026-11-10T10:00:00Z')).toMatch(/2026/);
  });
});

describe('totalPagesOf', () => {
  it('uses totalPages when the API sends it', () => {
    expect(totalPagesOf({ totalPages: 4 })).toBe(4);
  });

  it('counts pages from the total when totalPages is missing', () => {
    expect(totalPagesOf({ totalElements: 21, size: 10 })).toBe(3);
  });

  it('returns 0 for no data', () => {
    expect(totalPagesOf(undefined)).toBe(0);
    expect(totalPagesOf({ totalElements: 0, size: 10 })).toBe(0);
  });
});

describe('status info', () => {
  it('maps known statuses to a label and tone', () => {
    expect(subOrderStatusInfo('DELIVERED')).toEqual({ label: 'Delivered', tone: 'green' });
    expect(payoutStatusInfo('CREATED')).toEqual({ label: 'Awaiting transfer', tone: 'amber' });
    expect(earningStatusInfo('IN_PAYOUT')).toEqual({ label: 'In payout', tone: 'amber' });
  });

  it('falls back to the raw value for an unknown status', () => {
    expect(payoutStatusInfo('SOMETHING_NEW')).toEqual({ label: 'SOMETHING_NEW', tone: 'gray' });
  });
});