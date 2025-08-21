package com.selimbedirhan.hrms.controller;

import com.selimbedirhan.hrms.dto.EmployeeFileResponse;
import com.selimbedirhan.hrms.service.EmployeeFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class EmployeeFileController {

    private final EmployeeFileService fileService;

    @PostMapping(value = "/upload/{employeeId}", consumes = "multipart/form-data")
    public ResponseEntity<EmployeeFileResponse> uploadFile(
            @PathVariable Long employeeId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(fileService.uploadFile(employeeId, file));
    }


    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<EmployeeFileResponse>> getFiles(@PathVariable Long employeeId) {
        return ResponseEntity.ok(fileService.getFilesByEmployeeId(employeeId));
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long fileId) {
        fileService.deleteFile(fileId);
        return ResponseEntity.noContent().build();
    }
}
