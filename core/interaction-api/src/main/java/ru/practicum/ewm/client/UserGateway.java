package ru.practicum.ewm.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.exception.NotFoundException;
import ru.practicum.ewm.exception.ServiceUnavailableException;
import ru.practicum.ewm.user.dto.UserShortDto;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserGateway {

    private final UserClient userClient;

    // отображение: без user-service вернётся пустая карта
    public Map<Long, UserShortDto> findByIds(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        try {
            return userClient.findByIds(ids.stream().distinct().toList()).stream()
                    .collect(Collectors.toMap(UserShortDto::getId, Function.identity()));
        } catch (Exception e) {
            log.warn("user-service недоступен: {}", e.getMessage());
            return Map.of();
        }
    }

    // изменение: проверить пользователя
    public UserShortDto require(Long userId) {
        List<UserShortDto> users;
        try {
            users = userClient.findByIds(List.of(userId));
        } catch (Exception e) {
            throw new ServiceUnavailableException("user-service is unavailable", e);
        }
        return users.stream().findFirst()
                .orElseThrow(() -> new NotFoundException("User with id=" + userId + " was not found"));
    }

    // чтение: 404 для неизвестного пользователя, но без отказа, если сервис лежит
    public void checkIfAvailable(Long userId) {
        try {
            require(userId);
        } catch (ServiceUnavailableException e) {
            log.warn("Пользователь {} не проверен: {}", userId, e.getMessage());
        }
    }

    public static UserShortDto orUnknown(Map<Long, UserShortDto> users, Long userId) {
        UserShortDto user = users.get(userId);
        return user != null ? user : UserShortDto.builder().id(userId).name("Unknown").build();
    }
}
