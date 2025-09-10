package com.osaebros.alchemyBackend.entity;

import com.osaebros.alchemyBackend.model.OrderStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Entity
@Table(name = "orders")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    private long id;

    private String orderId;

    private String orderedBy;

    private String idempotencyKey;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items;

    private BigDecimal total;

    private BigDecimal subtotal;

    private BigDecimal tax;

    private String location;

    private OrderStatus status;
    private ZonedDateTime createdAt;

    private ZonedDateTime updatedAt;


    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            log.debug("Generating new orderId for the order");
            orderId = UUID.randomUUID().toString().replace("-", "").substring(0, 7);
            this.createdAt = ZonedDateTime.now();
            this.updatedAt = ZonedDateTime.now();
            this.status = OrderStatus.PENDING;
        }

        if ((subtotal == null || subtotal.compareTo(BigDecimal.ZERO) > 0) && items != null) {
            subtotal = items.stream()
                    .map(o -> o.getDrink().getPrice().multiply(BigDecimal.valueOf(o.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            tax = subtotal.multiply(BigDecimal.valueOf(0.2)).setScale(0, RoundingMode.HALF_UP);

            total = subtotal.add(tax).setScale(0, RoundingMode.HALF_UP);
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = ZonedDateTime.now();
    }
}
