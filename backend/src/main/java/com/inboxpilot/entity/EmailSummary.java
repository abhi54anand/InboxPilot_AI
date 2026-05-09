package com.inboxpilot.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "email_summaries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "email_id", nullable = false, unique = true)
    private Email email;

    @Column(columnDefinition = "TEXT")
    private String summaryPoints; // JSON array as string

    @Column(columnDefinition = "TEXT")
    private String actionItems; // JSON array as string

    @Column(columnDefinition = "TEXT")
    private String deadlines; // JSON array as string

    @CreationTimestamp
    private LocalDateTime createdAt;
}
