package com.selimbedirhan.hrms.service.impl;
import com.selimbedirhan.hrms.entity.Employee;
import com.selimbedirhan.hrms.dto.EmployeeRequest;
import com.selimbedirhan.hrms.dto.EmployeeResponse;
import com.selimbedirhan.hrms.entity.Department;
import com.selimbedirhan.hrms.entity.Status;
import com.selimbedirhan.hrms.exception.EmailAlreadyExistsException;
import com.selimbedirhan.hrms.exception.ResourceNotFoundException;
import com.selimbedirhan.hrms.mapper.EmployeeMapper;
import com.selimbedirhan.hrms.repository.DepartmentRepository;
import com.selimbedirhan.hrms.repository.EmployeeRepository;
import com.selimbedirhan.hrms.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;

    @Override
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        employeeRepository.findByEmail(request.getEmail()).ifPresent(e -> {
            throw new EmailAlreadyExistsException("Bu email zaten kayıtlı: " + request.getEmail());
        });

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Departman bulunamadı. ID: " + request.getDepartmentId()));

        Employee employee = Employee.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .position(request.getPosition())
                .status(Status.ACTIVE)
                .startDate(LocalDate.now())
                .department(department)
                .build();

        Employee saved = employeeRepository.save(employee);
        return employeeMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Çalışan bulunamadı. ID: " + id));
        return employeeMapper.toResponse(employee);
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Çalışan bulunamadı. ID: " + id));

        if (!employee.getEmail().equals(request.getEmail())) {
            employeeRepository.findByEmail(request.getEmail()).ifPresent(e -> {
                throw new EmailAlreadyExistsException("Bu email zaten kayıtlı: " + request.getEmail());
            });
            employee.setEmail(request.getEmail());
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Departman bulunamadı. ID: " + request.getDepartmentId()));

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setPhone(request.getPhone());
        employee.setPosition(request.getPosition());
        employee.setDepartment(department);

        Employee updated = employeeRepository.save(employee);
        return employeeMapper.toResponse(updated);
    }

    @Override
    public void terminateEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Çalışan bulunamadı. ID: " + id));

        employee.setStatus(Status.TERMINATED);
        employee.setEndDate(LocalDate.now());
        employeeRepository.save(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> search(int page, int size, String q) {
        List<Employee> list = employeeRepository.findAllByStatusNotOrderByIdAsc(Status.TERMINATED);
        List<EmployeeResponse> out = new java.util.ArrayList<>();
        for (var e : list) {
            if (q == null || q.isBlank()) {
                out.add(employeeMapper.toResponse(e));
                continue;
            }
            boolean match = false;
            try {
                long id = Long.parseLong(q.trim());
                match = (e.getId() != null && e.getId().equals(id));
            } catch (Exception ignore) {
                String qq = q.toLowerCase();
                match = (e.getFirstName()!=null && e.getFirstName().toLowerCase().contains(qq))
                     || (e.getLastName()!=null && e.getLastName().toLowerCase().contains(qq))
                     || (e.getEmail()!=null && e.getEmail().toLowerCase().contains(qq))
                     || (e.getPosition()!=null && e.getPosition().toLowerCase().contains(qq));
            }
            if (match) out.add(employeeMapper.toResponse(e));
        }
        // Not: gerçek paging yok; frontend için yeterli olacak.
        return out;
    }

    @Override
    public com.selimbedirhan.hrms.dto.EmployeeResponse updateStatus(Long id, com.selimbedirhan.hrms.entity.Status status, String reason) {
        com.selimbedirhan.hrms.entity.Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new com.selimbedirhan.hrms.exception.ResourceNotFoundException("Çalışan bulunamadı. ID: " + id));
        employee.setStatus(status);
        if (status == com.selimbedirhan.hrms.entity.Status.TERMINATED) {
            employee.setEndDate(LocalDate.now());
        }
        employeeRepository.save(employee);
        return employeeMapper.toResponse(employee);
    }

    @Override
    public List<EmployeeResponse> getTerminatedEmployees(){
        return employeeRepository.findEmployeeByStatus(Status.TERMINATED)
                .stream()
                .map(employeeMapper::toResponse)
                .toList();
    }
}
