package com.codex.result.repository;

import com.codex.result.model.ExecutionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ExecutionResultRepository extends JpaRepository<ExecutionResult, UUID> {
    List<ExecutionResult> findByUserId(String userId);
}
