package com.ficmart.gateway;


/**
 * PaymentStatus
 */
public enum PaymentStatus {

        PENDING,
        AUTHORIZED,
        CAPTURED,
        VOIDED,
        REFUNDED;

public boolean canTransitionTo(PaymentStatus next){
        if(this == PENDING){
          return next == AUTHORIZED;

        }
        if (this == AUTHORIZED){
            return next == CAPTURED || next == VOIDED;
        }
        if (this == CAPTURED){
            return next == REFUNDED;
        }
    return false;
}

}

