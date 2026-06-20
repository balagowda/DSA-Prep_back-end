package com.dsaprep.backend.service;

import com.dsaprep.backend.entity.Note;
import com.dsaprep.backend.entity.User;
import com.dsaprep.backend.repository.NoteRepository;
import com.dsaprep.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    public List<Note> getNotesByUser(Long userId) {
        return noteRepository.findByUserId(userId);
    }

    public List<Note> getNotesByUserAndTopic(Long userId, String topic) {
        return noteRepository.findByUserIdAndTopic(userId, topic);
    }

    @Transactional
    public Note createNote(Long userId, Note noteDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        Note note = Note.builder()
                .topic(noteDto.getTopic())
                .title(noteDto.getTitle())
                .description(noteDto.getDescription())
                .user(user)
                .build();

        return noteRepository.save(note);
    }

    @Transactional
    public Note updateNote(Long userId, String id, Note noteDto) {
        Note note = noteRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Note not found or unauthorized access."));

        note.setTopic(noteDto.getTopic());
        note.setTitle(noteDto.getTitle());
        note.setDescription(noteDto.getDescription());

        return noteRepository.save(note);
    }

    @Transactional
    public void deleteNote(Long userId, String id) {
        Note note = noteRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Note not found or unauthorized access."));

        noteRepository.delete(note);
    }
}
