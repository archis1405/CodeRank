package com.codex.submission.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "submissions")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Submission {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false) private String userId;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Language language;
    @Column(nullable = false, columnDefinition = "TEXT") private String sourceCode;
    @Column(columnDefinition = "TEXT") private String stdin;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status;
    @CreationTimestamp private LocalDateTime submittedAt;
    @UpdateTimestamp private LocalDateTime updatedAt;
    public enum Language { JAVA, PYTHON, CPP }
    public enum Status { PENDING, QUEUED, RUNNING, COMPLETED, FAILED, TIMEOUT }
}
