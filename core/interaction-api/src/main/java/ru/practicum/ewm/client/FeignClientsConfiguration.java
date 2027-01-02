package ru.practicum.ewm.client;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

// клиенты включаются здесь один раз: гейтвеи стали @Component и нужны в каждом сервисе
@Configuration(proxyBeanMethods = false)
@EnableFeignClients(basePackageClasses = FeignClientsConfiguration.class)
public class FeignClientsConfiguration {
}
