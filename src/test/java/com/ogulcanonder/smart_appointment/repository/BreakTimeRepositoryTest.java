package com.ogulcanonder.smart_appointment.repository;

import com.ogulcanonder.smart_appointment.entity.Account;
import com.ogulcanonder.smart_appointment.entity.BreakTime;
import com.ogulcanonder.smart_appointment.entity.Business;
import com.ogulcanonder.smart_appointment.entity.City;
import com.ogulcanonder.smart_appointment.entity.District;
import com.ogulcanonder.smart_appointment.entity.Employee;
import com.ogulcanonder.smart_appointment.enums.AccountType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class BreakTimeRepositoryTest {

    @Autowired
    private BreakTimeRepository breakTimeRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    private BreakTime breakTime;

    @BeforeEach
    public void setup() {

        Account account = new Account();
        account.setPhone("5555555555");
        account.setEmail("testemail@gmail.com");
        account.setPassword("TestPassword12*");
        account.setAccountType(AccountType.EMPLOYEE);
        testEntityManager.persistAndFlush(account);

        City city = new City();
        city.setName("testCity");

        District district = new District();
        district.setName("testDistrict");
        district.setCity(city);

        city.setDistricts(List.of(district));

        testEntityManager.persistAndFlush(city);
        testEntityManager.persistAndFlush(district);

        Business business = new Business();
        business.setCity(city);
        business.setDistrict(district);
        business.setAddress(" Test Business Address");
        business.setName("Test Business Name");
        testEntityManager.persistAndFlush(business);

        Employee employee = new Employee();
        employee.setAccount(account);
        employee.setBusiness(business);
        employee.setName("Test Employee");
        employee.setSurname("Test Surname");
        testEntityManager.persistAndFlush(employee);

        breakTime = new BreakTime();
        breakTime.setStartTime(LocalTime.of(13, 0));
        breakTime.setEndTime(LocalTime.of(14, 0));
        breakTime.setEmployee(employee);
        testEntityManager.persistAndFlush(breakTime);
    }

    @Test
    public void updateById_shouldEmployeeBreakTimeHoursSuccessfully() {
        BreakTime updateBreakTime = new BreakTime();
        updateBreakTime.setStartTime(LocalTime.of(14, 0));
        updateBreakTime.setEndTime(LocalTime.of(15, 0));

        int updateRows = breakTimeRepository.updateById(breakTime.getId(), updateBreakTime.getStartTime(), updateBreakTime.getEndTime(), breakTime.getEmployee().getId());
        testEntityManager.clear();

        BreakTime updatedBreakTime = breakTimeRepository.findById(breakTime.getId()).get();

        assertThat(updateRows).isEqualTo(1);
        assertThat(updateBreakTime.getStartTime()).isEqualTo(updatedBreakTime.getStartTime());
        assertThat(updateBreakTime.getEndTime()).isEqualTo(updatedBreakTime.getEndTime());
    }

    @Test
    public void updateById_shouldNotUpdateBreakTime_whenBreakTimeNotFound() {
        BreakTime updateBreakTime = new BreakTime();
        updateBreakTime.setStartTime(LocalTime.of(14, 0));
        updateBreakTime.setEndTime(LocalTime.of(15, 0));

        Long nonExistingBreakTime = 1500L;

        int updateRows = breakTimeRepository.updateById(nonExistingBreakTime, updateBreakTime.getStartTime(), updateBreakTime.getEndTime(), breakTime.getEmployee().getId());
        testEntityManager.clear();

        BreakTime existingBreakTime = breakTimeRepository.findById(breakTime.getId()).get();

        assertThat(updateRows).isEqualTo(0);
        assertThat(existingBreakTime.getStartTime()).isEqualTo(breakTime.getStartTime());
        assertThat(existingBreakTime.getEndTime()).isEqualTo(breakTime.getEndTime());
    }


    @Test
    public void updateById_shouldNotUpdateBreakTime_whenEmployeeDoesNotExist() {
        BreakTime updateBreakTime = new BreakTime();
        updateBreakTime.setStartTime(LocalTime.of(14, 0));
        updateBreakTime.setEndTime(LocalTime.of(15, 0));

        Long nonExistingEmployeeId = 1500L;
        int updateRows = breakTimeRepository.updateById(breakTime.getId(), updateBreakTime.getStartTime(), updateBreakTime.getEndTime(), nonExistingEmployeeId);
        testEntityManager.clear();

        BreakTime existingBreakTime = breakTimeRepository.findById(breakTime.getId()).get();

        assertThat(updateRows).isEqualTo(0);
        assertThat(existingBreakTime.getStartTime()).isEqualTo(breakTime.getStartTime());
        assertThat(existingBreakTime.getEndTime()).isEqualTo(breakTime.getEndTime());
    }


    @Test
    public void deleteByIdWithEmployeeId_shouldEmployeeBreakTimeHoursSuccessfully() {
        int deleteRows = breakTimeRepository.deleteByIdWithEmployeeId(breakTime.getId(), breakTime.getEmployee().getId());
        testEntityManager.clear();

        assertThat(deleteRows).isEqualTo(1);
        assertThat(breakTimeRepository.findById(breakTime.getId())).isEmpty();
    }

    @Test
    public void deleteByIdWithEmployeeId_shouldNotDeleteBreakTime_whenBreakTimeNotFound() {
        Long nonExistingBreakTime = 1500L;
        int deleteRows = breakTimeRepository.deleteByIdWithEmployeeId(nonExistingBreakTime, breakTime.getEmployee().getId());
        testEntityManager.clear();
        assertThat(deleteRows).isEqualTo(0);
        assertThat(breakTimeRepository.findById(nonExistingBreakTime)).isEmpty();
    }

    @Test
    public void deleteByIdWithEmployeeId_shouldNotDeleteBreakTime_whenEmployeeDoesNotExist() {
        Long nonExistingEmployeeId = 1500L;
        int deleteRows = breakTimeRepository.deleteByIdWithEmployeeId(breakTime.getId(), nonExistingEmployeeId);
        testEntityManager.clear();
        assertThat(deleteRows).isEqualTo(0);
        assertThat(breakTimeRepository.findById(breakTime.getId())).isPresent();
    }

}
