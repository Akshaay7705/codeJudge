package com.codejudge.leaderboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaderboardEntryResponse implements Serializable {
    private int rank;
    private Long userId;
    private String username;
    private Integer problemsSolved;
    private Integer totalSubmissions;
    private Double accuracy;
    private Double avgRuntime;
}
