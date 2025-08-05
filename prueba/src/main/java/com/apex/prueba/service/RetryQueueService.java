package com.apex.prueba.service;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;

import com.apex.prueba.entity.FailedOrderEntity;
import com.apex.prueba.model.OrderMessage;
import com.apex.prueba.model.RetryOrder;
import com.apex.prueba.repository.FailedOrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetryQueueService {

    private static final int MAX_ATTEMPTS = 3;

    private final ReactiveRedisTemplate<String, RetryOrder> redisTemplate;
    private final FailedOrderRepository failedOrderRepository;

    public Mono<Void> scheduleRetry(OrderMessage order, int currentAttempts) {
        int nextAttempt = currentAttempts + 1;
        if (nextAttempt > MAX_ATTEMPTS) {
            log.warn("Pedido {} alcanzó el máximo de intentos. Marcado como fallido", order.getOrderId());

            FailedOrderEntity failed = FailedOrderEntity.builder()
                    .orderId(order.getOrderId())
                    .originalOrder(order)
                    .reason("Máximo número de reintentos alcanzado")
                    .attempts(currentAttempts)
                    .failedAt(LocalDateTime.now())
                    .build();

            return failedOrderRepository.save(failed)
                    .doOnSuccess(f -> log.info("Pedido fallido {} guardado en Mongo", f.getOrderId()))
                    .then();
        }

        Duration delay = Duration.ofSeconds((long) Math.pow(2, nextAttempt));
        order.setAttempts(currentAttempts + 1);
        RetryOrder retryOrder = new RetryOrder();
        retryOrder.setOrder(order);
        retryOrder.setAttempts(nextAttempt);

        String redisKey = "retry:" + order.getOrderId();

        log.info("Reintentando pedido {} en {}s (intento #{})", order.getOrderId(), delay.getSeconds(), nextAttempt);
        return redisTemplate.opsForValue()
                .set(redisKey, retryOrder, delay)
                .doOnSuccess(success -> log.info("Pedido {} guardado en Redis: {}", order.getOrderId(), success))
                .then();
    }

    public Mono<RetryOrder> getRetryOrder(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public Mono<Void> removeRetryKey(String key) {
        return redisTemplate.delete(key)
                .doOnNext(result -> {
                    if (result > 0) {
                        log.info("Clave {} eliminada de Redis después de reprocesar con éxito", key);
                    } else {
                        log.warn("No se eliminó la clave {}, puede que no existiera", key);
                    }
                })
                .then();
    }

    public Flux<String> findAllRetryKeys() {
        return redisTemplate.keys("retry:*");
    }
}
