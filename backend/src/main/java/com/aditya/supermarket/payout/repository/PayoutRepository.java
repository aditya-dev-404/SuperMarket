package com.aditya.supermarket.payout.repository;

import com.aditya.supermarket.payout.entity.Payout;
import com.aditya.supermarket.payout.entity.PayoutStatus;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PayoutRepository extends JpaRepository<Payout, Long> {

    /** Locked load so two admins cannot mark the same payout as paid at the same time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payout p where p.id = :id")
    Optional<Payout> findForUpdateById(@Param("id") Long id);

    @Query(value = "select p from Payout p join fetch p.vendor",
        countQuery = "select count(p) from Payout p")
    Page<Payout> findAllWithVendor(Pageable pageable);

    @Query(value = "select p from Payout p join fetch p.vendor where p.status = :status",
        countQuery = "select count(p) from Payout p where p.status = :status")
    Page<Payout> findByStatusWithVendor(@Param("status") PayoutStatus status, Pageable pageable);

    @Query(value = "select p from Payout p join fetch p.vendor where p.vendor.id = :vendorId",
        countQuery = "select count(p) from Payout p where p.vendor.id = :vendorId")
    Page<Payout> findByVendorIdWithVendor(@Param("vendorId") Long vendorId, Pageable pageable);
}
