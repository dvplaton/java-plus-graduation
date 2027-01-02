package ru.practicum.ewm.comment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.ewm.client.EventGateway;
import ru.practicum.ewm.client.UserGateway;
import ru.practicum.ewm.comment.dto.CommentDto;
import ru.practicum.ewm.comment.dto.ModerateCommentRequest;
import ru.practicum.ewm.comment.dto.NewCommentDto;
import ru.practicum.ewm.event.dto.EventInternalDto;
import ru.practicum.ewm.event.model.EventState;
import ru.practicum.ewm.exception.ConflictException;
import ru.practicum.ewm.exception.NotFoundException;
import ru.practicum.ewm.exception.ServiceUnavailableException;
import ru.practicum.ewm.user.dto.UserShortDto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final EventGateway eventGateway;
    private final UserGateway userGateway;

    @Override
    @Transactional
    public CommentDto create(Long userId, Long eventId, NewCommentDto dto) {
        UserShortDto author = userGateway.require(userId);
        EventInternalDto event = eventGateway.require(eventId);

        if (event.state() != EventState.PUBLISHED) {
            throw new ConflictException("Event with id=" + eventId + " is not published");
        }

        Comment comment = Comment.builder()
                .text(dto.getText())
                .eventId(eventId)
                .authorId(userId)
                .status(CommentStatus.PENDING)
                .created(LocalDateTime.now())
                .build();
        return CommentMapper.toCommentDto(commentRepository.save(comment), author);
    }

    @Override
    @Transactional
    public CommentDto update(Long userId, Long commentId, NewCommentDto dto) {
        UserShortDto author = userGateway.require(userId);
        Comment comment = findCommentOrThrow(commentId);
        checkAuthor(comment, userId);

        // после правки снова на проверку
        comment.setText(dto.getText());
        comment.setStatus(CommentStatus.PENDING);
        comment.setUpdated(LocalDateTime.now());
        return CommentMapper.toCommentDto(comment, author);
    }

    @Override
    @Transactional
    public void deleteByAuthor(Long userId, Long commentId) {
        userGateway.require(userId);
        Comment comment = findCommentOrThrow(commentId);
        checkAuthor(comment, userId);
        commentRepository.delete(comment);
    }

    @Override
    public List<CommentDto> getUserComments(Long userId, int from, int size) {
        userGateway.checkIfAvailable(userId);
        return toDtos(commentRepository.findAllByAuthorId(userId, makePage(from, size)).getContent());
    }

    @Override
    public List<CommentDto> getEventComments(Long eventId, int from, int size) {
        // без event-service отдаем сохраненное: комментарии бывают только у опубликованных событий
        try {
            if (eventGateway.require(eventId).state() != EventState.PUBLISHED) {
                throw new NotFoundException("Event with id=" + eventId + " was not found");
            }
        } catch (ServiceUnavailableException e) {
            log.warn("Событие {} не проверено: {}", eventId, e.getMessage());
        }

        return toDtos(commentRepository
                .findAllByEventIdAndStatus(eventId, CommentStatus.PUBLISHED, makePage(from, size))
                .getContent());
    }

    @Override
    public CommentDto getPublished(Long commentId) {
        Comment comment = commentRepository.findByIdAndStatus(commentId, CommentStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Comment with id=" + commentId + " was not found"));
        return toDtos(List.of(comment)).getFirst();
    }

    @Override
    public List<CommentDto> getForAdmin(List<Long> users, List<Long> events, CommentStatus status,
                                        int from, int size) {
        return toDtos(commentRepository.findForAdmin(users, events, status, makePage(from, size)).getContent());
    }

    @Override
    @Transactional
    public CommentDto moderate(Long commentId, ModerateCommentRequest request) {
        Comment comment = findCommentOrThrow(commentId);

        // решать можно только по тем, что ждут проверки
        if (comment.getStatus() != CommentStatus.PENDING) {
            throw new ConflictException("Comment with id=" + commentId + " is not pending");
        }

        if (request.getAction() == ModerateCommentRequest.Action.PUBLISH) {
            comment.setStatus(CommentStatus.PUBLISHED);
        } else {
            comment.setStatus(CommentStatus.REJECTED);
        }
        return toDtos(List.of(comment)).getFirst();
    }

    @Override
    @Transactional
    public void deleteByAdmin(Long commentId) {
        Comment comment = findCommentOrThrow(commentId);
        commentRepository.delete(comment);
    }

    private Pageable makePage(int from, int size) {
        // from это сколько пропустить
        return PageRequest.of(from / size, size, Sort.by("id"));
    }

    private void checkAuthor(Comment comment, Long userId) {
        if (!comment.getAuthorId().equals(userId)) {
            throw new ConflictException("User with id=" + userId + " is not the author of comment");
        }
    }

    // авторы всей страницы запрашиваются одним вызовом
    private List<CommentDto> toDtos(List<Comment> comments) {
        Map<Long, UserShortDto> users = userGateway.findByIds(
                comments.stream().map(Comment::getAuthorId).toList());
        return comments.stream()
                .map(c -> CommentMapper.toCommentDto(c, UserGateway.orUnknown(users, c.getAuthorId())))
                .toList();
    }

    private Comment findCommentOrThrow(Long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Comment with id=" + commentId + " was not found"));
    }
}
