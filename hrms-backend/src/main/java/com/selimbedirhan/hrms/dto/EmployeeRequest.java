package com.selimbedirhan.hrms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeRequest {

    @NotBlank(message = "Ad boş olamaz")
    @Size(max = 50, message = "Ad 50 karakterden uzun olamaz")
    private String firstName;

    @NotBlank(message = "Soyad boş olamaz")
    @Size(max = 50, message = "Soyad 50 karakterden uzun olamaz")
    private String lastName;

    @NotBlank(message = "Email boş olamaz")
    @Email(message = "Geçerli bir email adresi giriniz")
    private String email;

    @Size(max = 15, message = "Telefon numarası en fazla 15 karakter olabilir")
    private String phone;

    @NotBlank(message = "Pozisyon boş olamaz")
    @Size(max = 100, message = "Pozisyon 100 karakteri geçemez")
    private String position;

    @NotNull(message = "Departman seçilmelidir")
    private Long departmentId;

}
