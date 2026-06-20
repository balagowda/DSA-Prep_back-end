package com.dsaprep.backend.controller;

import com.dsaprep.backend.entity.Note;
import com.dsaprep.backend.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    private Long getUserId(Authentication authentication) {
        return (Long) authentication.getCredentials();
    }

    @GetMapping
    public ResponseEntity<List<Note>> getNotes(Authentication authentication, @RequestParam(required = false) String topic) {
        Long userId = getUserId(authentication);
        List<Note> notes;
        if (topic != null && !topic.trim().isEmpty()) {
            notes = noteService.getNotesByUserAndTopic(userId, topic);
        } else {
            notes = noteService.getNotesByUser(userId);
        }
        return ResponseEntity.ok(notes);
    }

    @PostMapping
    public ResponseEntity<?> createNote(Authentication authentication, @RequestBody Note noteDto) {
        try {
            Note created = noteService.createNote(getUserId(authentication), noteDto);
            return ResponseEntity.ok(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateNote(Authentication authentication, @PathVariable String id, @RequestBody Note noteDto) {
        try {
            Note updated = noteService.updateNote(getUserId(authentication), id, noteDto);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNote(Authentication authentication, @PathVariable String id) {
        try {
            noteService.deleteNote(getUserId(authentication), id);
            return ResponseEntity.ok(Map.of("message", "Note deleted successfully!"));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }
}
