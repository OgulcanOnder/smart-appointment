package com.ogulcanonder.smart_appointment.service;


import com.ogulcanonder.smart_appointment.dto.request.BreakTimeRequestDTO;
import com.ogulcanonder.smart_appointment.dto.response.AccountResponseDTO;
import com.ogulcanonder.smart_appointment.dto.response.BreakTimeResponseDTO;
import com.ogulcanonder.smart_appointment.dto.response.EmployeeResponseDTO;
import com.ogulcanonder.smart_appointment.dto.response.WorkingHourResponseDTO;
import com.ogulcanonder.smart_appointment.entity.Account;
import com.ogulcanonder.smart_appointment.entity.BreakTime;
import com.ogulcanonder.smart_appointment.entity.Employee;
import com.ogulcanonder.smart_appointment.enums.AccountType;
import com.ogulcanonder.smart_appointment.exception.BreakTimeOverlappingException;
import com.ogulcanonder.smart_appointment.exception.ResourceNotFoundException;
import com.ogulcanonder.smart_appointment.mapper.BreakTimeMapper;
import com.ogulcanonder.smart_appointment.repository.BreakTimeRepository;
import com.ogulcanonder.smart_appointment.service.impl.BreakTimeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.BadCredentialsException;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

public class BreakTimeServiceImplTest {

    private BreakTimeRepository breakTimeRepository;
    private CurrentAccountProvider currentAccountProvider;
    private BreakTimeMapper breakTimeMapper;
    private WorkingHourService workingHourService;
    private BreakTimeServiceImpl breakTimeServiceImpl;

    @BeforeEach
    public void setup() {
        breakTimeRepository = Mockito.mock(BreakTimeRepository.class);
        currentAccountProvider = Mockito.mock(CurrentAccountProvider.class);
        breakTimeMapper = Mockito.mock(BreakTimeMapper.class);
        workingHourService = Mockito.mock(WorkingHourService.class);
        breakTimeServiceImpl = new BreakTimeServiceImpl(breakTimeRepository, currentAccountProvider, breakTimeMapper, workingHourService);
    }

    @Test
    public void add_shouldEmployeeBreakTimeHoursSuccessfully() {

        Employee employee = new Employee();
        employee.setId(1L);

        Account account = new Account();
        account.setId(1L);
        account.setEmployee(employee);

        BreakTimeRequestDTO breakTimeRequestDTO = new BreakTimeRequestDTO(LocalTime.of(13, 0), LocalTime.of(14, 0));

        AccountResponseDTO accountResponseDTO = new AccountResponseDTO("test@gmail.com", "5555555555", AccountType.EMPLOYEE);

        EmployeeResponseDTO employeeResponseDTO = new EmployeeResponseDTO(1L, "Employee", "Test", accountResponseDTO);

        WorkingHourResponseDTO workingHourResponseDTO = new WorkingHourResponseDTO(LocalTime.of(9, 0), LocalTime.of(18, 0),
                30, Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY), employeeResponseDTO);

        Mockito.when(currentAccountProvider.getCurrentAccount()).thenReturn(account);
        Mockito.when(workingHourService.findByEmployeeId(account.getEmployee().getId())).thenReturn(workingHourResponseDTO);
        Mockito.when(breakTimeRepository.findAllByEmployeeId(account.getEmployee().getId())).thenReturn(Collections.emptyList());

        BreakTime breakTime = BreakTime.builder()
                .startTime(breakTimeRequestDTO.startTime())
                .endTime(breakTimeRequestDTO.endTime())
                .employee(employee)
                .build();

        BreakTime save = breakTimeRepository.save(breakTime);
        BreakTimeResponseDTO expectedResult = new BreakTimeResponseDTO(employeeResponseDTO, List.of(breakTimeRequestDTO.startTime()), List.of(breakTimeRequestDTO.endTime()));
        Mockito.when(breakTimeRepository.save(any(BreakTime.class))).thenReturn(save);
        Mockito.when(breakTimeMapper.toResponseDto(save)).thenReturn(expectedResult);

        BreakTimeResponseDTO result = breakTimeServiceImpl.add(breakTimeRequestDTO);

