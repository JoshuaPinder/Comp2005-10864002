package uk.ac.plymouth.comp2005maternityapi.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import uk.ac.plymouth.comp2005maternityapi.dto.AdmissionDto;
import uk.ac.plymouth.comp2005maternityapi.dto.AllocationDto;
import uk.ac.plymouth.comp2005maternityapi.dto.EmployeeDto;
import uk.ac.plymouth.comp2005maternityapi.dto.PatientDto;
import uk.ac.plymouth.comp2005maternityapi.dto.RoomAllocationDto;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
public class ExternalMaternityApiClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public ExternalMaternityApiClient(RestTemplate restTemplate,
                                      @Value("${external.api.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public List<AdmissionDto> getAllAdmissions() {
        AdmissionDto[] response = restTemplate.getForObject(
                baseUrl + "/Admissions",
                AdmissionDto[].class
        );
        return response != null ? Arrays.asList(response) : Collections.emptyList();
    }

    public List<AllocationDto> getAllAllocations() {
        AllocationDto[] response = restTemplate.getForObject(
                baseUrl + "/Allocations",
                AllocationDto[].class
        );
        return response != null ? Arrays.asList(response) : Collections.emptyList();
    }

    public List<EmployeeDto> getAllEmployees() {
        EmployeeDto[] response = restTemplate.getForObject(
                baseUrl + "/Employees",
                EmployeeDto[].class
        );
        return response != null ? Arrays.asList(response) : Collections.emptyList();
    }

    public List<PatientDto> getAllPatients() {
        PatientDto[] response = restTemplate.getForObject(
                baseUrl + "/Patients",
                PatientDto[].class
        );
        return response != null ? Arrays.asList(response) : Collections.emptyList();
    }

    public List<RoomAllocationDto> getAllRoomAllocations() {
        RoomAllocationDto[] response = restTemplate.getForObject(
                baseUrl + "/RoomAllocations",
                RoomAllocationDto[].class
        );
        return response != null ? Arrays.asList(response) : Collections.emptyList();
    }
}