package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.response.InvoiceItemResponse;
import com.hospital.hospital_management.dto.response.InvoiceResponse;
import com.hospital.hospital_management.entity.Invoice;
import com.hospital.hospital_management.entity.InvoiceItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring", uses = {PatientMapper.class})
public interface InvoiceMapper {

    @Mapping(target = "appointmentId", source = "appointment.id")
    @Mapping(target = "paidAmount", ignore = true)   // computed in service (sum of payments)
    @Mapping(target = "balanceDue", ignore = true)   // computed in service
    InvoiceResponse toResponse(Invoice invoice);

    InvoiceItemResponse itemToResponse(InvoiceItem item);

    default InvoiceResponse toResponseWithPayments(Invoice invoice, BigDecimal paidAmount) {
        InvoiceResponse response = toResponse(invoice);
        response.setPaidAmount(paidAmount);
        response.setBalanceDue(invoice.getTotalAmount().subtract(paidAmount));
        return response;
    }
}