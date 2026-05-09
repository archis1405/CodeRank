package com.codex.submission.service;

import com.codex.submission.dto.*;
import com.codex.submission.kafka.SubmissionProducer;
import com.codex.submission.model.Submission;
import com.codex.submission.repository.SubmissionRepository;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service @RequiredArgsConstructor @Slf4j
public class SubmissionService {
    private final SubmissionRepository submissionRepository;
    private final SubmissionProducer submissionProducer;

    @Transactional
    @RateLimiter(name = "submission-api")
    public SubmissionResponse submit(String userId, SubmissionRequest request) {
        Submission submission = Submission.builder()
                .userId(userId)
                .language(request.getLanguage())
                .sourceCode(request.getSourceCode())
                .stdin(request.getStdin())
                .status(Submission.Status.QUEUED)
                .build();
        submission = submissionRepository.save(submission);

        ExecutionMessage message = ExecutionMessage.builder()
                .submissionId(submission.getId())
                .userId(userId)
                .language(submission.getLanguage())
                .sourceCode(submission.getSourceCode())
                .stdin(submission.getStdin())
                .build();
        submissionProducer.sendExecutionRequest(message);
        log.info("Submission queued: {}", submission.getId());
        return mapToResponse(submission);
    }

    public Page<SubmissionResponse> getMySubmissions(String userId, Pageable pageable) {
        return submissionRepository.findByUserId(userId, pageable).map(this::mapToResponse);
    }

    public SubmissionResponse getById(UUID id, String userId) {
        Submission s = submissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Submission not found: " + id));
        if (!s.getUserId().equals(userId)) throw new RuntimeException("Access denied");
        return mapToResponse(s);
    }

    private SubmissionResponse mapToResponse(Submission s) {
        return SubmissionResponse.builder()
                .id(s.getId()).userId(s.getUserId()).language(s.getLanguage())
                .sourceCode(s.getSourceCode()).status(s.getStatus())
                .submittedAt(s.getSubmittedAt()).build();
    }
}
