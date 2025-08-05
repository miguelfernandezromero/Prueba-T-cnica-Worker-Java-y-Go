package com.apex.prueba.service;

import com.apex.prueba.client.CustomerApiClient;
import com.apex.prueba.client.ProductApiClient;
import com.apex.prueba.model.OrderMessage;
import com.apex.prueba.model.ProductResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderProcessorService {

    private final CustomerApiClient customerApiClient;
    private final ProductApiClient productApiClient;
    private final OrderStorageService orderStorageService;
    private final RetryQueueService retryQueueService; 

    public Mono<Boolean> processOrder(OrderMessage order) {
        log.info("Procesando pedido: {}", order.getOrderId());

        return customerApiClient.getCustomerById(order.getCustomerId())
                .flatMap(customer -> {
                    if (!customer.isActive()) {
                        log.warn("Cliente inactivo: {}", customer.getId());
                        return Mono.just(false); 
                    }

                    return enrichProducts(order.getProducts())
                            .flatMap(products -> {
                                if (products.size() != order.getProducts().size()) {
                                    log.warn("Productos incompletos. Pedido: {}", order.getOrderId());
                                    return Mono.just(false); 
                                }

                                return orderStorageService.save(order, customer, products)
                                        .thenReturn(true); 
                            });
                })
                .onErrorResume(e -> {
                    log.error("Error crítico al procesar pedido {}: {}", order.getOrderId(), e.getMessage());
                    System.out.println("OrderProcessorServi: " + order.getAttempts());
                    return retryQueueService.scheduleRetry(order, order.getAttempts())
                            .thenReturn(false); 
                });
    }


    private Mono<List<ProductResponse>> enrichProducts(List<String> productIds) {
        return Flux.fromIterable(productIds)
                .flatMap(productApiClient::getProductById)
                .filter(this::isValidProduct) 
                .collectList();
    }

    private boolean isValidProduct(ProductResponse product) {
        return product.getId() != null &&
               product.getName() != null &&
               product.getPrice() > 0;
    }
}
