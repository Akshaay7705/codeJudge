package com.codejudge.problem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProblemSummaryResponse {

    private Long id;
    private String title;
    private String difficulty;
    private int totalTestCases;
}
