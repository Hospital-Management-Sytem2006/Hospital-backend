package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.InvoiceItemRequest;
import com.hospital.hospital_management.dto.request.InvoiceRequest;
import com.hospital.hospital_management.dto.response.InvoiceResponse;
import com.hospital.hospital_management.entity.Appointment;
import com.hospital.hospital_management.entity.Invoice;
import com.hospital.hospital_management.entity.InvoiceItem;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.enums.NotificationType;
import com.hospital.hospital_management.enums.PaymentStatus;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.InvoiceMapper;
import com.hospital.hospital_management.repository.AppointmentRepository;
import com.hospital.hospital_management.repository.InvoiceRepository;
import com.hospital.hospital_management.repository.PatientRepository;
import com.hospital.hospital_management.repository.PaymentRepository;
import com.hospital.hospital_management.service.InvoiceService;
import com.hospital.hospital_management.service.NotificationService;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final InvoiceMapper invoiceMapper;
    private final NotificationService notificationService;

    @Override
    public InvoiceResponse create(InvoiceRequest request) {

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.getPatientId()));

        Appointment appointment = null;
        if (request.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", request.getAppointmentId()));
        }

        Invoice invoice = Invoice.builder()
                .patient(patient)
                .appointment(appointment)
                .status(PaymentStatus.UNPAID)
                .issuedDate(LocalDateTime.now())
                .items(new ArrayList<>())
                .build();

        BigDecimal total = BigDecimal.ZERO;
        List<InvoiceItem> items = new ArrayList<>();

        for (InvoiceItemRequest itemReq : request.getItems()) {
            BigDecimal subTotal = itemReq.getUnitPrice()
                    .multiply(BigDecimal.valueOf(itemReq.getQuantity()));

            InvoiceItem item = InvoiceItem.builder()
                    .invoice(invoice)
                    .description(itemReq.getDescription())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(itemReq.getUnitPrice())
                    .subTotal(subTotal)
                    .build();

            items.add(item);
            total = total.add(subTotal);
        }

        invoice.setItems(items);
        invoice.setTotalAmount(total);

        Invoice saved = invoiceRepository.save(invoice);

        // Notify patient
        if (patient.getUser() != null) {
            notificationService.notifyUser(
                    patient.getUser().getId(),
                    "Invoice Issued",
                    String.format("A new invoice of $%.2f has been issued for your visit.", total),
                    NotificationType.INVOICE_ISSUED
            );
        }

        return invoiceMapper.toResponseWithPayments(saved, BigDecimal.ZERO);
    }

    @Override
    public InvoiceResponse getById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", "id", id));

        BigDecimal paidAmount = sumPayments(invoice.getId());
        return invoiceMapper.toResponseWithPayments(invoice, paidAmount);
    }

    @Override
    public List<InvoiceResponse> getByPatient(Long patientId) {
        return invoiceRepository.findByPatientId(patientId).stream()
                .map(invoice -> invoiceMapper.toResponseWithPayments(invoice, sumPayments(invoice.getId())))
                .toList();
    }

    @Override
    public Page<InvoiceResponse> search(PaymentStatus status, Pageable pageable) {
        Specification<Invoice> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return invoiceRepository.findAll(spec, pageable)
                .map(invoice -> invoiceMapper.toResponseWithPayments(invoice, sumPayments(invoice.getId())));
    }

    @Override
    public BigDecimal getTotalRevenueBetween(LocalDateTime start, LocalDateTime end) {
        return invoiceRepository.sumRevenueBetween(start, end);
    }

    private BigDecimal sumPayments(Long invoiceId) {
        return paymentRepository.findByInvoiceId(invoiceId).stream()
                .map(com.hospital.hospital_management.entity.Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}