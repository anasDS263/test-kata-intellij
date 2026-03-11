package com.delivery.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

@Configuration
@EnableKafka
public class KafkaConfig {
    // Kafka configuration is handled by Spring Boot auto-configuration
    // Topics will be created automatically or can be created via application.yml
}

