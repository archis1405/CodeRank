package com.codex.submission.dto;

import com.codex.submission.model.Submission.Language;
import lombok.*;
import java.util.UUID;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class ExecutionMessage {
    private UUID submissionId;
    private String userId;
    private Language language;
    private String sourceCode;
    private String stdin;
}
