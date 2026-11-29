package com.bytevault.payment.service;
import com.bytevault.payment.dto.PaymentRequest;
import com.bytevault.payment.entity.Payment;
import com.bytevault.payment.entity.PaymentStatus;
import com.bytevault.payment.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {
    @Mock PaymentRepository repository;
    private PaymentRequest request(boolean failure) {
        PaymentRequest request = new PaymentRequest();
        request.setOrderId(100L); request.setUserId(1L);
        request.setAmount(new BigDecimal("49.99")); request.setPaymentMethod("SIMULATED");
        request.setSimulateFailure(failure); return request;
    }
    @Test void savesSuccessfulPayment() {
        when(repository.findByOrderId(100L)).thenReturn(Optional.empty());
        when(repository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Payment result = new PaymentService(repository).processPayment(request(false));
        assertEquals(PaymentStatus.SUCCESS, result.getStatus());
        assertEquals(new BigDecimal("49.99"), result.getAmount());
        verify(repository).save(any(Payment.class));
    }
    @Test void returnsExistingPaymentForRepeatedOrder() {
        Payment existing = new Payment(); existing.setPaymentId(7L); existing.setOrderId(100L); existing.setStatus(PaymentStatus.SUCCESS);
        when(repository.findByOrderId(100L)).thenReturn(Optional.of(existing));
        Payment result = new PaymentService(repository).processPayment(request(false));
        assertSame(existing, result); verify(repository, never()).save(any(Payment.class));
    }
    @Test void savesSimulatedFailure() {
        when(repository.findByOrderId(100L)).thenReturn(Optional.empty());
        when(repository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Payment result = new PaymentService(repository).processPayment(request(true));
        assertEquals(PaymentStatus.FAILED, result.getStatus());
        assertEquals("Simulated payment failure", result.getFailureReason());
    }
}
