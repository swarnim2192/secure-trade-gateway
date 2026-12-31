package com.swarnim.stg.order.service;

import com.swarnim.stg.order.api.CreateOrderRequest;
import com.swarnim.stg.order.domain.Order;
import com.swarnim.stg.order.domain.OrderRepository;
import com.swarnim.stg.order.domain.OrderType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates an order. If an order with the same clientOrderId already exists,
     * returns it instead of creating a duplicate (idempotent retries).
     */
    @Transactional
    public Order create(CreateOrderRequest req) {
        validatePrice(req);
        return repository.findByClientOrderId(req.clientOrderId())
                .orElseGet(() -> repository.save(Order.newOrder(
                        req.clientOrderId(), req.accountId(), req.symbol(),
                        req.side(), req.type(), req.quantity(), req.limitPrice())));
    }

    @Transactional(readOnly = true)
    public Order get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    private void validatePrice(CreateOrderRequest req) {
        if (req.type() == OrderType.LIMIT && req.limitPrice() == null) {
            throw new InvalidOrderException("LIMIT orders need a limitPrice");
        }
        if (req.type() == OrderType.MARKET && req.limitPrice() != null) {
            throw new InvalidOrderException("MARKET orders must not have a limitPrice");
        }
    }
}
