package com.aditya.supermarket.review.controller;

import com.aditya.supermarket.common.dto.PagedResponse;
import com.aditya.supermarket.common.security.CurrentUser;
import com.aditya.supermarket.review.dto.AdminReviewResponse;
import com.aditya.supermarket.review.dto.RemoveReviewRequest;
import com.aditya.supermarket.review.dto.ReviewVisibility;
import com.aditya.supermarket.review.service.AdminReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Review moderation (ADMIN only, enforced by the /api/v1/admin/** rule in SecurityConfig). */
@RestController
@RequestMapping("/api/v1/admin/reviews")
@RequiredArgsConstructor
public class AdminReviewController {

    private final AdminReviewService adminReviewService;

    @GetMapping
    public PagedResponse<AdminReviewResponse> list(
        @RequestParam(required = false) Long productId,
        @RequestParam(defaultValue = "ALL") ReviewVisibility visibility,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
        return adminReviewService.list(productId, visibility, page, size);
    }

    @PatchMapping("/{reviewId}/remove")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable Long reviewId,
        @Valid @RequestBody RemoveReviewRequest request) {
        adminReviewService.remove(CurrentUser.id(jwt), reviewId, request.reason());
    }
}
