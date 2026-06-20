package com.dsaprep.backend.controller;

import com.dsaprep.backend.entity.Problem;
import com.dsaprep.backend.service.ProblemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/problems")
@RequiredArgsConstructor
public class ProblemController {

    private final ProblemService problemService;

    private Long getUserId(Authentication authentication) {
        return (Long) authentication.getCredentials();
    }

    @GetMapping
    public ResponseEntity<List<Problem>> getProblems(Authentication authentication) {
        List<Problem> problems = problemService.getProblemsByUser(getUserId(authentication));
        return ResponseEntity.ok(problems);
    }

    @PostMapping
    public ResponseEntity<?> createProblem(Authentication authentication, @RequestBody Problem problemDto) {
        try {
            Problem created = problemService.createProblem(getUserId(authentication), problemDto);
            return ResponseEntity.ok(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProblem(Authentication authentication, @PathVariable String id, @RequestBody Problem problemDto) {
        try {
            Problem updated = problemService.updateProblem(getUserId(authentication), id, problemDto);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProblem(Authentication authentication, @PathVariable String id) {
        try {
            problemService.deleteProblem(getUserId(authentication), id);
            return ResponseEntity.ok(Map.of("message", "Problem deleted successfully!"));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }
}
