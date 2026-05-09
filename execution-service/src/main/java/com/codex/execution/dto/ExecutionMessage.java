package com.codex.execution.dto;

import lombok.*;
import java.util.UUID;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class ExecutionMessage {
    private UUID submissionId;
    private String userId;
    private String language;
    private String sourceCode;
    private String stdin;
}
