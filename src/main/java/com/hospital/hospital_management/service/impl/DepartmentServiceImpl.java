package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.config.CacheConfig;
import com.hospital.hospital_management.dto.request.DepartmentRequest;
import com.hospital.hospital_management.dto.response.DepartmentResponse;
import com.hospital.hospital_management.entity.Department;
import com.hospital.hospital_management.exception.DuplicateResourceException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.DepartmentMapper;
import com.hospital.hospital_management.repository.DepartmentRepository;
import com.hospital.hospital_management.service.DepartmentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;

    @Override
    @CacheEvict(cacheNames = CacheConfig.DEPARTMENTS, allEntries = true)
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Department already exists: " + request.getName());
        }

        Department department = departmentMapper.toEntity(request);
        if (request.getActive() == null) {
            department.setActive(true);
        }

        Department saved = departmentRepository.save(department);
        return departmentMapper.toResponse(saved);
    }

    @Override
    @CacheEvict(cacheNames = CacheConfig.DEPARTMENTS, allEntries = true)
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));

        if (!department.getName().equalsIgnoreCase(request.getName())
                && departmentRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Department already exists: " + request.getName());
        }
        
        departmentMapper.updateEntityFromRequest(request, department);
        Department updated = departmentRepository.save(department);
        return departmentMapper.toResponse(updated);
    }

    @Override
    @CacheEvict(cacheNames = CacheConfig.DEPARTMENTS, allEntries = true)
    public void delete(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
        departmentRepository.delete(department);
    }

    @Override
    public DepartmentResponse getById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
        return departmentMapper.toResponse(department);
    }

    @Override
    @Cacheable(cacheNames = CacheConfig.DEPARTMENTS, key = "'all'")
    public List<DepartmentResponse> getAll() {
        return departmentRepository.findAll().stream()
                .map(departmentMapper::toResponse)
                .toList();
    }

    @Override
    public Page<DepartmentResponse> search(String keyword, Pageable pageable) {
        Specification<Department> spec = (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return null;
            }
            String like = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), like),
                    cb.like(cb.lower(root.get("description")), like)
            );
        };

        return departmentRepository.findAll(spec, pageable)
                .map(departmentMapper::toResponse);
    }
}