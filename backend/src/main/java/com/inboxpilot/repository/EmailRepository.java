package com.inboxpilot.repository;

import com.inboxpilot.entity.Email;
import com.inboxpilot.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailRepository extends JpaRepository<Email, Long> {

    Page<Email> findByUserOrderByTimestampDesc(User user, Pageable pageable);

    @Query("SELECT e FROM Email e WHERE e.user = :user AND " +
           "(LOWER(e.subject) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.sender) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.body) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY e.timestamp DESC")
    Page<Email> searchEmails(@Param("user") User user, @Param("search") String search, Pageable pageable);

    @Query("SELECT e FROM Email e WHERE e.user = :user AND e.priority = :priority ORDER BY e.timestamp DESC")
    Page<Email> findByUserAndPriority(@Param("user") User user,
                                      @Param("priority") Email.Priority priority,
                                      Pageable pageable);

    long countByUser(User user);
    long countByUserAndPriority(User user, Email.Priority priority);
    long countByUserAndIsRead(User user, boolean isRead);
    long countByUserAndHasReply(User user, boolean hasReply);
}
