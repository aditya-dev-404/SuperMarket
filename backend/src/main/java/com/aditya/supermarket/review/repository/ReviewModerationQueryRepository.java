package com.aditya.supermarket.review.repository;

import com.aditya.supermarket.review.dto.AdminReviewResponse;
import com.aditya.supermarket.review.dto.ReviewVisibility;
import com.aditya.supermarket.review.dto.VendorReviewResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Read-side SQL for the admin moderation list and the vendor's read-only review list. */
@Repository
@RequiredArgsConstructor
public class ReviewModerationQueryRepository {

    private static final String ADMIN_SELECT =
        """
        SELECT r.id, r.product_id, p.name AS product_name, u.first_name, u.last_name, u.email,
               r.rating, r.title, r.body, r.edited_at, r.created_at, r.deleted_at, r.deletion_reason
        FROM reviews r
        JOIN products p ON p.id = r.product_id
        JOIN users u ON u.id = r.user_id
        """;

    private static final String VENDOR_SELECT =
        """
        SELECT r.id, r.product_id, p.name AS product_name, u.first_name, u.last_name,
               r.rating, r.title, r.body, r.edited_at, r.created_at
        FROM reviews r
        JOIN products p ON p.id = r.product_id
        JOIN users u ON u.id = r.user_id
        """;

    private static final String ORDER_AND_PAGE =
        " ORDER BY r.created_at DESC, r.id DESC LIMIT :limit OFFSET :offset";

    private final JdbcClient jdbcClient;

    public List<AdminReviewResponse> findForAdmin(
        Long productId, ReviewVisibility visibility, int limit, long offset) {
        var statement =
            jdbcClient
                .sql(ADMIN_SELECT + adminWhere(productId, visibility) + ORDER_AND_PAGE)
                .param("limit", limit)
                .param("offset", offset);
        if (productId != null) {
            statement = statement.param("productId", productId);
        }
        return statement
            .query(
                (rs, rowNum) ->
                    new AdminReviewResponse(
                        rs.getLong("id"),
                        rs.getLong("product_id"),
                        rs.getString("product_name"),
                        ReviewQueryRepository.displayName(
                            rs.getString("first_name"), rs.getString("last_name")),
                        rs.getString("email"),
                        rs.getInt("rating"),
                        rs.getString("title"),
                        rs.getString("body"),
                        rs.getObject("edited_at") != null,
                        ReviewQueryRepository.toInstant(rs, "created_at"),
                        rs.getObject("deleted_at") != null,
                        ReviewQueryRepository.toInstant(rs, "deleted_at"),
                        rs.getString("deletion_reason")))
            .list();
    }

    public long countForAdmin(Long productId, ReviewVisibility visibility) {
        var statement =
            jdbcClient.sql("SELECT COUNT(*) FROM reviews r" + adminWhere(productId, visibility));
        if (productId != null) {
            statement = statement.param("productId", productId);
        }
        return statement.query(Long.class).single();
    }

    public List<VendorReviewResponse> findForVendor(
        Long vendorId, Long productId, int limit, long offset) {
        var statement =
            jdbcClient
                .sql(VENDOR_SELECT + vendorWhere(productId) + ORDER_AND_PAGE)
                .param("vendorId", vendorId)
                .param("limit", limit)
                .param("offset", offset);
        if (productId != null) {
            statement = statement.param("productId", productId);
        }
        return statement
            .query(
                (rs, rowNum) ->
                    new VendorReviewResponse(
                        rs.getLong("id"),
                        rs.getLong("product_id"),
                        rs.getString("product_name"),
                        ReviewQueryRepository.displayName(
                            rs.getString("first_name"), rs.getString("last_name")),
                        rs.getInt("rating"),
                        rs.getString("title"),
                        rs.getString("body"),
                        rs.getObject("edited_at") != null,
                        ReviewQueryRepository.toInstant(rs, "created_at")))
            .list();
    }

    public long countForVendor(Long vendorId, Long productId) {
        var statement =
            jdbcClient
                .sql(
                    "SELECT COUNT(*) FROM reviews r JOIN products p ON p.id = r.product_id"
                        + vendorWhere(productId))
                .param("vendorId", vendorId);
        if (productId != null) {
            statement = statement.param("productId", productId);
        }
        return statement.query(Long.class).single();
    }

    /** Only fixed SQL fragments are appended here; every value is bound as a parameter. */
    private static String adminWhere(Long productId, ReviewVisibility visibility) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        if (productId != null) {
            where.append(" AND r.product_id = :productId");
        }
        if (visibility == ReviewVisibility.VISIBLE) {
            where.append(" AND r.deleted_at IS NULL");
        } else if (visibility == ReviewVisibility.REMOVED) {
            where.append(" AND r.deleted_at IS NOT NULL");
        }
        return where.toString();
    }

    private static String vendorWhere(Long productId) {
        String where = " WHERE p.vendor_id = :vendorId AND r.deleted_at IS NULL";
        return productId == null ? where : where + " AND r.product_id = :productId";
    }
}
