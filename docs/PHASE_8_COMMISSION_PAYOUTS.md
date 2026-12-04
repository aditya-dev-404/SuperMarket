# Phase 8 - Commission, payouts and dashboards

## What this phase adds

Vendors now earn money from delivered orders, the platform keeps a commission, the admin pays vendors out, and both sides get a dashboard.

## Money rules

- Commission is a flat percentage of a sub-order's **items subtotal**, set in `app.commission.rate-percent` (default 10). It is rounded half-up to paise; the vendor gets the remainder, so commission + vendor share always equals the subtotal exactly.
- The COD shipping fee belongs to the platform. It is never part of the earning or the commission.
- An earning is created **when a sub-order becomes DELIVERED** (Cash on Delivery and online alike), in the same transaction as the status change. There is exactly one earning per sub-order (unique key).
- The commission rate used is stored on the earning, so changing the property later never alters old earnings.
- Cancelled, failed and unpaid sub-orders never earn. Delivered sub-orders cannot be cancelled in the current flow, so earnings are never reversed.
- A vendor's **available balance** is the sum of their earnings that are not yet part of a payout.

## Payout flow

1. Admin sees each vendor's available balance (`GET /api/v1/admin/payouts/balances`).
2. Admin creates a payout for a vendor. It takes **all** of that vendor's available earnings at once (no partial amounts). The earnings are locked first, so two admins cannot pay out the same earning twice.
3. The payout starts as `CREATED` ("awaiting transfer"): the money is set aside but not yet sent.
4. After transferring the money outside the system, admin marks the payout `PAID` with a payment reference (for example a bank transaction id). Marking it twice is rejected.
5. Vendors see their earnings, balances and payouts, but can never see another vendor's data.

Earning status: `AVAILABLE` (not in a payout) then `IN_PAYOUT`. Payout status: `CREATED` then `PAID`.

## Database (Flyway V10)

- `payouts` (vendor_id, amount, status, reference, created_by, paid_at)
- `vendor_earnings` (sub_order_id unique, vendor_id, payout_id nullable, gross_amount, commission_rate, commission_amount, net_amount, status)
- Table constraints keep the data honest: `net = gross - commission`, `AVAILABLE` only when there is no payout, `PAID` only with a reference and a paid date.
- V10 also backfills an earning at 10% for every sub-order that was already delivered. The next migration is **V11**.

## Backend structure

- `payout`: `config` (CommissionProperties, PayoutConfig), `entity` (VendorEarning, Payout, EarningStatus, PayoutStatus), `repository` (VendorEarningRepository, PayoutRepository, VendorBalance, EarningsTotals), `service` (CommissionCalculator, EarningService, PayoutService, VendorEarningService), `controller` (AdminPayoutController, VendorEarningController), `dto`.
- `dashboard` (new feature package): `controller`, `dto`, `repository` (DashboardQueryRepository with plain SQL through JdbcClient, plus two read-only count repositories), `service` (VendorDashboardService, AdminDashboardService).
- `VendorOrderService` calls `EarningService.recordDelivery` when a sub-order becomes DELIVERED.

## API reference

Vendor (role VENDOR, approved vendor):

| Method | Path | Returns |
|---|---|---|
| GET | `/api/v1/vendor/dashboard` | total sales, orders by status, earnings summary, 5 recent orders, 5 top products |
| GET | `/api/v1/vendor/earnings?page=&size=` | paged earnings, one per delivered sub-order |
| GET | `/api/v1/vendor/earnings/summary` | totalGross, totalCommission, totalNet, availableBalance, inPayoutAmount, paidOutAmount |
| GET | `/api/v1/vendor/payouts?page=&size=` | the vendor's payouts |

Admin (role ADMIN):

