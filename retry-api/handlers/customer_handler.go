package handlers

import (
	"net/http"
	"retry-api/models"

	"github.com/gin-gonic/gin"
)

func GetCustomer(c *gin.Context) {
	id := c.Param("id")

	// Puedes simular datos de acuerdo al ID
	if id == "cust-error" {
		c.JSON(http.StatusNotFound, gin.H{"error": "Cliente no encontrado"})
		return
	}

	customer := models.Customer{
		ID:     id,
		Name:   "John Doe",
		Active: id != "cust-inactive",
	}

	c.JSON(http.StatusOK, customer)
}
