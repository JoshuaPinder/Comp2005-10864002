package uk.ac.plymouth.comp2005maternityapi.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.plymouth.comp2005maternityapi.client.ExternalMaternityApiClient;
import uk.ac.plymouth.comp2005maternityapi.dto.AdmissionDto;
import uk.ac.plymouth.comp2005maternityapi.dto.RoomAllocationDto;


import java.util.List;

@RestController
public class DebugController {

    private final ExternalMaternityApiClient externalMaternityApiClient;

    public DebugController(ExternalMaternityApiClient externalMaternityApiClient) {
        this.externalMaternityApiClient = externalMaternityApiClient;
    }

    @GetMapping("/api/debug/admissions")
    public List<AdmissionDto> getAdmissions() {
        return externalMaternityApiClient.getAllAdmissions();
    }

    @GetMapping("/api/debug/room-allocations")
    public List<RoomAllocationDto> getRoomAllocations() {
        return externalMaternityApiClient.getAllRoomAllocations();
    }
}