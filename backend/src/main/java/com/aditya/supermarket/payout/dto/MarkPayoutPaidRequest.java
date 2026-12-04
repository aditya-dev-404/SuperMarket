package com.aditya.supermarket.payout.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * @param reference the admin's proof of transfer, e.g. a bank transaction id
 */
public record MarkPayoutPaidRequest(@NotBlank @Size(max = 100) String reference) {
}
