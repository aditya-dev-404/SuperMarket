package com.aditya.supermarket.dashboard.repository;

import com.aditya.supermarket.user.entity.Role;
import com.aditya.supermarket.user.entity.User;
import org.springframework.data.repository.Repository;

/**
 * Read-only counts for the admin dashboard, kept apart from UserRepository on purpose.
 */
public interface DashboardUserCounts extends Repository<User, Long> {

    long countByRole(Role role);
}
