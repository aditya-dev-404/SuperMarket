package com.aditya.supermarket.dashboard.repository;

import com.aditya.supermarket.vendor.entity.Vendor;
import com.aditya.supermarket.vendor.entity.VendorStatus;
import org.springframework.data.repository.Repository;

/**
 * Read-only counts for the admin dashboard, kept apart from VendorRepository on purpose.
 */
public interface DashboardVendorCounts extends Repository<Vendor, Long> {

    long countByStatus(VendorStatus status);
}
