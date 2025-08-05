package com.apex.prueba.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.apex.prueba.model.OrderMessage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "failed_orders")
public class FailedOrderEntity {
    @Id
    private String id;

    private String orderId;
    private OrderMessage originalOrder;
    private String reason;
    private int attempts;
    private LocalDateTime failedAt;
}
