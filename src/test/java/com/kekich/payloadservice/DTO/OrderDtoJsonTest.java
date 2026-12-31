package com.kekich.payloadservice.DTO;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kekich.payloadservice.model.OrderEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderDtoJsonTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void orderDtoDeserializesFromKafkaPayload() throws Exception {
        String json = "{\"orderId\":42,\"productIds\":[10,20],\"amount\":99.5}";

        OrderDTO dto = mapper.readValue(json, OrderDTO.class);

        assertThat(dto.getOrderId()).isEqualTo(42);
        assertThat(dto.getProductIds()).containsExactly(10L, 20L);
        assertThat(dto.getAmount()).isEqualTo(99.5);
    }

    @Test
    void orderDtoRoundTripsThroughJson() throws Exception {
        OrderDTO dto = new OrderDTO();
        dto.setOrderId(1);
        dto.setProductIds(List.of(5L));
        dto.setAmount(10.25);

        String json = mapper.writeValueAsString(dto);

        assertThat(json).contains("\"orderId\":1");
        assertThat(json).contains("\"productIds\":[5]");
        assertThat(json).contains("\"amount\":10.25");
        assertThat(mapper.readValue(json, OrderDTO.class)).isEqualTo(dto);
    }

    @Test
    void orderEventRoundTripsThroughJson() throws Exception {
        OrderEvent event = new OrderEvent();
        event.setName("order-created");
        event.setOrderId("42");

        String json = mapper.writeValueAsString(event);

        assertThat(json).contains("\"name\":\"order-created\"");
        assertThat(json).contains("\"orderId\":\"42\"");
        OrderEvent restored = mapper.readValue(json, OrderEvent.class);
        assertThat(restored.getName()).isEqualTo("order-created");
        assertThat(restored.getOrderId()).isEqualTo("42");
    }
}
