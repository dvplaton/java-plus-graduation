package ru.practicum.ewm.client;

import feign.Retryer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class FeignRetryConfiguration {

    // повтор при сетевых ошибках; внутренние вызовы только читают
    @Bean
    Retryer feignRetryer() {
        return new Retryer.Default(100, 500, 3);
    }
}
