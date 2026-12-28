package ru.practicum.ewm.event.dto;

import ru.practicum.ewm.event.model.EventState;

// только поля для других сервисов
public record EventInternalDto(Long id, Long initiatorId, EventState state,
                               Integer participantLimit, Boolean requestModeration) {
}
