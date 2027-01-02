package ru.practicum.ewm.client;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.event.dto.EventInternalDto;
import ru.practicum.ewm.exception.NotFoundException;
import ru.practicum.ewm.exception.ServiceUnavailableException;

@Component
@RequiredArgsConstructor
public class EventGateway {

    private final EventClient eventClient;

    public EventInternalDto require(Long eventId) {
        try {
            return eventClient.getById(eventId);
        } catch (FeignException.NotFound e) {
            throw new NotFoundException("Event with id=" + eventId + " was not found");
        } catch (Exception e) {
            throw new ServiceUnavailableException("event-service is unavailable", e);
        }
    }
}
