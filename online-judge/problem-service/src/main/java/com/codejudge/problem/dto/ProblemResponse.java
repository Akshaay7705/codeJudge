package com.codejudge.problem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProblemResponse {

    private Long id;
    private String title;
    private String description;
    private String difficulty;
    private Integer timeLimitMs;
    private Integer memoryLimitMb;
    private String inputFormat;
    private String outputFormat;
    private String constraints;
    private List<TestCaseResponse> sampleTestCases;
    private int totalTestCases;
    private LocalDateTime createdAt;
}
