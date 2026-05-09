package com.codex.submission.dto;

import com.codex.submission.model.Submission.Language;
import com.codex.submission.model.Submission.Status;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class SubmissionResponse {
    private UUID id;
    private String userId;
    private Language language;
    private String sourceCode;
    private Status status;
    private LocalDateTime submittedAt;
}
