package uk.ac.plymouth.comp2005maternityapi.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.plymouth.comp2005maternityapi.dto.PatientDto;
import uk.ac.plymouth.comp2005maternityapi.dto.EmployeeDto;
import uk.ac.plymouth.comp2005maternityapi.service.MaternityAnalysisService;

import java.util.List;

@RestController
public class MaternityController {

    private final MaternityAnalysisService maternityAnalysisService;

    public MaternityController(MaternityAnalysisService maternityAnalysisService) {
        this.maternityAnalysisService = maternityAnalysisService;
    }

    @GetMapping("/api/patients/{patientId}/rooms")
    public List<Integer> getRoomsUsedByPatient(@PathVariable Integer patientId) {
        return maternityAnalysisService.getRoomsUsedByPatient(patientId);
    }

    @GetMapping("/api/rooms/{roomId}/patients/recent")
    public List<PatientDto> getPatientsInRoomWithinLast7Days(@PathVariable Integer roomId) {
        return maternityAnalysisService.getPatientsInRoomWithinLast7Days(roomId);
    }

    @GetMapping("/api/rooms/least-used")
    public List<Integer> getLeastUsedRooms() {
        return maternityAnalysisService.getLeastUsedRooms();
    }

    @GetMapping("/api/staff/overloaded")
    public List<EmployeeDto> getStaffResponsibleForThreeOrMorePatientsConcurrently() {
        return maternityAnalysisService.getStaffResponsibleForThreeOrMorePatientsConcurrently();
    }
}