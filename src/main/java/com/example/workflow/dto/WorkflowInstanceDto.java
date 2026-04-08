package com.example.workflow.dto;

import com.example.workflow.entity.WorkflowInstance;
import lombok.Data;

@Data
public class WorkflowInstanceDto {
    private Long id;
    private Long workflowId;
    private Long currentStageId;
    private WorkflowInstance.Status status;
}
