package com.example.workflow.controller;

import com.example.workflow.dto.WorkflowDto;
import com.example.workflow.dto.WorkflowInstanceDto;
import com.example.workflow.entity.Workflow;
import com.example.workflow.entity.WorkflowInstance;
import com.example.workflow.service.WorkflowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping
    public ResponseEntity<WorkflowDto> createWorkflow(@RequestBody WorkflowDto workflowDto) {
        Workflow workflow = workflowService.createWorkflow(workflowDto);
        return ResponseEntity.ok(toDto(workflow));
    }

    @PostMapping("/{workflowId}/start")
    public ResponseEntity<WorkflowInstanceDto> startWorkflow(@PathVariable Long workflowId) {
        WorkflowInstance instance = workflowService.startWorkflow(workflowId);
        return ResponseEntity.ok(toDto(instance));
    }

    @GetMapping("/{instanceId}")
    public ResponseEntity<WorkflowInstanceDto> getWorkflowInstance(@PathVariable Long instanceId) {
        return workflowService.getWorkflowInstance(instanceId)
                .map(this::toDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<WorkflowDto>> getAllWorkflows() {
        List<Workflow> workflows = workflowService.getAllWorkflows();
        List<WorkflowDto> dtos = workflows.stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private WorkflowDto toDto(Workflow workflow) {
        WorkflowDto dto = new WorkflowDto();
        dto.setId(workflow.getId());
        dto.setName(workflow.getName());
        return dto;
    }

    private WorkflowInstanceDto toDto(WorkflowInstance instance) {
        WorkflowInstanceDto dto = new WorkflowInstanceDto();
        dto.setId(instance.getId());
        dto.setWorkflowId(instance.getWorkflow().getId());
        dto.setCurrentStageId(instance.getCurrentStage().getId());
        dto.setStatus(instance.getStatus());
        return dto;
    }
}
