package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.MedicineCategoryRequest;
import com.hospital.hospital_management.dto.response.MedicineCategoryResponse;
import com.hospital.hospital_management.entity.MedicineCategory;
import com.hospital.hospital_management.exception.DuplicateResourceException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.MedicineCategoryMapper;
import com.hospital.hospital_management.repository.MedicineCategoryRepository;
import com.hospital.hospital_management.service.MedicineCategoryService;
import com.hospital.hospital_management.config.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicineCategoryServiceImpl implements MedicineCategoryService {

    private final MedicineCategoryRepository medicineCategoryRepository;
    private final MedicineCategoryMapper medicineCategoryMapper;

    @Override
    @CacheEvict(cacheNames = CacheConfig.MEDICINE_CATEGORIES, allEntries = true)
    public MedicineCategoryResponse create(MedicineCategoryRequest request) {
        if (medicineCategoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Category already exists: " + request.getName());
        }
        MedicineCategory category = medicineCategoryMapper.toEntity(request);
        return medicineCategoryMapper.toResponse(medicineCategoryRepository.save(category));
    }

    @Override
    @CacheEvict(cacheNames = CacheConfig.MEDICINE_CATEGORIES, allEntries = true)
    public MedicineCategoryResponse update(Long id, MedicineCategoryRequest request) {
        MedicineCategory category = medicineCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MedicineCategory", "id", id));
        medicineCategoryMapper.updateEntityFromRequest(request, category);
        return medicineCategoryMapper.toResponse(medicineCategoryRepository.save(category));
    }

    @Override
    @CacheEvict(cacheNames = CacheConfig.MEDICINE_CATEGORIES, allEntries = true)
    public void delete(Long id) {
        MedicineCategory category = medicineCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MedicineCategory", "id", id));
        medicineCategoryRepository.delete(category);
    }

    @Override
    @Cacheable(cacheNames = CacheConfig.MEDICINE_CATEGORIES, key = "'all'")
    public List<MedicineCategoryResponse> getAll() {
        return medicineCategoryRepository.findAll().stream()
                .map(medicineCategoryMapper::toResponse)
                .toList();
    }
}