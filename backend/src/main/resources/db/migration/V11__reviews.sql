-- Phase 9: reviews & ratings.
-- Rating aggregates live on products so listings can show and sort by them without joins.
-- They only count visible (not admin-deleted) reviews and are recalculated from the reviews table.

ALTER TABLE products
    ADD COLUMN avg_rating DECIMAL(3, 2) NOT NULL DEFAULT 0.00,
    ADD COLUMN review_count INT NOT NULL DEFAULT 0,
    ADD CONSTRAINT ck_products_avg_rating CHECK (avg_rating BETWEEN 0 AND 5),
    ADD CONSTRAINT ck_products_review_count CHECK (review_count >= 0);

CREATE INDEX idx_products_top_rated ON products (avg_rating, review_count);

-- One row per customer per product. Admin deletion is a soft delete (deleted_*) and the row keeps
-- blocking a new review from that customer; a customer deleting their own review removes the row.
CREATE TABLE reviews
(
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id      BIGINT        NOT NULL,
    user_id         BIGINT        NOT NULL,
    rating          INT           NOT NULL,
    title           VARCHAR(100)  NULL,
    body            VARCHAR(2000) NULL,
    edited_at       DATETIME(6)   NULL,
    deleted_at      DATETIME(6)   NULL,
    deleted_by      BIGINT        NULL,
    deletion_reason VARCHAR(255)  NULL,
    created_at      DATETIME(6)   NOT NULL,
    updated_at      DATETIME(6)   NOT NULL,
    CONSTRAINT uk_reviews_user_product UNIQUE (user_id, product_id),
    CONSTRAINT ck_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT ck_reviews_deletion CHECK (
        (deleted_at IS NULL AND deleted_by IS NULL AND deletion_reason IS NULL)
            OR (deleted_at IS NOT NULL AND deleted_by IS NOT NULL AND deletion_reason IS NOT NULL)),
    CONSTRAINT fk_reviews_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_reviews_deleted_by FOREIGN KEY (deleted_by) REFERENCES users (id),
    INDEX idx_reviews_product_visible (product_id, deleted_at, created_at)
);
