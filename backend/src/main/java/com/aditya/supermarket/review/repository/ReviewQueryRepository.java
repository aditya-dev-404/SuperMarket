package com.aditya.supermarket.review.repository;

import com.aditya.supermarket.review.dto.MyReviewResponse;
import com.aditya.supermarket.review.dto.ReviewResponse;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Read-side SQL for reviews: joins author and product names without loading entities. */
@Repository
@RequiredArgsConstructor
public class ReviewQueryRepository {

    private static final String VISIBLE_REVIEW_SELECT =
        """
        SELECT r.id, r.product_id, r.rating, r.title, r.body, r.edited_at,
               r.created_at, r.updated_at, u.first_name, u.last_name
        FROM reviews r
        JOIN users u ON u.id = r.user_id
        """;

    private final JdbcClient jdbcClient;

    public Optional<String> findProductStatus(Long productId) {
        return jdbcClient
            .sql("SELECT status FROM products WHERE id = :productId")
            .param("productId", productId)
            .query(String.class)
            .optional();
    }

    /** Verified purchase: the customer has a DELIVERED sub-order containing this product. */
    public boolean hasDeliveredPurchase(Long userId, Long productId) {
        Long matches =
            jdbcClient
                .sql(
                    """
                    SELECT COUNT(*)
                    FROM sub_orders so
                    JOIN orders o ON o.id = so.order_id
                    JOIN order_items oi ON oi.sub_order_id = so.id
                    WHERE o.user_id = :userId
                      AND so.status = 'DELIVERED'
                      AND oi.product_id = :productId
                    """)
                .param("userId", userId)
                .param("productId", productId)
                .query(Long.class)
                .single();
        return matches > 0;
    }

    public List<ReviewResponse> findVisibleByProduct(Long productId, int limit, long offset) {
        return jdbcClient
            .sql(
                VISIBLE_REVIEW_SELECT
                    + """
                WHERE r.product_id = :productId AND r.deleted_at IS NULL
                ORDER BY r.created_at DESC, r.id DESC
                LIMIT :limit OFFSET :offset
                """)
            .param("productId", productId)
            .param("limit", limit)
            .param("offset", offset)
            .query((rs, rowNum) -> mapReview(rs))
            .list();
    }

    public long countVisibleByProduct(Long productId) {
        return jdbcClient
            .sql("SELECT COUNT(*) FROM reviews WHERE product_id = :productId AND deleted_at IS NULL")
            .param("productId", productId)
            .query(Long.class)
            .single();
    }

    public Optional<ReviewResponse> findVisibleById(Long reviewId) {
        return jdbcClient
            .sql(VISIBLE_REVIEW_SELECT + " WHERE r.id = :reviewId AND r.deleted_at IS NULL")
            .param("reviewId", reviewId)
            .query((rs, rowNum) -> mapReview(rs))
            .optional();
    }

    /** Number of visible reviews per star value; every value from 1 to 5 is present. */
    public Map<Integer, Long> countByRating(Long productId) {
        Map<Integer, Long> counts = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) {
            counts.put(star, 0L);
        }
        jdbcClient
            .sql(
                """
                SELECT rating, COUNT(*) AS total
                FROM reviews
                WHERE product_id = :productId AND deleted_at IS NULL
                GROUP BY rating
                """)
            .param("productId", productId)
            .query((rs, rowNum) -> Map.entry(rs.getInt("rating"), rs.getLong("total")))
            .list()
            .forEach(entry -> counts.put(entry.getKey(), entry.getValue()));
        return counts;
    }

    public List<MyReviewResponse> findVisibleByUser(Long userId, int limit, long offset) {
        return jdbcClient
            .sql(
                """
                SELECT r.id, r.product_id, p.name AS product_name, p.slug AS product_slug,
                       r.rating, r.title, r.body, r.edited_at, r.created_at, r.updated_at
                FROM reviews r
                JOIN products p ON p.id = r.product_id
                WHERE r.user_id = :userId AND r.deleted_at IS NULL
                ORDER BY r.created_at DESC, r.id DESC
                LIMIT :limit OFFSET :offset
                """)
            .param("userId", userId)
            .param("limit", limit)
            .param("offset", offset)
            .query(
                (rs, rowNum) ->
                    new MyReviewResponse(
                        rs.getLong("id"),
                        rs.getLong("product_id"),
                        rs.getString("product_name"),
                        rs.getString("product_slug"),
                        rs.getInt("rating"),
                        rs.getString("title"),
                        rs.getString("body"),
                        rs.getObject("edited_at") != null,
                        toInstant(rs, "created_at"),
                        toInstant(rs, "updated_at")))
            .list();
    }

    public long countVisibleByUser(Long userId) {
        return jdbcClient
            .sql("SELECT COUNT(*) FROM reviews WHERE user_id = :userId AND deleted_at IS NULL")
            .param("userId", userId)
            .query(Long.class)
            .single();
    }

    private static ReviewResponse mapReview(ResultSet rs) throws SQLException {
        return new ReviewResponse(
            rs.getLong("id"),
            rs.getLong("product_id"),
            rs.getInt("rating"),
            rs.getString("title"),
            rs.getString("body"),
            displayName(rs.getString("first_name"), rs.getString("last_name")),
            true,
            rs.getObject("edited_at") != null,
            toInstant(rs, "created_at"),
            toInstant(rs, "updated_at"));
    }

    /** "Aditya K." — first name plus last initial, so reviews do not expose full names. */
    static String displayName(String firstName, String lastName) {
        String first = firstName == null ? "" : firstName.trim();
        String last = lastName == null ? "" : lastName.trim();
        if (last.isEmpty()) {
            return first.isEmpty() ? "Customer" : first;
        }
        return first.isEmpty() ? last.charAt(0) + "." : first + " " + last.charAt(0) + ".";
    }

    /** Timestamps are stored as UTC (Hibernate time zone is UTC). */
    static Instant toInstant(ResultSet rs, String column) throws SQLException {
        LocalDateTime value = rs.getObject(column, LocalDateTime.class);
        return value == null ? null : value.toInstant(ZoneOffset.UTC);
    }
}
