package com.dsaprep.backend.service;

import com.dsaprep.backend.entity.Problem;
import com.dsaprep.backend.entity.User;
import com.dsaprep.backend.repository.ProblemRepository;
import com.dsaprep.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProblemService {

    private final ProblemRepository problemRepository;
    private final UserRepository userRepository;

    public List<Problem> getProblemsByUser(Long userId) {
        return problemRepository.findByUserId(userId);
    }

    @Transactional
    public Problem createProblem(Long userId, Problem problemDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        Problem problem = Problem.builder()
                .number(problemDto.getNumber())
                .name(problemDto.getName())
                .link(problemDto.getLink())
                .solved(problemDto.getSolved() != null ? problemDto.getSolved() : false)
                .reminderDays(problemDto.getReminderDays())
                .reminderSetAt(problemDto.getReminderSetAt())
                .reminderDueDate(problemDto.getReminderDueDate())
                .tags(problemDto.getTags())
                .descriptions(problemDto.getDescriptions())
                .user(user)
                .build();

        return problemRepository.save(problem);
    }

    @Transactional
    public Problem updateProblem(Long userId, String id, Problem problemDto) {
        Problem problem = problemRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found or unauthorized access."));

        problem.setNumber(problemDto.getNumber());
        problem.setName(problemDto.getName());
        problem.setLink(problemDto.getLink());
        problem.setSolved(problemDto.getSolved());
        problem.setReminderDays(problemDto.getReminderDays());
        problem.setReminderSetAt(problemDto.getReminderSetAt());
        problem.setReminderDueDate(problemDto.getReminderDueDate());
        
        problem.getTags().clear();
        if (problemDto.getTags() != null) {
            problem.getTags().addAll(problemDto.getTags());
        }

        problem.getDescriptions().clear();
        if (problemDto.getDescriptions() != null) {
            problem.getDescriptions().putAll(problemDto.getDescriptions());
        }

        return problemRepository.save(problem);
    }

    @Transactional
    public void deleteProblem(Long userId, String id) {
        Problem problem = problemRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found or unauthorized access."));

        problemRepository.delete(problem);
    }
}
