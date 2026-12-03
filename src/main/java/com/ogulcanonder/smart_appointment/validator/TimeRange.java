package com.ogulcanonder.smart_appointment.validator;

import java.time.LocalTime;

public interface TimeRange {
    LocalTime startTime();
    LocalTime endTime();
}
