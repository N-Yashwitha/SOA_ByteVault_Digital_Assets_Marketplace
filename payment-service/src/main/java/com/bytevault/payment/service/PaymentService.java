package com.bytevault.payment.service;
import com.bytevault.payment.dto.PaymentRequest;
import com.bytevault.payment.entity.Payment;
import com.bytevault.payment.entity.PaymentStatus;
import com.bytevault.payment.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.UUID;
@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    public PaymentService(PaymentRepository paymentRepository) { this.paymentRepository = paymentRepository; }
    @Transactional
    public Payment processPayment(PaymentRequest request) {
        // Idempotency: one payment record per order; repeated calls return the existing record.
        Payment existing = paymentRepository.findByOrderId(request.getOrderId()).orElse(null);
        if (existing != null) return existing;
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setUserId(request.getUserId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod().trim().toUpperCase());
        payment.setCreatedAt(LocalDateTime.now());
        payment.setTransactionReference("BV-PAY-" + UUID.randomUUID());
        // Simulated processor only. This does not charge money.
        if (request.isSimulateFailure()) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Simulated payment failure");
        } else {
            payment.setStatus(PaymentStatus.SUCCESS);
        }
        return paymentRepository.save(payment);
    }
    @Transactional
    public Payment refund(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only successful payments can be refunded");
        }
        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setUpdatedAt(LocalDateTime.now());
        return paymentRepository.save(payment);
    }
}
