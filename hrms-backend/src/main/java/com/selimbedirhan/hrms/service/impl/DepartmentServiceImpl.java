package com.selimbedirhan.hrms.service.impl;

import com.selimbedirhan.hrms.entity.Department;
import com.selimbedirhan.hrms.repository.DepartmentRepository;
import com.selimbedirhan.hrms.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {
    private final DepartmentRepository departmentRepository;
    @Override
    public List<Department> findAll() { return departmentRepository.findAll(); }
}
