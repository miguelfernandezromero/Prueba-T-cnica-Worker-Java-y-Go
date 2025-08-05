package models

import "time"

type OrderMessage struct {
	OrderID    string   `json:"orderId" bson:"orderId"`
	CustomerID string   `json:"customerId" bson:"customerId"`
	Products   []string `json:"products" bson:"products"`
}

type FailedOrder struct {
	OrderID       string       `json:"orderId" bson:"orderId"`
	Attempts      int          `json:"attempts" bson:"attempts"`
	Reason        string       `json:"reason" bson:"reason"`
	FailedAt      time.Time    `json:"failedAt" bson:"failedAt"`
	OriginalOrder OrderMessage `json:"originalOrder" bson:"originalOrder"`
}
