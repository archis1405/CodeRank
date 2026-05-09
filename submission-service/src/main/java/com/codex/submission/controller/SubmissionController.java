package com.codex.submission.controller;

import com.codex.submission.dto.*;
import com.codex.submission.service.SubmissionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/submissions")
@RequiredArgsConstructor
public class SubmissionController {
    private final SubmissionService submissionService;

    @PostMapping
    public ResponseEntity<SubmissionResponse> submit(
            @Valid @RequestBody SubmissionRequest request,
            HttpServletRequest httpRequest) {
        String userId = httpRequest.getHeader("X-User-Id");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(submissionService.submit(userId, request));
    }

    @GetMapping
    public ResponseEntity<Page<SubmissionResponse>> getMySubmissions(
            HttpServletRequest httpRequest,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String userId = httpRequest.getHeader("X-User-Id");
        Pageable pageable = PageRequest.of(page, size, Sort.by("submittedAt").descending());
        return ResponseEntity.ok(submissionService.getMySubmissions(userId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubmissionResponse> getById(@PathVariable UUID id, HttpServletRequest req) {
        return ResponseEntity.ok(submissionService.getById(id, req.getHeader("X-User-Id")));
    }
}
