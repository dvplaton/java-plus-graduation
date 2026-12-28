package ru.practicum.ewm.stats;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.client.StatsClient;
import ru.practicum.dto.EndpointHitDto;
import ru.practicum.dto.ViewStatsDto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatsFacade {

    private final StatsClient statsClient;

    // отказ статистики не ломает выдачу событий
    public void hit(String uri, String ip) {
        try {
            statsClient.hit(EndpointHitDto.builder()
                    .app("ewm-main-service")
                    .uri(uri)
                    .ip(ip)
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            log.warn("Просмотр не сохранен: {}", e.getMessage());
        }
    }

    public Map<String, Long> getViews(List<String> uris) {
        if (uris == null || uris.isEmpty()) {
            return Map.of();
        }
        try {
            List<ViewStatsDto> stats = statsClient.getStats(
                    LocalDateTime.of(1970, 1, 1, 0, 0),
                    LocalDateTime.now(),
                    uris,
                    true
            );
            return stats.stream()
                    .collect(Collectors.toMap(ViewStatsDto::getUri, ViewStatsDto::getHits));
        } catch (Exception e) {
            log.warn("Статистика недоступна: {}", e.getMessage());
            return Map.of();
        }
    }
}
