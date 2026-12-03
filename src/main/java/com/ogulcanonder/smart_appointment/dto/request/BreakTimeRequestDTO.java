package com.ogulcanonder.smart_appointment.dto.request;

import com.ogulcanonder.smart_appointment.validator.TimeRange;
import com.ogulcanonder.smart_appointment.validator.ValidTimeRange;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

@ValidTimeRange
public record BreakTimeRequestDTO(
        @NotNull(message = "Start time cannot be null")
        LocalTime startTime,
        @NotNull(message = "End time cannot be null")
        LocalTime endTime
) implements TimeRange {
}
