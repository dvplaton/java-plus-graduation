package ru.practicum.ewm.request;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class InternalRequestController {

    private final RequestService requestService;

    @PostMapping("/internal/requests/confirmed")
    public Map<Long, Long> countConfirmed(@RequestBody List<Long> eventIds) {
        return requestService.getConfirmedCounts(eventIds);
    }
}
