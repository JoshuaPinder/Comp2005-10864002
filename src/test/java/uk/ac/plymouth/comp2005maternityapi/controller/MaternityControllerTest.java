package uk.ac.plymouth.comp2005maternityapi.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.plymouth.comp2005maternityapi.dto.EmployeeDto;
import uk.ac.plymouth.comp2005maternityapi.dto.PatientDto;
import uk.ac.plymouth.comp2005maternityapi.service.MaternityAnalysisService;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MaternityController.class)
class MaternityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MaternityAnalysisService maternityAnalysisService;

    @Test
    void getRoomsUsedByPatient_returnsRoomIds() throws Exception {
        when(maternityAnalysisService.getRoomsUsedByPatient(2))
                .thenReturn(List.of(2, 4));

        mockMvc.perform(get("/api/patients/2/rooms"))
                .andExpect(status().isOk())
                .andExpect(content().json("[2,4]"));
    }

    @Test
    void getPatientsInRoomWithinLast7Days_returnsPatients() throws Exception {
        PatientDto patient = new PatientDto();
        patient.setId(1);
        patient.setForename("Viv");
        patient.setSurname("Robinson");
        patient.setNhsNumber("1113335555");

        when(maternityAnalysisService.getPatientsInRoomWithinLast7Days(3))
                .thenReturn(List.of(patient));

        mockMvc.perform(get("/api/rooms/3/patients/recent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].forename").value("Viv"))
                .andExpect(jsonPath("$[0].surname").value("Robinson"))
                .andExpect(jsonPath("$[0].nhsNumber").value("1113335555"));
    }

    @Test
    void getLeastUsedRooms_returnsRoomIds() throws Exception {
        when(maternityAnalysisService.getLeastUsedRooms())
                .thenReturn(List.of(2, 3, 4));

        mockMvc.perform(get("/api/rooms/least-used"))
                .andExpect(status().isOk())
                .andExpect(content().json("[2,3,4]"));
    }

    @Test
    void getStaffResponsibleForThreeOrMorePatientsConcurrently_returnsEmployees() throws Exception {
        EmployeeDto employee = new EmployeeDto();
        employee.setId(7);
        employee.setForename("Alex");
        employee.setSurname("Smith");

        when(maternityAnalysisService.getStaffResponsibleForThreeOrMorePatientsConcurrently())
                .thenReturn(List.of(employee));

        mockMvc.perform(get("/api/staff/overloaded"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].forename").value("Alex"))
                .andExpect(jsonPath("$[0].surname").value("Smith"));
    }

    @Test
    void getRoomsUsedByPatient_returnsEmptyListWhenNoRoomsFound() throws Exception {
        when(maternityAnalysisService.getRoomsUsedByPatient(99))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/patients/99/rooms"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}