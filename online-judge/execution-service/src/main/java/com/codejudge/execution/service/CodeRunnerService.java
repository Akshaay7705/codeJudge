package com.codejudge.execution.service;

import com.codejudge.execution.dto.ExecutionResultEvent;
import com.codejudge.execution.dto.SubmissionEvent;
import com.codejudge.execution.dto.TestCaseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * Orchestrates code execution: fetches test cases, runs code against each,
 * and aggregates results.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CodeRunnerService {

    private final DockerExecutionService dockerExecutionService;
    private final RestTemplate restTemplate;

    @Value("${execution.problem-service-url}")
    private String problemServiceUrl;

    /**
     * Run a submission against all test cases and return the aggregated result.
     */
    public ExecutionResultEvent runSubmission(SubmissionEvent event) {
        log.info("🏃 Running submission: id={}, problem={}, language={}",
                event.getSubmissionId(), event.getProblemId(), event.getLanguage());

        try {
            // Fetch test cases from Problem Service
            List<TestCaseDto> testCases = fetchTestCases(event.getProblemId());
            if (testCases.isEmpty()) {
                return buildResult(event, "RUNTIME_ERROR", 0, 0, 0,
                        "No test cases found for problem " + event.getProblemId(), null);
            }

            int passed = 0;
            long totalRuntime = 0;
            StringBuilder outputLog = new StringBuilder();

            for (int i = 0; i < testCases.size(); i++) {
                TestCaseDto tc = testCases.get(i);
                log.debug("Running test case {}/{}", i + 1, testCases.size());

                ExecutionResult result = dockerExecutionService.execute(
                        event.getLanguage(), event.getCode(), tc.getInput());

                totalRuntime += result.getRuntimeMs();

                // Check Time Limit Exceeded
                if (result.isTimeLimitExceeded()) {
                    return buildResult(event, "TIME_LIMIT_EXCEEDED", totalRuntime, passed,
                            testCases.size(), null, "Time Limit Exceeded on test case " + (i + 1));
                }

                // Check Runtime Error / Compilation Error
                if (result.getExitCode() != 0) {
                    String errorType = result.getStderr().contains("error:") ||
                            result.getStderr().contains("Error:") ?
                            "COMPILATION_ERROR" : "RUNTIME_ERROR";
                    return buildResult(event, errorType, totalRuntime, passed,
                            testCases.size(), null, result.getStderr());
                }

                // Compare output
                String expected = tc.getExpectedOutput().trim();
                String actual = result.getStdout().trim();

                if (expected.equals(actual)) {
                    passed++;
                    outputLog.append("Test case ").append(i + 1).append(": ✅ Passed\n");
                } else {
                    outputLog.append("Test case ").append(i + 1).append(": ❌ Wrong Answer\n");
                    outputLog.append("  Expected: ").append(truncate(expected)).append("\n");
                    outputLog.append("  Got:      ").append(truncate(actual)).append("\n");

                    return buildResult(event, "WRONG_ANSWER", totalRuntime, passed,
                            testCases.size(), outputLog.toString(), null);
                }
            }

            // All test cases passed
            long avgRuntime = totalRuntime / testCases.size();
            return buildResult(event, "ACCEPTED", avgRuntime, passed,
                    testCases.size(), outputLog.toString(), null);

        } catch (Exception e) {
            log.error("Execution failed for submission {}: {}", event.getSubmissionId(), e.getMessage(), e);
            return buildResult(event, "RUNTIME_ERROR", 0, 0, 0,
                    null, "Internal error: " + e.getMessage());
        }
    }

    private List<TestCaseDto> fetchTestCases(Long problemId) {
        String url = problemServiceUrl + "/api/problems/" + problemId + "/testcases/all";
        log.debug("Fetching test cases from: {}", url);

        ResponseEntity<List<TestCaseDto>> response = restTemplate.exchange(
                url, HttpMethod.GET, null,
                new ParameterizedTypeReference<List<TestCaseDto>>() {});

        List<TestCaseDto> testCases = response.getBody();
        log.info("Fetched {} test cases for problem {}", testCases != null ? testCases.size() : 0, problemId);
        return testCases != null ? testCases : List.of();
    }

    private ExecutionResultEvent buildResult(SubmissionEvent event, String status,
                                              long runtimeMs, int passed, int total,
                                              String output, String error) {
        return ExecutionResultEvent.builder()
                .submissionId(event.getSubmissionId())
                .userId(event.getUserId())
                .problemId(event.getProblemId())
                .status(status)
                .runtimeMs(runtimeMs)
                .memoryKb(0L)
                .testCasesPassed(passed)
                .totalTestCases(total)
                .output(output)
                .errorMessage(error)
                .build();
    }

    private String truncate(String s) {
        return s.length() > 100 ? s.substring(0, 100) + "..." : s;
    }
}
