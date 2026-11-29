package com.bytevault.payment.controller;
import com.bytevault.payment.dto.PaymentRequest;
import com.bytevault.payment.entity.Payment;
import com.bytevault.payment.repository.PaymentRepository;
import com.bytevault.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;
    public PaymentController(PaymentService paymentService, PaymentRepository paymentRepository) {
        this.paymentService = paymentService;
        this.paymentRepository = paymentRepository;
    }
    @PostMapping("/process")
    public ResponseEntity<Payment> processPayment(@Valid @RequestBody PaymentRequest request) {
        // Payment processing is idempotent; this endpoint returns 200 for both new and repeated calls.
        return ResponseEntity.ok(paymentService.processPayment(request));
    }
    @GetMapping
    public List<Payment> getAllPayments() { return paymentRepository.findAll(); }
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment> getPaymentByOrderId(@PathVariable Long orderId) {
        return paymentRepository.findByOrderId(orderId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<Payment> refund(@PathVariable Long paymentId) {
        return ResponseEntity.ok(paymentService.refund(paymentId));
    }
}
