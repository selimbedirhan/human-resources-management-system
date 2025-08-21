package com.selimbedirhan.hrms.service.impl;

import com.selimbedirhan.hrms.dto.LeaveRequest;
import com.selimbedirhan.hrms.dto.LeaveResponse;
import com.selimbedirhan.hrms.dto.LeaveSummaryResponse;
import com.selimbedirhan.hrms.entity.Employee;
import com.selimbedirhan.hrms.entity.Leave;
import com.selimbedirhan.hrms.exception.ResourceNotFoundException;
import com.selimbedirhan.hrms.mapper.LeaveMapper;
import com.selimbedirhan.hrms.repository.EmployeeRepository;
import com.selimbedirhan.hrms.repository.LeaveRepository;
import com.selimbedirhan.hrms.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveMapper leaveMapper;

    private static final int MAX_LEAVE_DAYS = 20;

    private int calculateWeekdays(LocalDate start, LocalDate end) {
        int days = 0;
        LocalDate date = start;
        while (!date.isAfter(end)) {
            if (!(date.getDayOfWeek() == java.time.DayOfWeek.SATURDAY || date.getDayOfWeek() == java.time.DayOfWeek.SUNDAY)) {
                days++;
            }
            date = date.plusDays(1);
        }
        return days;
    }

    @Override
    public LeaveResponse createLeave(Long employeeId, LeaveRequest request) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Çalışan bulunamadı. ID: " + employeeId));

        int usedDays = leaveRepository.getTotalLeaveDaysByEmployee(employee);

        int weekdays = calculateWeekdays(request.getStartDate(), request.getEndDate());
        if (request.getRequestedDays() == null || request.getRequestedDays() != weekdays) {
            throw new IllegalArgumentException("Girilen izin gün sayısı ile tarih aralığındaki hafta içi gün sayısı uyuşmuyor! (Hafta sonları hariç) ");
        }

        if (usedDays + weekdays > MAX_LEAVE_DAYS) {
            throw new IllegalArgumentException("İzin hakkı aşıldı! Maksimum 20 gün izin kullanılabilir.");
        }

        Leave leave = Leave.builder()
                .employee(employee)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .totalDays(weekdays)
                .status(com.selimbedirhan.hrms.entity.LeaveStatus.ACTIVE)
                .build();

        Leave saved = leaveRepository.save(leave);
        return leaveMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveResponse> getAllLeaves() {
        return leaveRepository.findAll()
                .stream()
                .map(leaveMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveResponse> getLeavesByEmployeeId(Long employeeId) {
        if (employeeId == null) {
            return getAllLeaves();
        }
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Çalışan bulunamadı. ID: " + employeeId));
        return leaveRepository.findAllByEmployee(employee)
                .stream()
                .map(leaveMapper::toResponse)
                .toList();
    }

    @Override
    public LeaveSummaryResponse getLeaveSummaryByEmployeeId(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Çalışan bulunamadı. ID: " + employeeId));

        List<Leave> leaves = leaveRepository.findAllByEmployee(employee);
        int totalDaysUsed = leaves.stream().mapToInt(Leave::getTotalDays).sum();
        int remaining = 20 - totalDaysUsed;

        // Eğer hiç izin alınmadıysa start ve end date null olabilir
        java.time.LocalDate earliestStart = leaves.stream()
                .map(Leave::getStartDate)
                .min(java.time.LocalDate::compareTo)
                .orElse(null);

        java.time.LocalDate latestEnd = leaves.stream()
                .map(Leave::getEndDate)
                .max(java.time.LocalDate::compareTo)
                .orElse(null);

        String fullName = employee.getFirstName() + " " + employee.getLastName();
        return leaveMapper.toSummaryResponse(fullName, earliestStart, latestEnd, totalDaysUsed, remaining);
    }

    @Override
    public LeaveResponse updateLeaveDates(Long leaveId, LocalDate newEndDate) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("İzin kaydı bulunamadı. ID: " + leaveId));
        if (leave.getStatus() == com.selimbedirhan.hrms.entity.LeaveStatus.CANCELLED) {
            throw new IllegalArgumentException("İptal edilmiş izin güncellenemez.");
        }
        LocalDate today = LocalDate.now();
        // Tamamı geçmiş izni değiştirme
        if (leave.getEndDate().isBefore(today)) {
            throw new IllegalArgumentException("Geçmişe ait izin değiştirilemez.");
        }
        // Yeni bitiş başlangıçtan önce olamaz ve mevcut bitişten ileri olamaz
        if (newEndDate.isBefore(leave.getStartDate())) {
            throw new IllegalArgumentException("Yeni bitiş tarihi başlangıç tarihinden önce olamaz.");
        }
        if (newEndDate.isAfter(leave.getEndDate())) {
            throw new IllegalArgumentException("Yeni bitiş tarihi mevcut bitiş tarihinden daha ileri olamaz.");
        }
        LocalDate effectiveNewEnd = newEndDate;
        // İzin başlamışsa/geçiyorsa sadece kalan günleri değiştirebiliriz → en fazla dünü seçebilir
        if (!leave.getStartDate().isAfter(today)) {
            LocalDate latestAllowed = today.minusDays(1);
            if (effectiveNewEnd.isAfter(latestAllowed)) {
                effectiveNewEnd = latestAllowed;
            }
            if (effectiveNewEnd.isBefore(leave.getStartDate())) {
                effectiveNewEnd = leave.getStartDate();
            }
        }
        int newTotalDays = calculateWeekdays(leave.getStartDate(), effectiveNewEnd);
        leave.setEndDate(effectiveNewEnd);
        leave.setTotalDays(newTotalDays);
        // Eğer kısalma olduysa PARTIAL_CANCELLED, aksi halde ACTIVE kalsın
        leave.setStatus(effectiveNewEnd.isBefore(leave.getEndDate()) ? com.selimbedirhan.hrms.entity.LeaveStatus.PARTIAL_CANCELLED : com.selimbedirhan.hrms.entity.LeaveStatus.ACTIVE);
        Leave updated = leaveRepository.save(leave);
        return leaveMapper.toResponse(updated);
    }

    @Override
    public void cancelLeave(Long leaveId) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("İzin kaydı bulunamadı. ID: " + leaveId));
        LocalDate today = LocalDate.now();
        if (leave.getEndDate().isBefore(today)) {
            throw new IllegalArgumentException("Geçmişe ait izin iptal edilemez.");
        }
        // İzin başlamadıysa tamamen iptal
        if (leave.getStartDate().isAfter(today)) {
            leave.setStatus(com.selimbedirhan.hrms.entity.LeaveStatus.CANCELLED);
            leave.setTotalDays(0);
            leaveRepository.save(leave);
            return;
        }
        // İzin devam ediyorsa: kalan günleri iptal et → bitişi düne çek
        LocalDate newEnd = today.minusDays(1);
        if (newEnd.isBefore(leave.getStartDate())) {
            newEnd = leave.getStartDate();
        }
        int newTotalDays = calculateWeekdays(leave.getStartDate(), newEnd);
        leave.setEndDate(newEnd);
        leave.setTotalDays(newTotalDays);
        leave.setStatus(com.selimbedirhan.hrms.entity.LeaveStatus.PARTIAL_CANCELLED);
        leaveRepository.save(leave);
    }
}
