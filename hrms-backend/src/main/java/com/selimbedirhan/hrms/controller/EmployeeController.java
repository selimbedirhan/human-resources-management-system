package com.selimbedirhan.hrms.controller;

import com.selimbedirhan.hrms.dto.EmployeeRequest;
import com.selimbedirhan.hrms.dto.EmployeeResponse;
import com.selimbedirhan.hrms.entity.Status;
import com.selimbedirhan.hrms.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(employeeService.search(page, size, q));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    @PostMapping
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.ok(employeeService.createEmployee(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<EmployeeResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam Status status,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(employeeService.updateStatus(id, status, reason));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> terminate(@PathVariable Long id) {
        employeeService.terminateEmployee(id);
        return ResponseEntity.ok("terminated");
    }

    @GetMapping("terminatedList")
    public ResponseEntity<List<EmployeeResponse>> terminatedList() {
        return ResponseEntity.ok(employeeService.getTerminatedEmployees());
    }
}
