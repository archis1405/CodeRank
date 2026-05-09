package com.codex.execution.kafka;

import com.codex.execution.dto.*;
import com.codex.execution.service.DockerExecutionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor @Slf4j
public class ExecutionConsumer {
    private final DockerExecutionService executionService;
    private final KafkaTemplate<String, ExecutionResult> kafkaTemplate;

    @KafkaListener(topics = "code-execution-requests", groupId = "execution-group",
                   containerFactory = "kafkaListenerContainerFactory")
    public void consume(ExecutionMessage message, Acknowledgment ack) {
        log.info("Received execution request: {}", message.getSubmissionId());
        try {
            ExecutionResult result = executionService.execute(message);
            kafkaTemplate.send("code-execution-results", result.getSubmissionId().toString(), result);
            log.info("Execution complete for {}: status={}, time={}ms",
                    result.getSubmissionId(), result.getStatus(), result.getExecutionTimeMs());
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process execution: {}", e.getMessage(), e);
            // Don't ack — will be retried by Kafka
        }
    }
}
