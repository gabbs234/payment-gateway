package com.ficmart.gateway;


import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;


    @RestController
    @RequestMapping("/payments")
public class PaymentController {
        public record PaymentResponse(
            UUID paymentId,
            String orderId,
            String customerId,
            long amountCents,
            PaymentStatus status
        ){
        static PaymentResponse from (Payment p) {
                return new PaymentResponse(
                p.getId(),
                p.getOrderId(),
                p.getCustomerId(),
                p.getAmountCents(),
                p.getStatus()
            );
        
        }      

  }

  private final PaymentService service;
  private final PaymentRepository repo;

  public PaymentController(
            PaymentService service,
            PaymentRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @PostMapping("/authorize")
    public ResponseEntity<PaymentResponse> authorize(
        @RequestBody
        PaymentService.AuthorizeRequest req) {
            Payment payment = service.authorize(req);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(PaymentResponse.from(payment));
    }

     @GetMapping("/order/{orderId}")
    public List<PaymentResponse> byOrder(
            @PathVariable String orderId) {
        return repo.findByOrderId(orderId).stream()
                .map(PaymentResponse::from)
                .toList();
    }

        @PostMapping("/{paymentId}/capture")
    public PaymentResponse capture(
            @PathVariable UUID paymentId) {
        Payment payment = service.capture(paymentId);
        return PaymentResponse.from(payment);
    }
}

