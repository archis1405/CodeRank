package com.codex.result.service;

import com.codex.result.dto.*;
import com.codex.result.model.ExecutionResult;
import com.codex.result.repository.ExecutionResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service @RequiredArgsConstructor @Slf4j
public class ResultService {
    private final ExecutionResultRepository resultRepository;

    @Transactional
    public void saveResult(ExecutionResultMessage message) {
        ExecutionResult result = ExecutionResult.builder()
                .submissionId(message.getSubmissionId())
                .userId(message.getUserId())
                .status(message.getStatus())
                .stdout(message.getStdout())
                .stderr(message.getStderr())
                .executionTimeMs(message.getExecutionTimeMs())
                .memoryUsedKb(message.getMemoryUsedKb())
                .exitCode(message.getExitCode())
                .build();
        resultRepository.save(result);
        log.info("Result saved for submission: {}", message.getSubmissionId());
    }

    @Cacheable(value = "results", key = "#submissionId")
    public ExecutionResultDto getResult(UUID submissionId) {
        return resultRepository.findById(submissionId)
                .map(this::toDto)
                .orElseThrow(() -> new RuntimeException("Result not found: " + submissionId));
    }

    private ExecutionResultDto toDto(ExecutionResult r) {
        return ExecutionResultDto.builder()
                .submissionId(r.getSubmissionId()).userId(r.getUserId()).status(r.getStatus())
                .stdout(r.getStdout()).stderr(r.getStderr())
                .executionTimeMs(r.getExecutionTimeMs()).memoryUsedKb(r.getMemoryUsedKb())
                .exitCode(r.getExitCode()).createdAt(r.getCreatedAt()).build();
    }
}
