package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.request.BedRequest;
import com.hospital.hospital_management.dto.request.RoomRequest;
import com.hospital.hospital_management.dto.response.BedResponse;
import com.hospital.hospital_management.dto.response.RoomResponse;
import com.hospital.hospital_management.enums.BedStatus;

import java.util.List;
import java.util.Map;

public interface RoomService {

    RoomResponse createRoom(RoomRequest request);
    RoomResponse updateRoom(Long id, RoomRequest request);
    void deleteRoom(Long id);
    List<RoomResponse> getAllRooms();
    List<RoomResponse> getRoomsByDepartment(Long departmentId);

    BedResponse addBed(BedRequest request);
    BedResponse updateBedStatus(Long bedId, BedStatus status);
    void deleteBed(Long bedId);
    Map<BedStatus, Long> getBedAvailabilitySummary();
}