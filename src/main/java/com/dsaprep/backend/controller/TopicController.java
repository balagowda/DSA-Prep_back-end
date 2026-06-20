package com.dsaprep.backend.controller;

import com.dsaprep.backend.entity.Topic;
import com.dsaprep.backend.service.TopicService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;

    private Long getUserId(Authentication authentication) {
        return (Long) authentication.getCredentials();
    }

    @GetMapping
    public ResponseEntity<List<Topic>> getTopics(Authentication authentication) {
        List<Topic> topics = topicService.getTopicsByUser(getUserId(authentication));
        return ResponseEntity.ok(topics);
    }

    @PostMapping
    public ResponseEntity<?> createTopic(Authentication authentication, @RequestBody TopicRequest request) {
        try {
            Topic created = topicService.createTopic(getUserId(authentication), request.getName());
            return ResponseEntity.ok(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @PutMapping("/{oldName}")
    public ResponseEntity<?> renameTopic(Authentication authentication, @PathVariable String oldName, @RequestBody TopicRequest request) {
        try {
            Topic renamed = topicService.renameTopic(getUserId(authentication), oldName, request.getName());
            return ResponseEntity.ok(renamed);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<?> deleteTopic(Authentication authentication, @PathVariable String name) {
        try {
            topicService.deleteTopic(getUserId(authentication), name);
            return ResponseEntity.ok(Map.of("message", "Topic deleted successfully!"));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @Data
    public static class TopicRequest {
        private String name;
    }
}
