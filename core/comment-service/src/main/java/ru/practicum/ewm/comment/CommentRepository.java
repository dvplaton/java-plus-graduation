package ru.practicum.ewm.comment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    Page<Comment> findAllByEventIdAndStatus(Long eventId, CommentStatus status, Pageable pageable);

    Page<Comment> findAllByAuthorId(Long authorId, Pageable pageable);

    Optional<Comment> findByIdAndStatus(Long id, CommentStatus status);

    // пустой фильтр значит без фильтра
    @Query("""
            SELECT c FROM Comment c
            WHERE (:users IS NULL OR c.authorId IN :users)
              AND (:events IS NULL OR c.eventId IN :events)
              AND (:status IS NULL OR c.status = :status)
            """)
    Page<Comment> findForAdmin(@Param("users") List<Long> users,
                               @Param("events") List<Long> events,
                               @Param("status") CommentStatus status,
                               Pageable pageable);
}
