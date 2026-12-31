package com.swarnim.stg.order.api;

import com.swarnim.stg.order.domain.Order;
import com.swarnim.stg.order.domain.OrderStatus;
import com.swarnim.stg.order.domain.OrderType;
import com.swarnim.stg.order.domain.Side;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String clientOrderId,
        String accountId,
        String symbol,
        Side side,
        OrderType type,
        long quantity,
        BigDecimal limitPrice,
        OrderStatus status,
        Instant createdAt
) {
    public static OrderResponse from(Order o) {
        return new OrderResponse(o.getId(), o.getClientOrderId(), o.getAccountId(), o.getSymbol(),
                o.getSide(), o.getType(), o.getQuantity(), o.getLimitPrice(), o.getStatus(), o.getCreatedAt());
    }
}
