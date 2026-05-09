package com.codex.result.dto;

import lombok.*;
import java.util.UUID;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class ExecutionResultMessage {
    private UUID submissionId;
    private String userId;
    private String status;
    private String stdout;
    private String stderr;
    private long executionTimeMs;
    private long memoryUsedKb;
    private int exitCode;
}
