package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.AppointmentCancelRequest;
import com.hospital.hospital_management.dto.request.AppointmentRequest;
import com.hospital.hospital_management.dto.request.AppointmentRescheduleRequest;
import com.hospital.hospital_management.dto.response.AppointmentResponse;
import com.hospital.hospital_management.enums.AppointmentStatus;
import com.hospital.hospital_management.service.AppointmentService;
import com.hospital.hospital_management.util.ApiResponse;
import com.hospital.hospital_management.util.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointment", description = "Book, cancel, reschedule, confirm, and search appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @PreAuthorize("hasAuthority('APPOINTMENT_CREATE')")
    @Operation(summary = "Book a new appointment (auto-generates queue number)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> book(
            @Valid @RequestBody AppointmentRequest request) {
        AppointmentResponse response = appointmentService.book(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Appointment booked successfully", response));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('APPOINTMENT_DELETE') or hasAuthority('APPOINTMENT_UPDATE')")
    @Operation(summary = "Cancel an appointment")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancel(
            @PathVariable Long id, @RequestBody(required = false) AppointmentCancelRequest request) {
        AppointmentResponse response = appointmentService.cancel(id, request);
        return ResponseEntity.ok(ApiResponse.success("Appointment cancelled", response));
    }

    @PatchMapping("/{id}/reschedule")
    @PreAuthorize("hasAuthority('APPOINTMENT_UPDATE')")
    @Operation(summary = "Reschedule an appointment (recalculates queue number)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> reschedule(
            @PathVariable Long id, @Valid @RequestBody AppointmentRescheduleRequest request) {
        AppointmentResponse response = appointmentService.reschedule(id, request);
        return ResponseEntity.ok(ApiResponse.success("Appointment rescheduled", response));
    }

    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasAuthority('APPOINTMENT_UPDATE')")
    @Operation(summary = "Confirm a pending appointment")
    public ResponseEntity<ApiResponse<AppointmentResponse>> confirm(@PathVariable Long id) {
        AppointmentResponse response = appointmentService.confirm(id);
        return ResponseEntity.ok(ApiResponse.success("Appointment confirmed", response));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('APPOINTMENT_UPDATE')")
    @Operation(summary = "Mark appointment as completed (Doctor)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> complete(@PathVariable Long id) {
        AppointmentResponse response = appointmentService.complete(id);
        return ResponseEntity.ok(ApiResponse.success("Appointment marked as completed", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('APPOINTMENT_READ')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Appointment retrieved", appointmentService.getById(id)));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAuthority('APPOINTMENT_READ')")
    @Operation(summary = "Get all appointments for a specific patient")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(ApiResponse.success("Appointments retrieved", appointmentService.getByPatient(patientId)));
    }

    @GetMapping("/doctor/{doctorId}/schedule")
    @PreAuthorize("hasAuthority('APPOINTMENT_READ')")
    @Operation(summary = "Get doctor's appointment schedule for a specific date")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getDoctorSchedule(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.success("Doctor schedule retrieved",
                appointmentService.getByDoctorAndDate(doctorId, date)));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('APPOINTMENT_READ')")
    @Operation(summary = "Search/filter appointments with pagination")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> search(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "appointmentDate") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        PageResponse<AppointmentResponse> response =
                PageResponse.from(appointmentService.search(status, doctorId, patientId, date, pageable));

        return ResponseEntity.ok(ApiResponse.success("Search results", response));
    }
}