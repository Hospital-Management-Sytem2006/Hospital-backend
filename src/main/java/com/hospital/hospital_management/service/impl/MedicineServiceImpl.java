package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.MedicineRequest;
import com.hospital.hospital_management.dto.response.MedicineResponse;
import com.hospital.hospital_management.entity.Medicine;
import com.hospital.hospital_management.entity.MedicineCategory;
import com.hospital.hospital_management.exception.BadRequestException;
import com.hospital.hospital_management.exception.InsufficientStockException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.MedicineMapper;
import com.hospital.hospital_management.repository.MedicineCategoryRepository;
import com.hospital.hospital_management.repository.MedicineRepository;
import com.hospital.hospital_management.service.MedicineService;
import com.hospital.hospital_management.service.NotificationService;
import com.hospital.hospital_management.config.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicineServiceImpl implements MedicineService {

    private static final int LOW_STOCK_THRESHOLD = 100;

    private final MedicineRepository medicineRepository;
    private final MedicineCategoryRepository medicineCategoryRepository;
    private final MedicineMapper medicineMapper;
    private final NotificationService notificationService;

    @Override
    @CacheEvict(cacheNames = CacheConfig.LOW_STOCK_MEDICINES, allEntries = true)
    public MedicineResponse create(MedicineRequest request) {
        MedicineCategory category = medicineCategoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("MedicineCategory", "id", request.getCategoryId()));

        Medicine medicine = medicineMapper.toEntity(request);
        medicine.setCategory(category);

        Medicine saved = medicineRepository.save(medicine);
        checkAndNotifyLowStock(saved);

        return medicineMapper.toResponse(saved);
    }

    @Override
    @CacheEvict(cacheNames = CacheConfig.LOW_STOCK_MEDICINES, allEntries = true)
    public MedicineResponse update(Long id, MedicineRequest request) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", "id", id));

        MedicineCategory category = medicineCategoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("MedicineCategory", "id", request.getCategoryId()));

        medicine.setName(request.getName());
        medicine.setCategory(category);
        medicine.setStock(request.getStock());
        medicine.setPrice(request.getPrice());
        medicine.setExpiredDate(request.getExpiredDate());
        medicine.setDescription(request.getDescription());

        Medicine updated = medicineRepository.save(medicine);
        checkAndNotifyLowStock(updated);

        return medicineMapper.toResponse(updated);
    }

    @Override
    @CacheEvict(cacheNames = CacheConfig.LOW_STOCK_MEDICINES, allEntries = true)
    public void delete(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", "id", id));
        medicineRepository.delete(medicine);
    }

    @Override
    public MedicineResponse getById(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", "id", id));
        return medicineMapper.toResponse(medicine);
    }

    @Override
    public Page<MedicineResponse> search(String keyword, Long categoryId, Boolean lowStockOnly, Pageable pageable) {

        Specification<Medicine> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(keyword)) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%"));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (Boolean.TRUE.equals(lowStockOnly)) {
                predicates.add(cb.lessThan(root.get("stock"), LOW_STOCK_THRESHOLD));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return medicineRepository.findAll(spec, pageable)
                .map(medicineMapper::toResponse);
    }

    @Override
    @Cacheable(cacheNames = CacheConfig.LOW_STOCK_MEDICINES, key = "'all'")
    public List<MedicineResponse> getLowStockAlerts() {
        return medicineRepository.findLowStock(LOW_STOCK_THRESHOLD).stream()
                .map(medicineMapper::toResponse)
                .toList();
    }

    @Override
    @CacheEvict(cacheNames = CacheConfig.LOW_STOCK_MEDICINES, allEntries = true)
    public MedicineResponse adjustStock(Long id, int quantityChange, String reason) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", "id", id));

        int newStock = medicine.getStock() + quantityChange;
        if (newStock < 0) {
            throw new InsufficientStockException(
                    "Insufficient stock for " + medicine.getName() + ". Available: " + medicine.getStock());
        }
        if (quantityChange == 0) {
            throw new BadRequestException("Quantity change cannot be zero");
        }

        medicine.setStock(newStock);
        Medicine updated = medicineRepository.save(medicine);
        checkAndNotifyLowStock(updated);

        return medicineMapper.toResponse(updated);
    }

    private void checkAndNotifyLowStock(Medicine medicine) {
        if (medicine.getStock() < LOW_STOCK_THRESHOLD) {
            notificationService.notifyLowStock(medicine.getId(), medicine.getName(), medicine.getStock());
        }
    }
}