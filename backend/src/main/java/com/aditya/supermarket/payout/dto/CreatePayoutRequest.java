package com.aditya.supermarket.payout.dto;

import jakarta.validation.constraints.NotNull;

public record CreatePayoutRequest(@NotNull Long vendorId) {
}
