package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.annotation.Auditable;
import com.hospital.hospital_management.dto.request.PaymentRequest;
import com.hospital.hospital_management.dto.response.PaymentResponse;
import com.hospital.hospital_management.entity.Invoice;
import com.hospital.hospital_management.entity.Payment;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.AuditAction;
import com.hospital.hospital_management.enums.PaymentStatus;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.PaymentMapper;
import com.hospital.hospital_management.repository.InvoiceRepository;
import com.hospital.hospital_management.repository.PaymentRepository;
import com.hospital.hospital_management.repository.UserRepository;
import com.hospital.hospital_management.service.PaymentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;
    private final PaymentMapper paymentMapper;

    @Override
    @Auditable(action = AuditAction.PAYMENT, entityName = "Payment")
    public PaymentResponse recordPayment(PaymentRequest request, Long receivedByUserId) {

        Invoice invoice = invoiceRepository.findById(request.getInvoiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", "id", request.getInvoiceId()));

        if (invoice.getStatus() == PaymentStatus.PAID) {
            throw new BadRequestException("This invoice has already been fully paid");
        }
        if (invoice.getStatus() == PaymentStatus.REFUNDED) {
            throw new BadRequestException("Cannot record payment on a refunded invoice");
        }

        User receivedBy = userRepository.findById(receivedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", receivedByUserId));

        BigDecimal alreadyPaid = paymentRepository.findByInvoiceId(invoice.getId()).stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal newTotalPaid = alreadyPaid.add(request.getAmount());

        if (newTotalPaid.compareTo(invoice.getTotalAmount()) > 0) {
            throw new BadRequestException(
                    "Payment amount exceeds the remaining balance. Balance due: " +
                            invoice.getTotalAmount().subtract(alreadyPaid));
        }

        Payment payment = Payment.builder()
                .invoice(invoice)
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .paymentDate(LocalDateTime.now())
                .receivedBy(receivedBy)
                .build();

        Payment saved = paymentRepository.save(payment);

        // Update invoice status based on new total paid
        if (newTotalPaid.compareTo(invoice.getTotalAmount()) == 0) {
            invoice.setStatus(PaymentStatus.PAID);
        } else {
            invoice.setStatus(PaymentStatus.PARTIAL);
        }
        invoiceRepository.save(invoice);

        return paymentMapper.toResponse(saved);
    }

    @Override
    public List<PaymentResponse> getByInvoice(Long invoiceId) {
        return paymentRepository.findByInvoiceId(invoiceId).stream()
                .map(paymentMapper::toResponse)
                .toList();
    }
}