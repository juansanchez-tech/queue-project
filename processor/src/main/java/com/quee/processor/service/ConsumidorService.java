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

    @Value("${simulacion.mu}")
    private double mu;

    public ConsumidorService(BlockingQueue<Long> cola) {
        this.cola = cola;
    }

    // Se ejecuta según la tasa mu.
    // Si mu = 3, se ejecuta cada 333ms (1000/3)
    @Scheduled(fixedDelayString = "${simulacion.mu-delay-ms}")
    public void procesarSolicitud() {
        Long tiempoLlegada = cola.poll(); // Saca el elemento más antiguo (First In, First Out)

        if (tiempoLlegada != null) {
            long tiempoEnEspera = System.currentTimeMillis() - tiempoLlegada;
            log.info(">>>> [Consumidor] Solicitud procesada. Esperó: {}ms. Q(t) restante: {}",
                tiempoEnEspera, cola.size());
        }
    }
}
