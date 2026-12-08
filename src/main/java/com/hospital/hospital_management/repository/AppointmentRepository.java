package com.hospital.hospital_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hospital.hospital_management.entity.Appointment;
import com.hospital.hospital_management.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long>, JpaSpecificationExecutor<Appointment> {

    List<Appointment> findByDoctorIdAndAppointmentDateBetween(
            Long doctorId, LocalDateTime start, LocalDateTime end);

    List<Appointment> findByPatientId(Long patientId);

    List<Appointment> findByStatus(AppointmentStatus status);

    @Query("SELECT COALESCE(MAX(a.queueNumber), 0) FROM Appointment a " +
           "WHERE a.doctor.id = :doctorId AND FUNCTION('DATE', a.appointmentDate) = FUNCTION('DATE', :date)")
    Integer findMaxQueueNumberForDoctorOnDate(@Param("doctorId") Long doctorId,
                                               @Param("date") LocalDateTime date);

    // Add this method inside AppointmentRepository interface
    @Query("SELECT FUNCTION('DATE', a.appointmentDate), COUNT(a) FROM Appointment a " +
        "WHERE a.appointmentDate BETWEEN :start AND :end " +
        "GROUP BY FUNCTION('DATE', a.appointmentDate) ORDER BY FUNCTION('DATE', a.appointmentDate)")
    List<Object[]> countAppointmentsGroupedByDate(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    @Query("SELECT COUNT(a) FROM Appointment a WHERE FUNCTION('DATE', a.appointmentDate) = CURRENT_DATE")
    long countTodayAppointments();
    long countByAppointmentDateBetween(LocalDateTime start, LocalDateTime end);
    Page<Appointment> findByPatient_FullNameContainingIgnoreCase(
        String fullName,
        Pageable pageable
    );
}