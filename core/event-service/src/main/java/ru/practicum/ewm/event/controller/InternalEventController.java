package ru.practicum.ewm.event.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ru.practicum.ewm.event.dto.EventInternalDto;
import ru.practicum.ewm.event.repository.EventRepository;
import ru.practicum.ewm.exception.NotFoundException;

@RestController
@RequiredArgsConstructor
public class InternalEventController {

    private final EventRepository eventRepository;

    @GetMapping("/internal/events/{eventId}")
    public EventInternalDto get(@PathVariable("eventId") Long eventId) {
        return eventRepository.findById(eventId)
                .map(e -> new EventInternalDto(e.getId(), e.getInitiatorId(), e.getState(),
                        e.getParticipantLimit(), e.getRequestModeration()))
                .orElseThrow(() -> new NotFoundException("Event with id=" + eventId + " was not found"));
    }
}
