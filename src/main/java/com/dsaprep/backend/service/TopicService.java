package com.dsaprep.backend.service;

import com.dsaprep.backend.entity.Problem;
import com.dsaprep.backend.entity.Topic;
import com.dsaprep.backend.entity.User;
import com.dsaprep.backend.repository.ProblemRepository;
import com.dsaprep.backend.repository.TopicRepository;
import com.dsaprep.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TopicService {

    private final TopicRepository topicRepository;
    private final ProblemRepository problemRepository;
    private final UserRepository userRepository;

    public List<Topic> getTopicsByUser(Long userId) {
        return topicRepository.findByUserId(userId);
    }

    @Transactional
    public Topic createTopic(Long userId, String name) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (topicRepository.existsByUserIdAndName(userId, name)) {
            throw new IllegalArgumentException("Topic already exists.");
        }

        Topic topic = Topic.builder()
                .name(name)
                .user(user)
                .build();

        return topicRepository.save(topic);
    }

    @Transactional
    public Topic renameTopic(Long userId, String oldName, String newName) {
        Topic topic = topicRepository.findByUserIdAndName(userId, oldName)
                .orElseThrow(() -> new IllegalArgumentException("Topic not found."));

        if (topicRepository.existsByUserIdAndName(userId, newName)) {
            throw new IllegalArgumentException("Topic with new name already exists.");
        }

        // 1. Save new topic name
        topic.setName(newName);
        Topic updatedTopic = topicRepository.save(topic);

        // 2. Cascade rename across all problems
        List<Problem> problems = problemRepository.findByUserId(userId);
        for (Problem problem : problems) {
            boolean modified = false;

            // Rename tag
            List<String> tags = problem.getTags();
            if (tags.contains(oldName)) {
                tags.replaceAll(t -> t.equals(oldName) ? newName : t);
                modified = true;
            }

            // Rename description key
            Map<String, String> descriptions = problem.getDescriptions();
            if (descriptions.containsKey(oldName)) {
                String descValue = descriptions.remove(oldName);
                descriptions.put(newName, descValue);
                modified = true;
            }

            if (modified) {
                problemRepository.save(problem);
            }
        }

        return updatedTopic;
    }

    @Transactional
    public void deleteTopic(Long userId, String name) {
        Topic topic = topicRepository.findByUserIdAndName(userId, name)
                .orElseThrow(() -> new IllegalArgumentException("Topic not found."));

        // 1. Delete topic
        topicRepository.delete(topic);

        // 2. Cascade remove tag and description key from problems
        List<Problem> problems = problemRepository.findByUserId(userId);
        for (Problem problem : problems) {
            boolean modified = false;

            List<String> tags = problem.getTags();
            if (tags.contains(name)) {
                tags.remove(name);
                modified = true;
            }

            Map<String, String> descriptions = problem.getDescriptions();
            if (descriptions.containsKey(name)) {
                descriptions.remove(name);
                modified = true;
            }

            if (modified) {
                problemRepository.save(problem);
            }
        }
    }
}
