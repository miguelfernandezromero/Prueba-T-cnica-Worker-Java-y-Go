package main

import (
	"context"
	"log"
	"retry-api/handlers"
	"time"

	"github.com/gin-gonic/gin"
	"go.mongodb.org/mongo-driver/mongo"
	"go.mongodb.org/mongo-driver/mongo/options"
)

func main() {
	// Conexión a MongoDB
	ctx, cancel := context.WithTimeout(context.Background(), 10*time.Second)
	defer cancel()

	client, err := mongo.Connect(ctx, options.Client().ApplyURI("mongodb://localhost:27017"))
	if err != nil {
		log.Fatal("Error conectando a MongoDB:", err)
	}

	db := client.Database("pedidos")
	failedOrderCollection := db.Collection("failed_orders")

	// Router Gin
	r := gin.Default()

	api := r.Group("/api")
	{
		api.GET("/customers/:id", handlers.GetCustomer)
		api.GET("/products/:id", handlers.GetProduct)

		// Nuevo endpoint de pedidos fallidos
		failedHandler := handlers.NewFailedOrderHandler(failedOrderCollection)
		api.GET("/failed-orders", failedHandler.GetFailedOrders)
	}

	log.Println("Servidor corriendo en http://localhost:9090")
	r.Run(":9090")
}
