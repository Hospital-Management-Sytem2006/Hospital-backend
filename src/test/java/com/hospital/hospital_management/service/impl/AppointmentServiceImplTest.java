package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.AppointmentCancelRequest;
import com.hospital.hospital_management.dto.request.AppointmentRequest;
import com.hospital.hospital_management.dto.response.AppointmentResponse;
import com.hospital.hospital_management.entity.Appointment;
import com.hospital.hospital_management.entity.Department;
import com.hospital.hospital_management.entity.Doctor;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.enums.AppointmentStatus;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.mapper.AppointmentMapper;
import com.hospital.hospital_management.repository.AppointmentRepository;
import com.hospital.hospital_management.repository.DepartmentRepository;
import com.hospital.hospital_management.repository.DoctorRepository;
import com.hospital.hospital_management.repository.PatientRepository;
import com.hospital.hospital_management.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceImplTest {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private DoctorRepository doctorRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private AppointmentMapper appointmentMapper;
    @Mock private NotificationService notificationService;

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    private Patient patient;
    private Doctor doctor;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        Department department = Department.builder().name("Cardiology").build();
        department.setId(1L);

        patient = Patient.builder().fullName("John Doe").build();
        patient.setId(1L);

        doctor = Doctor.builder().fullName("Dr. Smith").department(department).active(true).build();
        doctor.setId(1L);

        appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .department(department)
                .appointmentDate(LocalDateTime.now().plusDays(1))
                .queueNumber(1)
                .status(AppointmentStatus.PENDING)
                .build();
        appointment.setId(1L);
    }

    @Test
    void book_shouldAssignQueueNumberOne_whenNoExistingAppointmentsForDoctorOnDate() {
        AppointmentRequest request = new AppointmentRequest();
        request.setPatientId(1L);
        request.setDoctorId(1L);
        request.setAppointmentDate(LocalDateTime.now().plusDays(1));

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findMaxQueueNumberForDoctorOnDate(eq(1L), any())).thenReturn(0);
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(appointmentMapper.toResponse(any(Appointment.class))).thenReturn(
                AppointmentResponse.builder().id(1L).queueNumber(1).build());

        AppointmentResponse result = appointmentService.book(request);

        assertThat(result.getQueueNumber()).isEqualTo(1);
    }

    @Test
    void book_shouldIncrementQueueNumber_whenAppointmentsAlreadyExistForDoctorOnDate() {
        AppointmentRequest request = new AppointmentRequest();
        request.setPatientId(1L);
        request.setDoctorId(1L);
        request.setAppointmentDate(LocalDateTime.now().plusDays(1));

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findMaxQueueNumberForDoctorOnDate(eq(1L), any())).thenReturn(5);
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(appointmentMapper.toResponse(any(Appointment.class))).thenReturn(
                AppointmentResponse.builder().id(1L).queueNumber(6).build());

        AppointmentResponse result = appointmentService.book(request);

        assertThat(result.getQueueNumber()).isEqualTo(6);
    }

    @Test
    void book_shouldThrowBadRequestException_whenDoctorIsInactive() {
        doctor.setActive(false);

        AppointmentRequest request = new AppointmentRequest();
        request.setPatientId(1L);
        request.setDoctorId(1L);
        request.setAppointmentDate(LocalDateTime.now().plusDays(1));

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));

        assertThatThrownBy(() -> appointmentService.book(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("inactive");

        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void cancel_shouldSucceed_whenStatusIsPending() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(appointmentMapper.toResponse(any(Appointment.class))).thenReturn(
                AppointmentResponse.builder().id(1L).status(AppointmentStatus.CANCELLED).build());

        AppointmentResponse result = appointmentService.cancel(1L, new AppointmentCancelRequest());

        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.CANCELLED);
    }

    @Test
    void cancel_shouldThrowBadRequestException_whenAlreadyCompleted() {
        appointment.setStatus(AppointmentStatus.COMPLETED);
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> appointmentService.cancel(1L, new AppointmentCancelRequest()))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("completed");
    }

    @Test
    void cancel_shouldThrowBadRequestException_whenAlreadyCancelled() {
        appointment.setStatus(AppointmentStatus.CANCELLED);
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> appointmentService.cancel(1L, new AppointmentCancelRequest()))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already cancelled");
    }

    @Test
    void confirm_shouldSucceed_whenStatusIsPending() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(appointmentMapper.toResponse(any(Appointment.class))).thenReturn(
                AppointmentResponse.builder().id(1L).status(AppointmentStatus.CONFIRMED).build());

        AppointmentResponse result = appointmentService.confirm(1L);

        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.CONFIRMED);
    }

    @Test
    void confirm_shouldThrowBadRequestException_whenStatusIsNotPending() {
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> appointmentService.confirm(1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("PENDING");
    }

    private static Long eq(Long value) { return org.mockito.ArgumentMatchers.eq(value); }
}