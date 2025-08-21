package com.selimbedirhan.hrms.repository;

import com.selimbedirhan.hrms.entity.Employee;
import com.selimbedirhan.hrms.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmail(String email);

    List<Employee> findAllByStatusNotOrderByIdAsc(Status status);

    List<Employee> findEmployeeByStatus(Status status);
}
