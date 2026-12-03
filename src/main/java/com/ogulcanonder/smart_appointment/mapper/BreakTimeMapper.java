package com.ogulcanonder.smart_appointment.mapper;

import com.ogulcanonder.smart_appointment.dto.response.BreakTimeResponseDTO;
import com.ogulcanonder.smart_appointment.entity.BreakTime;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BreakTimeMapper {
    private final EmployeeMapper employeeMapper;

    public BreakTimeMapper(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    public BreakTimeResponseDTO toResponseDto(BreakTime breakTime) {
        if (breakTime == null) {
            return null;
        }
        return new BreakTimeResponseDTO(
                employeeMapper.toResponseDto(breakTime.getEmployee()),
                List.of(breakTime.getStartTime()),
                List.of(breakTime.getEndTime())
        );
    }

    public BreakTimeResponseDTO toResponseDto(List<BreakTime> breakTimes) {
        if (breakTimes == null || breakTimes.isEmpty()) {
            return null;
        }
        return new BreakTimeResponseDTO(
                employeeMapper.toResponseDto(breakTimes.getFirst().getEmployee()),
                breakTimes.stream().map(BreakTime::getStartTime).toList(),
                breakTimes.stream().map(BreakTime::getEndTime).toList()
        );

    }
}
