package com.quee.processor.controller;

import com.quee.processor.service.ProductorService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/productor")
public class ProductorController {

    private final ProductorService productorService;

    @Value("${simulacion.lambda}")
    private double lambda;

    public ProductorController(ProductorService productorService) {
        this.productorService = productorService;
    }

    @PostMapping("/solicitud")
    public ResponseEntity<String> recibirSolicitud() {
        boolean procesada = productorService.agregarSolicitudALaCola();

        if (procesada) {
            return ResponseEntity.ok("Solicitud registrada (λ=" + lambda + "). " +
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
}
