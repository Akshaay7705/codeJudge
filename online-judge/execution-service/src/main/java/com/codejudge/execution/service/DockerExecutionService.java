package com.codejudge.execution.service;

import com.codejudge.execution.dto.TestCaseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.concurrent.*;

/**
 * Executes user code inside Docker containers with sandboxing.
 * Each submission runs in a fresh, isolated container with:
 * - No network access (--network none)
 * - Memory limits
 * - Time limits enforced via container timeout
 */
@Service
@Slf4j
public class DockerExecutionService {

    @Value("${execution.time-limit-seconds:30}")
    private int timeLimitSeconds;

    @Value("${execution.memory-limit-mb:256}")
    private int memoryLimitMb;

    /**
     * Execute code for a single test case.
     * Returns an ExecutionResult with stdout, stderr, exit code, and runtime.
     */
    public ExecutionResult execute(String language, String code, String input) {
        Path tempDir = null;
        ExecutorService streamReader = Executors.newFixedThreadPool(2);
        try {
            // Create temp directory for this execution
            tempDir = Files.createTempDirectory("codejudge-");
            String fileName = getFileName(language);
            Path codeFile = tempDir.resolve(fileName);
            Files.writeString(codeFile, code);

            // Write input to a file
            Path inputFile = tempDir.resolve("input.txt");
            Files.writeString(inputFile, input);

            // Build Docker command
            String dockerImage = getDockerImage(language);
            String runCommand = buildRunCommand(language, fileName);

            ProcessBuilder pb = new ProcessBuilder(
                    "docker", "run",
                    "--rm",                                          // Auto-remove container
                    "--network", "none",                            // No network access
                    "--memory", memoryLimitMb + "m",                // Memory limit
                    "--memory-swap", memoryLimitMb + "m",           // Prevent swap
                    "--cpus", "1",                                   // CPU limit
                    "--pids-limit", "50",                            // Process limit
                    // NOTE: --read-only is intentionally omitted. On Docker Desktop (Mac/ARM64)
                    // --read-only + --tmpfs prevents executing compiled binaries from /tmp.
                    // Security is maintained by: code mounted :ro, --network none, --rm, resource limits.
                    "-v", tempDir.toAbsolutePath() + ":/code:ro",   // Mount code read-only
                    "-w", "/tmp",                                    // Working directory (writable)
                    dockerImage,
                    "/bin/sh", "-c", runCommand
            );

            pb.redirectErrorStream(false);
            long startTime = System.currentTimeMillis();
            Process process = pb.start();

            // Read stdout and stderr concurrently in background threads to avoid pipe deadlock.
            // If we don't drain these pipes before waitFor(), large output fills the OS pipe
            // buffer and the container blocks waiting for a reader — causing false TLE.
            Future<String> stdoutFuture = streamReader.submit(() -> readStream(process.getInputStream()));
            Future<String> stderrFuture = streamReader.submit(() -> readStream(process.getErrorStream()));

            // Wait with timeout
            boolean finished = process.waitFor(timeLimitSeconds, TimeUnit.SECONDS);
            long endTime = System.currentTimeMillis();
            long runtimeMs = endTime - startTime;

            if (!finished) {
                process.destroyForcibly();
                return ExecutionResult.builder()
                        .stdout("")
                        .stderr("Time Limit Exceeded")
                        .exitCode(-1)
                        .runtimeMs(runtimeMs)
                        .timeLimitExceeded(true)
                        .build();
            }

            // Collect stdout/stderr (futures should be done since process has exited)
            String stdout = "";
            String stderr = "";
            try {
                stdout = stdoutFuture.get(5, TimeUnit.SECONDS).trim();
                stderr = stderrFuture.get(5, TimeUnit.SECONDS).trim();
            } catch (TimeoutException | ExecutionException ex) {
                log.warn("Stream read timed out or failed: {}", ex.getMessage());
                stdoutFuture.cancel(true);
                stderrFuture.cancel(true);
            }

            int exitCode = process.exitValue();

            return ExecutionResult.builder()
                    .stdout(stdout)
                    .stderr(stderr)
                    .exitCode(exitCode)
                    .runtimeMs(runtimeMs)
                    .timeLimitExceeded(false)
                    .build();

        } catch (Exception e) {
            log.error("Execution error: {}", e.getMessage(), e);
            return ExecutionResult.builder()
                    .stdout("")
                    .stderr("Internal execution error: " + e.getMessage())
                    .exitCode(-1)
                    .runtimeMs(0)
                    .timeLimitExceeded(false)
                    .build();
        } finally {
            streamReader.shutdownNow();
            // Cleanup temp directory
            if (tempDir != null) {
                try {
                    Files.walk(tempDir)
                            .sorted(Comparator.reverseOrder())
                            .map(Path::toFile)
                            .forEach(File::delete);
                } catch (IOException e) {
                    log.warn("Failed to clean up temp dir: {}", tempDir);
                }
            }
        }
    }

    /**
     * Returns the correct Docker image for each language.
     * Uses arm64-compatible images that are confirmed available locally.
     * - Java:   eclipse-temurin:17-jdk  (replaces deprecated openjdk:17-slim)
     * - Python: python:3.11-slim
     * - C++:    gcc:12-bullseye
     */
    private String getDockerImage(String language) {
        return switch (language.toLowerCase()) {
            case "java"       -> "eclipse-temurin:17-jdk";
            case "python"     -> "python:3.11-slim";
            case "cpp", "c++" -> "gcc:12-bullseye";
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    private String getFileName(String language) {
        return switch (language.toLowerCase()) {
            case "java"       -> "Main.java";
            case "python"     -> "solution.py";
            case "cpp", "c++" -> "solution.cpp";
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    private String buildRunCommand(String language, String fileName) {
        return switch (language.toLowerCase()) {
            // Java: copy to /tmp (writable), compile, then run reading stdin from input file
            case "java" -> "cp /code/" + fileName + " /tmp/Main.java && cd /tmp && javac Main.java 2>&1 && java -Xmx" + memoryLimitMb + "m Main < /code/input.txt";
            // Python: run directly from read-only mount, stdin from input file
            case "python" -> "python3 -B /code/" + fileName + " < /code/input.txt";
            // C++: copy to /tmp, compile, then run
            case "cpp", "c++" -> "cp /code/" + fileName + " /tmp/solution.cpp && cd /tmp && g++ -o solution solution.cpp -std=c++17 2>&1 && ./solution < /code/input.txt";
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    private String readStream(InputStream is) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (sb.length() > 0) sb.append("\n");
                sb.append(line);
            }
        }
        return sb.toString();
    }
}
