package com.aditya.supermarket.dashboard.service;

import com.aditya.supermarket.order.entity.SubOrderStatus;
import java.util.EnumMap;
import java.util.Map;

/**
 * Turns the sparse "status to count" rows from the database into a map that always contains
 * every status the dashboards show, so the frontend never has to guess for a missing key.
 */
final class StatusCounts {

    private StatusCounts() {
    }

    static Map<SubOrderStatus, Long> zeroFilled(Map<String, Long> counts) {
        Map<SubOrderStatus, Long> result = new EnumMap<>(SubOrderStatus.class);
        for (SubOrderStatus status : SubOrderStatus.values()) {
            // PENDING_PAYMENT sub-orders are never visible: no one has paid yet
            if (status != SubOrderStatus.PENDING_PAYMENT) {
                result.put(status, counts.getOrDefault(status.name(), 0L));
            }
        }
        return result;
    }
}
