package com.ficmart.gateway;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table 
public class Payment {
    @Id 
    private UUID id;

    @Column(name = "order_id", nullable = false)
    private String orderId;

    @Column (name = "customer_id", nullable = false)
    private String customerId;


}
