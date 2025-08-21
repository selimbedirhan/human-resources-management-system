package com.selimbedirhan.hrms.service;

import com.selimbedirhan.hrms.dto.EmployeeRequest;
import com.selimbedirhan.hrms.dto.EmployeeResponse;
import com.selimbedirhan.hrms.entity.Status;

import java.util.List;

public interface EmployeeService {
    EmployeeResponse createEmployee(EmployeeRequest request);
    EmployeeResponse getEmployeeById(Long id);
    EmployeeResponse updateEmployee(Long id, EmployeeRequest request);
    void terminateEmployee(Long id); // soft delete
    List<EmployeeResponse> search(int page, int size, String q);
    EmployeeResponse updateStatus(Long id, Status status, String reason);

    List<EmployeeResponse>getTerminatedEmployees();
}
