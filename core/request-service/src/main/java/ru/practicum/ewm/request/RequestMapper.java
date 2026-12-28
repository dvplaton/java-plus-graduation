package ru.practicum.ewm.request;

import lombok.experimental.UtilityClass;
import ru.practicum.ewm.request.dto.ParticipationRequestDto;

import java.time.LocalDateTime;

@UtilityClass
public class RequestMapper {

    public ParticipationRequest toEntity(Long eventId, Long requesterId, RequestStatus status) {
        return ParticipationRequest.builder()
                .eventId(eventId)
                .requesterId(requesterId)
                .created(LocalDateTime.now())
                .status(status)
                .build();
    }

    public ParticipationRequestDto toDto(ParticipationRequest request) {
        return ParticipationRequestDto.builder()
                .id(request.getId())
                .event(request.getEventId())
                .requester(request.getRequesterId())
                .created(request.getCreated())
                .status(request.getStatus())
                .build();
    }
}
