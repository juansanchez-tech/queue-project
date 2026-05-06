package com.queue.generator.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@Slf4j
public class GeneradorService {
    @Value("${simulacion.lambda:5}")
    private double lambda;

    private final WebClient webClient;
    private volatile boolean corriendo = true;

    public GeneradorService(WebClient.Builder builder,
                            @Value("${productor.url}") String productorUrl) {
        this.webClient = builder.baseUrl(productorUrl).build();
    }

    @PostConstruct
    public void iniciar() {
        Thread generador = new Thread(() -> {
            while (corriendo) {
                try {
                    webClient.post()
                        .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/productor/solicitud")
                            .queryParam("lambda", lambda)
                            .build())
                        .retrieve()
                        .bodyToMono(String.class)
                        .subscribe(resp -> log.info("[Generador] λ={}/s | resp={}", lambda, resp));

                    Thread.sleep(Math.round(1000.0 / lambda));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        generador.setDaemon(true);
        generador.setName("generador-thread");
        generador.start();
    }

    // Cambia λ en caliente durante la demo
    public void setLambda(double nuevaLambda) {
        this.lambda = Math.max(1, nuevaLambda);
        log.info("[Generador] λ cambiado a {}/s", this.lambda);
    }

    public double getLambda() { return lambda; }
    public int getTamanoCola() { return 0; } // el productor tiene esta info
}
