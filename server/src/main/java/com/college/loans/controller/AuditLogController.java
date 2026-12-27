package com.college.loans.controller;

import com.college.loans.dto.response.AuditLogResponse;
import com.college.loans.service.AuditService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit-log")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditService auditService;

    @GetMapping
    public List<AuditLogResponse> getLatest() {
        return auditService.latest();
    }
}
