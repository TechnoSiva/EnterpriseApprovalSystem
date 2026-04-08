package com.example.workflow.controller;

import com.example.workflow.dto.ApprovalRequest;
import com.example.workflow.dto.WorkflowInstanceDto;
import com.example.workflow.entity.WorkflowInstance;
import com.example.workflow.service.ApprovalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @PostMapping
    public ResponseEntity<WorkflowInstanceDto> approveOrReject(@RequestBody ApprovalRequest approvalRequest) {
        WorkflowInstance instance = approvalService.approveOrReject(approvalRequest.getApprovalDto(), approvalRequest.getContext());
        return ResponseEntity.ok(toDto(instance));
    }

    private WorkflowInstanceDto toDto(WorkflowInstance instance) {
        WorkflowInstanceDto dto = new WorkflowInstanceDto();
        dto.setId(instance.getId());
        dto.setWorkflowId(instance.getWorkflow().getId());
        if (instance.getCurrentStage() != null) {
            dto.setCurrentStageId(instance.getCurrentStage().getId());
        }
        dto.setStatus(instance.getStatus());
        return dto;
    }
}
