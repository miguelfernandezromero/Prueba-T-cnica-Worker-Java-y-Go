package handlers

import (
	"net/http"
	"retry-api/models"

	"github.com/gin-gonic/gin"
)

func GetProduct(c *gin.Context) {
	id := c.Param("id")

	if id == "prod-error" {
		c.JSON(http.StatusNotFound, gin.H{"error": "Producto no encontrado"})
		return
	}

	product := models.Product{
		ID:    id,
		Name:  "Producto " + id,
		Price: 99.99,
	}

	c.JSON(http.StatusOK, product)
}
