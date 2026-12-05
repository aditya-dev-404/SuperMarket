package com.aditya.supermarket.review.controller;

import com.aditya.supermarket.common.dto.PagedResponse;
import com.aditya.supermarket.common.security.CurrentUser;
import com.aditya.supermarket.review.dto.MyReviewResponse;
import com.aditya.supermarket.review.dto.ReviewEligibilityResponse;
import com.aditya.supermarket.review.dto.ReviewResponse;
import com.aditya.supermarket.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The logged-in customer's own review data (any logged-in user; no role restriction). */
@RestController
@RequestMapping("/api/v1/reviews/me")
@RequiredArgsConstructor
public class MyReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public PagedResponse<MyReviewResponse> list(
        @AuthenticationPrincipal Jwt jwt,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        return reviewService.listMyReviews(CurrentUser.id(jwt), page, size);
    }

    @GetMapping("/products/{productId}")
    public ReviewResponse own(@AuthenticationPrincipal Jwt jwt, @PathVariable Long productId) {
        return reviewService.findOwn(CurrentUser.id(jwt), productId);
    }

    @GetMapping("/products/{productId}/eligibility")
    public ReviewEligibilityResponse eligibility(
        @AuthenticationPrincipal Jwt jwt, @PathVariable Long productId) {
        return reviewService.eligibility(CurrentUser.id(jwt), productId);
    }
}
