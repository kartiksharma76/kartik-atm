package com.kartik.atm.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositWithdrawRequest {

    @NotNull(message = "Account is required")
    private Long accountId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1.00", message = "Minimum amount is ₹1")
    private BigDecimal amount;

    private String description;

    /** Channel used: NET_BANKING, ATM, BRANCH, MOBILE, UPI */
    private String channel = "NET_BANKING";
}
