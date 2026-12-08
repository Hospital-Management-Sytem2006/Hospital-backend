package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.AppointmentCancelRequest;
import com.hospital.hospital_management.dto.request.AppointmentRequest;
import com.hospital.hospital_management.dto.request.AppointmentRescheduleRequest;
import com.hospital.hospital_management.dto.response.AppointmentResponse;
import com.hospital.hospital_management.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {

    AppointmentResponse book(AppointmentRequest request);

    AppointmentResponse cancel(Long id, AppointmentCancelRequest request);

    AppointmentResponse reschedule(Long id, AppointmentRescheduleRequest request);

    AppointmentResponse confirm(Long id);

    AppointmentResponse complete(Long id);

    AppointmentResponse getById(Long id);

    List<AppointmentResponse> getByPatient(Long patientId);

    List<AppointmentResponse> getByDoctorAndDate(Long doctorId, LocalDate date);

    Page<AppointmentResponse> search(AppointmentStatus status, Long doctorId, Long patientId,
                                       LocalDate date, Pageable pageable);

    long countTodayAppointments();
}