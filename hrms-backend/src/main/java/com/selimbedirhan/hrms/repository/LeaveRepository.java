package com.selimbedirhan.hrms.repository;

import com.selimbedirhan.hrms.entity.Employee;
import com.selimbedirhan.hrms.entity.Leave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LeaveRepository extends JpaRepository<Leave, Long> {

    List<Leave> findAllByEmployee(Employee employee);

    @Query("SELECT COALESCE(SUM(l.totalDays), 0) FROM Leave l WHERE l.employee = :employee")
    int getTotalLeaveDaysByEmployee(@Param("employee") Employee employee);
}
