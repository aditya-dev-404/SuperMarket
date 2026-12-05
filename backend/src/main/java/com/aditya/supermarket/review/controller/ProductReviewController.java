package com.aditya.supermarket.review.controller;

import com.aditya.supermarket.common.dto.PagedResponse;
import com.aditya.supermarket.common.security.CurrentUser;
import com.aditya.supermarket.review.dto.ReviewRequest;
import com.aditya.supermarket.review.dto.ReviewResponse;
import com.aditya.supermarket.review.dto.ReviewSummaryResponse;
import com.aditya.supermarket.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reviews of one product. GETs are public (SecurityConfig permits GET /api/v1/products/**);
 * POST, PUT and DELETE require a logged-in customer.
 */
@RestController
@RequestMapping("/api/v1/products/{productId}/reviews")
@RequiredArgsConstructor
public class ProductReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public PagedResponse<ReviewResponse> list(
        @PathVariable Long productId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        return reviewService.listProductReviews(productId, page, size);
    }

    @GetMapping("/summary")
    public ReviewSummaryResponse summary(@PathVariable Long productId) {
        return reviewService.summary(productId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable Long productId,
        @Valid @RequestBody ReviewRequest request) {
        return reviewService.create(CurrentUser.id(jwt), productId, request);
    }

    @PutMapping("/me")
    public ReviewResponse update(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable Long productId,
        @Valid @RequestBody ReviewRequest request) {
        return reviewService.update(CurrentUser.id(jwt), productId, request);
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long productId) {
        reviewService.deleteOwn(CurrentUser.id(jwt), productId);
    }
}
