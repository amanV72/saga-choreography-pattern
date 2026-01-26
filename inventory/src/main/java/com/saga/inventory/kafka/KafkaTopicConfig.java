package com.saga.inventory.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;


@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic topicForSuccess() {
        return TopicBuilder
                .name("Inventory-success")
                .partitions(3)
                .build();
    }

    @Bean
    public NewTopic topicForFailure() {
        return TopicBuilder.name("Inventory-failed").partitions(3).build();
    }

    @Bean
    public NewTopic topicForRevert() {
        return TopicBuilder.name("Inventory-reverted").partitions(3).build();
    }

    @Bean
    public NewTopic topicForFinalize() {
        return TopicBuilder.name("Inventory-finalized").partitions(3).build();
    }
}
