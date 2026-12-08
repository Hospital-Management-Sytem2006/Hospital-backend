package com.hospital.hospital_management.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PrescriptionRequest {

    @NotNull(message = "Medical record is required")
    private Long medicalRecordId;

    @NotEmpty(message = "At least one medicine item is required")
    private List<PrescriptionItemRequest> items;

    @Getter
    @Setter
    public static class PrescriptionItemRequest {
        @NotNull(message = "Medicine is required")
        private Long medicineId;

        @NotNull
        private String dose;

        @NotNull
        private String frequency;

        @NotNull
        private String duration;

        @NotNull
        private Integer quantity;
    }
}