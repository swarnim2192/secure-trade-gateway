package com.swarnim.stg.order;

import com.swarnim.stg.order.api.CreateOrderRequest;
import com.swarnim.stg.order.api.OrderController;
import com.swarnim.stg.order.domain.Order;
import com.swarnim.stg.order.domain.OrderType;
import com.swarnim.stg.order.domain.Side;
import com.swarnim.stg.order.service.OrderNotFoundException;
import com.swarnim.stg.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OrderService service;

    @Test
    void createReturns201WithLocation() throws Exception {
        Order order = Order.newOrder("c-1", "acct-1", "AAPL", Side.BUY, OrderType.LIMIT, 10, new BigDecimal("190.50"));
        when(service.create(any(CreateOrderRequest.class))).thenReturn(order);

        mvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clientOrderId":"c-1","accountId":"acct-1","symbol":"AAPL",
                                 "side":"BUY","type":"LIMIT","quantity":10,"limitPrice":190.50}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/orders/" + order.getId()))
                .andExpect(jsonPath("$.symbol").value("AAPL"))
                .andExpect(jsonPath("$.status").value("NEW"));
    }

    @Test
    void createRejectsBadInputWith400() throws Exception {
        mvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clientOrderId":"","accountId":"acct-1","symbol":"aapl",
                                 "side":"BUY","type":"MARKET","quantity":0}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUnknownOrderReturns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.get(id)).thenThrow(new OrderNotFoundException(id));

        mvc.perform(get("/api/orders/" + id))
                .andExpect(status().isNotFound());
    }
}
