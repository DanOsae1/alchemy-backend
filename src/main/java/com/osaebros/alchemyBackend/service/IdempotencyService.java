package com.osaebros.alchemyBackend.service;

public interface IdempotencyService {

    boolean exists(String key);

    void save(String key, String orderId);

//    String getOrderId(String key);
}

