package com.example.workflow.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AuditLogDto {
    private Long id;
    private String action;
    private String username;
    private LocalDateTime timestamp;
    private String details;
}
