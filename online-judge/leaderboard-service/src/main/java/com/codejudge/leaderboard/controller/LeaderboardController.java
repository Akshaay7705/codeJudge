package com.codejudge.leaderboard.controller;

import com.codejudge.leaderboard.dto.LeaderboardEntryResponse;
import com.codejudge.leaderboard.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    /**
     * Get top 50 leaderboard (cached in Redis).
     */
    @GetMapping
    public ResponseEntity<List<LeaderboardEntryResponse>> getLeaderboard() {
        return ResponseEntity.ok(leaderboardService.getTopLeaderboard());
    }

    /**
     * Get specific user's ranking.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<LeaderboardEntryResponse> getUserRanking(@PathVariable Long userId) {
        return ResponseEntity.ok(leaderboardService.getUserRanking(userId));
    }
}
