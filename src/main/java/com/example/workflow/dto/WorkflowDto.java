package com.example.workflow.dto;

import lombok.Data;
import java.util.List;

@Data
public class WorkflowDto {
    private Long id;
    private String name;
    private List<WorkflowStageDto> stages;
}
