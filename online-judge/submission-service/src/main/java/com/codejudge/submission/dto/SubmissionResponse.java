package com.codejudge.submission.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionResponse {

    private Long id;
    private Long userId;
    private Long problemId;
    private String language;
    private String code;
    private String status;
    private Long runtimeMs;
    private Long memoryKb;
    private String output;
    private String errorMessage;
    private Integer testCasesPassed;
    private Integer totalTestCases;
    private LocalDateTime submittedAt;
}
