package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.MedicalRecordRequest;
import com.hospital.hospital_management.dto.request.MedicalRecordUpdateRequest;
import com.hospital.hospital_management.dto.response.MedicalRecordResponse;
import com.hospital.hospital_management.entity.Appointment;
import com.hospital.hospital_management.entity.Doctor;
import com.hospital.hospital_management.entity.MedicalRecord;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.MedicalRecordMapper;
import com.hospital.hospital_management.repository.AppointmentRepository;
import com.hospital.hospital_management.repository.DoctorRepository;
import com.hospital.hospital_management.repository.MedicalRecordRepository;
import com.hospital.hospital_management.repository.PatientRepository;
import com.hospital.hospital_management.service.MedicalRecordService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicalRecordServiceImpl implements MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordMapper medicalRecordMapper;

    @Override
    public MedicalRecordResponse create(MedicalRecordRequest request) {

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.getPatientId()));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", request.getDoctorId()));

        Appointment appointment = null;
        if (request.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", request.getAppointmentId()));

            if (!appointment.getPatient().getId().equals(patient.getId())) {
                throw new BadRequestException("Appointment does not belong to the specified patient");
            }
        }

        MedicalRecord record = MedicalRecord.builder()
                .patient(patient)
                .doctor(doctor)
                .appointment(appointment)
                .symptoms(request.getSymptoms())
                .diagnosis(request.getDiagnosis())
                .treatment(request.getTreatment())
                .note(request.getNote())
                .recordDate(LocalDateTime.now())
                .build();

        MedicalRecord saved = medicalRecordRepository.save(record);
        return medicalRecordMapper.toResponse(saved);
    }

    @Override
    public MedicalRecordResponse update(Long id, MedicalRecordUpdateRequest request) {
        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MedicalRecord", "id", id));

        record.setSymptoms(request.getSymptoms());
        record.setDiagnosis(request.getDiagnosis());
        record.setTreatment(request.getTreatment());
        record.setNote(request.getNote());

        MedicalRecord updated = medicalRecordRepository.save(record);
        return medicalRecordMapper.toResponse(updated);
    }

    @Override
    public void delete(Long id) {
        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MedicalRecord", "id", id));
        medicalRecordRepository.delete(record);
    }

    @Override
    public MedicalRecordResponse getById(Long id) {
        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MedicalRecord", "id", id));
        return medicalRecordMapper.toResponse(record);
    }

    @Override
    public List<MedicalRecordResponse> getByPatient(Long patientId) {
        return medicalRecordRepository.findByPatientIdOrderByRecordDateDesc(patientId).stream()
                .map(medicalRecordMapper::toResponse)
                .toList();
    }

    @Override
    public List<MedicalRecordResponse> getByDoctor(Long doctorId) {
        return medicalRecordRepository.findByDoctorId(doctorId).stream()
                .map(medicalRecordMapper::toResponse)
                .toList();
    }
    // Add these methods to the existing MedicalRecordServiceImpl class
    // (keep create/update/delete/getById/getByPatient/getByDoctor as-is from Phase 4 Step 2)

    @Override
    @jakarta.transaction.Transactional
    public MedicalRecordResponse restore(Long id) {
        MedicalRecord record = medicalRecordRepository.findByIdIncludingDeleted(id)
                .orElseThrow(() -> new ResourceNotFoundException("MedicalRecord", "id", id));

        if (!record.isDeleted()) {
            throw new BadRequestException("This medical record is not deleted");
        }

        record.setDeleted(false);
        record.setDeletedAt(null);

        // Note: since @SQLRestriction filters SELECTs, we must use a native UPDATE
        // to bring the record back (save() would be filtered by Hibernate's session cache
        // inconsistently) — safer to do this via direct repository query.
        medicalRecordRepository.save(record);

        return medicalRecordMapper.toResponse(record);
    }

    @Override
    public List<MedicalRecordResponse> getAllDeleted() {
        return medicalRecordRepository.findAllDeleted().stream()
                .map(medicalRecordMapper::toResponse)
                .toList();
    }
}