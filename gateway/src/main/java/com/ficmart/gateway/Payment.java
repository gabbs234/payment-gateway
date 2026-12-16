package com.ficmart.gateway;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
@Getter
@Entity
@Table(name = "payments")
public class Payment {
    @Id 
    private UUID id;

    @Column(name = "order_id", nullable = false)
    private String orderId;

    @Column (name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "amount_cents", nullable = false)
    private long amountCents;

    @Column(nullable = false)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(name = "card_last4")
    private String cardLast4;

    @Column(name = "bank_authorization_id")
    private String bankAuthorizationId;

    @Column(name = "bank_capture_id")
    private String bankCaptureId;

    @Column(name =  "bank_void_id")
    private String bankVoidId;

    @Column(name = "bank_refund_id")
    private String bankRefundId;

    @Column(name = "created_at" , nullable = false)
    private Instant createdAt;

     @Column(name = "authorized_at" )
    private Instant authorizedAt;

     @Column(name = "captured_at")
    private Instant capturedAt;

     @Column(name = "voided_at")
    private Instant voidedAt;


     @Column(name = "refunded_at")
    private Instant refundedAt;


    @Column(name = "updated_at" , nullable = false)
    private Instant updatedAt;
    
    protected Payment() {
        // JPA only
    }

    public  Payment(String orderId, String customerId, long amountCents, String cardLast4){
    this.id = UUID.randomUUID();
    this.orderId = orderId;
    this.customerId = customerId;
    this. amountCents = amountCents;
    this.cardLast4 = cardLast4;
    this.currency = "USD";
    this.status = PaymentStatus.PENDING;
    this.createdAt = Instant.now();
    this.updatedAt = this.createdAt;
}

public void transitionTo(PaymentStatus next){
    if(!status.canTransitionTo(next)){
        throw new IllegalStateException("Cannot move from " + status + " to " + next);
    }
    Instant now = Instant.now();
    switch (next) {
        case AUTHORIZED -> authorizedAt = now;
        case CAPTURED -> capturedAt = now;
        case VOIDED -> voidedAt = now;
        case REFUNDED -> refundedAt = now;
        default -> {}
            
    }
    this.status = next;
    this.updatedAt = now;
}

public UUID getId() { 
    return id;}

public String getCustomerId() {
    return customerId;
}

public long getAmountCents() {
    return amountCents;
}

public PaymentStatus getStatus() {
    return status;
}

public Instant getUpdatedAt() {
    return updatedAt;
}

public void setBankAuthorizationId(String bankAuthorizationId) {
    this.bankAuthorizationId = bankAuthorizationId;
}

public void setBankCaptureId(String bankCaptureId) {
    this.bankCaptureId = bankCaptureId;
}

public void setBankVoidId(String bankVoidId) {
    this.bankVoidId = bankVoidId;
}

public void setBankRefundId(String bankRefundId) {
    this.bankRefundId = bankRefundId;
}

}
