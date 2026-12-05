package com.aditya.supermarket.review.dto;

import java.math.BigDecimal;
import java.util.Map;

/** Rating overview of a product; the breakdown holds a count for every star value 5 down to 1. */
public record ReviewSummaryResponse(
    BigDecimal averageRating, long reviewCount, Map<Integer, Long> breakdown) {}
