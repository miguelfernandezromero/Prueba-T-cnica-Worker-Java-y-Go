package com.apex.prueba.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.apex.prueba.entity.FailedOrderEntity;
import com.apex.prueba.model.OrderMessage;
import com.apex.prueba.repository.FailedOrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class FailedOrderService {
    private final FailedOrderRepository failedOrderRepository;

    public Mono<Void> saveFailedOrder(OrderMessage order, String reason) {
        FailedOrderEntity entity = FailedOrderEntity.builder()
                .orderId(order.getOrderId())
                .originalOrder(order)
                .reason(reason)
                .failedAt(LocalDateTime.now())
                .build();

        log.warn("Guardando pedido fallido: {} | Razón: {}", order.getOrderId(), reason);

        return failedOrderRepository.save(entity).then();
    }
}
