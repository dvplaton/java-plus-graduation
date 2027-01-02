package ru.practicum.ewm.event.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.client.UserGateway;
import ru.practicum.ewm.event.dto.EventFullDto;
import ru.practicum.ewm.event.dto.EventShortDto;
import ru.practicum.ewm.event.model.Event;
import ru.practicum.ewm.request.RequestGateway;
import ru.practicum.ewm.user.dto.UserShortDto;

import java.util.List;
import java.util.Map;

// дополняет события данными других сервисов: по одному вызову на весь список
@Component
@RequiredArgsConstructor
public class EventDtoAssembler {

    private final EventMapper mapper;
    private final UserGateway userGateway;
    private final RequestGateway requestGateway;

    public List<EventShortDto> toShortDtos(List<Event> events, Map<String, Long> views) {
        Map<Long, UserShortDto> users = users(events);
        Map<Long, Long> confirmed = confirmed(events);
        return events.stream()
                .map(e -> mapper.toShortDto(e, views.getOrDefault("/events/" + e.getId(), 0L),
                        UserGateway.orUnknown(users, e.getInitiatorId()),
                        confirmed.getOrDefault(e.getId(), 0L)))
                .toList();
    }

    public List<EventFullDto> toFullDtos(List<Event> events, Map<String, Long> views) {
        Map<Long, UserShortDto> users = users(events);
        Map<Long, Long> confirmed = confirmed(events);
        return events.stream()
                .map(e -> mapper.toFullDto(e, views.getOrDefault("/events/" + e.getId(), 0L),
                        UserGateway.orUnknown(users, e.getInitiatorId()),
                        confirmed.getOrDefault(e.getId(), 0L)))
                .toList();
    }

    public EventFullDto toFullDto(Event event, Long views) {
        return toFullDtos(List.of(event), Map.of("/events/" + event.getId(), views)).getFirst();
    }

    private Map<Long, UserShortDto> users(List<Event> events) {
        return userGateway.findByIds(events.stream().map(Event::getInitiatorId).toList());
    }

    private Map<Long, Long> confirmed(List<Event> events) {
        return requestGateway.countConfirmed(events.stream().map(Event::getId).toList());
    }
}
