package ru.practicum.ewm.event.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import ru.practicum.ewm.event.model.Event;

import java.util.List;

@RequiredArgsConstructor
public class EventLimitRepositoryImpl implements EventLimitRepository {

    private final EntityManager entityManager;

    @Override
    public List<EventLimit> findLimits(Specification<Event> filters) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<EventLimit> query = builder.createQuery(EventLimit.class);
        Root<Event> event = query.from(Event.class);
        query.select(builder.construct(EventLimit.class, event.get("id"), event.get("participantLimit")))
                .where(filters.toPredicate(event, query, builder))
                .orderBy(builder.asc(event.get("eventDate")), builder.asc(event.get("id")));
        return entityManager.createQuery(query).getResultList();
    }
}
