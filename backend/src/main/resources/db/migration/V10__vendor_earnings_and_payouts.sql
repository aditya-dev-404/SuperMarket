-- Phase 8: commission ledger (vendor_earnings) and vendor payouts.
-- payouts is created first because vendor_earnings references it.

CREATE TABLE payouts
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    vendor_id  BIGINT         NOT NULL,
    amount     DECIMAL(12, 2) NOT NULL,
    status     VARCHAR(20)    NOT NULL,
    reference  VARCHAR(100)   NULL,
    created_by BIGINT         NOT NULL,
    paid_at    DATETIME(6)    NULL,
    created_at DATETIME(6)    NOT NULL,
    updated_at DATETIME(6)    NOT NULL,
    CONSTRAINT fk_payouts_vendor FOREIGN KEY (vendor_id) REFERENCES vendors (id),
    CONSTRAINT fk_payouts_created_by FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT ck_payouts_amount CHECK (amount > 0),
    CONSTRAINT ck_payouts_status CHECK (status IN ('CREATED', 'PAID')),
    CONSTRAINT ck_payouts_paid_state CHECK (
        (status = 'CREATED' AND paid_at IS NULL AND reference IS NULL)
            OR (status = 'PAID' AND paid_at IS NOT NULL AND reference IS NOT NULL))
);

CREATE INDEX idx_payouts_vendor_created ON payouts (vendor_id, created_at);
CREATE INDEX idx_payouts_status_created ON payouts (status, created_at);

-- One row per delivered sub-order. The commission rate in force at delivery time is stored,
-- so changing app.commission.rate-percent later never rewrites past earnings.
CREATE TABLE vendor_earnings
(
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    sub_order_id      BIGINT         NOT NULL,
    vendor_id         BIGINT         NOT NULL,
    payout_id         BIGINT         NULL,
    gross_amount      DECIMAL(12, 2) NOT NULL,
    commission_rate   DECIMAL(5, 2)  NOT NULL,
    commission_amount DECIMAL(12, 2) NOT NULL,
    net_amount        DECIMAL(12, 2) NOT NULL,
    status            VARCHAR(20)    NOT NULL,
    created_at        DATETIME(6)    NOT NULL,
    updated_at        DATETIME(6)    NOT NULL,
    CONSTRAINT uk_vendor_earnings_sub_order UNIQUE (sub_order_id),
    CONSTRAINT fk_vendor_earnings_sub_order FOREIGN KEY (sub_order_id) REFERENCES sub_orders (id),
    CONSTRAINT fk_vendor_earnings_vendor FOREIGN KEY (vendor_id) REFERENCES vendors (id),
    CONSTRAINT fk_vendor_earnings_payout FOREIGN KEY (payout_id) REFERENCES payouts (id),
    CONSTRAINT ck_vendor_earnings_rate CHECK (commission_rate BETWEEN 0 AND 100),
    CONSTRAINT ck_vendor_earnings_amounts CHECK (
        gross_amount >= 0 AND commission_amount >= 0 AND net_amount = gross_amount - commission_amount),
    CONSTRAINT ck_vendor_earnings_status CHECK (status IN ('AVAILABLE', 'IN_PAYOUT')),
    CONSTRAINT ck_vendor_earnings_payout_state CHECK (
        (status = 'AVAILABLE' AND payout_id IS NULL)
            OR (status = 'IN_PAYOUT' AND payout_id IS NOT NULL))
);

CREATE INDEX idx_vendor_earnings_vendor_status ON vendor_earnings (vendor_id, status);
CREATE INDEX idx_vendor_earnings_payout ON vendor_earnings (payout_id);

-- Backfill: sub-orders delivered before Phase 8 get an earning at the default 10% rate.
-- Flyway SQL cannot read application properties, so the default rate is written out here.
INSERT INTO vendor_earnings (sub_order_id, vendor_id, payout_id, gross_amount, commission_rate,
                             commission_amount, net_amount, status, created_at, updated_at)
SELECT so.id,
       so.vendor_id,
       NULL,
       so.subtotal,
       10.00,
       ROUND(so.subtotal * 10 / 100, 2),
       so.subtotal - ROUND(so.subtotal * 10 / 100, 2),
       'AVAILABLE',
       UTC_TIMESTAMP(6),
       UTC_TIMESTAMP(6)
FROM sub_orders so
WHERE so.status = 'DELIVERED';
