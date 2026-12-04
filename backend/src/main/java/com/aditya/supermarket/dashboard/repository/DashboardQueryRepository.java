package com.aditya.supermarket.dashboard.repository;

import com.aditya.supermarket.dashboard.dto.RecentSubOrderResponse;
import com.aditya.supermarket.dashboard.dto.TopProductResponse;
import com.aditya.supermarket.order.entity.PaymentMethod;
import com.aditya.supermarket.order.entity.PaymentStatus;
import com.aditya.supermarket.order.entity.SubOrderStatus;
import com.aditya.supermarket.payout.entity.EarningStatus;
import com.aditya.supermarket.payout.entity.PayoutStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Read-only aggregate queries for the dashboards. Plain SQL is used because these are
 * reporting queries over several tables, not entity loading.
 *
 * <p>"Visible" sub-orders follow the same rule as the vendor order list: Cash on Delivery
 * orders always count, online orders only once paid (or paid and then cancelled), so abandoned
 * and failed online payments never show up in any figure.
 */
@Repository
@RequiredArgsConstructor
public class DashboardQueryRepository {

    private static final String VISIBLE_ORDER =
        "(o.payment_method = :cod or o.payment_status in (:paid, :refundPending))";

    private final JdbcClient jdbc;

    /** Sub-orders per status; pass null for the whole platform. Statuses with no rows are absent. */
    public Map<String, Long> countSubOrdersByStatus(Long vendorId) {
        String sql = "select so.status as status, count(*) as total "
            + "from sub_orders so join orders o on o.id = so.order_id "
            + "where " + VISIBLE_ORDER
            + (vendorId == null ? "" : " and so.vendor_id = :vendorId")
            + " group by so.status";
        JdbcClient.StatementSpec statement = withVisibilityParams(jdbc.sql(sql));
        if (vendorId != null) {
            statement = statement.param("vendorId", vendorId);
        }
        Map<String, Long> counts = new HashMap<>();
        statement.query(rs -> {
            counts.put(rs.getString("status"), rs.getLong("total"));
        });
        return counts;
    }

    public BigDecimal deliveredSalesOfVendor(Long vendorId) {
        return jdbc.sql("select coalesce(sum(subtotal), 0) from sub_orders "
                + "where vendor_id = :vendorId and status = :delivered")
            .param("vendorId", vendorId)
            .param("delivered", SubOrderStatus.DELIVERED.name())
            .query(BigDecimal.class)
            .single();
    }

    public BigDecimal deliveredSalesOfPlatform() {
        return jdbc.sql("select coalesce(sum(subtotal), 0) from sub_orders where status = :delivered")
            .param("delivered", SubOrderStatus.DELIVERED.name())
            .query(BigDecimal.class)
            .single();
    }

    public List<RecentSubOrderResponse> recentSubOrders(Long vendorId, int limit) {
        String sql = "select so.id as sub_order_id, o.order_number as order_number, "
            + "so.created_at as ordered_at, so.status as status, so.subtotal as subtotal "
            + "from sub_orders so join orders o on o.id = so.order_id "
            + "where so.vendor_id = :vendorId and " + VISIBLE_ORDER
            + " order by so.created_at desc, so.id desc limit :limit";
        return withVisibilityParams(jdbc.sql(sql))
            .param("vendorId", vendorId)
            .param("limit", limit)
            .query((rs, rowNum) -> new RecentSubOrderResponse(
                rs.getLong("sub_order_id"),
                rs.getString("order_number"),
                rs.getObject("ordered_at", LocalDateTime.class).toInstant(ZoneOffset.UTC),
                SubOrderStatus.valueOf(rs.getString("status")),
                rs.getBigDecimal("subtotal")))
            .list();
    }

    /** Best sellers by units, counting only delivered sub-orders so cancelled orders never inflate them. */
    public List<TopProductResponse> topProducts(Long vendorId, int limit) {
        String sql = "select oi.product_id as product_id, oi.product_name as product_name, "
            + "sum(oi.quantity) as units_sold, sum(oi.line_total) as revenue "
            + "from order_items oi join sub_orders so on so.id = oi.sub_order_id "
            + "where so.vendor_id = :vendorId and so.status = :delivered "
            + "group by oi.product_id, oi.product_name "
            + "order by units_sold desc, revenue desc limit :limit";
        return jdbc.sql(sql)
            .param("vendorId", vendorId)
            .param("delivered", SubOrderStatus.DELIVERED.name())
            .param("limit", limit)
            .query((rs, rowNum) -> new TopProductResponse(
                rs.getObject("product_id", Long.class),
                rs.getString("product_name"),
                rs.getLong("units_sold"),
                rs.getBigDecimal("revenue")))
            .list();
    }

    public BigDecimal totalCommission() {
        return jdbc.sql("select coalesce(sum(commission_amount), 0) from vendor_earnings")
            .query(BigDecimal.class)
            .single();
    }

    public BigDecimal availableToPayOut() {
        return jdbc.sql("select coalesce(sum(net_amount), 0) from vendor_earnings where status = :available")
            .param("available", EarningStatus.AVAILABLE.name())
            .query(BigDecimal.class)
            .single();
    }

    /** Payout amount and count per status; a status with no payouts is absent. */
    public Map<PayoutStatus, PayoutTotal> payoutTotalsByStatus() {
        Map<PayoutStatus, PayoutTotal> totals = new HashMap<>();
        jdbc.sql("select status, coalesce(sum(amount), 0) as total_amount, count(*) as total_count "
                + "from payouts group by status")
            .query(rs -> {
                totals.put(PayoutStatus.valueOf(rs.getString("status")),
                    new PayoutTotal(rs.getBigDecimal("total_amount"), rs.getLong("total_count")));
            });
        return totals;
    }

    private JdbcClient.StatementSpec withVisibilityParams(JdbcClient.StatementSpec statement) {
        return statement
            .param("cod", PaymentMethod.COD.name())
            .param("paid", PaymentStatus.PAID.name())
            .param("refundPending", PaymentStatus.REFUND_PENDING.name());
    }

    public record PayoutTotal(BigDecimal amount, long count) {
    }
}
