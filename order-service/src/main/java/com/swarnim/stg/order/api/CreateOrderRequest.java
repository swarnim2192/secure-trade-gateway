package com.swarnim.stg.order.api;

import com.swarnim.stg.order.domain.OrderType;
import com.swarnim.stg.order.domain.Side;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Body of POST /api/orders. clientOrderId makes the request safe to retry. */
public record CreateOrderRequest(
        @NotBlank @Size(max = 64) String clientOrderId,
        @NotBlank @Size(max = 64) String accountId,
        @NotBlank @Pattern(regexp = "^[A-Z]{1,10}$", message = "must be 1-10 capital letters") String symbol,
        @NotNull Side side,
        @NotNull OrderType type,
        @Positive long quantity,
        @DecimalMin(value = "0.0001") BigDecimal limitPrice
) {
}
