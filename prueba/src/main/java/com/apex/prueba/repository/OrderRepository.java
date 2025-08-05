package com.apex.prueba.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.apex.prueba.entity.OrderEntity;

public interface OrderRepository extends ReactiveMongoRepository<OrderEntity, String> {

}
