package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.PrescriptionRequest;
import com.hospital.hospital_management.dto.response.PrescriptionResponse;
import com.hospital.hospital_management.entity.*;
import com.hospital.hospital_management.enums.NotificationType;
import com.hospital.hospital_management.exception.InsufficientStockException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.PrescriptionMapper;
import com.hospital.hospital_management.repository.MedicalRecordRepository;
import com.hospital.hospital_management.repository.MedicineRepository;
import com.hospital.hospital_management.repository.PrescriptionRepository;
import com.hospital.hospital_management.service.NotificationService;
import com.hospital.hospital_management.service.PrescriptionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PrescriptionServiceImpl implements PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final MedicineRepository medicineRepository;
    private final PrescriptionMapper prescriptionMapper;
    private final NotificationService notificationService;

    @Override
    public PrescriptionResponse create(PrescriptionRequest request) {

        MedicalRecord medicalRecord = medicalRecordRepository.findById(request.getMedicalRecordId())
                .orElseThrow(() -> new ResourceNotFoundException("MedicalRecord", "id", request.getMedicalRecordId()));

        Prescription prescription = Prescription.builder()
                .medicalRecord(medicalRecord)
                .doctor(medicalRecord.getDoctor())
                .patient(medicalRecord.getPatient())
                .prescriptionDate(LocalDateTime.now())
                .items(new ArrayList<>())
                .build();

        List<PrescriptionItem> items = new ArrayList<>();
        for (PrescriptionRequest.PrescriptionItemRequest itemReq : request.getItems()) {

            Medicine medicine = medicineRepository.findById(itemReq.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine", "id", itemReq.getMedicineId()));

            // Validate stock availability (reservation check — actual deduction happens at dispense time)
            if (medicine.getStock() < itemReq.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for " + medicine.getName() +
                                ". Available: " + medicine.getStock() + ", Requested: " + itemReq.getQuantity());
            }

            PrescriptionItem item = PrescriptionItem.builder()
                    .prescription(prescription)
                    .medicine(medicine)
                    .dose(itemReq.getDose())
                    .frequency(itemReq.getFrequency())
                    .duration(itemReq.getDuration())
                    .quantity(itemReq.getQuantity())
                    .build();

            items.add(item);
        }

        prescription.setItems(items);
        Prescription saved = prescriptionRepository.save(prescription);

        // Notify patient (portal account) that prescription is ready
        Patient patient = medicalRecord.getPatient();
        if (patient.getUser() != null) {
            notificationService.notifyUser(
                    patient.getUser().getId(),
                    "Prescription Ready",
                    "Dr. " + medicalRecord.getDoctor().getFullName() + " has issued a new prescription for you.",
                    NotificationType.PRESCRIPTION_READY
            );
        }

        return prescriptionMapper.toResponse(saved);
    }

    @Override
    public PrescriptionResponse getById(Long id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription", "id", id));
        return prescriptionMapper.toResponse(prescription);
    }

    @Override
    public List<PrescriptionResponse> getByPatient(Long patientId) {
        return prescriptionRepository.findByPatientId(patientId).stream()
                .map(prescriptionMapper::toResponse)
                .toList();
    }

    @Override
    public List<PrescriptionResponse> getByMedicalRecord(Long medicalRecordId) {
        return prescriptionRepository.findByMedicalRecordId(medicalRecordId).stream()
                .map(prescriptionMapper::toResponse)
                .toList();
    }

    @Override
    public byte[] generatePrescriptionPdf(Long id) {
        // Full PDF generation implementation comes in Phase 5 (Reports module — iText/OpenPDF)
        throw new UnsupportedOperationException("PDF generation will be implemented in Phase 5 (Reports Module)");
    }
}