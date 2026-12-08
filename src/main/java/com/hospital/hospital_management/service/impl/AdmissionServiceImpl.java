package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.AdmissionRequest;
import com.hospital.hospital_management.dto.response.AdmissionResponse;
import com.hospital.hospital_management.entity.Admission;
import com.hospital.hospital_management.entity.Bed;
import com.hospital.hospital_management.entity.Doctor;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.enums.AdmissionStatus;
import com.hospital.hospital_management.enums.BedStatus;
import com.hospital.hospital_management.enums.NotificationType;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.AdmissionMapper;
import com.hospital.hospital_management.repository.AdmissionRepository;
import com.hospital.hospital_management.repository.BedRepository;
import com.hospital.hospital_management.repository.DoctorRepository;
import com.hospital.hospital_management.repository.PatientRepository;
import com.hospital.hospital_management.service.AdmissionService;
import com.hospital.hospital_management.service.NotificationService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AdmissionServiceImpl implements AdmissionService {

    private final AdmissionRepository admissionRepository;
    private final PatientRepository patientRepository;
    private final BedRepository bedRepository;
    private final DoctorRepository doctorRepository;
    private final AdmissionMapper admissionMapper;
    private final NotificationService notificationService;

    @Override
    public AdmissionResponse admit(AdmissionRequest request) {

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.getPatientId()));

        Bed bed = bedRepository.findById(request.getBedId())
                .orElseThrow(() -> new ResourceNotFoundException("Bed", "id", request.getBedId()));

        if (bed.getStatus() != BedStatus.AVAILABLE) {
            throw new BadRequestException("Bed " + bed.getBedNumber() + " is not available (status: " + bed.getStatus() + ")");
        }

        Doctor doctor = null;
        if (request.getDoctorId() != null) {
            doctor = doctorRepository.findById(request.getDoctorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", request.getDoctorId()));
        }

        Admission admission = Admission.builder()
                .patient(patient)
                .bed(bed)
                .doctor(doctor)
                .admissionDate(LocalDateTime.now())
                .status(AdmissionStatus.ADMITTED)
                .build();

        Admission saved = admissionRepository.save(admission);

        bed.setStatus(BedStatus.OCCUPIED);
        bedRepository.save(bed);

        // ✅ Notify patient
        notifyIfLinked(patient, "Admission Confirmed",
                String.format("You have been admitted to Bed %s.", bed.getBedNumber()));

        return admissionMapper.toResponse(saved);
    }

    @Override
    public AdmissionResponse discharge(Long id) {
        Admission admission = admissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admission", "id", id));

        if (admission.getStatus() == AdmissionStatus.DISCHARGED) {
            throw new BadRequestException("Patient is already discharged");
        }

        admission.setStatus(AdmissionStatus.DISCHARGED);
        admission.setDischargeDate(LocalDateTime.now());
        Admission updated = admissionRepository.save(admission);

        Bed bed = admission.getBed();
        bed.setStatus(BedStatus.AVAILABLE);
        bedRepository.save(bed);

        // ✅ Notify patient
        notifyIfLinked(admission.getPatient(), "Discharged",
                "You have been discharged. Thank you for choosing our hospital.");

        return admissionMapper.toResponse(updated);
    }

    @Override
    public AdmissionResponse transferBed(Long id, Long newBedId) {
        Admission admission = admissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admission", "id", id));

        if (admission.getStatus() != AdmissionStatus.ADMITTED) {
            throw new BadRequestException("Can only transfer beds for currently admitted patients");
        }

        Bed newBed = bedRepository.findById(newBedId)
                .orElseThrow(() -> new ResourceNotFoundException("Bed", "id", newBedId));

        if (newBed.getStatus() != BedStatus.AVAILABLE) {
            throw new BadRequestException("Target bed " + newBed.getBedNumber() + " is not available");
        }

        Bed oldBed = admission.getBed();
        oldBed.setStatus(BedStatus.AVAILABLE);
        bedRepository.save(oldBed);

        newBed.setStatus(BedStatus.OCCUPIED);
        bedRepository.save(newBed);

        admission.setBed(newBed);
        admission.setStatus(AdmissionStatus.TRANSFERRED);
        Admission updated = admissionRepository.save(admission);

        // Re-set to ADMITTED after transfer record is logged (TRANSFERRED is a transient marker)
        updated.setStatus(AdmissionStatus.ADMITTED);
        updated = admissionRepository.save(updated);

        // ✅ Notify patient
        notifyIfLinked(admission.getPatient(), "Bed Transferred",
                String.format("You have been transferred to Bed %s.", newBed.getBedNumber()));

        return admissionMapper.toResponse(updated);
    }

    @Override
    public AdmissionResponse getById(Long id) {
        Admission admission = admissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admission", "id", id));
        return admissionMapper.toResponse(admission);
    }

    @Override
    public List<AdmissionResponse> getByPatient(Long patientId) {
        return admissionRepository.findByPatientId(patientId).stream()
                .map(admissionMapper::toResponse)
                .toList();
    }

    @Override
    public List<AdmissionResponse> getActiveAdmissions() {
        return admissionRepository.findByStatus(AdmissionStatus.ADMITTED).stream()
                .map(admissionMapper::toResponse)
                .toList();
    }

    /**
     * Sends a notification only if the patient has a linked User account.
     * Walk-in patients without a login are silently skipped.
     */
        private void notifyIfLinked(Patient patient, String title, String message) {
        if (patient.getUser() != null) {   // ✅ ត្រូវនឹង nullable @OneToOne
            notificationService.notifyUser(
                    patient.getUser().getId(),
                    title,
                    message,
                    NotificationType.ADMISSION_UPDATE
            );
        }
    }
}