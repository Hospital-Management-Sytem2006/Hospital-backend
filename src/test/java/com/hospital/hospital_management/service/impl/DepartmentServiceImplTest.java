package com.hospital.hospital_management.service.impl;

import com.hospital.hospital_management.dto.request.DepartmentRequest;
import com.hospital.hospital_management.dto.response.DepartmentResponse;
import com.hospital.hospital_management.entity.Department;
import com.hospital.hospital_management.exception.DuplicateResourceException;
import com.hospital.hospital_management.exception.ResourceNotFoundException;
import com.hospital.hospital_management.mapper.DepartmentMapper;
import com.hospital.hospital_management.repository.DepartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceImplTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private DepartmentMapper departmentMapper;

    @InjectMocks
    private DepartmentServiceImpl departmentService;

    private Department department;
    private DepartmentRequest request;
    private DepartmentResponse response;

    @BeforeEach
    void setUp() {
        department = Department.builder()
                .name("Cardiology")
                .description("Heart care")
                .active(true)
                .build();
        department.setId(1L);

        request = new DepartmentRequest();
        request.setName("Cardiology");
        request.setDescription("Heart care");
        request.setActive(true);

        response = DepartmentResponse.builder()
                .id(1L)
                .name("Cardiology")
                .description("Heart care")
                .active(true)
                .build();
    }

    @Test
    void create_shouldSucceed_whenNameIsUnique() {
        when(departmentRepository.existsByNameIgnoreCase("Cardiology")).thenReturn(false);
        when(departmentMapper.toEntity(request)).thenReturn(department);
        when(departmentRepository.save(department)).thenReturn(department);
        when(departmentMapper.toResponse(department)).thenReturn(response);

        DepartmentResponse result = departmentService.create(request);

        assertThat(result.getName()).isEqualTo("Cardiology");
        verify(departmentRepository).save(department);
    }

    @Test
    void create_shouldThrowDuplicateResourceException_whenNameAlreadyExists() {
        when(departmentRepository.existsByNameIgnoreCase("Cardiology")).thenReturn(true);

        assertThatThrownBy(() -> departmentService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");

        verify(departmentRepository, never()).save(any());
    }

    @Test
    void getById_shouldReturnDepartment_whenExists() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(departmentMapper.toResponse(department)).thenReturn(response);

        DepartmentResponse result = departmentService.getById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Cardiology");
    }

    @Test
    void getById_shouldThrowResourceNotFoundException_whenNotExists() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("id")
                .hasMessageContaining("99");
    }

    @Test
    void delete_shouldRemoveDepartment_whenExists() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));

        departmentService.delete(1L);

        verify(departmentRepository).delete(department);
    }

    @Test
    void delete_shouldThrowResourceNotFoundException_whenNotExists() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(departmentRepository,never()).delete(any(Department.class));
    }

    @Test
    void getAll_shouldReturnMappedList() {
        when(departmentRepository.findAll()).thenReturn(List.of(department));
        when(departmentMapper.toResponse(department)).thenReturn(response);

        List<DepartmentResponse> result = departmentService.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Cardiology");
    }
}