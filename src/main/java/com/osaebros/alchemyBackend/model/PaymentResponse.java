package com.osaebros.alchemyBackend.model;

import lombok.*;

@Builder
@AllArgsConstructor
@Getter
@NoArgsConstructor
@EqualsAndHashCode
public class PaymentResponse {

    String clientSecret;
}
