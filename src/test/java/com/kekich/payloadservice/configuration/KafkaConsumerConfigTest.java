package com.kekich.payloadservice.configuration;

import com.kekich.payloadservice.DTO.OrderDTO;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class KafkaConsumerConfigTest {

    @Test
    @SuppressWarnings("unchecked")
    void consumerFactoryUsesLocalKafkaWithStringKeyAndJsonValue() {
        KafkaConsumer config = new KafkaConsumer();

        ConsumerFactory<String, OrderDTO> factory = config.consumerFactory();

        assertThat(factory).isInstanceOf(DefaultKafkaConsumerFactory.class);
        Map<String, Object> props =
                ((DefaultKafkaConsumerFactory<String, OrderDTO>) factory).getConfigurationProperties();
        assertThat(props.get(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG)).isEqualTo("localhost:9092");
        assertThat(props.get(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG))
                .isEqualTo(StringDeserializer.class);
        assertThat(props.get(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG))
                .isEqualTo(com.fasterxml.jackson.databind.JsonDeserializer.class);
    }
}
