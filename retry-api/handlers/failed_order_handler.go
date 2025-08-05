package handlers

import (
	"context"
	"log"
	"net/http"
	"retry-api/models"
	"time"

	"github.com/gin-gonic/gin"
	"go.mongodb.org/mongo-driver/bson"
	"go.mongodb.org/mongo-driver/mongo"
)

// Handler struct para inyectar la colección de MongoDB
type FailedOrderHandler struct {
	Collection *mongo.Collection
}

// Constructor del handler
func NewFailedOrderHandler(collection *mongo.Collection) *FailedOrderHandler {
	return &FailedOrderHandler{Collection: collection}
}

// GET /api/failed-orders
func (h *FailedOrderHandler) GetFailedOrders(c *gin.Context) {
	ctx, cancel := context.WithTimeout(context.Background(), 5*time.Second)
	defer cancel()

	cursor, err := h.Collection.Find(ctx, bson.M{})
	if err != nil {
		log.Printf("Error consultando la colección: %v", err)
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Error consultando pedidos fallidos"})
		return
	}
	defer cursor.Close(ctx)

	var failedOrders []models.FailedOrder
	if err := cursor.All(ctx, &failedOrders); err != nil {
		log.Printf("Error leyendo documentos: %v", err)
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Error procesando resultados"})
		return
	}

	c.JSON(http.StatusOK, failedOrders)
}
