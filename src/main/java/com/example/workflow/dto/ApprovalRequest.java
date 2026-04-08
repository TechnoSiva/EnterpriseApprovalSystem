package com.example.workflow.dto;

import lombok.Data;

import java.util.Map;

@Data
public class ApprovalRequest {
    private ApprovalDto approvalDto;
    private Map<String, Object> context;
}
