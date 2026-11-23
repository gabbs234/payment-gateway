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
  ...  
}


}
