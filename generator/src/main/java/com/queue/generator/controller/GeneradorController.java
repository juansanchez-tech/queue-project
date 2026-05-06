package com.queue.generator.controller;

import com.queue.generator.service.GeneradorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/generador")
public class GeneradorController {
    private final GeneradorService generadorService;

    public GeneradorController(GeneradorService generadorService) {
        this.generadorService = generadorService;
    }

    // Demo escenario 1 — saturación
    // POST /api/v1/generador/lambda?valor=15
    @PostMapping("/lambda")
    public ResponseEntity<String> cambiarLambda(@RequestParam double valor) {
        generadorService.setLambda(valor);
        return ResponseEntity.ok("λ actualizada a " + valor + "/s");
    }

    @GetMapping("/estado")
    public ResponseEntity<Map<String, Object>> estado() {
        return ResponseEntity.ok(Map.of(
            "lambda_actual", generadorService.getLambda(),
            "delay_ms",      Math.round(1000.0 / generadorService.getLambda())
        ));
    }
}
