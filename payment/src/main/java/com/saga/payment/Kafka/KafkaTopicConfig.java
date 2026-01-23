package com.saga.payment.Kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic topicForSuccess(){
        return TopicBuilder
                .name("payment-success")
                .partitions(3)
                .build();
    }

    @Bean
    public NewTopic topicForFailure(){
        return TopicBuilder
                .name("payment-failed")
                .partitions(3)
                .build();
    }
}
