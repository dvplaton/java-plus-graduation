package ru.practicum.ewm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;
import ru.practicum.ewm.client.EventClient;
import ru.practicum.ewm.client.EventGateway;
import ru.practicum.ewm.client.UserClient;
import ru.practicum.ewm.client.UserGateway;

@SpringBootApplication
@EnableFeignClients(clients = {UserClient.class, EventClient.class})
@Import({UserGateway.class, EventGateway.class})
public class CommentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommentServiceApplication.class, args);
    }
}
