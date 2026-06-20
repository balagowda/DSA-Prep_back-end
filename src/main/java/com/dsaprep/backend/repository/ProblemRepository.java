package com.dsaprep.backend.repository;

import com.dsaprep.backend.entity.Problem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProblemRepository extends JpaRepository<Problem, String> {
    List<Problem> findByUserId(Long userId);
    Optional<Problem> findByIdAndUserId(String id, Long userId);
}
