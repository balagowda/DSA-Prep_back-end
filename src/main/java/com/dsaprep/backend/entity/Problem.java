package com.dsaprep.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "problems")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Problem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String number;

    @Column(nullable = false)
    private String name;

    private String link;

    @Column(nullable = false)
    @Builder.Default
    private Boolean solved = false;

    private String reminderDays;

    private String reminderSetAt;

    private String reminderDueDate;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "problem_tags", joinColumns = @JoinColumn(name = "problem_id"))
    @Column(name = "tag")
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "problem_descriptions", joinColumns = @JoinColumn(name = "problem_id"))
    @MapKeyColumn(name = "tag_name")
    @Column(name = "description", length = 2000)
    @Builder.Default
    private Map<String, String> descriptions = new HashMap<>();
}
