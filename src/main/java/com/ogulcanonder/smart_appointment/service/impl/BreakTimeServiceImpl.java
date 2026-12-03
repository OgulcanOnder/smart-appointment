package com.ogulcanonder.smart_appointment.service.impl;

import com.ogulcanonder.smart_appointment.dto.request.BreakTimeRequestDTO;
import com.ogulcanonder.smart_appointment.dto.response.BreakTimeResponseDTO;
import com.ogulcanonder.smart_appointment.dto.response.WorkingHourResponseDTO;
import com.ogulcanonder.smart_appointment.entity.Account;
import com.ogulcanonder.smart_appointment.entity.BreakTime;
import com.ogulcanonder.smart_appointment.exception.BreakTimeOverlappingException;
import com.ogulcanonder.smart_appointment.exception.ResourceNotFoundException;
import com.ogulcanonder.smart_appointment.mapper.BreakTimeMapper;
import com.ogulcanonder.smart_appointment.repository.BreakTimeRepository;
import com.ogulcanonder.smart_appointment.service.BreakTimeService;
import com.ogulcanonder.smart_appointment.service.CurrentAccountProvider;
import com.ogulcanonder.smart_appointment.service.WorkingHourService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BreakTimeServiceImpl implements BreakTimeService {
    private final BreakTimeRepository breakTimeRepository;
    private final CurrentAccountProvider currentAccountProvider;
    private final BreakTimeMapper breakTimeMapper;
    private final WorkingHourService workingHourService;

    public BreakTimeServiceImpl(BreakTimeRepository breakTimeRepository, CurrentAccountProvider currentAccountProvider,
                                BreakTimeMapper breakTimeMapper, WorkingHourService workingHourService) {
        this.breakTimeRepository = breakTimeRepository;
        this.currentAccountProvider = currentAccountProvider;
        this.breakTimeMapper = breakTimeMapper;
        this.workingHourService = workingHourService;
    }


    @Transactional
    @Override
    public BreakTimeResponseDTO add(BreakTimeRequestDTO breakTimeRequestDTO) {
        Account account = currentAccountProvider.getCurrentAccount();
        WorkingHourResponseDTO workingHour = workingHourService.findByEmployeeId(account.getEmployee().getId());
        List<BreakTime> existingBreakTimes = breakTimeRepository.findAllByEmployeeId(account.getEmployee().getId());
        if (isWithinWorkingHours(breakTimeRequestDTO.startTime(), breakTimeRequestDTO.endTime(),
                workingHour.startTime(), workingHour.endTime())) {
            validateNoOverlappingBreakTime(
                    breakTimeRequestDTO.startTime(), breakTimeRequestDTO.endTime(), existingBreakTimes);
            BreakTime breakTime = BreakTime.builder()
                    .startTime(breakTimeRequestDTO.startTime())
                    .endTime(breakTimeRequestDTO.endTime())
                    .employee(account.getEmployee())
                    .build();
            return breakTimeMapper.toResponseDto(breakTimeRepository.save(breakTime));
        }
        throw new BadCredentialsException("The break durations entered are not included in the working hours range.");
    }

    @Override
    public BreakTimeResponseDTO getAllByEmployeeId() {
        Long employeeId = currentAccountProvider.getCurrentAccount().getEmployee().getId();
        return breakTimeMapper.toResponseDto(breakTimeRepository.findAllByEmployeeId(employeeId));
    }

    @Transactional
    @Override
    public void updateById(Long id, BreakTimeRequestDTO breakTimeRequestDTO) {
        Long employeeId = currentAccountProvider.getCurrentAccount().getEmployee().getId();
        WorkingHourResponseDTO workingHour = workingHourService.findByEmployeeId(employeeId);
        List<BreakTime> existingBreakTimes = breakTimeRepository.findAllByEmployeeId(employeeId);
        if (isWithinWorkingHours(breakTimeRequestDTO.startTime(), breakTimeRequestDTO.endTime(),
                workingHour.startTime(), workingHour.endTime())) {
            validateNoOverlappingBreakTime(
                    breakTimeRequestDTO.startTime(), breakTimeRequestDTO.endTime(), existingBreakTimes);
            int updateRows = breakTimeRepository.updateById(
                    id, breakTimeRequestDTO.startTime(), breakTimeRequestDTO.endTime(), employeeId);
            if (updateRows == 0) {
                throw new ResourceNotFoundException("Break time not found");
            }
        } else {
            throw new BadCredentialsException(
                    "The break durations entered are not included in the working hours range.");
        }
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        Long employeeId = currentAccountProvider.getCurrentAccount().getEmployee().getId();
        int deleteRows = breakTimeRepository.deleteByIdWithEmployeeId(id, employeeId);
        if (deleteRows == 0) {
            throw new ResourceNotFoundException("Break time not found");
        }
    }

    private boolean isWithinWorkingHours(LocalTime startTime, LocalTime endTime,
                                         LocalTime workingStartTime, LocalTime workingEndTime) {
        return !startTime.isBefore(workingStartTime) && !startTime.isAfter(workingEndTime)
                && !endTime.isBefore(workingStartTime) && !endTime.isAfter(workingEndTime);
    }

    private void validateNoOverlappingBreakTime(LocalTime newStartTime, LocalTime newEndTime,
                                                List<BreakTime> existingBreakTimes) {
        boolean hasOverlappingBreakTime = existingBreakTimes.stream()
                .anyMatch(existing -> isOverlapping(newStartTime, newEndTime,
                        existing.getStartTime(), existing.getEndTime()));
        if (hasOverlappingBreakTime) {
            throw new BreakTimeOverlappingException("The break durations entered overlap with an existing break.");
        }
    }

    private boolean isOverlapping(LocalTime newStartTime, LocalTime newEndTime,
                                  LocalTime existingStartTime, LocalTime existingEndTime) {
        return newStartTime.isBefore(existingEndTime) && newEndTime.isAfter(existingStartTime);
    }

}
