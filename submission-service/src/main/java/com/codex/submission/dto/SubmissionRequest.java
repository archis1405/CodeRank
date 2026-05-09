package com.codex.submission.dto;

import com.codex.submission.model.Submission.Language;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class SubmissionRequest {
    @NotNull private Language language;
    @NotBlank @Size(max=50000) private String sourceCode;
    private String stdin;
}
