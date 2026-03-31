package uk.ac.plymouth.comp2005maternityapi.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.plymouth.comp2005maternityapi.client.ExternalMaternityApiClient;
import uk.ac.plymouth.comp2005maternityapi.dto.AdmissionDto;
import uk.ac.plymouth.comp2005maternityapi.dto.AllocationDto;
import uk.ac.plymouth.comp2005maternityapi.dto.EmployeeDto;
import uk.ac.plymouth.comp2005maternityapi.dto.PatientDto;
import uk.ac.plymouth.comp2005maternityapi.dto.RoomAllocationDto;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MaternityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExternalMaternityApiClient externalMaternityApiClient;

    @Test
    void getRoomsUsedByPatient_returnsJoinedRoomData() throws Exception {
        AdmissionDto admission1 = new AdmissionDto();
        admission1.setId(1);
        admission1.setPatientID(2);

        AdmissionDto admission2 = new AdmissionDto();
        admission2.setId(2);
        admission2.setPatientID(2);

        RoomAllocationDto room1 = new RoomAllocationDto();
        room1.setAdmissionID(1);
        room1.setRoomID(4);

        RoomAllocationDto room2 = new RoomAllocationDto();
        room2.setAdmissionID(1);
        room2.setRoomID(2);

        RoomAllocationDto room3 = new RoomAllocationDto();
        room3.setAdmissionID(2);
        room3.setRoomID(4);

        when(externalMaternityApiClient.getAllAdmissions()).thenReturn(List.of(admission1, admission2));
        when(externalMaternityApiClient.getAllRoomAllocations()).thenReturn(List.of(room1, room2, room3));

        mockMvc.perform(get("/api/patients/2/rooms"))
                .andExpect(status().isOk())
                .andExpect(content().json("[4,2]"));
    }

    @Test
    void getLeastUsedRooms_returnsAllTiedRooms() throws Exception {
        RoomAllocationDto room1 = new RoomAllocationDto();
        room1.setAdmissionID(1);
        room1.setRoomID(2);

        RoomAllocationDto room2 = new RoomAllocationDto();
        room2.setAdmissionID(2);
        room2.setRoomID(3);

        RoomAllocationDto room3 = new RoomAllocationDto();
        room3.setAdmissionID(3);
        room3.setRoomID(4);

        when(externalMaternityApiClient.getAllRoomAllocations()).thenReturn(List.of(room1, room2, room3));

        mockMvc.perform(get("/api/rooms/least-used"))
                .andExpect(status().isOk())
                .andExpect(content().json("[2,3,4]"));
    }

    @Test
    void getPatientsInRoomWithinLast7Days_returnsPatientData() throws Exception {
        RoomAllocationDto roomAllocation = new RoomAllocationDto();
        roomAllocation.setAdmissionID(10);
        roomAllocation.setRoomID(3);
        roomAllocation.setTimeIn(LocalDateTime.of(2020, 12, 7, 22, 14));
        roomAllocation.setTimeOut(null);

        AdmissionDto admission = new AdmissionDto();
        admission.setId(10);
        admission.setPatientID(1);

        PatientDto patient = new PatientDto();
        patient.setId(1);
        patient.setForename("Viv");
        patient.setSurname("Robinson");
        patient.setNhsNumber("1113335555");

        when(externalMaternityApiClient.getAllRoomAllocations()).thenReturn(List.of(roomAllocation));
        when(externalMaternityApiClient.getAllAdmissions()).thenReturn(List.of(admission));
        when(externalMaternityApiClient.getAllPatients()).thenReturn(List.of(patient));

        mockMvc.perform(get("/api/rooms/3/patients/recent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].forename").value("Viv"))
                .andExpect(jsonPath("$[0].surname").value("Robinson"))
                .andExpect(jsonPath("$[0].nhsNumber").value("1113335555"));
    }

    @Test
    void getStaffResponsibleForThreeOrMorePatientsConcurrently_returnsEmployeeData() throws Exception {
        AllocationDto allocation1 = new AllocationDto();
        allocation1.setEmployeeID(7);
        allocation1.setAdmissionID(100);
        allocation1.setStartTime(LocalDateTime.of(2020, 12, 10, 9, 0));
        allocation1.setEndTime(LocalDateTime.of(2020, 12, 10, 12, 0));

        AllocationDto allocation2 = new AllocationDto();
        allocation2.setEmployeeID(7);
        allocation2.setAdmissionID(101);
        allocation2.setStartTime(LocalDateTime.of(2020, 12, 10, 9, 30));
        allocation2.setEndTime(LocalDateTime.of(2020, 12, 10, 11, 30));

        AllocationDto allocation3 = new AllocationDto();
        allocation3.setEmployeeID(7);
        allocation3.setAdmissionID(102);
        allocation3.setStartTime(LocalDateTime.of(2020, 12, 10, 10, 0));
        allocation3.setEndTime(LocalDateTime.of(2020, 12, 10, 13, 0));

        EmployeeDto employee = new EmployeeDto();
        employee.setId(7);
        employee.setForename("Alex");
        employee.setSurname("Smith");

        when(externalMaternityApiClient.getAllAllocations()).thenReturn(List.of(allocation1, allocation2, allocation3));
        when(externalMaternityApiClient.getAllEmployees()).thenReturn(List.of(employee));

        mockMvc.perform(get("/api/staff/overloaded"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].forename").value("Alex"))
                .andExpect(jsonPath("$[0].surname").value("Smith"));
    }
}