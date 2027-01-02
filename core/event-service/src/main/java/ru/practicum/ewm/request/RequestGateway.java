package ru.practicum.ewm.request;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.client.RequestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class RequestGateway {

    private static final int BATCH_SIZE = 1000;

    private final RequestClient requestClient;

    // без request-service считаем, что подтвержденных заявок нет
    public Map<Long, Long> countConfirmed(List<Long> eventIds) {
        if (eventIds.isEmpty()) {
            return Map.of();
        }
        try {
            Map<Long, Long> counts = new HashMap<>();
            for (int from = 0; from < eventIds.size(); from += BATCH_SIZE) {
                counts.putAll(requestClient.countConfirmed(
                        eventIds.subList(from, Math.min(from + BATCH_SIZE, eventIds.size()))));
            }
            return counts;
        } catch (Exception e) {
            log.warn("request-service недоступен: {}", e.getMessage());
            return Map.of();
        }
    }
}
