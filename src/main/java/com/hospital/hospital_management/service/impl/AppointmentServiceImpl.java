package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.AppointmentCancelRequest;
import com.hospital.hospital_management.dto.request.AppointmentRequest;
import com.hospital.hospital_management.dto.request.AppointmentRescheduleRequest;
import com.hospital.hospital_management.dto.response.AppointmentResponse;
import com.hospital.hospital_management.entity.Appointment;
import com.hospital.hospital_management.entity.Department;
import com.hospital.hospital_management.entity.Doctor;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.enums.AppointmentStatus;
import com.hospital.hospital_management.enums.NotificationType;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.AppointmentMapper;
import com.hospital.hospital_management.repository.AppointmentRepository;
import com.hospital.hospital_management.repository.DepartmentRepository;
import com.hospital.hospital_management.repository.DoctorRepository;
import com.hospital.hospital_management.repository.PatientRepository;
import com.hospital.hospital_management.service.AppointmentService;
import com.hospital.hospital_management.service.NotificationService;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final AppointmentMapper appointmentMapper;
    private final NotificationService notificationService;

    @Override
    public AppointmentResponse book(AppointmentRequest request) {

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.getPatientId()));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", request.getDoctorId()));

        if (!doctor.isActive()) {
            throw new BadRequestException("Doctor is currently inactive and cannot accept new appointments");
        }

        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));
        } else {
            department = doctor.getDepartment();
        }

        // Generate next queue number for this doctor on this date
        Integer maxQueue = appointmentRepository.findMaxQueueNumberForDoctorOnDate(
                doctor.getId(), request.getAppointmentDate());
        int nextQueueNumber = (maxQueue == null ? 0 : maxQueue) + 1;

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .department(department)
                .appointmentDate(request.getAppointmentDate())
                .queueNumber(nextQueueNumber)
                .reason(request.getReason())
                .status(AppointmentStatus.PENDING)
                .build();

        Appointment saved = appointmentRepository.save(appointment);

        // Notify patient if they have a portal account
        notifyIfLinked(patient, "Appointment Booked",
                String.format("Your appointment with Dr. %s is booked for %s. Queue number: %d",
                        doctor.getFullName(), request.getAppointmentDate(), nextQueueNumber));

        return appointmentMapper.toResponse(saved);
    }

    @Override
    public AppointmentResponse cancel(Long id, AppointmentCancelRequest request) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BadRequestException("Cannot cancel an already completed appointment");
        }
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BadRequestException("Appointment is already cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        if (request != null && request.getCancellationReason() != null) {
            appointment.setReason(appointment.getReason() + " [Cancelled: " + request.getCancellationReason() + "]");
        }

        Appointment updated = appointmentRepository.save(appointment);

        // ✅ Notify patient
        notifyIfLinked(updated.getPatient(), "Appointment Cancelled",
                String.format("Your appointment with Dr. %s on %s has been cancelled.",
                        updated.getDoctor().getFullName(), updated.getAppointmentDate().toLocalDate()));

        return appointmentMapper.toResponse(updated);
    }

    @Override
    public AppointmentResponse reschedule(Long id, AppointmentRescheduleRequest request) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));

        if (appointment.getStatus() == AppointmentStatus.COMPLETED
                || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BadRequestException("Cannot reschedule a " + appointment.getStatus() + " appointment");
        }

        // Recalculate queue number for the new date
        Integer maxQueue = appointmentRepository.findMaxQueueNumberForDoctorOnDate(
                appointment.getDoctor().getId(), request.getNewAppointmentDate());
        int nextQueueNumber = (maxQueue == null ? 0 : maxQueue) + 1;

        appointment.setAppointmentDate(request.getNewAppointmentDate());
        appointment.setQueueNumber(nextQueueNumber);
        appointment.setStatus(AppointmentStatus.PENDING);
        if (request.getReason() != null) {
            appointment.setReason(request.getReason());
        }

        Appointment updated = appointmentRepository.save(appointment);

        // ✅ Notify patient
        notifyIfLinked(updated.getPatient(), "Appointment Rescheduled",
                String.format("Your appointment with Dr. %s has been rescheduled to %s. New queue number: %d",
                        updated.getDoctor().getFullName(), request.getNewAppointmentDate(), nextQueueNumber));

        return appointmentMapper.toResponse(updated);
    }

    @Override
    public AppointmentResponse confirm(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new BadRequestException("Only PENDING appointments can be confirmed");
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        Appointment updated = appointmentRepository.save(appointment);

        // ✅ Notify patient
        notifyIfLinked(updated.getPatient(), "Appointment Confirmed",
                String.format("Your appointment with Dr. %s on %s has been confirmed.",
                        updated.getDoctor().getFullName(), updated.getAppointmentDate().toLocalDate()));

        return appointmentMapper.toResponse(updated);
    }

    @Override
    public AppointmentResponse complete(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BadRequestException("Cannot complete a cancelled appointment");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        Appointment updated = appointmentRepository.save(appointment);
        return appointmentMapper.toResponse(updated);
        // ℹ️ Complete មិនចាំបាច់ Notify ទេ — Patient ស្ថិតនៅ Hospital រួចហើយពេលនេះ
    }

    @Override
    public AppointmentResponse getById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));
        return appointmentMapper.toResponse(appointment);
    }

    @Override
    public List<AppointmentResponse> getByPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(appointmentMapper::toResponse)
                .toList();
    }

    @Override
    public List<AppointmentResponse> getByDoctorAndDate(Long doctorId, LocalDate date) {
        LocalDateTime start = LocalDateTime.of(date, LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);

        return appointmentRepository.findByDoctorIdAndAppointmentDateBetween(doctorId, start, end).stream()
                .map(appointmentMapper::toResponse)
                .toList();
    }

    @Override
    public Page<AppointmentResponse> search(AppointmentStatus status, Long doctorId, Long patientId,
                                              LocalDate date, Pageable pageable) {

        Specification<Appointment> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (doctorId != null) {
                predicates.add(cb.equal(root.get("doctor").get("id"), doctorId));
            }
            if (patientId != null) {
                predicates.add(cb.equal(root.get("patient").get("id"), patientId));
            }
            if (date != null) {
                LocalDateTime start = LocalDateTime.of(date, LocalTime.MIN);
                LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);
                predicates.add(cb.between(root.get("appointmentDate"), start, end));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return appointmentRepository.findAll(spec, pageable)
                .map(appointmentMapper::toResponse);
    }

    @Override
    public long countTodayAppointments() {
        return appointmentRepository.countTodayAppointments();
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
                    NotificationType.APPOINTMENT_REMINDER
            );
        }
    }
}