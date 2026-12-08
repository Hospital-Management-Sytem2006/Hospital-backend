package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.config.AppProperties;
import com.hospital.hospital_management.dto.request.DoctorRequest;
import com.hospital.hospital_management.dto.request.DoctorUpdateRequest;
import com.hospital.hospital_management.dto.response.DoctorResponse;
import com.hospital.hospital_management.entity.Department;
import com.hospital.hospital_management.entity.Doctor;
import com.hospital.hospital_management.entity.Role;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.RoleName;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.exception.DuplicateResourceException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.DoctorMapper;
import com.hospital.hospital_management.repository.DepartmentRepository;
import com.hospital.hospital_management.repository.DoctorRepository;
import com.hospital.hospital_management.repository.RoleRepository;
import com.hospital.hospital_management.repository.UserRepository;
import com.hospital.hospital_management.service.DoctorService;
import com.hospital.hospital_management.config.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import com.hospital.hospital_management.annotation.Auditable;
import com.hospital.hospital_management.enums.AuditAction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Transactional
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final DoctorMapper doctorMapper;
    private final AppProperties appProperties;

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheConfig.DOCTORS, allEntries = true)
    })
    public DoctorResponse create(DoctorRequest request) {

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));

        Doctor doctor = doctorMapper.toEntity(request);
        doctor.setDepartment(department);

        // Optional: create linked portal login account
        if (StringUtils.hasText(request.getUsername()) && StringUtils.hasText(request.getPassword())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new DuplicateResourceException("Username already exists: " + request.getUsername());
            }
            if (StringUtils.hasText(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("Email already registered: " + request.getEmail());
            }

            Role doctorRole = roleRepository.findByName(RoleName.DOCTOR)
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "name", RoleName.DOCTOR));

            Set<Role> roles = new HashSet<>();
            roles.add(doctorRole);

            User user = User.builder()
                    .username(request.getUsername())
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .fullName(request.getFullName())
                    .phone(request.getPhone())
                    .enabled(true)
                    .emailVerified(true)
                    .roles(roles)
                    .build();

            User savedUser = userRepository.save(user);
            doctor.setUser(savedUser);
        }

        Doctor saved = doctorRepository.save(doctor);
        return doctorMapper.toResponse(saved);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheConfig.DOCTORS, allEntries = true),
            @CacheEvict(cacheNames = CacheConfig.DOCTOR_BY_ID, key = "#id")
    })
    public DoctorResponse update(Long id, DoctorUpdateRequest request) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", id));

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));

        doctor.setFullName(request.getFullName());
        doctor.setGender(request.getGender());
        doctor.setPhone(request.getPhone());
        doctor.setEmail(request.getEmail());
        doctor.setDepartment(department);
        doctor.setSpecialty(request.getSpecialty());
        doctor.setExperienceYears(request.getExperienceYears());
        if (request.getImage() != null) {
            doctor.setImage(request.getImage());
        }
        if (request.getActive() != null) {
            doctor.setActive(request.getActive());
        }

        Doctor updated = doctorRepository.save(doctor);
        return doctorMapper.toResponse(updated);
    }

    @Override
    @Auditable(action = AuditAction.DELETE, entityName = "Doctor")
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheConfig.DOCTORS, allEntries = true),
            @CacheEvict(cacheNames = CacheConfig.DOCTOR_BY_ID, key = "#id")
    })
    public void delete(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", id));
        doctorRepository.delete(doctor);
    }

    @Override
    @Cacheable(cacheNames = CacheConfig.DOCTOR_BY_ID, key = "#id")
    public DoctorResponse getById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", id));
        return doctorMapper.toResponse(doctor);
    }

    @Override
    @Cacheable(cacheNames = CacheConfig.DOCTORS, key = "#departmentId")
    public List<DoctorResponse> getByDepartment(Long departmentId) {
        return doctorRepository.findByDepartmentId(departmentId).stream()
                .map(doctorMapper::toResponse)
                .toList();
    }

    @Override
    public Page<DoctorResponse> search(String keyword, Long departmentId, Boolean active, Pageable pageable) {

        Specification<Doctor> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("fullName")), like),
                        cb.like(cb.lower(root.get("specialty")), like),
                        cb.like(cb.lower(root.get("email")), like)
                ));
            }

            if (departmentId != null) {
                predicates.add(cb.equal(root.get("department").get("id"), departmentId));
            }

            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }

            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };

        return doctorRepository.findAll(spec, pageable)
                .map(doctorMapper::toResponse);
    }

    
    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheConfig.DOCTORS, allEntries = true),
            @CacheEvict(cacheNames = CacheConfig.DOCTOR_BY_ID, key = "#id")
    })
    public DoctorResponse uploadImage(Long id, MultipartFile file) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", id));

        if (file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestException("Only image files are allowed");
        }

        try {
            String uploadDir = appProperties.getFile().getUploadDir() + "/doctors";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String extension = getFileExtension(file.getOriginalFilename());
            String fileName = "doctor_" + id + "_" + UUID.randomUUID() + extension;
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath);

            doctor.setImage("/uploads/doctors/" + fileName);
            Doctor updated = doctorRepository.save(doctor);
            return doctorMapper.toResponse(updated);

        } catch (IOException e) {
            throw new BadRequestException("Failed to upload image: " + e.getMessage());
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf("."));
    }
}