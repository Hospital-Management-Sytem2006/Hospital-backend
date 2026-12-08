package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.AdmissionRequest;
import com.hospital.hospital_management.dto.response.AdmissionResponse;
import com.hospital.hospital_management.entity.*;
import com.hospital.hospital_management.enums.AdmissionStatus;
import com.hospital.hospital_management.enums.BedStatus;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.mapper.AdmissionMapper;
import com.hospital.hospital_management.repository.AdmissionRepository;
import com.hospital.hospital_management.repository.BedRepository;
import com.hospital.hospital_management.repository.DoctorRepository;
import com.hospital.hospital_management.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdmissionServiceImplTest {

    @Mock private AdmissionRepository admissionRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private BedRepository bedRepository;
    @Mock private DoctorRepository doctorRepository;
    @Mock private AdmissionMapper admissionMapper;

    @InjectMocks
    private AdmissionServiceImpl admissionService;

    private Patient patient;
    private Bed bed;

    @BeforeEach
    void setUp() {
        patient = Patient.builder().fullName("Jane Doe").build();
        patient.setId(1L);

        Room room = Room.builder().roomNumber("101").build();
        room.setId(1L);

        bed = Bed.builder().room(room).bedNumber("A1").status(BedStatus.AVAILABLE).build();
        bed.setId(1L);
    }

    @Test
    void admit_shouldSucceed_andMarkBedOccupied_whenBedIsAvailable() {
        AdmissionRequest request = new AdmissionRequest();
        request.setPatientId(1L);
        request.setBedId(1L);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(bedRepository.findById(1L)).thenReturn(Optional.of(bed));
        when(admissionRepository.save(any(Admission.class))).thenAnswer(inv -> inv.getArgument(0));
        when(admissionMapper.toResponse(any(Admission.class))).thenReturn(
                AdmissionResponse.builder().id(1L).status(AdmissionStatus.ADMITTED).build());

        AdmissionResponse result = admissionService.admit(request);

        assertThat(result.getStatus()).isEqualTo(AdmissionStatus.ADMITTED);
        assertThat(bed.getStatus()).isEqualTo(BedStatus.OCCUPIED);
        verify(bedRepository).save(bed);
    }

    @Test
    void admit_shouldThrowBadRequestException_whenBedNotAvailable() {
        bed.setStatus(BedStatus.OCCUPIED);

        AdmissionRequest request = new AdmissionRequest();
        request.setPatientId(1L);
        request.setBedId(1L);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(bedRepository.findById(1L)).thenReturn(Optional.of(bed));

        assertThatThrownBy(() -> admissionService.admit(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("not available");

        verify(admissionRepository, never()).save(any());
    }

    @Test
    void discharge_shouldFreeUpBed_whenAdmissionExists() {
        Admission admission = Admission.builder()
                .patient(patient)
                .bed(bed)
                .status(AdmissionStatus.ADMITTED)
                .build();
        admission.setId(1L);
        bed.setStatus(BedStatus.OCCUPIED);

        when(admissionRepository.findById(1L)).thenReturn(Optional.of(admission));
        when(admissionRepository.save(any(Admission.class))).thenAnswer(inv -> inv.getArgument(0));
        when(admissionMapper.toResponse(any(Admission.class))).thenReturn(
                AdmissionResponse.builder().id(1L).status(AdmissionStatus.DISCHARGED).build());

        AdmissionResponse result = admissionService.discharge(1L);

        assertThat(result.getStatus()).isEqualTo(AdmissionStatus.DISCHARGED);
        assertThat(bed.getStatus()).isEqualTo(BedStatus.AVAILABLE);
    }

    @Test
    void discharge_shouldThrowBadRequestException_whenAlreadyDischarged() {
        Admission admission = Admission.builder()
                .patient(patient)
                .bed(bed)
                .status(AdmissionStatus.DISCHARGED)
                .build();
        admission.setId(1L);

        when(admissionRepository.findById(1L)).thenReturn(Optional.of(admission));

        assertThatThrownBy(() -> admissionService.discharge(1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already discharged");
    }
}