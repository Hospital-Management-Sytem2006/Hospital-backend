package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.config.AppProperties;
import com.hospital.hospital_management.dto.request.LaboratoryRequest;
import com.hospital.hospital_management.dto.response.LaboratoryResponse;
import com.hospital.hospital_management.entity.*;
import com.hospital.hospital_management.enums.LabTestStatus;
import com.hospital.hospital_management.enums.NotificationType;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.LaboratoryMapper;
import com.hospital.hospital_management.repository.*;
import com.hospital.hospital_management.service.LaboratoryService;
import com.hospital.hospital_management.service.NotificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class LaboratoryServiceImpl implements LaboratoryService {

    private final LaboratoryRepository laboratoryRepository;
    private final LaboratoryResultRepository laboratoryResultRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final LaboratoryMapper laboratoryMapper;
    private final NotificationService notificationService;
    private final AppProperties appProperties;

    @Override
    public LaboratoryResponse request(LaboratoryRequest request) {

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.getPatientId()));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", request.getDoctorId()));

        Laboratory laboratory = Laboratory.builder()
                .patient(patient)
                .doctor(doctor)
                .testType(request.getTestType())
                .requestDate(LocalDateTime.now())
                .status(LabTestStatus.REQUESTED)
                .build();

        Laboratory saved = laboratoryRepository.save(laboratory);

        // ✅ Notify patient — lab test requested
        notifyIfLinked(patient, "Lab Test Requested",
                String.format("Dr. %s has requested a %s test for you.",
                        doctor.getFullName(), request.getTestType()));

        return laboratoryMapper.toResponse(saved);
    }

    @Override
    public LaboratoryResponse updateStatus(Long id, LabTestStatus status) {
        Laboratory laboratory = laboratoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory", "id", id));

        if (laboratory.getStatus() == LabTestStatus.COMPLETED
                || laboratory.getStatus() == LabTestStatus.CANCELLED) {
            throw new BadRequestException("Cannot change status of a " + laboratory.getStatus() + " lab request");
        }

        laboratory.setStatus(status);
        Laboratory updated = laboratoryRepository.save(laboratory);
        return laboratoryMapper.toResponse(updated);
    }

    @Override
    public LaboratoryResponse uploadResult(Long id, String resultDetails, MultipartFile file, Long uploadedByUserId) {

        Laboratory laboratory = laboratoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory", "id", id));

        if (laboratory.getStatus() == LabTestStatus.CANCELLED) {
            throw new BadRequestException("Cannot upload result for a cancelled lab request");
        }

        User uploadedBy = userRepository.findById(uploadedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", uploadedByUserId));

        String fileUrl = null;
        if (file != null && !file.isEmpty()) {
            String contentType = file.getContentType();
            if (contentType == null || !contentType.equals("application/pdf")) {
                throw new BadRequestException("Only PDF files are allowed for lab results");
            }
            fileUrl = storeResultFile(id, file);
        }

        LaboratoryResult result = laboratoryResultRepository.findByLaboratoryId(id)
                .orElse(LaboratoryResult.builder().laboratory(laboratory).build());

        result.setResultDetails(resultDetails);
        if (fileUrl != null) {
            result.setResultFileUrl(fileUrl);
        }
        result.setUploadedBy(uploadedBy);
        result.setResultDate(LocalDateTime.now());

        laboratoryResultRepository.save(result);

        laboratory.setStatus(LabTestStatus.COMPLETED);
        Laboratory updatedLab = laboratoryRepository.save(laboratory);

        // Notify patient
        notifyIfLinked(laboratory.getPatient(), "Lab Result Ready",
                "Your " + laboratory.getTestType() + " result is now available.");

        return laboratoryMapper.toResponse(updatedLab);
    }

    private String storeResultFile(Long labId, MultipartFile file) {
        try {
            String uploadDir = appProperties.getFile().getUploadDir() + "/lab-results";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String fileName = "lab_" + labId + "_" + UUID.randomUUID() + ".pdf";
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath);

            return "/uploads/lab-results/" + fileName;
        } catch (IOException e) {
            throw new BadRequestException("Failed to upload lab result file: " + e.getMessage());
        }
    }

    @Override
    public LaboratoryResponse getById(Long id) {
        Laboratory laboratory = laboratoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory", "id", id));
        return laboratoryMapper.toResponse(laboratory);
    }

    @Override
    public List<LaboratoryResponse> getByPatient(Long patientId) {
        return laboratoryRepository.findByPatientId(patientId).stream()
                .map(laboratoryMapper::toResponse)
                .toList();
    }

    @Override
    public List<LaboratoryResponse> getByStatus(LabTestStatus status) {
        return laboratoryRepository.findByStatus(status).stream()
                .map(laboratoryMapper::toResponse)
                .toList();
    }

    /**
     * Sends a notification only if the patient has a linked User account.
     * Walk-in patients without a login are silently skipped.
     */
    private void notifyIfLinked(Patient patient, String title, String message) {
        if (patient.getUser() != null) {
            notificationService.notifyUser(
                    patient.getUser().getId(),
                    title,
                    message,
                    NotificationType.LAB_RESULT_READY
            );
        }
    }
}