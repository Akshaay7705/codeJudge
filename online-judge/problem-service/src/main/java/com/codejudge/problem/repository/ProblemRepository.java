package com.codejudge.problem.repository;

import com.codejudge.problem.entity.Difficulty;
import com.codejudge.problem.entity.Problem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProblemRepository extends JpaRepository<Problem, Long> {

    Page<Problem> findByDifficulty(Difficulty difficulty, Pageable pageable);
}
