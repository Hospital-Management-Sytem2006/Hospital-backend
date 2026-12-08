package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.BedRequest;
import com.hospital.hospital_management.dto.request.RoomRequest;
import com.hospital.hospital_management.dto.response.BedResponse;
import com.hospital.hospital_management.dto.response.RoomResponse;
import com.hospital.hospital_management.entity.Bed;
import com.hospital.hospital_management.entity.Department;
import com.hospital.hospital_management.entity.Room;
import com.hospital.hospital_management.enums.BedStatus;
import com.hospital.hospital_management.exception.DuplicateResourceException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.RoomMapper;
import com.hospital.hospital_management.repository.BedRepository;
import com.hospital.hospital_management.repository.DepartmentRepository;
import com.hospital.hospital_management.repository.RoomRepository;
import com.hospital.hospital_management.service.RoomService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;
    private final DepartmentRepository departmentRepository;
    private final RoomMapper roomMapper;

    @Override
    public RoomResponse createRoom(RoomRequest request) {
        if (roomRepository.existsByRoomNumber(request.getRoomNumber())) {
            throw new DuplicateResourceException("Room number already exists: " + request.getRoomNumber());
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));

        Room room = roomMapper.toEntity(request);
        room.setDepartment(department);

        Room saved = roomRepository.save(room);
        return roomMapper.toResponse(saved);
    }

    @Override
    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));

        roomMapper.updateEntityFromRequest(request, room);
        room.setDepartment(department);

        Room updated = roomRepository.save(room);
        return roomMapper.toResponse(updated);
    }

    @Override
    public void deleteRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
        roomRepository.delete(room);
    }

    @Override
    public List<RoomResponse> getAllRooms() {
        return roomRepository.findAll().stream().map(roomMapper::toResponse).toList();
    }

    @Override
    public List<RoomResponse> getRoomsByDepartment(Long departmentId) {
        return roomRepository.findByDepartmentId(departmentId).stream()
                .map(roomMapper::toResponse)
                .toList();
    }

    @Override
    public BedResponse addBed(BedRequest request) {
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", request.getRoomId()));

        Bed bed = Bed.builder()
                .room(room)
                .bedNumber(request.getBedNumber())
                .status(BedStatus.AVAILABLE)
                .build();

        Bed saved = bedRepository.save(bed);
        return roomMapper.bedToResponse(saved);
    }

    @Override
    public BedResponse updateBedStatus(Long bedId, BedStatus status) {
        Bed bed = bedRepository.findById(bedId)
                .orElseThrow(() -> new ResourceNotFoundException("Bed", "id", bedId));
        bed.setStatus(status);
        Bed updated = bedRepository.save(bed);
        return roomMapper.bedToResponse(updated);
    }

    @Override
    public void deleteBed(Long bedId) {
        Bed bed = bedRepository.findById(bedId)
                .orElseThrow(() -> new ResourceNotFoundException("Bed", "id", bedId));
        bedRepository.delete(bed);
    }

    @Override
    public Map<BedStatus, Long> getBedAvailabilitySummary() {
        Map<BedStatus, Long> summary = new EnumMap<>(BedStatus.class);
        for (BedStatus status : BedStatus.values()) {
            summary.put(status, bedRepository.countByStatus(status));
        }
        return summary;
    }
}