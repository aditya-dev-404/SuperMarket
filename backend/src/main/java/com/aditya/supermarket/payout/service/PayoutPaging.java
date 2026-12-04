package com.aditya.supermarket.payout.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Keeps page requests within sane bounds so a client cannot ask for thousands of rows at once.
 */
final class PayoutPaging {

    static final int MAX_PAGE_SIZE = 50;

    private PayoutPaging() {
    }

    static Pageable of(int page, int size, Sort sort) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE), sort);
    }
}
