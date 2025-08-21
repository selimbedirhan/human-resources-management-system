package com.selimbedirhan.hrms.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveRequest {
    @NotNull(message = "Baslangic tarihi bos olamaz")
    @FutureOrPresent(message = "Baslangic tarihi gecmis olamaz")
    private LocalDate startDate;

    @NotNull(message = "Bitiş tarihi boş olamaz")
    @FutureOrPresent(message = "Bitis tarihi gecmis olamaz")
    private LocalDate endDate;

    @NotNull(message = "İzin gün sayısı boş olamaz")
    private Integer requestedDays;

    @NotNull(message = "Calisan ID bos olamaz")
    private Long employeeId;

}
