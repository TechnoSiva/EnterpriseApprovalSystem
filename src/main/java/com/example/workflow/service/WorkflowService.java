package com.example.workflow.service;

import com.example.workflow.dto.WorkflowDto;
import com.example.workflow.dto.WorkflowStageDto;
import com.example.workflow.entity.Workflow;
import com.example.workflow.entity.WorkflowInstance;
import com.example.workflow.entity.WorkflowStage;
import com.example.workflow.repository.WorkflowInstanceRepository;
import com.example.workflow.repository.WorkflowRepository;
import com.example.workflow.repository.WorkflowStageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final WorkflowStageRepository workflowStageRepository;
    private final WorkflowInstanceRepository workflowInstanceRepository;
    private final AuditLogService auditLogService;

    public WorkflowService(WorkflowRepository workflowRepository,
                           WorkflowStageRepository workflowStageRepository,
                           WorkflowInstanceRepository workflowInstanceRepository,
                           AuditLogService auditLogService) {
        this.workflowRepository = workflowRepository;
        this.workflowStageRepository = workflowStageRepository;
        this.workflowInstanceRepository = workflowInstanceRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public Workflow createWorkflow(WorkflowDto workflowDto) {
        Workflow workflow = new Workflow();
        workflow.setName(workflowDto.getName());
        workflow = workflowRepository.save(workflow);

        for (WorkflowStageDto stageDto : workflowDto.getStages()) {
            WorkflowStage stage = new WorkflowStage();
            stage.setWorkflow(workflow);
            stage.setStageOrder(stageDto.getStageOrder());
            stage.setRole(stageDto.getRole());
            workflowStageRepository.save(stage);
        }
        auditLogService.log("CREATE_WORKFLOW", "SYSTEM", "Workflow created: " + workflow.getName());
        return workflow;
    }

    @Transactional
    public WorkflowInstance startWorkflow(Long workflowId) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new RuntimeException("Workflow not found"));

        WorkflowStage firstStage = workflowStageRepository.findByWorkflowAndStageOrder(workflow, 1)
                .orElseThrow(() -> new RuntimeException("First stage not found for workflow"));

        WorkflowInstance instance = new WorkflowInstance();
        instance.setWorkflow(workflow);
        instance.setCurrentStage(firstStage);
        instance.setStatus(WorkflowInstance.Status.PENDING);
        instance = workflowInstanceRepository.save(instance);

        auditLogService.log("START_WORKFLOW", "SYSTEM", "Workflow instance started: " + instance.getId());
        return instance;
    }

    public Optional<WorkflowInstance> getWorkflowInstance(Long instanceId) {
        return workflowInstanceRepository.findById(instanceId);
    }

    public List<Workflow> getAllWorkflows() {
        return workflowRepository.findAll();
    }
}
