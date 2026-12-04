package com.aditya.supermarket.payout.repository;

import com.aditya.supermarket.payout.entity.EarningStatus;
import com.aditya.supermarket.payout.entity.PayoutStatus;
import com.aditya.supermarket.payout.entity.VendorEarning;
import jakarta.persistence.LockModeType;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VendorEarningRepository extends JpaRepository<VendorEarning, Long> {

    boolean existsBySubOrderId(Long subOrderId);

    /**
     * Locks a vendor's earnings of the given status so two admins cannot pay out the same
     * earnings at the same time; the second one waits and then finds nothing left.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from VendorEarning e where e.vendor.id = :vendorId and e.status = :status order by e.id")
    List<VendorEarning> findForUpdateByVendorIdAndStatus(@Param("vendorId") Long vendorId,
                                                         @Param("status") EarningStatus status);

    @Query(value = "select e from VendorEarning e "
        + "join fetch e.subOrder so join fetch so.customerOrder left join fetch e.payout "
        + "where e.vendor.id = :vendorId",
        countQuery = "select count(e) from VendorEarning e where e.vendor.id = :vendorId")
    Page<VendorEarning> findDetailedByVendorId(@Param("vendorId") Long vendorId, Pageable pageable);

    /**
     * One row per vendor that has earnings of the given status, largest balance first.
     * Ordering is part of the query, so callers must pass an unsorted pageable.
     */
    @Query(value = "select v.id as vendorId, v.storeName as storeName, sum(e.netAmount) as availableAmount, "
        + "count(e) as earningsCount from VendorEarning e join e.vendor v "
        + "where e.status = :status group by v.id, v.storeName order by sum(e.netAmount) desc",
        countQuery = "select count(distinct e.vendor.id) from VendorEarning e where e.status = :status")
    Page<VendorBalance> findBalancesByStatus(@Param("status") EarningStatus status, Pageable pageable);

    /**
     * Lifetime totals for one vendor. An aggregate query always returns one row, but the sums
     * are null when the vendor has no earnings yet.
     */
    @Query("select sum(e.grossAmount) as totalGross, sum(e.commissionAmount) as totalCommission, "
        + "sum(e.netAmount) as totalNet, "
        + "sum(case when e.status = :available then e.netAmount else 0 end) as availableBalance, "
        + "sum(case when p.status = :created then e.netAmount else 0 end) as inPayoutAmount, "
        + "sum(case when p.status = :paid then e.netAmount else 0 end) as paidOutAmount "
        + "from VendorEarning e left join e.payout p where e.vendor.id = :vendorId")
    EarningsTotals findTotalsByVendorId(@Param("vendorId") Long vendorId,
                                        @Param("available") EarningStatus available,
                                        @Param("created") PayoutStatus created,
                                        @Param("paid") PayoutStatus paid);
}
