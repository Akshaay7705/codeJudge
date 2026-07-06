package com.codejudge.submission.service;

import com.codejudge.submission.dto.*;
import com.codejudge.submission.entity.Submission;
import com.codejudge.submission.entity.SubmissionStatus;
import com.codejudge.submission.kafka.SubmissionProducer;
import com.codejudge.submission.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final SubmissionProducer submissionProducer;

    /**
     * Submit code for evaluation.
     * Saves to DB with PENDING status, then publishes to Kafka.
     */
    @Transactional
    public SubmissionResponse submitCode(Long userId, SubmitCodeRequest request) {
        Submission submission = Submission.builder()
                .userId(userId)
                .problemId(request.getProblemId())
                .language(request.getLanguage().toLowerCase())
                .code(request.getCode())
                .status(SubmissionStatus.PENDING)
                .build();

        submission = submissionRepository.save(submission);
        log.info("Submission created: ID={}, userId={}, problemId={}", 
                submission.getId(), userId, request.getProblemId());

        // Publish to Kafka for execution
        SubmissionEvent event = SubmissionEvent.builder()
                .submissionId(submission.getId())
                .userId(userId)
                .problemId(request.getProblemId())
                .language(request.getLanguage().toLowerCase())
                .code(request.getCode())
                .build();

        submissionProducer.sendSubmission(event);

        return toResponse(submission);
    }

    /**
     * Get submission by ID (used for polling results).
     */
    public SubmissionResponse getSubmission(Long id) {
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Submission with ID " + id + " not found"));
        return toResponse(submission);
    }

    /**
     * Get all submissions for a user.
     */
    public List<SubmissionResponse> getUserSubmissions(Long userId) {
        return submissionRepository.findByUserIdOrderBySubmittedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private SubmissionResponse toResponse(Submission s) {
        return SubmissionResponse.builder()
                .id(s.getId())
                .userId(s.getUserId())
                .problemId(s.getProblemId())
                .language(s.getLanguage())
                .code(s.getCode())
                .status(s.getStatus().name())
                .runtimeMs(s.getRuntimeMs())
                .memoryKb(s.getMemoryKb())
                .output(s.getOutput())
                .errorMessage(s.getErrorMessage())
                .testCasesPassed(s.getTestCasesPassed())
                .totalTestCases(s.getTotalTestCases())
                .submittedAt(s.getSubmittedAt())
                .build();
    }
}
