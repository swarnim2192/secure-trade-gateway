package com.swarnim.stg.order;

import com.swarnim.stg.order.api.CreateOrderRequest;
import com.swarnim.stg.order.domain.Order;
import com.swarnim.stg.order.domain.OrderRepository;
import com.swarnim.stg.order.domain.OrderStatus;
import com.swarnim.stg.order.domain.OrderType;
import com.swarnim.stg.order.domain.Side;
import com.swarnim.stg.order.service.InvalidOrderException;
import com.swarnim.stg.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Runs against an in-memory database with the real Flyway schema. */
@DataJpaTest
@Import(OrderService.class)
class OrderServiceTest {

    @Autowired
    private OrderService service;

    @Autowired
    private OrderRepository repository;

    private CreateOrderRequest limitBuy(String clientOrderId) {
        return new CreateOrderRequest(clientOrderId, "acct-1", "AAPL", Side.BUY, OrderType.LIMIT, 10, new BigDecimal("190.50"));
    }

    @Test
    void createSavesNewOrder() {
        Order saved = service.create(limitBuy("c-1"));

        Order found = service.get(saved.getId());
        assertThat(found.getStatus()).isEqualTo(OrderStatus.NEW);
        assertThat(found.getSymbol()).isEqualTo("AAPL");
    }

    @Test
    void sameClientOrderIdReturnsExistingOrder() {
        Order first = service.create(limitBuy("c-2"));
        Order retry = service.create(limitBuy("c-2"));

        assertThat(retry.getId()).isEqualTo(first.getId());
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void limitOrderWithoutPriceIsRejected() {
        CreateOrderRequest bad = new CreateOrderRequest("c-3", "acct-1", "AAPL", Side.BUY, OrderType.LIMIT, 10, null);

        assertThatThrownBy(() -> service.create(bad)).isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void marketOrderWithPriceIsRejected() {
        CreateOrderRequest bad = new CreateOrderRequest("c-4", "acct-1", "AAPL", Side.SELL, OrderType.MARKET, 5, new BigDecimal("10"));

        assertThatThrownBy(() -> service.create(bad)).isInstanceOf(InvalidOrderException.class);
    }
}
