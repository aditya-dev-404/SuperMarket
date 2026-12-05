package com.aditya.supermarket.catalog.repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Batched read of the rating aggregates kept on {@code products} (avg_rating, review_count).
 * For callers that build product cards from entities instead of the storefront query.
 */
@Repository
@RequiredArgsConstructor
public class ProductRatingQueryRepository {

    public record ProductRating(BigDecimal averageRating, int reviewCount) {

        /** Used for a product that is missing from the result (no rating row to show). */
        public static ProductRating none() {
            return new ProductRating(BigDecimal.ZERO, 0);
        }
    }

    private final JdbcClient jdbc;

    /** One query for all ids; products that do not exist are simply absent from the map. */
    public Map<Long, ProductRating> findRatings(Collection<Long> productIds) {
        if (productIds.isEmpty()) {
            return Map.of();
        }
        return jdbc.sql("SELECT id, avg_rating, review_count FROM products WHERE id IN (:ids)")
            .param("ids", productIds)
            .query((rs, rowNum) -> Map.entry(
                rs.getLong("id"),
                new ProductRating(rs.getBigDecimal("avg_rating"), rs.getInt("review_count"))))
            .list()
            .stream()
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (first, second) -> first));
    }
}
