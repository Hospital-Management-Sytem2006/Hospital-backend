package com.hospital.hospital_management.workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.hospital_management.config.AbstractIntegrationTest;
import com.hospital.hospital_management.dto.request.*;

import com.hospital.hospital_management.repository.DepartmentRepository;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@AutoConfigureMockMvc
class AppointmentWorkflowIntegrationTest extends AbstractIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private DepartmentRepository departmentRepository;

    private String adminToken;
    private Long departmentId;

    @BeforeEach
    void setUp() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("admin");
        loginRequest.setPassword("Admin@123");

        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andReturn().getResponse().getContentAsString();

        adminToken = objectMapper.readTree(response).path("data").path("accessToken").asText();

        // Departments are pre-seeded — grab the first one
        departmentId = departmentRepository.findAll().get(0).getId();
    }

    @Test
    void fullPatientJourney_registerPatientBookAppointmentDiagnoseAndPrescribe() throws Exception {

        // Step 1: Register a doctor
        DoctorRequest doctorRequest = new DoctorRequest();
        doctorRequest.setFullName("Dr. Sarah Chen");
        doctorRequest.setGender(com.hospital.hospital_management.enums.Gender.FEMALE);
        doctorRequest.setDepartmentId(departmentId);
        doctorRequest.setSpecialty("General Medicine");
        doctorRequest.setExperienceYears(5);

        String doctorResponse = mockMvc.perform(post("/api/v1/doctors")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(doctorRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long doctorId = objectMapper.readTree(doctorResponse).path("data").path("id").asLong();

        // Step 2: Register a walk-in patient
        PatientRequest patientRequest = new PatientRequest();
        patientRequest.setFullName("Alice Wong");
        patientRequest.setGender(com.hospital.hospital_management.enums.Gender.FEMALE);
        patientRequest.setPhone("098765432");

        String patientResponse = mockMvc.perform(post("/api/v1/patients")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patientRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long patientId = objectMapper.readTree(patientResponse).path("data").path("id").asLong();

        // Step 3: Book an appointment — verify queue number starts at 1
        AppointmentRequest appointmentRequest = new AppointmentRequest();
        appointmentRequest.setPatientId(patientId);
        appointmentRequest.setDoctorId(doctorId);
        appointmentRequest.setAppointmentDate(java.time.LocalDateTime.now().plusDays(1));
        appointmentRequest.setReason("Fever and cough");

        String appointmentResponse = mockMvc.perform(post("/api/v1/appointments")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appointmentRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.queueNumber").value(1))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();

        Long appointmentId = objectMapper.readTree(appointmentResponse).path("data").path("id").asLong();

        // Step 4: Book a SECOND appointment for the same doctor/date — queue number should be 2
        AppointmentRequest secondAppointment = new AppointmentRequest();
        secondAppointment.setPatientId(patientId);
        secondAppointment.setDoctorId(doctorId);
        secondAppointment.setAppointmentDate(appointmentRequest.getAppointmentDate());
        secondAppointment.setReason("Follow-up");

        mockMvc.perform(post("/api/v1/appointments")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondAppointment)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.queueNumber").value(2));

        // Step 5: Doctor creates a Medical Record for the first appointment
        MedicalRecordRequest recordRequest = new MedicalRecordRequest();
        recordRequest.setPatientId(patientId);
        recordRequest.setDoctorId(doctorId);
        recordRequest.setAppointmentId(appointmentId);
        recordRequest.setSymptoms("Fever, cough, sore throat");
        recordRequest.setDiagnosis("Common cold");
        recordRequest.setTreatment("Rest and hydration");

        String recordResponse = mockMvc.perform(post("/api/v1/medical-records")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recordRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long medicalRecordId = objectMapper.readTree(recordResponse).path("data").path("id").asLong();

        // Step 6: Complete the appointment
        mockMvc.perform(patch("/api/v1/appointments/{id}/complete", appointmentId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        // Step 7: Verify patient's medical history now shows this record
        mockMvc.perform(get("/api/v1/medical-records/patient/{patientId}", patientId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].diagnosis").value("Common cold"));
    }

    @Test
    void cancelledAppointment_cannotBeCompletedAfterward() throws Exception {
        // Setup: register doctor + patient (abbreviated — reuse pattern above)
        DoctorRequest doctorRequest = new DoctorRequest();
        doctorRequest.setFullName("Dr. Test");
        doctorRequest.setGender(com.hospital.hospital_management.enums.Gender.MALE);
        doctorRequest.setDepartmentId(departmentId);

        String doctorResponse = mockMvc.perform(post("/api/v1/doctors")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(doctorRequest)))
                .andReturn().getResponse().getContentAsString();
        Long doctorId = objectMapper.readTree(doctorResponse).path("data").path("id").asLong();

        PatientRequest patientRequest = new PatientRequest();
        patientRequest.setFullName("Test Patient");
        patientRequest.setGender(com.hospital.hospital_management.enums.Gender.MALE);
        patientRequest.setPhone("011111111");

        String patientResponse = mockMvc.perform(post("/api/v1/patients")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patientRequest)))
                .andReturn().getResponse().getContentAsString();
        Long patientId = objectMapper.readTree(patientResponse).path("data").path("id").asLong();

        AppointmentRequest appointmentRequest = new AppointmentRequest();
        appointmentRequest.setPatientId(patientId);
        appointmentRequest.setDoctorId(doctorId);
        appointmentRequest.setAppointmentDate(java.time.LocalDateTime.now().plusDays(2));

        String appointmentResponse = mockMvc.perform(post("/api/v1/appointments")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appointmentRequest)))
                .andReturn().getResponse().getContentAsString();
        Long appointmentId = objectMapper.readTree(appointmentResponse).path("data").path("id").asLong();

        // Cancel it
        mockMvc.perform(patch("/api/v1/appointments/{id}/cancel", appointmentId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));

        // Attempt to complete a cancelled appointment — must fail
        mockMvc.perform(patch("/api/v1/appointments/{id}/complete", appointmentId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
    }
}