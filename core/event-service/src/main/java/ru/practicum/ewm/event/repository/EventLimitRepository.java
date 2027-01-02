package ru.practicum.ewm.event.repository;

import org.springframework.data.jpa.domain.Specification;
import ru.practicum.ewm.event.model.Event;

import java.util.List;

public interface EventLimitRepository {

    // только два столбца, без загрузки сущностей
    List<EventLimit> findLimits(Specification<Event> filters);
}
