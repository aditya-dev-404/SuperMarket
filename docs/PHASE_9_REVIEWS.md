# Phase 9 – Reviews & ratings (reference)

## Rules

- Only a customer with a DELIVERED sub-order containing the product can review it (verified purchase).
- One review per customer per product. Rating 1-5 required; title up to 100 and comment up to 2000
  characters, both optional. No images.
- The customer can edit their review any time (shown as "edited") and delete it; after deleting they can
  write a new one.
- Vendors can only read reviews of their own products; they cannot hide or change them.
- Only an admin can remove a review, with a required reason (up to 255 characters). Removal is a soft
  delete: who, when and why are stored, the rating is recalculated, and that customer cannot review the
  product again.
- `products.avg_rating` and `products.review_count` count visible reviews only and are recalculated from
  the `reviews` table in the same transaction as every change, after locking the product row.
- Reviews of an archived product are hidden (404) and come back when the product is active again.
- "Top rated" sort ranks products with at least `app.review.top-rated-min-count` (default 3) reviews
  first; products with fewer reviews follow.
- No review emails and no review rows on the dashboards.

## Schema (V11__reviews.sql)

- `products`: `avg_rating DECIMAL(3,2)`, `review_count INT`, index `idx_products_top_rated`.
- `reviews`: `product_id`, `user_id`, `rating`, `title`, `body`, `edited_at`, `deleted_at`, `deleted_by`,
  `deletion_reason`, unique (`user_id`, `product_id`), check constraints on rating and on the
  all-or-nothing deletion columns.

## API

| Method | Path | Access |
|---|---|---|
| GET | `/api/v1/products/{productId}/reviews?page=&size=` | public |
| GET | `/api/v1/products/{productId}/reviews/summary` | public |
| POST | `/api/v1/products/{productId}/reviews` | logged in (verified buyer) |
| PUT | `/api/v1/products/{productId}/reviews/me` | logged in |
| DELETE | `/api/v1/products/{productId}/reviews/me` | logged in |
| GET | `/api/v1/reviews/me?page=&size=` | logged in |
| GET | `/api/v1/reviews/me/products/{productId}` | logged in (own review, 404 if none) |
| GET | `/api/v1/reviews/me/products/{productId}/eligibility` | logged in |
| GET | `/api/v1/vendor/reviews?productId=&page=&size=` | VENDOR |
| GET | `/api/v1/admin/reviews?productId=&visibility=ALL\|VISIBLE\|REMOVED&page=&size=` | ADMIN |
| PATCH | `/api/v1/admin/reviews/{reviewId}/remove` body `{"reason":"..."}` | ADMIN |

Errors: 400 validation, 404 product/review not found, 409 already reviewed, 422 not purchased /
removed by a moderator / already removed.

## Frontend

Routes: `/my-reviews`, `/vendor/reviews`, `/admin/reviews`; the product page embeds
`<ProductReviews productId={...} />`; cards use `RatingBadge`; storefront sort has "Top rated".

## Snippets for your project docs

**docs/API.md** – add a "Reviews" section from the table above.

**docs/PROJECT_CONTEXT.md**

```
Phase 9 (Reviews & ratings): done. Verified-purchase reviews, avg_rating/review_count on products (V11),
admin soft-delete with reason, vendor read-only list, "Top rated" sort (app.review.top-rated-min-count=3).
Next: Phase 10 (real payment gateway). Next migration: V12.
```

**docs/ROADMAP.md** – mark Phase 9 done.
