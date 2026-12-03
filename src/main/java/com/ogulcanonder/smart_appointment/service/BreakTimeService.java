package com.ogulcanonder.smart_appointment.service;

import com.ogulcanonder.smart_appointment.dto.request.BreakTimeRequestDTO;
import com.ogulcanonder.smart_appointment.dto.response.BreakTimeResponseDTO;

public interface BreakTimeService {
    public BreakTimeResponseDTO add(BreakTimeRequestDTO breakTimeRequestDTO);

    public BreakTimeResponseDTO getAllByEmployeeId();

    public void updateById(Long id, BreakTimeRequestDTO breakTimeRequestDTO);

    public void deleteById(Long id);
}
