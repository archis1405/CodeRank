package com.codex.execution.service;

import com.codex.execution.config.ExecutionConfig;
import com.codex.execution.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.UUID;
import java.util.concurrent.*;

@Service @RequiredArgsConstructor @Slf4j
public class DockerExecutionService {

    private final ExecutionConfig config;

    public ExecutionResult execute(ExecutionMessage message) {
        Path workDir = null;
        try {
            workDir = createWorkDirectory(message.getSubmissionId());
            writeSourceFile(workDir, message.getLanguage(), message.getSourceCode());
            if (message.getStdin() != null) {
                Files.writeString(workDir.resolve("stdin.txt"), message.getStdin());
            }
            return runInDocker(workDir, message);
        } catch (Exception e) {
            log.error("Execution failed for {}: {}", message.getSubmissionId(), e.getMessage());
            return ExecutionResult.builder()
                    .submissionId(message.getSubmissionId())
                    .userId(message.getUserId())
                    .status("FAILED")
                    .stderr("Internal execution error: " + e.getMessage())
                    .exitCode(-1)
                    .build();
        } finally {
            if (workDir != null) cleanup(workDir);
        }
    }

    private Path createWorkDirectory(UUID submissionId) throws IOException {
        Path dir = Path.of("/tmp/codex-exec/" + submissionId);
        Files.createDirectories(dir);
        return dir;
    }

    private void writeSourceFile(Path workDir, String language, String code) throws IOException {
        String filename = switch (language.toUpperCase()) {
            case "JAVA" -> "Main.java";
            case "PYTHON" -> "solution.py";
            case "CPP" -> "solution.cpp";
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
        Files.writeString(workDir.resolve(filename), code);
    }

    private ExecutionResult runInDocker(Path workDir, ExecutionMessage message) throws Exception {
        String dockerImage = getDockerImage(message.getLanguage());
        String runCommand = getRunCommand(message.getLanguage());
        boolean hasStdin = message.getStdin() != null && !message.getStdin().isBlank();

        // Build docker command with all security constraints
        String[] cmd = buildDockerCommand(dockerImage, runCommand, workDir.toString(),
                message.getSubmissionId().toString(), hasStdin);

        long startTime = System.currentTimeMillis();
        Process process = Runtime.getRuntime().exec(cmd);

        // Read stdout and stderr concurrently
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Future<String> stdoutFuture = executor.submit(() -> readStream(process.getInputStream()));
        Future<String> stderrFuture = executor.submit(() -> readStream(process.getErrorStream()));

        boolean finished = process.waitFor(config.getTimeoutSeconds() + 5L, TimeUnit.SECONDS);
        long execTime = System.currentTimeMillis() - startTime;
        executor.shutdown();

        if (!finished) {
            process.destroyForcibly();
            return ExecutionResult.builder()
                    .submissionId(message.getSubmissionId())
                    .userId(message.getUserId())
                    .status("TIMEOUT")
                    .stderr("Execution timed out after " + config.getTimeoutSeconds() + " seconds")
                    .executionTimeMs(execTime)
                    .exitCode(124)
                    .build();
        }

        String stdout = stdoutFuture.get(2, TimeUnit.SECONDS);
        String stderr = stderrFuture.get(2, TimeUnit.SECONDS);
        int exitCode = process.exitValue();

        // Read memory usage from cgroup stats file written by container
        long memoryKb = readMemoryUsage(workDir);

        String status = (exitCode == 0) ? "COMPLETED" : "FAILED";
        return ExecutionResult.builder()
                .submissionId(message.getSubmissionId())
                .userId(message.getUserId())
                .status(status)
                .stdout(truncate(stdout, 65536))
                .stderr(truncate(stderr, 8192))
                .executionTimeMs(execTime)
                .memoryUsedKb(memoryKb)
                .exitCode(exitCode)
                .build();
    }

    private String[] buildDockerCommand(String image, String runCmd, String workDir,
                                         String containerId, boolean hasStdin) {
        String stdinFlag = hasStdin ? "--interactive" : "";
        // Security: no network, read-only filesystem with writable /tmp, resource limits
        return new String[]{
            "docker", "run", "--rm",
            "--name", "codex-" + containerId,
            "--network", config.getNetwork(),
            "--memory", config.getMemoryLimitMb() + "m",
            "--memory-swap", config.getMemoryLimitMb() + "m",
            "--cpu-quota", String.valueOf(config.getCpuQuota()),
            "--cpu-period", String.valueOf(config.getCpuPeriod()),
            "--pids-limit", String.valueOf(config.getPidsLimit()),
            "--read-only",
            "--tmpfs", "/tmp:size=64m,exec",
            "--security-opt", "no-new-privileges:true",
            "--cap-drop", "ALL",
            "--ulimit", "nofile=64:64",
            "--ulimit", "nproc=" + config.getPidsLimit() + ":" + config.getPidsLimit(),
            "-v", workDir + ":/code:ro",
            "-w", "/code",
            image,
            "sh", "-c", "timeout " + config.getTimeoutSeconds() + " " + runCmd +
                    " && echo $? > /tmp/exit_code || echo $? > /tmp/exit_code"
        };
    }

    private String getDockerImage(String language) {
        return switch (language.toUpperCase()) {
            case "JAVA" -> "codex-java-sandbox:latest";
            case "PYTHON" -> "codex-python-sandbox:latest";
            case "CPP" -> "codex-cpp-sandbox:latest";
            default -> throw new IllegalArgumentException("Unsupported: " + language);
        };
    }

    private String getRunCommand(String language) {
        return switch (language.toUpperCase()) {
            case "JAVA" -> "javac Main.java && java -Xmx200m -Xss1m -cp . Main";
            case "PYTHON" -> "python3 -u solution.py";
            case "CPP" -> "g++ -O2 -o solution solution.cpp && ./solution";
            default -> throw new IllegalArgumentException("Unsupported: " + language);
        };
    }

    private String readStream(InputStream is) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line).append("\n");
            return sb.toString();
        } catch (IOException e) { return ""; }
    }

    private long readMemoryUsage(Path workDir) {
        try {
            Path statsFile = workDir.resolve("memory.txt");
            if (Files.exists(statsFile)) {
                return Long.parseLong(Files.readString(statsFile).trim()) / 1024;
            }
        } catch (Exception ignored) {}
        return 0L;
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() > maxLen ? s.substring(0, maxLen) + "\n[Output truncated]" : s;
    }

    private void cleanup(Path workDir) {
        try {
            Files.walk(workDir).sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> { try { Files.delete(p); } catch (IOException ignored) {} });
        } catch (IOException e) { log.warn("Cleanup failed: {}", e.getMessage()); }
    }
}
