package com.selimbedirhan.hrms.service;

import com.selimbedirhan.hrms.dto.LeaveRequest;
import com.selimbedirhan.hrms.dto.LeaveResponse;
import com.selimbedirhan.hrms.dto.LeaveSummaryResponse;

import java.time.LocalDate;
import java.util.List;

public interface LeaveService {

    LeaveResponse createLeave(Long employeeId, LeaveRequest request);

    List<LeaveResponse> getAllLeaves();

    List<LeaveResponse> getLeavesByEmployeeId(Long employeeId);

    LeaveSummaryResponse getLeaveSummaryByEmployeeId(Long employeeId);

    LeaveResponse updateLeaveDates(Long leaveId, LocalDate newEndDate);
    void cancelLeave(Long leaveId);
}
