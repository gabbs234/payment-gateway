package com.ficmart.gateway;


/**
 * PaymentStatus
 */
public enum PaymentStatus {

        PENDING,
        AUTHORIZED,
        CAPTURED,
        VOIDED,
        FAILED,
        REFUNDED;

public boolean canTransitionTo(PaymentStatus next){
        if(this == PENDING){
          return next == AUTHORIZED || next == FAILED;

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

