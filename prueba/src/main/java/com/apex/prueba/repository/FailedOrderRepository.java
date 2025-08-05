package com.apex.prueba.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.apex.prueba.entity.FailedOrderEntity;

public interface FailedOrderRepository extends ReactiveMongoRepository<FailedOrderEntity, String> {
}
