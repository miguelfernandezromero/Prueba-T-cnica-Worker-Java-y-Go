package com.apex.prueba.service;

import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.apex.prueba.model.RetryOrder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetryPollerService {

	private final RetryQueueService retryQueueService;
	private final OrderProcessorService orderProcessorService;

	@Scheduled(fixedDelay = 10000) // 10 segundos
	public void pollRetries() {
		// log.info("Escaneando pedidos en retry...");
		retryQueueService.findAllRetryKeys().flatMap(this::processRetry).subscribe();
	}

	private Mono<Void> processRetry(String key) {
		return retryQueueService.getRetryOrder(key).flatMap(retryOrder -> {
			log.info("Reprocesando pedido desde retry: {}", retryOrder.getOrder().getOrderId());
			retryOrder.getOrder().setAttempts(retryOrder.getAttempts());
			return orderProcessorService.processOrder(retryOrder.getOrder()).flatMap(success -> {
				if (success) {
					log.info("Pedido {} reprocesado con éxito, eliminando de Redis",
							retryOrder.getOrder().getOrderId());
					return retryQueueService.removeRetryKey(key);
				} else {
					log.warn("Pedido {} falló nuevamente, se mantiene en Redis", retryOrder.getOrder().getOrderId());
					return Mono.empty();
				}
			});
		}).onErrorResume(e -> {
			log.error("Error general al obtener o reprocesar retry: {}", e.getMessage());
			return Mono.empty();
		});
	}

}
