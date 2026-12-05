package com.aditya.supermarket.review.repository;

import com.aditya.supermarket.review.entity.Review;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByUserIdAndProductId(Long userId, Long productId);

    /**
     * Locks the product row and returns its status. Every review write takes this lock first, so
     * concurrent writes for one product are serialized: no duplicate review, no stale aggregate.
     */
    @Query(
        value = "SELECT p.status FROM products p WHERE p.id = :productId FOR UPDATE",
        nativeQuery = true)
    Optional<String> lockProductStatus(@Param("productId") Long productId);

    /** Rebuilds avg_rating and review_count from the visible reviews, so they can never drift. */
    @Modifying(flushAutomatically = true)
    @Query(
        value =
            """
            UPDATE products p
            SET p.avg_rating = COALESCE(
                    (SELECT ROUND(AVG(r.rating), 2) FROM reviews r
                     WHERE r.product_id = p.id AND r.deleted_at IS NULL), 0),
                p.review_count =
                    (SELECT COUNT(*) FROM reviews r
                     WHERE r.product_id = p.id AND r.deleted_at IS NULL)
            WHERE p.id = :productId
            """,
        nativeQuery = true)
    void recalculateProductRating(@Param("productId") Long productId);
}
