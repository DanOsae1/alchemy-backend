package com.osaebros.alchemyBackend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequest {

    private Map<String, Long> items; // Map of drink names to quantities
    private String microControllerId;
    private long timestamp;

    // Additional fields and methods can be added as needed
}
