package com.quee.processor.controller;

import com.quee.processor.service.ConsumidorService;
import com.quee.processor.service.ProductorService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/productor")
public class ProductorController {

    private final ProductorService productorService;
    private final ConsumidorService consumidorService;

    @Value("${simulacion.lambda}")
    private double lambda;

    @Autowired
    public ProductorController(ProductorService productorService, ConsumidorService consumidorService)
    {
        this.productorService = productorService;
        this.consumidorService = consumidorService;
    }

    @PostMapping("/solicitud")
    public ResponseEntity<String> recibirSolicitud(
        @RequestParam(name = "lambda", required = false) Double lambdaRecibida) {

        // Si el generador envió su lambda, usamos esa. Si no, usamos la local.
        double lambdaActual = (lambdaRecibida != null) ? lambdaRecibida : this.lambda;

        boolean procesada = productorService.agregarSolicitudALaCola();

        if (procesada) {
            return ResponseEntity.ok("Solicitud registrada (λ actual=" + lambdaActual + "). " +
                "Q(t) actual: " + productorService.obtenerTamanoCola());
        } else {
            return ResponseEntity.status(503).body("Error: Sistema saturado");
        }
    }

    @GetMapping("/estado")
    public ResponseEntity<Map<String, Object>> verEstadoCola() {
        Map<String, Object> estado = new HashMap<>();

        estado.put("cola_actual_L", productorService.obtenerTamanoCola());
        estado.put("lambda_configurada", lambda);
        // Aquí podrías añadir más variables del modelo más adelante
        return ResponseEntity.ok(estado);
    }

    // Escenario 1 — saturación: mu-delay alto = procesa lento = cola crece
    // Escenario 2 — estable:    mu-delay bajo = procesa rápido = cola se vacía
    @PostMapping("/mu")
    public ResponseEntity<String> cambiarMu(@RequestParam long delayMs) {
        consumidorService.setDelay(delayMs);
        return ResponseEntity.ok("μ delay actualizado a " + delayMs + "ms");
    }
}
