package com.apex.prueba.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RetryOrder {
    private OrderMessage order;
    private int attempts;
}
