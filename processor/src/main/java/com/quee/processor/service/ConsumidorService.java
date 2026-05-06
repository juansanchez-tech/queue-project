package com.quee.processor.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.BlockingQueue;

@Service
@Slf4j
public class ConsumidorService {
    private final BlockingQueue<Long> cola;

    private volatile long delayMs;

    @Value("${simulacion.mu-delay-ms:200}")
    public void setDelayMs(long delayMs) {
        this.delayMs = delayMs;
    }

    public void setDelay(long newDelay) {
        this.delayMs = newDelay;
        log.info("[Consumidor] delay actualizado a {}ms", newDelay);
    }

    public ConsumidorService(BlockingQueue<Long> cola) {
        this.cola = cola;
    }

    // Se ejecuta según la tasa mu.
    // Si mu = 3, se ejecuta cada 333ms (1000/3)
    @Scheduled(fixedDelay = 50)
    public void procesarSolicitud() {
        Long tiempoLlegada = cola.poll();

        if (tiempoLlegada != null) {
            long W = System.currentTimeMillis() - tiempoLlegada;

            log.info("[Consumidor] W={}ms | Q(t)={}", W, cola.size());

            try {
                Thread.sleep(delayMs); // μ real controlado aquí
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
