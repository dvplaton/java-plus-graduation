package ru.practicum.ewm.user;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.practicum.ewm.user.dto.UserShortDto;

import java.util.List;

// внутренний API, наружу через gateway не публикуется
@RestController
@RequiredArgsConstructor
public class InternalUserController {

    private final UserRepository userRepository;

    @PostMapping("/internal/users/lookup")
    public List<UserShortDto> findByIds(@RequestBody List<Long> ids) {
        return userRepository.findAllById(ids).stream()
                .map(UserMapper::toUserShortDto)
                .toList();
    }
}
