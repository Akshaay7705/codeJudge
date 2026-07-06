package com.codejudge.problem.controller;

import com.codejudge.problem.dto.*;
import com.codejudge.problem.service.ProblemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/problems")
@RequiredArgsConstructor
public class ProblemController {

    private final ProblemService problemService;

    /**
     * List all problems with optional difficulty filter and pagination.
     * GET /api/problems?difficulty=EASY&page=0&size=20
     */
    @GetMapping
    public ResponseEntity<Page<ProblemSummaryResponse>> getAllProblems(
            @RequestParam(required = false) String difficulty,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(problemService.getAllProblems(difficulty, page, size));
    }

    /**
     * Get problem detail (shows only visible test cases).
     * GET /api/problems/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProblemResponse> getProblemById(@PathVariable Long id) {
        return ResponseEntity.ok(problemService.getProblemById(id));
    }

    /**
     * Get ALL test cases for a problem (internal use by Execution Service).
     * GET /api/problems/{id}/testcases/all
     */
    @GetMapping("/{id}/testcases/all")
    public ResponseEntity<List<TestCaseResponse>> getAllTestCases(@PathVariable Long id) {
        return ResponseEntity.ok(problemService.getAllTestCases(id));
    }

    /**
     * Create a new problem (admin only — auth enforced by API Gateway).
     * POST /api/problems
     */
    @PostMapping
    public ResponseEntity<ProblemResponse> createProblem(
            @Valid @RequestBody CreateProblemRequest request) {
        ProblemResponse response = problemService.createProblem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Add a test case to a problem.
     * POST /api/problems/{id}/testcases
     */
    @PostMapping("/{id}/testcases")
    public ResponseEntity<TestCaseResponse> addTestCase(
            @PathVariable Long id,
            @Valid @RequestBody CreateTestCaseRequest request) {
        TestCaseResponse response = problemService.addTestCase(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
