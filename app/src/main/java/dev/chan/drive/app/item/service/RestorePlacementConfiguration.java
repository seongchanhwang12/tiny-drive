package dev.chan.drive.app.item.service;

import dev.chan.drive.app.item.domain.RestorePlacementPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class RestorePlacementConfiguration {

    @Bean
    public RestorePlacementPolicy restorePlacementPolicy() {
        return new RestorePlacementPolicy();
    }
}
