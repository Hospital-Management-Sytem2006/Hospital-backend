package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.response.SearchResultResponse;
import com.hospital.hospital_management.dto.response.SearchResultResponse.SearchItem;
import com.hospital.hospital_management.entity.Appointment;
import com.hospital.hospital_management.entity.Doctor;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.repository.AppointmentRepository;
import com.hospital.hospital_management.repository.DoctorRepository;
import com.hospital.hospital_management.repository.PatientRepository;
import com.hospital.hospital_management.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private static final int LIMIT = 5;

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    @Override
    public SearchResultResponse search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return SearchResultResponse.builder()
                    .patients(List.of()).doctors(List.of()).appointments(List.of())
                    .build();
        }

        List<SearchItem> patients = patientRepository
                .findByFullNameContainingIgnoreCaseOrPhoneContaining(keyword, keyword, PageRequest.of(0, LIMIT))
                .stream()
                .map(this::toItem)
                .toList();

        List<SearchItem> doctors = doctorRepository
                .findByFullNameContainingIgnoreCase(keyword, PageRequest.of(0, LIMIT))
                .stream()
                .map(this::toItem)
                .toList();

        List<SearchItem> appointments = appointmentRepository
                .findByPatient_FullNameContainingIgnoreCase(keyword, PageRequest.of(0, LIMIT))
                .stream()
                .map(this::toItem)
                .toList();

        return SearchResultResponse.builder()
                .patients(patients)
                .doctors(doctors)
                .appointments(appointments)
                .build();
    }

    private SearchItem toItem(Patient p) {
        return SearchItem.builder()
                .id(p.getId())
                .title(p.getFullName())
                .subtitle(p.getPhone())
                .url("/pages/admin/patients.html?id=" + p.getId())
                .build();
    }

    private SearchItem toItem(Doctor d) {
        return SearchItem.builder()
                .id(d.getId())
                .title(d.getFullName())
                .subtitle(d.getSpecialty())
                .url("/pages/admin/doctors.html?id=" + d.getId())
                .build();
    }

    private SearchItem toItem(Appointment a) {
        return SearchItem.builder()
                .id(a.getId())
                .title(a.getPatient().getFullName())
                .subtitle(a.getAppointmentDate() != null ? a.getAppointmentDate().toLocalDate().toString() : "")
                .url("/pages/admin/appointments.html?id=" + a.getId())
                .build();
    }
}