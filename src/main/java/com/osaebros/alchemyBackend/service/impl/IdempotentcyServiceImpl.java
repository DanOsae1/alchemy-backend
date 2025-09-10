package com.osaebros.alchemyBackend.service.impl;

import com.osaebros.alchemyBackend.service.IdempotencyService;

public class IdempotentcyServiceImpl implements IdempotencyService {

//        private final RedisTemplate<String, String> redisTemplate;

    @Override
    public boolean exists(String key) {
//            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        return false;
    }

    @Override
    public void save(String key, String orderId) {
//            redisTemplate.opsForValue().set(key, orderId);
    }

//        @Override
//        public String getOrderId(String key) {
//            return redisTemplate.opsForValue().get(key);
//        }
//    }
}
