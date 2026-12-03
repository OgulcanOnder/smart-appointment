package com.ogulcanonder.smart_appointment.dto.response;

import java.time.LocalTime;
import java.util.List;

public record BreakTimeResponseDTO(
        EmployeeResponseDTO employee,
        List<LocalTime> startTime,
        List<LocalTime> endTime
) {
}
