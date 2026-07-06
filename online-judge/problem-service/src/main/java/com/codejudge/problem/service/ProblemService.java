package com.codejudge.problem.service;

import com.codejudge.problem.dto.*;
import com.codejudge.problem.entity.Difficulty;
import com.codejudge.problem.entity.Problem;
import com.codejudge.problem.entity.TestCase;
import com.codejudge.problem.repository.ProblemRepository;
import com.codejudge.problem.repository.TestCaseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProblemService {

    private final ProblemRepository problemRepository;
    private final TestCaseRepository testCaseRepository;

    /**
     * Get all problems with optional difficulty filter and pagination.
     */
    public Page<ProblemSummaryResponse> getAllProblems(String difficulty, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());

        Page<Problem> problems;
        if (difficulty != null && !difficulty.isBlank()) {
            problems = problemRepository.findByDifficulty(Difficulty.valueOf(difficulty.toUpperCase()), pageable);
        } else {
            problems = problemRepository.findAll(pageable);
        }

        return problems.map(this::toSummaryResponse);
    }

    /**
     * Get problem detail by ID (only shows non-hidden test cases to users).
     */
    public ProblemResponse getProblemById(Long id) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Problem with ID " + id + " not found"));

        List<TestCase> visibleTestCases = testCaseRepository.findByProblemIdAndIsHiddenFalse(id);
        int totalTestCases = testCaseRepository.findByProblemId(id).size();

        return ProblemResponse.builder()
                .id(problem.getId())
                .title(problem.getTitle())
                .description(problem.getDescription())
                .difficulty(problem.getDifficulty().name())
                .timeLimitMs(problem.getTimeLimitMs())
                .memoryLimitMb(problem.getMemoryLimitMb())
                .inputFormat(problem.getInputFormat())
                .outputFormat(problem.getOutputFormat())
                .constraints(problem.getConstraints())
                .sampleTestCases(visibleTestCases.stream().map(this::toTestCaseResponse).toList())
                .totalTestCases(totalTestCases)
                .createdAt(problem.getCreatedAt())
                .build();
    }

    /**
     * Get ALL test cases for a problem (used internally by Execution Service).
     */
    public List<TestCaseResponse> getAllTestCases(Long problemId) {
        List<TestCase> testCases = testCaseRepository.findByProblemId(problemId);
        return testCases.stream().map(this::toTestCaseResponse).toList();
    }

    /**
     * Create a new problem (admin only).
     */
    @Transactional
    public ProblemResponse createProblem(CreateProblemRequest request) {
        Problem problem = Problem.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .difficulty(Difficulty.valueOf(request.getDifficulty().toUpperCase()))
                .timeLimitMs(request.getTimeLimitMs())
                .memoryLimitMb(request.getMemoryLimitMb())
                .inputFormat(request.getInputFormat())
                .outputFormat(request.getOutputFormat())
                .constraints(request.getConstraints())
                .build();

        problem = problemRepository.save(problem);
        log.info("Problem created: {} (ID: {})", problem.getTitle(), problem.getId());

        return ProblemResponse.builder()
                .id(problem.getId())
                .title(problem.getTitle())
                .description(problem.getDescription())
                .difficulty(problem.getDifficulty().name())
                .timeLimitMs(problem.getTimeLimitMs())
                .memoryLimitMb(problem.getMemoryLimitMb())
                .inputFormat(problem.getInputFormat())
                .outputFormat(problem.getOutputFormat())
                .constraints(problem.getConstraints())
                .totalTestCases(0)
                .createdAt(problem.getCreatedAt())
                .build();
    }

    /**
     * Add a test case to a problem.
     */
    @Transactional
    public TestCaseResponse addTestCase(Long problemId, CreateTestCaseRequest request) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new RuntimeException("Problem with ID " + problemId + " not found"));

        TestCase testCase = TestCase.builder()
                .problem(problem)
                .input(request.getInput())
                .expectedOutput(request.getExpectedOutput())
                .isHidden(request.getIsHidden())
                .build();

        testCase = testCaseRepository.save(testCase);
        log.info("Test case added to problem {} (TestCase ID: {})", problemId, testCase.getId());

        return toTestCaseResponse(testCase);
    }

    private ProblemSummaryResponse toSummaryResponse(Problem problem) {
        int totalTestCases = testCaseRepository.findByProblemId(problem.getId()).size();
        return ProblemSummaryResponse.builder()
                .id(problem.getId())
                .title(problem.getTitle())
                .difficulty(problem.getDifficulty().name())
                .totalTestCases(totalTestCases)
                .build();
    }

    private TestCaseResponse toTestCaseResponse(TestCase testCase) {
        return TestCaseResponse.builder()
                .id(testCase.getId())
                .input(testCase.getInput())
                .expectedOutput(testCase.getExpectedOutput())
                .isHidden(testCase.getIsHidden())
                .build();
    }
}
