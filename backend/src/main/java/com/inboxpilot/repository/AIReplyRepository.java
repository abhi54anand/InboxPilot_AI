package com.inboxpilot.repository;

import com.inboxpilot.entity.AIReply;
import com.inboxpilot.entity.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AIReplyRepository extends JpaRepository<AIReply, Long> {
    Optional<AIReply> findByEmail(Email email);
}
