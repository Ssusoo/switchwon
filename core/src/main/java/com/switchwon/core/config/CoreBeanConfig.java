package com.switchwon.core.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class CoreBeanConfig {
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
