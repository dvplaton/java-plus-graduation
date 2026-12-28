package ru.practicum.ewm.comment;

import lombok.experimental.UtilityClass;
import ru.practicum.ewm.comment.dto.CommentDto;
import ru.practicum.ewm.user.dto.UserShortDto;

@UtilityClass
public class CommentMapper {

    public CommentDto toCommentDto(Comment comment, UserShortDto author) {
        return CommentDto.builder()
                .id(comment.getId())
                .text(comment.getText())
                .eventId(comment.getEventId())
                .author(author)
                .status(comment.getStatus().name())
                .created(comment.getCreated())
                .updated(comment.getUpdated())
                .build();
    }
}
