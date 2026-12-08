package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.response.PaymentResponse;
import com.hospital.hospital_management.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "invoiceId", source = "invoice.id")
    @Mapping(target = "receivedByName", source = "receivedBy.fullName")
    PaymentResponse toResponse(Payment payment);
}