        assertEquals(expectedResult, result);
        Mockito.verify(currentAccountProvider, Mockito.times(1)).getCurrentAccount();
        Mockito.verify(workingHourService, Mockito.times(1)).findByEmployeeId(account.getEmployee().getId());
        Mockito.verify(breakTimeRepository, Mockito.times(1)).findAllByEmployeeId(account.getEmployee().getId());
        Mockito.verify(breakTimeRepository, Mockito.times(1)).save(breakTime);
        Mockito.verify(breakTimeMapper, Mockito.times(1)).toResponseDto(save);
    }


    @Test
    public void add_shouldThrowException_whenEmployeeWorkingHoursNotFound() {

        Employee employee = new Employee();
        employee.setId(1L);

        Account account = new Account();
        account.setId(1L);
        account.setEmployee(employee);

        BreakTimeRequestDTO breakTimeRequestDTO = new BreakTimeRequestDTO(LocalTime.of(13, 0), LocalTime.of(14, 0));

        Mockito.when(currentAccountProvider.getCurrentAccount()).thenReturn(account);
        Mockito.when(workingHourService.findByEmployeeId(account.getEmployee().getId()))
                .thenThrow(new ResourceNotFoundException(" The Employee Not Found Working Hours"));

        assertThrows(ResourceNotFoundException.class, () -> breakTimeServiceImpl.add(breakTimeRequestDTO));

    }

    @Test
    public void add_shouldThrowException_whenNotWithinWorkingHours() {

        Employee employee = new Employee();
        employee.setId(1L);

        Account account = new Account();
        account.setId(1L);
        account.setEmployee(employee);

        BreakTimeRequestDTO breakTimeRequestDTO = new BreakTimeRequestDTO(LocalTime.of(20, 0), LocalTime.of(21, 0));

        AccountResponseDTO accountResponseDTO = new AccountResponseDTO("test@gmail.com", "5555555555", AccountType.EMPLOYEE);

        EmployeeResponseDTO employeeResponseDTO = new EmployeeResponseDTO(1L, "Employee", "Test", accountResponseDTO);

        WorkingHourResponseDTO workingHourResponseDTO = new WorkingHourResponseDTO(LocalTime.of(9, 0), LocalTime.of(18, 0),
                30, Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY), employeeResponseDTO);

        Mockito.when(currentAccountProvider.getCurrentAccount()).thenReturn(account);
        Mockito.when(workingHourService.findByEmployeeId(account.getEmployee().getId())).thenReturn(workingHourResponseDTO);
        Mockito.when(breakTimeRepository.findAllByEmployeeId(account.getEmployee().getId())).thenReturn(Collections.emptyList());

        assertThrows(BadCredentialsException.class, () -> breakTimeServiceImpl.add(breakTimeRequestDTO));
    }

    @Test
    public void add_shouldThrowException_whenOverLappingBreakTime() {

        Employee employee = new Employee();
        employee.setId(1L);

        Account account = new Account();
        account.setId(1L);
        account.setEmployee(employee);

        BreakTimeRequestDTO breakTimeRequestDTO = new BreakTimeRequestDTO(LocalTime.of(13, 20), LocalTime.of(14, 0));

        AccountResponseDTO accountResponseDTO = new AccountResponseDTO("test@gmail.com", "5555555555", AccountType.EMPLOYEE);

        EmployeeResponseDTO employeeResponseDTO = new EmployeeResponseDTO(1L, "Employee", "Test", accountResponseDTO);

        WorkingHourResponseDTO workingHourResponseDTO = new WorkingHourResponseDTO(LocalTime.of(9, 0), LocalTime.of(18, 0),
                30, Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY), employeeResponseDTO);

        BreakTime existingBreakTime = BreakTime.builder()
                .startTime(LocalTime.of(13, 0))
                .endTime(LocalTime.of(14, 30))
                .employee(employee)
                .build();

        Mockito.when(currentAccountProvider.getCurrentAccount()).thenReturn(account);
        Mockito.when(workingHourService.findByEmployeeId(account.getEmployee().getId())).thenReturn(workingHourResponseDTO);
        Mockito.when(breakTimeRepository.findAllByEmployeeId(account.getEmployee().getId())).thenReturn(List.of(existingBreakTime));

        assertThrows(BreakTimeOverlappingException.class, () -> breakTimeServiceImpl.add(breakTimeRequestDTO));
    }


    @Test
    public void getAllBreakTimeByEmployeeId_shouldReturnAllBreakTime() {
        Employee employee = new Employee();
        employee.setId(1L);

        Account account = new Account();
        account.setId(1L);
        account.setEmployee(employee);

        AccountResponseDTO accountResponseDTO = new AccountResponseDTO("test@gmail.com", "5555555555", AccountType.EMPLOYEE);

        EmployeeResponseDTO employeeResponseDTO = new EmployeeResponseDTO(1L, "Employee", "Test", accountResponseDTO);

        BreakTime breakTime = BreakTime.builder()
                .startTime(LocalTime.of(13, 0))
                .endTime(LocalTime.of(14, 30))
                .employee(employee)
                .build();

        List<BreakTime> allBreakTimes = List.of(breakTime);

        BreakTimeResponseDTO expectedResult = new BreakTimeResponseDTO(employeeResponseDTO, List.of(breakTime.getStartTime()), List.of(breakTime.getEndTime()));

        Mockito.when(currentAccountProvider.getCurrentAccount()).thenReturn(account);
        Mockito.when(breakTimeRepository.findAllByEmployeeId(employee.getId())).thenReturn(allBreakTimes);
        Mockito.when(breakTimeMapper.toResponseDto(allBreakTimes)).thenReturn(expectedResult);

        BreakTimeResponseDTO result = breakTimeServiceImpl.getAllByEmployeeId();

        assertEquals(expectedResult, result);

    }

    @Test
    public void getAllBreakTimeByEmployeeId_shouldEmptyBreakTime_whenNotAvailableBreakTime() {
        Employee employee = new Employee();
        employee.setId(1L);

        Account account = new Account();
        account.setId(1L);
        account.setEmployee(employee);

        AccountResponseDTO accountResponseDTO = new AccountResponseDTO("test@gmail.com", "5555555555", AccountType.EMPLOYEE);

        EmployeeResponseDTO employeeResponseDTO = new EmployeeResponseDTO(1L, "Employee", "Test", accountResponseDTO);

        List<BreakTime> allBreakTimes = new ArrayList<>();

        BreakTimeResponseDTO expectedResult = new BreakTimeResponseDTO(employeeResponseDTO, Collections.emptyList(), Collections.emptyList());

        Mockito.when(currentAccountProvider.getCurrentAccount()).thenReturn(account);
        Mockito.when(breakTimeRepository.findAllByEmployeeId(employee.getId())).thenReturn(allBreakTimes);
        Mockito.when(breakTimeMapper.toResponseDto(allBreakTimes)).thenReturn(expectedResult);

        BreakTimeResponseDTO result = breakTimeServiceImpl.getAllByEmployeeId();

        assertEquals(expectedResult, result);
    }

    @Test
    public void updateById_shouldUpdateBreakTimeSuccessfully() {
        Employee employee = new Employee();
        employee.setId(1L);

        Account account = new Account();
        account.setId(1L);
        account.setEmployee(employee);

        BreakTimeRequestDTO breakTimeRequestDTO = new BreakTimeRequestDTO(LocalTime.of(15, 0), LocalTime.of(15, 15));

        AccountResponseDTO accountResponseDTO = new AccountResponseDTO("test@gmail.com", "5555555555", AccountType.EMPLOYEE);

        EmployeeResponseDTO employeeResponseDTO = new EmployeeResponseDTO(1L, "Employee", "Test", accountResponseDTO);

        WorkingHourResponseDTO workingHourResponseDTO = new WorkingHourResponseDTO(LocalTime.of(9, 0), LocalTime.of(18, 0),
                30, Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY), employeeResponseDTO);

        BreakTime breakTime = BreakTime.builder()
                .startTime(LocalTime.of(13, 0))
                .endTime(LocalTime.of(14, 0))
                .employee(employee)
                .build();
        breakTime.setId(1L);

        Mockito.when(currentAccountProvider.getCurrentAccount()).thenReturn(account);
        Mockito.when(workingHourService.findByEmployeeId(account.getEmployee().getId())).thenReturn(workingHourResponseDTO);
        Mockito.when(breakTimeRepository.findAllByEmployeeId(account.getEmployee().getId())).thenReturn(List.of(breakTime));

        Mockito.when(breakTimeRepository.updateById(breakTime.getId(), breakTimeRequestDTO.startTime(), breakTimeRequestDTO.endTime(), employee.getId())).thenReturn(1);
        breakTimeServiceImpl.updateById(breakTime.getId(), breakTimeRequestDTO);

        Mockito.verify(currentAccountProvider, Mockito.times(1)).getCurrentAccount();
        Mockito.verify(workingHourService, Mockito.times(1)).findByEmployeeId(employee.getId());
        Mockito.verify(breakTimeRepository, Mockito.times(1)).findAllByEmployeeId(employee.getId());
        Mockito.verify(breakTimeRepository, Mockito.times(1)).updateById(
                breakTime.getId(),
                breakTimeRequestDTO.startTime(),
                breakTimeRequestDTO.endTime(),
                employee.getId()
        );
    }

    @Test
    public void updateById_shouldThrowException_whenBreakTimeNotFound() {
        Employee employee = new Employee();
        employee.setId(1L);

        Account account = new Account();
        account.setId(1L);
        account.setEmployee(employee);

        Long notFoundBreakTimeId=100L;

        BreakTimeRequestDTO breakTimeRequestDTO = new BreakTimeRequestDTO(LocalTime.of(13, 0), LocalTime.of(14, 0));

        Mockito.when(currentAccountProvider.getCurrentAccount()).thenReturn(account);
        Mockito.when(workingHourService.findByEmployeeId(account.getEmployee().getId()))
                .thenThrow(new ResourceNotFoundException(" The Employee Not Found Working Hours"));

        assertThrows(ResourceNotFoundException.class, () -> breakTimeServiceImpl.updateById(notFoundBreakTimeId, breakTimeRequestDTO));
    }

    @Test
    public void updateById_shouldThrowException_whenNotWithinWorkingHours() {

        Employee employee = new Employee();
        employee.setId(1L);

        Account account = new Account();
        account.setId(1L);
        account.setEmployee(employee);

        Long notFoundBreakTimeId=100L;

        BreakTimeRequestDTO breakTimeRequestDTO = new BreakTimeRequestDTO(LocalTime.of(20, 0), LocalTime.of(21, 0));

        AccountResponseDTO accountResponseDTO = new AccountResponseDTO("test@gmail.com", "5555555555", AccountType.EMPLOYEE);

        EmployeeResponseDTO employeeResponseDTO = new EmployeeResponseDTO(1L, "Employee", "Test", accountResponseDTO);

        WorkingHourResponseDTO workingHourResponseDTO = new WorkingHourResponseDTO(LocalTime.of(9, 0), LocalTime.of(18, 0),
                30, Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY), employeeResponseDTO);

        Mockito.when(currentAccountProvider.getCurrentAccount()).thenReturn(account);
        Mockito.when(workingHourService.findByEmployeeId(account.getEmployee().getId())).thenReturn(workingHourResponseDTO);
        Mockito.when(breakTimeRepository.findAllByEmployeeId(account.getEmployee().getId())).thenReturn(Collections.emptyList());

        assertThrows(BadCredentialsException.class, () -> breakTimeServiceImpl.updateById(notFoundBreakTimeId,breakTimeRequestDTO));
    }

    @Test
    public void updateById_shouldThrowException_whenOverLappingBreakTime() {

        Employee employee = new Employee();
        employee.setId(1L);

        Account account = new Account();
        account.setId(1L);
        account.setEmployee(employee);

        BreakTimeRequestDTO breakTimeRequestDTO = new BreakTimeRequestDTO(LocalTime.of(13, 20), LocalTime.of(14, 0));

        AccountResponseDTO accountResponseDTO = new AccountResponseDTO("test@gmail.com", "5555555555", AccountType.EMPLOYEE);

        EmployeeResponseDTO employeeResponseDTO = new EmployeeResponseDTO(1L, "Employee", "Test", accountResponseDTO);

        WorkingHourResponseDTO workingHourResponseDTO = new WorkingHourResponseDTO(LocalTime.of(9, 0), LocalTime.of(18, 0),
                30, Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY), employeeResponseDTO);

        BreakTime existingBreakTime = BreakTime.builder()
                .startTime(LocalTime.of(13, 0))
                .endTime(LocalTime.of(14, 30))
                .employee(employee)
                .build();
        existingBreakTime.setId(1L);

        Mockito.when(currentAccountProvider.getCurrentAccount()).thenReturn(account);
        Mockito.when(workingHourService.findByEmployeeId(account.getEmployee().getId())).thenReturn(workingHourResponseDTO);
        Mockito.when(breakTimeRepository.findAllByEmployeeId(account.getEmployee().getId())).thenReturn(List.of(existingBreakTime));

        assertThrows(BreakTimeOverlappingException.class, () -> breakTimeServiceImpl.updateById(existingBreakTime.getId(), breakTimeRequestDTO));
    }

}
