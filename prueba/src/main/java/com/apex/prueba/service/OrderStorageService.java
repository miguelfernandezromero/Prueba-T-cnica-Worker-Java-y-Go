package com.apex.prueba.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.apex.prueba.entity.OrderEntity;
import com.apex.prueba.entity.ProductEmbedded;
import com.apex.prueba.model.CustomerResponse;
import com.apex.prueba.model.OrderMessage;
import com.apex.prueba.model.ProductResponse;
import com.apex.prueba.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderStorageService {
	
	
	private final OrderRepository orderRepository;

    public Mono<Void> save(OrderMessage order, CustomerResponse customer, List<ProductResponse> products) {
    	
        List<ProductEmbedded> productList = products.stream()
                .map(p -> ProductEmbedded.builder()
                        .productId(p.getId())
                        .name(p.getName())
                        .price(p.getPrice())
                        .build())
                .collect(Collectors.toList());

        OrderEntity entity = OrderEntity.builder()
                .orderId(order.getOrderId())
                .customerId(customer.getId())
                .products(productList)
                .build();

        return orderRepository.save(entity)
                .doOnSuccess(o -> log.info("Pedido {} guardado correctamente", order.getOrderId()))
                .then(); 
    }
}
