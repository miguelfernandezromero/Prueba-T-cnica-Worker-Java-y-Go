package com.apex.prueba.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderMessage {
	private String orderId;
	private String customerId;
	private Integer attempts = 0;
	private List<String> products;
}
