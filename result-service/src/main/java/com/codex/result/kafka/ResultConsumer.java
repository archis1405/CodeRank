package com.codex.result.kafka;

import com.codex.result.dto.ExecutionResultMessage;
import com.codex.result.service.ResultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor @Slf4j
public class ResultConsumer {
    private final ResultService resultService;

    @KafkaListener(topics = "code-execution-results", groupId = "result-group")
    public void consume(ExecutionResultMessage message, Acknowledgment ack) {
        log.info("Received result for submission: {}", message.getSubmissionId());
        try {
            resultService.saveResult(message);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to save result: {}", e.getMessage());
        }
    }
}
