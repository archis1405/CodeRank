package com.codex.submission.kafka;

import com.codex.submission.dto.ExecutionMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component @RequiredArgsConstructor @Slf4j
public class SubmissionProducer {
    private static final String TOPIC = "code-execution-requests";
    private final KafkaTemplate<String, ExecutionMessage> kafkaTemplate;

    public void sendExecutionRequest(ExecutionMessage message) {
        CompletableFuture<SendResult<String, ExecutionMessage>> future =
                kafkaTemplate.send(TOPIC, message.getSubmissionId().toString(), message);
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Sent execution request for submission: {}", message.getSubmissionId());
            } else {
                log.error("Failed to send execution request: {}", ex.getMessage());
            }
        });
    }
}
