# Prueba Técnica – Procesamiento de Pedidos con Reintentos y Enriquecimiento

Este proyecto contiene una solución completa para el procesamiento de pedidos utilizando:
- Spring Boot + WebFlux (Java)
- Go (API de enriquecimiento de clientes y productos)
- Kafka, MongoDB, Redis

## Estructura

### Java (Backend Reactor)
- **OrderKafkaListener**: Escucha los pedidos desde Kafka.
- **OrderProcessorService**: Orquesta la validación, enriquecimiento y persistencia.
- **RetryQueueService**: Maneja la lógica de reintentos con Redis.
- **RetryPollerService**: Escanea Redis periódicamente para reprocesar.
- **FailedOrderService / Repository**: Guarda pedidos fallidos en MongoDB.

### Go (API de enriquecimiento)
- **GET /api/customers/:id**
- **GET /api/products/:id**
- **GET /api/failed-orders**

MongoDB se usa como fuente compartida entre el backend Java y Go.

## Tecnologías

- Java 17, Spring Boot, WebFlux, Reactor
- Go 1.22, Gin, Fiber, Mongo Driver
- Kafka, Redis, MongoDB
- Docker (opcional)

## Ejecutar

### Backend Java
```bash
./mvnw spring-boot:run
```

### API en Go
```bash
go run main.go
```

### MongoDB
Asegúrate de tener MongoDB corriendo en:
```
mongodb://localhost:27017
```

## Recomendaciones

- Puedes usar Docker para MongoDB y Redis.
- Validar los reintentos observando logs de `RetryPollerService`.
- Agregar index en la colección `failed_orders` por `orderId`.

## Autor

Desarrollado como parte de una prueba técnica por **Miguel Fernandez Romero**