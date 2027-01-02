package ru.practicum.ewm.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.practicum.ewm.user.dto.UserShortDto;

import java.util.List;

@FeignClient(name = "user-service")
public interface UserClient {

    @PostMapping("/internal/users/lookup")
    List<UserShortDto> findByIds(@RequestBody List<Long> ids);
}
