package ru.practicum.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class StatsClientConfiguration {

    @Bean
    StatsClient statsClient(DiscoveryClient discoveryClient,
                            @Value("${stats.server.id:stats-server}") String serviceId) {
        return new StatsClient(discoveryClient, serviceId);
    }
}
