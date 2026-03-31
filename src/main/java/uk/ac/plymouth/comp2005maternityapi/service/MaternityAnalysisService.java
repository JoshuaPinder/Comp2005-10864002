package uk.ac.plymouth.comp2005maternityapi.service;

import org.springframework.stereotype.Service;
import uk.ac.plymouth.comp2005maternityapi.client.ExternalMaternityApiClient;
import uk.ac.plymouth.comp2005maternityapi.dto.AdmissionDto;
import uk.ac.plymouth.comp2005maternityapi.dto.AllocationDto;
import uk.ac.plymouth.comp2005maternityapi.dto.EmployeeDto;
import uk.ac.plymouth.comp2005maternityapi.dto.PatientDto;
import uk.ac.plymouth.comp2005maternityapi.dto.RoomAllocationDto;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MaternityAnalysisService {

    private final ExternalMaternityApiClient externalMaternityApiClient;
    private final Clock clock;

    public MaternityAnalysisService(ExternalMaternityApiClient externalMaternityApiClient, Clock clock) {
        this.externalMaternityApiClient = externalMaternityApiClient;
        this.clock = clock;
    }

    public List<Integer> getRoomsUsedByPatient(Integer patientId) {
        Set<Integer> admissionIds = externalMaternityApiClient.getAllAdmissions().stream()
                .filter(admission -> Objects.equals(admission.getPatientID(), patientId))
                .map(AdmissionDto::getId)
                .collect(Collectors.toSet());

        return externalMaternityApiClient.getAllRoomAllocations().stream()
                .filter(roomAllocation -> admissionIds.contains(roomAllocation.getAdmissionID()))
                .map(RoomAllocationDto::getRoomID)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    public List<PatientDto> getPatientsInRoomWithinLast7Days(Integer roomId) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime sevenDaysAgo = now.minusDays(7);

        List<RoomAllocationDto> matchingRoomAllocations = externalMaternityApiClient.getAllRoomAllocations().stream()
                .filter(roomAllocation -> Objects.equals(roomAllocation.getRoomID(), roomId))
                .filter(roomAllocation -> overlapsLastSevenDays(roomAllocation, sevenDaysAgo, now))
                .toList();

        Set<Integer> admissionIds = matchingRoomAllocations.stream()
                .map(RoomAllocationDto::getAdmissionID)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<Integer> patientIds = externalMaternityApiClient.getAllAdmissions().stream()
                .filter(admission -> admissionIds.contains(admission.getId()))
                .map(AdmissionDto::getPatientID)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        return externalMaternityApiClient.getAllPatients().stream()
                .filter(patient -> patientIds.contains(patient.getId()))
                .toList();
    }

    public List<Integer> getLeastUsedRooms() {
        Map<Integer, Long> roomUsageCounts = externalMaternityApiClient.getAllRoomAllocations().stream()
                .map(RoomAllocationDto::getRoomID)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(roomId -> roomId, Collectors.counting()));

        if (roomUsageCounts.isEmpty()) {
            return List.of();
        }

        long minimumUsage = roomUsageCounts.values().stream()
                .min(Long::compareTo)
                .orElse(0L);

        return roomUsageCounts.entrySet().stream()
                .filter(entry -> entry.getValue() == minimumUsage)
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }

    public List<EmployeeDto> getStaffResponsibleForThreeOrMorePatientsConcurrently() {
        Map<Integer, List<AllocationDto>> allocationsByEmployee = externalMaternityApiClient.getAllAllocations().stream()
                .filter(allocation -> allocation.getEmployeeID() != null)
                .collect(Collectors.groupingBy(AllocationDto::getEmployeeID));

        Set<Integer> overloadedEmployeeIds = allocationsByEmployee.entrySet().stream()
                .filter(entry -> hasThreeOrMoreConcurrentAllocations(entry.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        return externalMaternityApiClient.getAllEmployees().stream()
                .filter(employee -> overloadedEmployeeIds.contains(employee.getId()))
                .toList();
    }

    private boolean overlapsLastSevenDays(RoomAllocationDto roomAllocation,
                                          LocalDateTime sevenDaysAgo,
                                          LocalDateTime now) {
        LocalDateTime timeIn = roomAllocation.getTimeIn();
        LocalDateTime timeOut = roomAllocation.getTimeOut();

        if (timeIn == null) {
            return false;
        }

        LocalDateTime effectiveTimeOut = (timeOut != null) ? timeOut : now;

        return !timeIn.isAfter(now) && !effectiveTimeOut.isBefore(sevenDaysAgo);
    }

    private boolean hasThreeOrMoreConcurrentAllocations(List<AllocationDto> allocations) {
        List<LocalDateTime> candidateTimes = allocations.stream()
                .map(AllocationDto::getStartTime)
                .filter(Objects::nonNull)
                .sorted()
                .toList();

        for (LocalDateTime candidateTime : candidateTimes) {
            long activeCount = allocations.stream()
                    .filter(allocation -> isActiveAt(allocation, candidateTime))
                    .count();

            if (activeCount >= 3) {
                return true;
            }
        }

        return false;
    }

    private boolean isActiveAt(AllocationDto allocation, LocalDateTime time) {
        if (allocation.getStartTime() == null) {
            return false;
        }

        LocalDateTime endTime = allocation.getEndTime() != null
                ? allocation.getEndTime()
                : LocalDateTime.now(clock);

        return !allocation.getStartTime().isAfter(time) && !endTime.isBefore(time);
    }
}