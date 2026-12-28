package ru.practicum.ewm.request;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.client.RequestClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class RequestGateway {

    private final RequestClient requestClient;

    // без request-service считаем, что подтвержденных заявок нет
    public Map<Long, Long> countConfirmed(List<Long> eventIds) {
        if (eventIds.isEmpty()) {
            return Map.of();
        }
        try {
            return requestClient.countConfirmed(eventIds);
        } catch (Exception e) {
            log.warn("request-service недоступен: {}", e.getMessage());
            return Map.of();
        }
    }
}
