package com.industrial.ops.web;

import com.industrial.ops.domain.ProductionOrder;
import com.industrial.ops.repository.ProductionOrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.data.domain.Sort.by;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductionOrderRepository orderRepository;

    @Test
    void listsOrders() throws Exception {
        when(orderRepository.findAll(by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt")))
                .thenReturn(List.of(new ProductionOrder("ORD-1", "Widget", 10)));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderNumber").value("ORD-1"))
                .andExpect(jsonPath("$[0].product").value("Widget"));
    }

    @Test
    void createsOrder() throws Exception {
        when(orderRepository.findByOrderNumber(anyString())).thenReturn(Optional.empty());
        when(orderRepository.save(any(ProductionOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderNumber\":\"ORD-9\",\"product\":\"Pump\",\"quantity\":5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNumber").value("ORD-9"));
    }

    @Test
    void rejectsDuplicateOrderNumber() throws Exception {
        when(orderRepository.findByOrderNumber("ORD-1"))
                .thenReturn(Optional.of(new ProductionOrder("ORD-1", "Widget", 10)));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderNumber\":\"ORD-1\",\"product\":\"Pump\",\"quantity\":5}"))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderNumber\":\"\",\"product\":\"Pump\",\"quantity\":0}"))
                .andExpect(status().isBadRequest());
    }
}
