package uk.ac.plymouth.comp2005maternityapi.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;
import uk.ac.plymouth.comp2005maternityapi.dto.AdmissionDto;
import uk.ac.plymouth.comp2005maternityapi.dto.RoomAllocationDto;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ExternalMaternityApiClientTest {

    private RestTemplate restTemplate;
    private ExternalMaternityApiClient client;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        client = new ExternalMaternityApiClient(restTemplate, "https://example.com");
    }

    @Test
    void getAllAdmissions_returnsMappedAdmissions() {
        AdmissionDto admission1 = new AdmissionDto();
        admission1.setId(1);
        admission1.setPatientID(2);
        admission1.setAdmissionDate(LocalDateTime.of(2020, 11, 28, 16, 45));
        admission1.setDischargeDate(LocalDateTime.of(2020, 11, 28, 23, 56));

        AdmissionDto admission2 = new AdmissionDto();
        admission2.setId(2);
        admission2.setPatientID(1);
        admission2.setAdmissionDate(LocalDateTime.of(2020, 12, 7, 22, 14));
        admission2.setDischargeDate(null);

        when(restTemplate.getForObject(
                "https://example.com/Admissions",
                AdmissionDto[].class
        )).thenReturn(new AdmissionDto[]{admission1, admission2});

        List<AdmissionDto> result = client.getAllAdmissions();

        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
    }

    @Test
    void getAllAdmissions_returnsEmptyListWhenResponseIsNull() {
        when(restTemplate.getForObject(
                "https://example.com/Admissions",
                AdmissionDto[].class
        )).thenReturn(null);

        List<AdmissionDto> result = client.getAllAdmissions();

        assertEquals(List.of(), result);
    }

    @Test
    void getAllRoomAllocations_returnsMappedRoomAllocations() {
        RoomAllocationDto allocation1 = new RoomAllocationDto();
        allocation1.setId(1);
        allocation1.setAdmissionID(2);
        allocation1.setRoomID(3);
        allocation1.setTimeIn(LocalDateTime.of(2020, 12, 7, 22, 14));
        allocation1.setTimeOut(null);

        RoomAllocationDto allocation2 = new RoomAllocationDto();
        allocation2.setId(2);
        allocation2.setAdmissionID(1);
        allocation2.setRoomID(2);
        allocation2.setTimeIn(LocalDateTime.of(2020, 11, 28, 16, 45));
        allocation2.setTimeOut(LocalDateTime.of(2020, 11, 28, 20, 45));

        when(restTemplate.getForObject(
                "https://example.com/RoomAllocations",
                RoomAllocationDto[].class
        )).thenReturn(new RoomAllocationDto[]{allocation1, allocation2});

        List<RoomAllocationDto> result = client.getAllRoomAllocations();

        assertEquals(2, result.size());
        assertEquals(3, result.get(0).getRoomID());
        assertEquals(2, result.get(1).getRoomID());
    }

    @Test
    void getAllRoomAllocations_returnsEmptyListWhenResponseIsNull() {
        when(restTemplate.getForObject(
                "https://example.com/RoomAllocations",
                RoomAllocationDto[].class
        )).thenReturn(null);

        List<RoomAllocationDto> result = client.getAllRoomAllocations();

        assertEquals(List.of(), result);
    }
}