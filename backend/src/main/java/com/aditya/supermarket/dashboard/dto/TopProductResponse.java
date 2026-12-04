package com.aditya.supermarket.dashboard.dto;

import java.math.BigDecimal;

/**
 * @param productId null when the product was deleted after the order; the name is the snapshot taken at checkout
 */
public record TopProductResponse(Long productId, String productName, long unitsSold, BigDecimal revenue) {
}
