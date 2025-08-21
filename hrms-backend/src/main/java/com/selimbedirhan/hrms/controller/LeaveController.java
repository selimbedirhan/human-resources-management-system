package com.selimbedirhan.hrms.controller;

import com.selimbedirhan.hrms.dto.LeaveRequest;
import com.selimbedirhan.hrms.dto.LeaveResponse;
import com.selimbedirhan.hrms.dto.LeaveSummaryResponse;
import com.selimbedirhan.hrms.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping("/{employeeId}")
    public ResponseEntity<LeaveResponse> createLeave(@PathVariable Long employeeId,
                                                     @Valid @RequestBody LeaveRequest request) {
        LeaveResponse response = leaveService.createLeave(employeeId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<LeaveResponse>> listAll() {
        return ResponseEntity.ok(leaveService.getLeavesByEmployeeId(null));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveResponse>> listByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(leaveService.getLeavesByEmployeeId(employeeId));
    }

    @GetMapping("/summary/{employeeId}")
    public ResponseEntity<LeaveSummaryResponse> getLeaveSummary(@PathVariable Long employeeId) {
        return ResponseEntity.ok(leaveService.getLeaveSummaryByEmployeeId(employeeId));
    }

    @PatchMapping("/{leaveId}/end-date")
    public ResponseEntity<LeaveResponse> updateLeaveEndDate(@PathVariable Long leaveId, @RequestParam LocalDate newEndDate) {
        LeaveResponse response = leaveService.updateLeaveDates(leaveId, newEndDate);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{leaveId}")
    public ResponseEntity<Void> cancelLeave(@PathVariable Long leaveId) {
        leaveService.cancelLeave(leaveId);
        return ResponseEntity.noContent().build();
    }
}