| Method | Path | Body | Returns |
|---|---|---|---|
| GET | `/api/v1/admin/dashboard` | | platform sales, commission earned, orders by status, customer and vendor counts, pending applications, payout overview |
| GET | `/api/v1/admin/payouts/balances?page=&size=` | | vendors with money waiting, largest first |
| POST | `/api/v1/admin/payouts` (201) | `{ "vendorId": 7 }` | the new payout |
| PATCH | `/api/v1/admin/payouts/{id}/paid` | `{ "reference": "UTR123" }` | the paid payout |
| GET | `/api/v1/admin/payouts?status=&page=&size=` | | paged payouts, optional status CREATED or PAID |

`size` is limited to 1-50 on every list. Errors follow the usual ProblemDetail format: 400 invalid input, 404 vendor or payout not found, 422 business rule (no earnings available, payout already paid).

## Dashboard figures

- **Sales** = subtotal of DELIVERED sub-orders (before commission, shipping excluded).
- **Orders by status** counts sub-orders; PENDING_PAYMENT is never shown. COD orders always count, online orders only once paid, so failed and unpaid online orders appear nowhere.
- **Commission earned** = sum of the commission stored on each earning.

## Frontend

- Vendor: numbers section on the vendor dashboard, `/vendor/earnings`, `/vendor/payouts`.
- Admin: `/admin/dashboard`, `/admin/payouts` (balances, create payout with a second-click confirmation, mark as paid with a reference, status filter).
- Code in `features/dashboard`, `features/payouts`, shared pieces in `components/common` (StatCard, StatusPill, QueryBoundary, PageControls, ConfirmButton).

## Limits and later work

- No payout cancel or edit (hardening phase).
- One global commission rate; per-vendor or per-category rates can come later.
- No refunds or returns after delivery.
- Dashboards show current totals only (no date ranges or charts).

---

## Snippets to paste into the existing docs

### docs/API.md (append)

```markdown
## Earnings, payouts and dashboards (Phase 8)

| Method | Path | Role | Description |
|---|---|---|---|
| GET | /api/v1/vendor/dashboard | VENDOR | Sales, order counts, earnings summary, recent orders, top products |
| GET | /api/v1/vendor/earnings | VENDOR | Paged earnings (one per delivered sub-order) |
| GET | /api/v1/vendor/earnings/summary | VENDOR | Gross, commission, net, available, in payout, paid out |
| GET | /api/v1/vendor/payouts | VENDOR | The vendor's payouts |
| GET | /api/v1/admin/dashboard | ADMIN | Platform sales, commission, counts, payout overview |
| GET | /api/v1/admin/payouts/balances | ADMIN | Vendors with money waiting for payout |
| GET | /api/v1/admin/payouts | ADMIN | Payouts, optional `status` (CREATED, PAID) |
| POST | /api/v1/admin/payouts | ADMIN | Create a payout for all of a vendor's available earnings |
| PATCH | /api/v1/admin/payouts/{id}/paid | ADMIN | Mark a payout paid, body `{ "reference": "..." }` |
```

### docs/PROJECT_CONTEXT.md (append)

```markdown
## Phase 8 - Commission, payouts and dashboards (done)

- Flyway V10: `vendor_earnings` and `payouts`; next migration is V11.
- Commission: global flat rate `app.commission.rate-percent` (default 10) on the items subtotal. An earning is recorded when a sub-order is DELIVERED (`EarningService.recordDelivery`, called from `VendorOrderService`); the rate used is stored on the row.
- Payouts: admin creates a payout from all of a vendor's available earnings (locked), then marks it PAID with a reference.
- Packages: `payout` (config, entity, repository, service, controller, dto) and `dashboard` (SQL reporting queries through JdbcClient).
- Frontend: `features/dashboard`, `features/payouts`, pages VendorEarningsPage, VendorPayoutsPage, AdminDashboardPage, AdminPayoutsPage; new shared components StatCard, StatusPill, QueryBoundary, PageControls, ConfirmButton.
- Not included: payout cancel, refunds after delivery, per-vendor rates, date-range reports.
```

### docs/ROADMAP.md

Mark "Phase 8 - Commission & payouts, dashboards" as done, and keep "Phase 9 - Reviews & ratings" as next.