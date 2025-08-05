package com.apex.prueba.client;

import java.time.Duration;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import com.apex.prueba.model.CustomerResponse;

import io.netty.handler.timeout.ReadTimeoutException;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

@Slf4j
@Component
public class CustomerApiClient {
	private final WebClient webClient;

    public CustomerApiClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public Mono<CustomerResponse> getCustomerById(String customerId) {
        return webClient.get()
                .uri("/api/customers/{id}", customerId)
                .retrieve()
                .bodyToMono(CustomerResponse.class)
                .timeout(Duration.ofSeconds(10))
                .retryWhen(Retry.backoff(3, Duration.ofMillis(500))
                        .filter(this::isRetryable)
                        .onRetryExhaustedThrow((spec, signal) ->
                                new RuntimeException("API de cliente falló después de varios intentos")))
                .doOnError(err -> log.error("Error al obtener cliente {}: {}", customerId, err.getMessage()));
    }

    private boolean isRetryable(Throwable throwable) {
        return throwable instanceof WebClientRequestException
                || throwable instanceof ReadTimeoutException;
    }
}
