package com.apex.prueba.client;

import java.time.Duration;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import com.apex.prueba.model.ProductResponse;

import io.netty.handler.timeout.ReadTimeoutException;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

@Slf4j
@Component
public class ProductApiClient {
	 private final WebClient webClient;

	    public ProductApiClient(WebClient webClient) {
	        this.webClient = webClient;
	    }

	    public Mono<ProductResponse> getProductById(String productId) {
	        return webClient.get()
	                .uri("/api/products/{id}", productId)
	                .retrieve()
	                .bodyToMono(ProductResponse.class)
	                .timeout(Duration.ofSeconds(3))
	                .retryWhen(Retry.backoff(3, Duration.ofMillis(500))
	                        .filter(this::isRetryable)
	                        .onRetryExhaustedThrow((spec, signal) ->
	                                new RuntimeException("API de producto falló después de varios intentos")))
	                .doOnError(err -> log.error("Error al obtener producto {}: {}", productId, err.getMessage()));
	    }

	    private boolean isRetryable(Throwable throwable) {
	        return throwable instanceof WebClientRequestException
	                || throwable instanceof ReadTimeoutException;
	    }
}
