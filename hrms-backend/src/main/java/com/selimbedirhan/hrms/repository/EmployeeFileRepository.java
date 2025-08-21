package com.selimbedirhan.hrms.repository;

import com.selimbedirhan.hrms.entity.EmployeeFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeFileRepository extends JpaRepository<EmployeeFile, Long> {
    List<EmployeeFile> findAllByEmployeeId(Long employeeId);
}
