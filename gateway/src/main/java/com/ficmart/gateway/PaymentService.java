package com.ficmart.gateway;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentService {

    public record AuthorizeRequest(
            String orderId,
            String customerId,
            long amountCents,
            String cardNumber,
            String cvv,
            int expiryMonth,
            int expiryYear) {}

    private final PaymentRepository repo;
    private final BankClient bank;

    public PaymentService(
            PaymentRepository repo,
            BankClient bank) {
        this.repo = repo;
        this.bank = bank;
    }

    public Payment authorize(AuthorizeRequest req) {
        String last4 = req.cardNumber().substring(
                req.cardNumber().length() - 4);

        // Step 1: write the PENDING receipt first
        Payment payment = repo.save(new Payment(
                req.orderId(),
                req.customerId(),
                req.amountCents(),
                last4));

        // Step 2: send the messenger to the bank
        Map<String, Object> body = Map.of(
                "card_number", req.cardNumber(),
                "cvv", req.cvv(),
                "expiry_month", req.expiryMonth(),
                "expiry_year", req.expiryYear(),
                "amount", req.amountCents());
            
                try {
            var reply = bank.authorize(
                    payment.getId().toString(), body);

            payment.setBankAuthorizationId(
                    reply.authorizationId());
            payment.transitionTo(PaymentStatus.AUTHORIZED);
            return repo.save(payment);

        } catch (Exceptions.BankRejectedException e) {
            // bank said no, and it's final
            payment.transitionTo(PaymentStatus.FAILED);
            repo.save(payment);
            throw e;
        }

    }
    // BankUnavailableException is not caught on purpose.
        // The receipt stays PENDING, and a later check
        // asks the bank what really happened.

    public Payment capture(UUID paymentId){
        Payment payment = repo.findById(paymentId)
        .orElseThrow(() -> new IllegalArgumentException(
                    "Payment not found"));
 if (!payment.getStatus()
            .canTransitionTo(PaymentStatus.CAPTURED)) {
        throw new IllegalStateException(
                "Cannot capture a payment that is "
                + payment.getStatus());
        
                }

    Map<String, Object> body = Map.of(
            "authorization_id",
            payment.getBankAuthorizationId(),
            "amount", payment.getAmountCents());

    var reply = bank.capture(
            "capture-" + payment.getId(), body);

    payment.setBankCaptureId(reply.captureId());
    payment.transitionTo(PaymentStatus.CAPTURED);
    return repo.save(payment);    
        }

}


        