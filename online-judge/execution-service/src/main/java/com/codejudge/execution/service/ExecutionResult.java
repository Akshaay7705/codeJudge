package com.codejudge.execution.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionResult {
    private String stdout;
    private String stderr;
    private int exitCode;
    private long runtimeMs;
    private boolean timeLimitExceeded;
}
