package uk.ac.plymouth.comp2005maternityapi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.ac.plymouth.comp2005maternityapi.client.ExternalMaternityApiClient;
import uk.ac.plymouth.comp2005maternityapi.dto.AdmissionDto;
import uk.ac.plymouth.comp2005maternityapi.dto.AllocationDto;
import uk.ac.plymouth.comp2005maternityapi.dto.EmployeeDto;
import uk.ac.plymouth.comp2005maternityapi.dto.PatientDto;
import uk.ac.plymouth.comp2005maternityapi.dto.RoomAllocationDto;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MaternityAnalysisServiceTest {

    private FakeExternalMaternityApiClient fakeClient;
    private MaternityAnalysisService service;

    @BeforeEach
    void setUp() {
        fakeClient = new FakeExternalMaternityApiClient();

        Clock fixedClock = Clock.fixed(
                Instant.parse("2020-12-10T12:00:00Z"),
                ZoneId.of("UTC")
        );

        service = new MaternityAnalysisService(fakeClient, fixedClock);
    }

    @Test
    void getRoomsUsedByPatient_returnsDistinctRoomsForPatient() {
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

        fakeClient.admissions = List.of(admission1, admission2);
        fakeClient.roomAllocations = List.of(room1, room2, room3);

        List<Integer> result = service.getRoomsUsedByPatient(2);

        assertEquals(List.of(4, 2), result);
    }

    @Test
    void getLeastUsedRooms_returnsAllRoomsWhenUsageIsTied() {
        RoomAllocationDto room1 = new RoomAllocationDto();
        room1.setAdmissionID(1);
        room1.setRoomID(2);

        RoomAllocationDto room2 = new RoomAllocationDto();
        room2.setAdmissionID(2);
        room2.setRoomID(3);

        RoomAllocationDto room3 = new RoomAllocationDto();
        room3.setAdmissionID(3);
        room3.setRoomID(4);

        fakeClient.roomAllocations = List.of(room1, room2, room3);

        List<Integer> result = service.getLeastUsedRooms();

        assertEquals(List.of(2, 3, 4), result);
    }

    @Test
    void getPatientsInRoomWithinLast7Days_returnsMatchingPatients() {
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

        fakeClient.roomAllocations = List.of(roomAllocation);
        fakeClient.admissions = List.of(admission);
        fakeClient.patients = List.of(patient);

        List<PatientDto> result = service.getPatientsInRoomWithinLast7Days(3);

        assertEquals(1, result.size());
        assertEquals(1, result.getFirst().getId());
    }

    @Test
    void getStaffResponsibleForThreeOrMorePatientsConcurrently_returnsMatchingEmployee() {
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

        fakeClient.allocations = List.of(allocation1, allocation2, allocation3);
        fakeClient.employees = List.of(employee);

        List<EmployeeDto> result = service.getStaffResponsibleForThreeOrMorePatientsConcurrently();

        assertEquals(1, result.size());
        assertEquals(7, result.getFirst().getId());
    }

    @Test
    void getRoomsUsedByPatient_returnsEmptyListWhenPatientHasNoAdmissions() {
        AdmissionDto admission = new AdmissionDto();
        admission.setId(1);
        admission.setPatientID(2);

        RoomAllocationDto roomAllocation = new RoomAllocationDto();
        roomAllocation.setAdmissionID(1);
        roomAllocation.setRoomID(4);

        fakeClient.admissions = List.of(admission);
        fakeClient.roomAllocations = List.of(roomAllocation);

        List<Integer> result = service.getRoomsUsedByPatient(99);

        assertEquals(List.of(), result);
    }

    @Test
    void getStaffResponsibleForThreeOrMorePatientsConcurrently_returnsEmptyListWhenOnlyTwoOverlap() {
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

        EmployeeDto employee = new EmployeeDto();
        employee.setId(7);
        employee.setForename("Alex");
        employee.setSurname("Smith");

        fakeClient.allocations = List.of(allocation1, allocation2);
        fakeClient.employees = List.of(employee);

        List<EmployeeDto> result = service.getStaffResponsibleForThreeOrMorePatientsConcurrently();

        assertEquals(List.of(), result);
    }

    private static class FakeExternalMaternityApiClient extends ExternalMaternityApiClient {

        private List<AdmissionDto> admissions = List.of();
        private List<AllocationDto> allocations = List.of();
        private List<EmployeeDto> employees = List.of();
        private List<PatientDto> patients = List.of();
        private List<RoomAllocationDto> roomAllocations = List.of();

        FakeExternalMaternityApiClient() {
            super(null, "");
        }

        @Override
        public List<AdmissionDto> getAllAdmissions() {
            return admissions;
        }

        @Override
        public List<AllocationDto> getAllAllocations() {
            return allocations;
        }

        @Override
        public List<EmployeeDto> getAllEmployees() {
            return employees;
        }

        @Override
        public List<PatientDto> getAllPatients() {
            return patients;
        }

        @Override
        public List<RoomAllocationDto> getAllRoomAllocations() {
            return roomAllocations;
        }
    }
}