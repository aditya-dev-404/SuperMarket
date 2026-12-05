# Phase 9 – Test plan (reviews & ratings)

Do the sections in order. If something fails, send me the exact error and we fix it one by one.

## 0. Build and start

1. Backend: `cd backend && mvn clean verify` (all tests green). If you see odd Lombok errors on JDK 25:
   `rm -rf target` and run it again.
2. Make sure `application.properties` has `app.review.top-rated-min-count=3`.
3. Start the backend (Docker MySQL + Mailpit running as usual). Flyway should apply V11.
4. Check in MySQL (`mysql -h127.0.0.1 -P3307 -u supermarket -p supermarket`):

   ```sql
   SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 2;
   DESCRIBE reviews;
   SHOW COLUMNS FROM products LIKE '%rating%';
   SHOW COLUMNS FROM products LIKE 'review_count';
   ```

   Expect V11 `reviews` with `success = 1`, the `reviews` table, and the two new product columns.
5. Frontend: `cd frontend && npm test && npm run lint`, then `npm run dev`.

## 1. Test data

You need: a **vendor** with an ACTIVE product, **customer A** with a DELIVERED order containing that
product, **customer B** who never bought it, and the **admin**. Reuse earlier test data where possible.
To get a delivered order: place an order as customer A, then as the vendor move the sub-order
PROCESSING → SHIPPED → DELIVERED.

## 2. Customer flow (UI)

| # | Do | Expect |
|---|---|---|
| 1 | Logged out, open the product | Rating summary shows "No reviews yet.", "Log in to review products you have bought." |
| 2 | Log in as customer B (no purchase), open the product | "Only customers who have received this product can review it." |
| 3 | Log in as customer A, open the product | "Write a review" button |
| 4 | Click it, press Submit without choosing stars | "Please select a rating." |
| 5 | Choose 4 stars, title "Good", comment "Works well", submit | Review appears in the list with "Verified purchase" and "Your review"; summary shows 4.0 and 1 review; form replaced by your review card |
| 6 | Reload the page | Same state (data comes from the server) |
| 7 | Edit: change to 5 stars and the text | List shows "(edited)", summary 5.0 |
| 8 | Edit again without changing anything and save | "(edited)" stays as it was (no change) |
| 9 | Delete → "Yes, delete" | Review gone, summary back to "No reviews yet.", "Write a review" is back |
| 10 | Write a new review again | Works (re-review after own delete is allowed) |
| 11 | In order details, a DELIVERED item shows "Write a review" | Click opens the product with the form already open (if you have no review yet) |
| 12 | Open "My reviews" | Your review with product link, Edit and Delete; edit inline works |

## 3. Storefront

| # | Do | Expect |
|---|---|---|
| 1 | Product listing | Cards show stars, average and count (or "No reviews yet") |
| 2 | Sort by "Top rated" | Products with at least 3 reviews first, ordered by average then count |
| 3 | A product with one 5-star review | Listed after products with 3+ reviews |

(Needs the storefront backend edits from `PHASE_9_BATCH_2.md`, Part B. If you skipped them, skip this
section.)

## 4. Admin moderation

1. Log in as admin, open "Reviews" (`/admin/reviews`): the review of customer A is listed with the email.
2. Click "Remove review", then "Confirm removal" with an empty reason → "A reason is required."
3. Enter "Abusive language" and confirm. The row shows "Removed", the reason and date.
4. Filter "Removed only": only removed reviews. "Visible only": it is gone.
5. Click a product name: list filters to that product; "Show all" clears it.
6. As customer A, open the product: the review is gone, the summary no longer counts it, and the message
   "Your review of this product was removed by a moderator." shows; no "Write a review" button.
7. Try `POST` as customer A with curl (section 6): expect 422. `PUT`/`DELETE .../reviews/me`: expect 404.

## 5. Vendor

1. Log in as the vendor, open "Reviews" from the dashboard card (`/vendor/reviews`).
2. Reviews of the vendor's own products show; no edit/delete/remove buttons.
3. Click a product name to filter, "Show all" to clear.
4. Another vendor's product reviews must not appear.

## 6. API checks (curl)

Log in to get an access token, then `export TOKEN=...` (use the token from the login response).
Replace `10` with a real product id; the backend runs on port 8088.

```bash
# public
curl -s localhost:8088/api/v1/products/10/reviews | head -c 400
curl -s localhost:8088/api/v1/products/10/reviews/summary

# validation: rating 6 -> 400, no token -> 401
curl -s -o /dev/null -w "%{http_code}\n" -X POST localhost:8088/api/v1/products/10/reviews \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"rating":6}'
curl -s -o /dev/null -w "%{http_code}\n" -X POST localhost:8088/api/v1/products/10/reviews \
  -H "Content-Type: application/json" -d '{"rating":5}'

# duplicate review -> 409 (customer A, second POST)
# customer B (no purchase) POST -> 422
# non-existent product -> 404
curl -s -o /dev/null -w "%{http_code}\n" localhost:8088/api/v1/products/999999/reviews/summary
```

Role checks: customer token on `/api/v1/admin/reviews` → 403; customer token on `/api/v1/vendor/reviews`
→ 403.

## 7. Database consistency

After the steps above:

```sql
SELECT p.id, p.avg_rating, p.review_count,
       (SELECT ROUND(AVG(rating), 2) FROM reviews r WHERE r.product_id = p.id AND r.deleted_at IS NULL) AS real_avg,
       (SELECT COUNT(*) FROM reviews r WHERE r.product_id = p.id AND r.deleted_at IS NULL) AS real_count
FROM products p WHERE p.review_count > 0 OR p.id = 10;

SELECT id, user_id, product_id, rating, deleted_at, deleted_by, deletion_reason FROM reviews;
```

`avg_rating`/`review_count` must equal `real_avg`/`real_count`. The admin-removed row has `deleted_*` filled.

## 8. Edge cases

- Archive the product (vendor): its reviews are not shown (404). Reactivate: they return.
- Title of 101 characters or comment of 2001 characters via curl → 400.
- Two browsers submitting the first review for the same product at the same moment: only one succeeds
  (the other gets 409).

## 9. Wrap-up

```bash
git status
git add -A
git commit -m "feat(review): add verified-purchase reviews, ratings and moderation"
git checkout main
git merge --ff-only <your-phase9-branch>
git push origin main
```

(Use your real branch name; if you want a separate commit for docs, commit them first.) Then update
`docs/API.md`, `docs/PROJECT_CONTEXT.md` and `docs/ROADMAP.md` with the snippets from
`PHASE_9_REVIEWS.md`, and start Phase 10 (real payment gateway) in a new chat with "superMarket Phase 10".
Next migration: V12.
