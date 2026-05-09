package com.codex.result.controller;

import com.codex.result.dto.ExecutionResultDto;
import com.codex.result.service.ResultService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/results")
@RequiredArgsConstructor
public class ResultController {
    private final ResultService resultService;

    @GetMapping("/{submissionId}")
    public ResponseEntity<ExecutionResultDto> getResult(
            @PathVariable UUID submissionId,
            HttpServletRequest request) {
        return ResponseEntity.ok(resultService.getResult(submissionId));
    }
}
