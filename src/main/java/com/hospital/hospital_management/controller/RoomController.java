package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.request.BedRequest;
import com.hospital.hospital_management.dto.request.RoomRequest;
import com.hospital.hospital_management.dto.response.BedResponse;
import com.hospital.hospital_management.dto.response.RoomResponse;
import com.hospital.hospital_management.enums.BedStatus;
import com.hospital.hospital_management.service.RoomService;
import com.hospital.hospital_management.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
@Tag(name = "Room & Bed", description = "Room and bed management for admissions")
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    @PreAuthorize("hasAuthority('ROOM_MANAGE')")
    public ResponseEntity<ApiResponse<RoomResponse>> createRoom(@Valid @RequestBody RoomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Room created", roomService.createRoom(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROOM_MANAGE')")
    public ResponseEntity<ApiResponse<RoomResponse>> updateRoom(
            @PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Room updated", roomService.updateRoom(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROOM_MANAGE')")
    public ResponseEntity<ApiResponse<Void>> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.ok(ApiResponse.success("Room deleted", null));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROOM_MANAGE') or hasAuthority('ADMISSION_MANAGE')")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getAllRooms() {
        return ResponseEntity.ok(ApiResponse.success("Rooms retrieved", roomService.getAllRooms()));
    }

    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasAuthority('ROOM_MANAGE') or hasAuthority('ADMISSION_MANAGE')")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getByDepartment(@PathVariable Long departmentId) {
        return ResponseEntity.ok(ApiResponse.success("Rooms retrieved", roomService.getRoomsByDepartment(departmentId)));
    }

    @PostMapping("/beds")
    @PreAuthorize("hasAuthority('BED_MANAGE')")
    public ResponseEntity<ApiResponse<BedResponse>> addBed(@Valid @RequestBody BedRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Bed added", roomService.addBed(request)));
    }

    @PatchMapping("/beds/{bedId}/status")
    @PreAuthorize("hasAuthority('BED_MANAGE') or hasAuthority('ADMISSION_MANAGE')")
    public ResponseEntity<ApiResponse<BedResponse>> updateBedStatus(
            @PathVariable Long bedId, @RequestParam BedStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Bed status updated", roomService.updateBedStatus(bedId, status)));
    }

    @DeleteMapping("/beds/{bedId}")
    @PreAuthorize("hasAuthority('BED_MANAGE')")
    public ResponseEntity<ApiResponse<Void>> deleteBed(@PathVariable Long bedId) {
        roomService.deleteBed(bedId);
        return ResponseEntity.ok(ApiResponse.success("Bed deleted", null));
    }

    @GetMapping("/beds/availability-summary")
    @PreAuthorize("hasAuthority('DASHBOARD_VIEW') or hasAuthority('ADMISSION_MANAGE')")
    public ResponseEntity<ApiResponse<Map<BedStatus, Long>>> getBedAvailabilitySummary() {
        return ResponseEntity.ok(ApiResponse.success("Bed summary retrieved", roomService.getBedAvailabilitySummary()));
    }
}