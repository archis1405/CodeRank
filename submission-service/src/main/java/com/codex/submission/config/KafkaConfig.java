package com.codex.submission.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
    @Bean
    public NewTopic executionRequestsTopic() {
        return TopicBuilder.name("code-execution-requests")
                .partitions(3).replicas(1).build();
    }
    @Bean
    public NewTopic executionResultsTopic() {
        return TopicBuilder.name("code-execution-results")
                .partitions(3).replicas(1).build();
    }
}
