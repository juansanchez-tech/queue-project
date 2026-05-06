package com.quee.processor.service;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.concurrent.BlockingQueue;

@Service
@Slf4j
public class ProductorService {
    private final BlockingQueue<Long> cola;

    public ProductorService(BlockingQueue<Long> cola, MeterRegistry registry) {
        this.cola = cola;

        // Registramos la métrica "sistema.cola.tamano" en Actuator
        Gauge.builder("sistema.cola.tamano", cola, Collection::size)
            .description("Tamaño actual de la cola Q(t)")
            .register(registry);
    }

    /**
     * Procesa la entrada de una nueva solicitud al sistema.
     * Representa el incremento de Q(t).
     */
    public boolean agregarSolicitudALaCola() {
        long tiempoEntrada = System.currentTimeMillis();
        boolean exito = cola.offer(tiempoEntrada);

        if (exito) {
            log.info("Solicitud encolada. Tamaño actual de Q(t): {}", cola.size());
        } else {
            log.warn("Capacidad de la cola excedida (Saturación)");
        }

        return exito;
    }

    public int obtenerTamanoCola() {
        return cola.size();
    }
}
