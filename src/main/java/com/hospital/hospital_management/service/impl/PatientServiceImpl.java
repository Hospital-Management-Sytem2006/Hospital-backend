package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.PatientRequest;
import com.hospital.hospital_management.dto.request.PatientUpdateRequest;
import com.hospital.hospital_management.dto.response.PatientResponse;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.entity.Role;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.BloodGroup;
import com.hospital.hospital_management.enums.RoleName;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.exception.DuplicateResourceException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.PatientMapper;
import com.hospital.hospital_management.repository.PatientRepository;
import com.hospital.hospital_management.repository.RoleRepository;
import com.hospital.hospital_management.repository.UserRepository;
import com.hospital.hospital_management.service.PatientService;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final PatientMapper patientMapper;

    @Override
    public PatientResponse create(PatientRequest request) {
        Patient patient = patientMapper.toEntity(request);
        Patient saved = patientRepository.save(patient);
        return patientMapper.toResponse(saved);
    }

    @Override
    public PatientResponse update(Long id, PatientUpdateRequest request) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", id));

        patient.setFullName(request.getFullName());
        patient.setGender(request.getGender());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setBloodGroup(request.getBloodGroup());
        patient.setAddress(request.getAddress());
        patient.setPhone(request.getPhone());
        patient.setEmergencyContact(request.getEmergencyContact());
        patient.setAllergies(request.getAllergies());
        patient.setInsuranceProvider(request.getInsuranceProvider());
        patient.setInsuranceNumber(request.getInsuranceNumber());

        Patient updated = patientRepository.save(patient);
        return patientMapper.toResponse(updated);
    }

    @Override
    public void delete(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", id));
        patientRepository.delete(patient);
    }

    @Override
    public PatientResponse getById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", id));
        return patientMapper.toResponse(patient);
    }

    @Override
    public PatientResponse getByUserId(Long userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "userId", userId));
        return patientMapper.toResponse(patient);
    }

    @Override
    public Page<PatientResponse> search(String keyword, String bloodGroup, Pageable pageable) {

        Specification<Patient> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("fullName")), like),
                        cb.like(cb.lower(root.get("phone")), like),
                        cb.like(cb.lower(root.get("address")), like)
                ));
            }

            if (StringUtils.hasText(bloodGroup)) {
                try {
                    BloodGroup bg = BloodGroup.valueOf(bloodGroup.toUpperCase());
                    predicates.add(cb.equal(root.get("bloodGroup"), bg));
                } catch (IllegalArgumentException ignored) {
                    // invalid blood group filter value -> ignored, no filter applied
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return patientRepository.findAll(spec, pageable)
                .map(patientMapper::toResponse);
    }

    @Override
    public PatientResponse createPortalAccount(Long patientId, String username, String email, String rawPassword) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));

        if (patient.getUser() != null) {
            throw new BadRequestException("This patient already has a portal account");
        }
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username already exists: " + username);
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }

        Role patientRole = roleRepository.findByName(RoleName.PATIENT)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", RoleName.PATIENT));

        Set<Role> roles = new HashSet<>();
        roles.add(patientRole);

        User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .fullName(patient.getFullName())
                .phone(patient.getPhone())
                .enabled(true)
                .emailVerified(true)
                .roles(roles)
                .build();

        User savedUser = userRepository.save(user);
        patient.setUser(savedUser);

        Patient updated = patientRepository.save(patient);
        return patientMapper.toResponse(updated);
    }
}