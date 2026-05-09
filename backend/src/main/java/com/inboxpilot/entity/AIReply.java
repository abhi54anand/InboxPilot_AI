package com.inboxpilot.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ai_replies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIReply {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "email_id", nullable = false, unique = true)
    private Email email;

    @Column(columnDefinition = "TEXT")
    private String professionalReply;

    @Column(columnDefinition = "TEXT")
    private String conciseReply;

    @Column(columnDefinition = "TEXT")
    private String friendlyReply;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
