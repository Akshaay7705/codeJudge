package com.codejudge.submission.controller;

import com.codejudge.submission.dto.SubmissionResponse;
import com.codejudge.submission.dto.SubmitCodeRequest;
import com.codejudge.submission.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    /**
     * Submit code for evaluation.
     * UserId is extracted from the X-User-Id header set by the API Gateway.
     */
    @PostMapping
    public ResponseEntity<SubmissionResponse> submitCode(
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @Valid @RequestBody SubmitCodeRequest request) {

        Long userId = userIdHeader != null ? Long.parseLong(userIdHeader) : 1L;
        SubmissionResponse response = submissionService.submitCode(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get submission by ID (for polling results).
     */
    @GetMapping("/{id}")
    public ResponseEntity<SubmissionResponse> getSubmission(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.getSubmission(id));
    }

    /**
     * Get all submissions for a user.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SubmissionResponse>> getUserSubmissions(@PathVariable Long userId) {
        return ResponseEntity.ok(submissionService.getUserSubmissions(userId));
    }
}
