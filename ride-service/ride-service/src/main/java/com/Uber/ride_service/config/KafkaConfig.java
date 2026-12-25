package com.Uber.ride_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic rideRequestedTopic() {
        return TopicBuilder.name(System.getenv().getOrDefault("RIDE_REQUESTED_TOPIC", "ride.requested")).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic rideMatchedTopic() {
        return TopicBuilder.name(System.getenv().getOrDefault("RIDE_MATCHED_TOPIC", "ride.matched")).partitions(3).replicas(1).build();
    }
}
