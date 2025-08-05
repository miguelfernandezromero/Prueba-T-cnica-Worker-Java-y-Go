package com.apex.prueba.client;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
	 @Bean
	    public WebClient webClient(WebClient.Builder builder) {
	        return builder
	                //.baseUrl("https://a13adba7-53b3-4d59-9d8d-dc11b31ff1f2.mock.pstmn.io") mock postman
	                .baseUrl("http://localhost:9090")
	                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
	                .build();
	    }
}
