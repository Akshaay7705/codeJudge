package com.codejudge.leaderboard.repository;

import com.codejudge.leaderboard.entity.LeaderboardEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeaderboardRepository extends JpaRepository<LeaderboardEntry, Long> {

    Optional<LeaderboardEntry> findByUserId(Long userId);

    List<LeaderboardEntry> findTop50ByOrderByProblemsSolvedDescAccuracyDescAvgRuntimeAsc();
}
