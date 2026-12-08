package com.hospital.hospital_management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.hospital_management.config.AbstractIntegrationTest;
import com.hospital.hospital_management.dto.request.DepartmentRequest;
import com.hospital.hospital_management.dto.request.LoginRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@AutoConfigureMockMvc
class DepartmentControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String obtainAdminAccessToken() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("admin");
        loginRequest.setPassword("Admin@123");

        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(response).path("data").path("accessToken").asText();
    }

    @Test
    void createDepartment_shouldReturn401_withoutAuthToken() throws Exception {
        DepartmentRequest request = new DepartmentRequest();
        request.setName("Neurology");

        mockMvc.perform(post("/api/v1/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createDepartment_shouldSucceed_withValidAdminToken() throws Exception {
        String token = obtainAdminAccessToken();

        DepartmentRequest request = new DepartmentRequest();
        request.setName("Neurology");
        request.setDescription("Brain and nervous system care");

        mockMvc.perform(post("/api/v1/departments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Neurology"));
    }

    @Test
    void createDepartment_shouldReturn409_whenNameAlreadyExists() throws Exception {
        String token = obtainAdminAccessToken();

        DepartmentRequest request = new DepartmentRequest();
        request.setName("ICU");

        mockMvc.perform(post("/api/v1/departments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // Duplicate name
        mockMvc.perform(post("/api/v1/departments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void getAllDepartments_shouldReturnSeededDepartments() throws Exception {
        String token = obtainAdminAccessToken();

        // Departments are seeded by DepartmentSeeder on app startup (Cardiology, Neurology, ICU, etc.)
        mockMvc.perform(get("/api/v1/departments")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").exists());
    }

    @Test
    void deleteDepartment_shouldReturn404_whenDepartmentDoesNotExist() throws Exception {
        String token = obtainAdminAccessToken();

        mockMvc.perform(delete("/api/v1/departments/{id}", 99999L)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}