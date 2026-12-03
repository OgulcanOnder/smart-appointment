package com.ogulcanonder.smart_appointment.repository;

import com.ogulcanonder.smart_appointment.entity.BreakTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface BreakTimeRepository extends JpaRepository<BreakTime, Long> {
    List<BreakTime> findAllByEmployeeId(Long employeeId);

    @Modifying
    @Query("UPDATE BreakTime b SET b.startTime=:startTime, b.endTime=:endTime" +
            " WHERE b.employee.id=:employeeId AND b.id=:id")
    int updateById(@Param("id") Long id, @Param("startTime") LocalTime startTime,
                   @Param("endTime") LocalTime endTime, @Param("employeeId") Long employeeId);

    @Modifying
    @Query("DELETE FROM BreakTime b WHERE b.employee.id=:employeeId AND b.id=:id")
    int deleteByIdWithEmployeeId(@Param("id") Long id, @Param("employeeId") Long employeeId);
}
