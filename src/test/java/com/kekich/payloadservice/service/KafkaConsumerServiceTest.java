package com.kekich.payloadservice.service;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KafkaConsumerServiceTest {

    private final KafkaConsumerService service = new KafkaConsumerService();

    private final Logger logger = (Logger) LoggerFactory.getLogger(KafkaConsumerService.class);
    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();

    @BeforeEach
    void attachAppender() {
        appender.start();
        logger.addAppender(appender);
    }

    @AfterEach
    void detachAppender() {
        logger.detachAppender(appender);
    }

    private String loggedMessages() {
        return appender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .reduce("", (a, b) -> a + "\n" + b);
    }

    @Test
    void consumeOrderEventParsesValidJsonPayload() {
        service.consumeOrderEvent("{\"orderId\":42,\"productIds\":[10,20],\"amount\":99.5}");

        String logs = loggedMessages();
        assertThat(logs).contains("Received order event: {");
        assertThat(logs).contains("OrderDTO(orderId=42, productIds=[10, 20], amount=99.5)");
    }

    @Test
    void consumeOrderEventFillsDefaultsForMissingFields() {
        service.consumeOrderEvent("{}");

        assertThat(loggedMessages())
                .contains("OrderDTO(orderId=0, productIds=null, amount=0.0)");
    }

    @Test
    void consumeOrderEventRejectsMalformedJson() {
        assertThatThrownBy(() -> service.consumeOrderEvent("not a json"))
                .isInstanceOf(RuntimeException.class)
                .hasCauseInstanceOf(com.fasterxml.jackson.core.JsonProcessingException.class);
    }

    @Test
    void consumeOrderEventRejectsUnknownFields() {
        assertThatThrownBy(() -> service.consumeOrderEvent("{\"unknown\":1}"))
                .isInstanceOf(RuntimeException.class);
    }
}
