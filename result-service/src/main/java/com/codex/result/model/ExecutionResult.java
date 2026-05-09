package com.codex.result.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "execution_results")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ExecutionResult {
    @Id
    private UUID submissionId;
    @Column(nullable = false) private String userId;
    @Column(nullable = false) private String status;
    @Column(columnDefinition = "TEXT") private String stdout;
    @Column(columnDefinition = "TEXT") private String stderr;
    private long executionTimeMs;
    private long memoryUsedKb;
    private int exitCode;
    @CreationTimestamp private LocalDateTime createdAt;
}
