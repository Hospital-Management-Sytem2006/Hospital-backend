package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.PaymentRequest;
import com.hospital.hospital_management.dto.response.PaymentResponse;
import com.hospital.hospital_management.entity.Invoice;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.entity.Payment;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.PaymentMethod;
import com.hospital.hospital_management.enums.PaymentStatus;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.mapper.PaymentMapper;
import com.hospital.hospital_management.repository.InvoiceRepository;
import com.hospital.hospital_management.repository.PaymentRepository;
import com.hospital.hospital_management.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private InvoiceRepository invoiceRepository;
    @Mock private UserRepository userRepository;
    @Mock private PaymentMapper paymentMapper;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Invoice invoice;
    private User receivedBy;

    @BeforeEach
    void setUp() {
        Patient patient = Patient.builder().fullName("John Doe").build();
        patient.setId(1L);

        invoice = Invoice.builder()
                .patient(patient)
                .totalAmount(BigDecimal.valueOf(100))
                .status(PaymentStatus.UNPAID)
                .build();
        invoice.setId(1L);

        receivedBy = User.builder().username("receptionist1").build();
        receivedBy.setId(2L);
    }

    @Test
    void recordPayment_shouldSetStatusPartial_whenPaymentLessThanTotal() {
        PaymentRequest request = new PaymentRequest();
        request.setInvoiceId(1L);
        request.setAmount(BigDecimal.valueOf(40));
        request.setPaymentMethod(PaymentMethod.CASH);

        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));
        when(userRepository.findById(2L)).thenReturn(Optional.of(receivedBy));
        when(paymentRepository.findByInvoiceId(1L)).thenReturn(List.of());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(paymentMapper.toResponse(any(Payment.class))).thenReturn(
                PaymentResponse.builder().id(1L).amount(BigDecimal.valueOf(40)).build());

        paymentService.recordPayment(request, 2L);

        assertThat(invoice.getStatus()).isEqualTo(PaymentStatus.PARTIAL);
        verify(invoiceRepository).save(invoice);
    }

    @Test
    void recordPayment_shouldSetStatusPaid_whenPaymentEqualsTotal() {
        PaymentRequest request = new PaymentRequest();
        request.setInvoiceId(1L);
        request.setAmount(BigDecimal.valueOf(100));
        request.setPaymentMethod(PaymentMethod.CARD);

        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));
        when(userRepository.findById(2L)).thenReturn(Optional.of(receivedBy));
        when(paymentRepository.findByInvoiceId(1L)).thenReturn(List.of());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(paymentMapper.toResponse(any(Payment.class))).thenReturn(
                PaymentResponse.builder().id(1L).amount(BigDecimal.valueOf(100)).build());

        paymentService.recordPayment(request, 2L);

        assertThat(invoice.getStatus()).isEqualTo(PaymentStatus.PAID);
    }

    @Test
    void recordPayment_shouldThrowBadRequestException_whenOverpaying() {
        PaymentRequest request = new PaymentRequest();
        request.setInvoiceId(1L);
        request.setAmount(BigDecimal.valueOf(150));
        request.setPaymentMethod(PaymentMethod.CASH);

        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));
        when(userRepository.findById(2L)).thenReturn(Optional.of(receivedBy));
        when(paymentRepository.findByInvoiceId(1L)).thenReturn(List.of());

        assertThatThrownBy(() -> paymentService.recordPayment(request, 2L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("exceeds");

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void recordPayment_shouldThrowBadRequestException_whenInvoiceAlreadyPaid() {
        invoice.setStatus(PaymentStatus.PAID);

        PaymentRequest request = new PaymentRequest();
        request.setInvoiceId(1L);
        request.setAmount(BigDecimal.valueOf(10));
        request.setPaymentMethod(PaymentMethod.CASH);

        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));

        assertThatThrownBy(() -> paymentService.recordPayment(request, 2L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already been fully paid");
    }

    @Test
    void recordPayment_shouldAccumulatePartialPayments_beforeCheckingOverpayment() {
        // Simulate an existing partial payment of $60 already made
        Payment existingPayment = Payment.builder().invoice(invoice).amount(BigDecimal.valueOf(60)).build();

        PaymentRequest request = new PaymentRequest();
        request.setInvoiceId(1L);
        request.setAmount(BigDecimal.valueOf(50));   // 60 + 50 = 110 > 100 total → should fail
        request.setPaymentMethod(PaymentMethod.CASH);

        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));
        when(userRepository.findById(2L)).thenReturn(Optional.of(receivedBy));
        when(paymentRepository.findByInvoiceId(1L)).thenReturn(List.of(existingPayment));

        assertThatThrownBy(() -> paymentService.recordPayment(request, 2L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("exceeds");
    }
}