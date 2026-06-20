package com.dsaprep.backend.repository;

import com.dsaprep.backend.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NoteRepository extends JpaRepository<Note, String> {
    List<Note> findByUserId(Long userId);
    Optional<Note> findByIdAndUserId(String id, Long userId);
    List<Note> findByUserIdAndTopic(Long userId, String topic);
}
