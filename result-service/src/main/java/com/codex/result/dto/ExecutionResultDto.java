package com.codex.result.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class ExecutionResultDto {
    private UUID submissionId;
    private String userId;
    private String status;
    private String stdout;
    private String stderr;
    private long executionTimeMs;
    private long memoryUsedKb;
    private int exitCode;
    private LocalDateTime createdAt;
}
