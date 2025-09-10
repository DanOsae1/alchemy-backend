package com.osaebros.alchemyBackend.model;

import lombok.Getter;

@Getter
public enum OrderStatus {

    PENDING("PENDING"),
    PROCESSING("PROCESSING"),
    PAID("PAID"),
    READY_TO_DISPENSE("READY_TO_DISPENSE"),
    COMPLETED("COMPLETED"),
    FAILED("FAILED");

    private final String status;

    OrderStatus(String status) {
        this.status = status;
    }

    public static OrderStatus fromString(String status) {
        for (OrderStatus orderStatus : OrderStatus.values()) {
            if (orderStatus.status.equalsIgnoreCase(status)) {
                return orderStatus;
            }
        }
        throw new IllegalArgumentException("Unknown order status: " + status);
    }
}
