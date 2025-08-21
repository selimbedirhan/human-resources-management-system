package com.selimbedirhan.hrms.controller;

import com.selimbedirhan.hrms.entity.Department;
import com.selimbedirhan.hrms.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {
    private final DepartmentService departmentService;
    @GetMapping
    public ResponseEntity<List<Department>> all() { return ResponseEntity.ok(departmentService.findAll()); }
}
