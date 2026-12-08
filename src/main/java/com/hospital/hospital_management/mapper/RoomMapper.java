package com.hospital.hospital_management.mapper;

import com.hospital.hospital_management.dto.request.RoomRequest;
import com.hospital.hospital_management.dto.response.BedResponse;
import com.hospital.hospital_management.dto.response.RoomResponse;
import com.hospital.hospital_management.entity.Bed;
import com.hospital.hospital_management.entity.Room;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RoomMapper {

    @Mapping(target = "departmentName", source = "department.name")
    RoomResponse toResponse(Room room);

    BedResponse bedToResponse(Bed bed);

    @Mapping(target = "department", ignore = true)
    Room toEntity(RoomRequest request);

    @Mapping(target = "department", ignore = true)
    void updateEntityFromRequest(RoomRequest request, @MappingTarget Room room);
}