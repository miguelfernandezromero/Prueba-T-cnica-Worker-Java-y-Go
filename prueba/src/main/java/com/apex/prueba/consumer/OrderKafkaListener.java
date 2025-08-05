package com.apex.prueba.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.apex.prueba.model.OrderMessage;
import com.apex.prueba.service.OrderProcessorService;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class OrderKafkaListener {

    private final ObjectMapper objectMapper;
    private final OrderProcessorService orderProcessorService;

    public OrderKafkaListener(ObjectMapper objectMapper, OrderProcessorService orderProcessorService) {
        this.objectMapper = objectMapper;
        this.orderProcessorService = orderProcessorService;
    }

    @KafkaListener(topics = "order-topic", groupId = "order-worker")
    public void consume(String message) {
        try {
            OrderMessage order = objectMapper.readValue(message, OrderMessage.class);
            log.info("Mensaje recibido: {}", order.getOrderId());

            orderProcessorService.processOrder(order)
                .doOnError(error -> log.error("Error procesando pedido {}: {}", order.getOrderId(), error.getMessage()))
                .doOnSuccess(ignored -> log.info("Pedido {} procesado completamente", order.getOrderId()))
                .subscribe();

        } catch (Exception e) {
            log.error("Error al parsear el mensaje de Kafka: {}", e.getMessage());
        }
    }
}

