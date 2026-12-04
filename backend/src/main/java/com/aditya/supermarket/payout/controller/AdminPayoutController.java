package com.aditya.supermarket.payout.controller;

import com.aditya.supermarket.common.dto.PagedResponse;
import com.aditya.supermarket.common.security.CurrentUser;
import com.aditya.supermarket.payout.dto.CreatePayoutRequest;
import com.aditya.supermarket.payout.dto.MarkPayoutPaidRequest;
import com.aditya.supermarket.payout.dto.PayoutResponse;
import com.aditya.supermarket.payout.dto.VendorBalanceResponse;
import com.aditya.supermarket.payout.entity.PayoutStatus;
import com.aditya.supermarket.payout.service.PayoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin payouts. Access is limited to ADMIN by the /api/v1/admin/** rule in SecurityConfig.
 */
@RestController
@RequestMapping("/api/v1/admin/payouts")
@RequiredArgsConstructor
public class AdminPayoutController {

    private final PayoutService payoutService;

    @GetMapping("/balances")
    public PagedResponse<VendorBalanceResponse> balances(@RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "20") int size) {
        return payoutService.listBalances(page, size);
    }

    @GetMapping
    public PagedResponse<PayoutResponse> list(@RequestParam(required = false) PayoutStatus status,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        return payoutService.listPayouts(status, page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PayoutResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreatePayoutRequest request) {
        return payoutService.createPayout(request.vendorId(), CurrentUser.id(jwt));
    }

    @PatchMapping("/{id}/paid")
    public PayoutResponse markPaid(@PathVariable Long id, @Valid @RequestBody MarkPayoutPaidRequest request) {
        return payoutService.markPaid(id, request.reference());
    }
}
