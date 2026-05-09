package com.codex.execution.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "execution.docker")
@Data
public class ExecutionConfig {
    private int timeoutSeconds = 10;
    private int memoryLimitMb = 256;
    private long cpuQuota = 50000L;
    private long cpuPeriod = 100000L;
    private String network = "none";
    private int pidsLimit = 50;
}
