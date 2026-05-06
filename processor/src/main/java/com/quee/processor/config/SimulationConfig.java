package com.quee.processor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Configuration
public class SimulationConfig {
    // Esta es la representación física de Q(t) en tu código
    @Bean
    public BlockingQueue<Long> colaDeSolicitudes() {
        return new LinkedBlockingQueue<>();
    }
}
