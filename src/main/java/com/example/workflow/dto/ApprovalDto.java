package com.example.workflow.dto;

import lombok.Data;

@Data
public class ApprovalDto {
    private Long workflowInstanceId;
    private Long userId;
    private String action;
}
