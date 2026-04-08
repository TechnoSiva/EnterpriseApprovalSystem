package com.example.workflow.service;

import com.example.workflow.dto.ApprovalDto;
import com.example.workflow.entity.*;
import com.example.workflow.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ApprovalService {

    private final ApprovalRepository approvalRepository;
    private final WorkflowInstanceRepository workflowInstanceRepository;
    private final UserRepository userRepository;
    private final WorkflowStageRepository workflowStageRepository;
    private final RuleRepository ruleRepository;
    private final RuleEngineService ruleEngineService;
    private final AuditLogService auditLogService;

    public ApprovalService(ApprovalRepository approvalRepository,
                           WorkflowInstanceRepository workflowInstanceRepository,
                           UserRepository userRepository,
                           WorkflowStageRepository workflowStageRepository,
                           RuleRepository ruleRepository,
                           RuleEngineService ruleEngineService,
                           AuditLogService auditLogService) {
        this.approvalRepository = approvalRepository;
        this.workflowInstanceRepository = workflowInstanceRepository;
        this.userRepository = userRepository;
        this.workflowStageRepository = workflowStageRepository;
        this.ruleRepository = ruleRepository;
        this.ruleEngineService = ruleEngineService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public WorkflowInstance approveOrReject(ApprovalDto approvalDto, Map<String, Object> context) {
        WorkflowInstance instance = workflowInstanceRepository.findById(approvalDto.getWorkflowInstanceId())
                .orElseThrow(() -> new RuntimeException("Workflow instance not found"));

        User user = userRepository.findById(approvalDto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Basic validation: Check if the user has the required role for the current stage
        if (!instance.getCurrentStage().getRole().equals(user.getRole())) {
            throw new RuntimeException("User does not have the required role for this stage");
        }

        // Log the approval/rejection action
        Approval approval = new Approval();
        approval.setWorkflowInstance(instance);
        approval.setUser(user);
        approval.setAction(approvalDto.getAction());
        approval.setTimestamp(LocalDateTime.now());
        approvalRepository.save(approval);

        auditLogService.log(approvalDto.getAction(), user.getName(), "Instance " + instance.getId());

        if ("APPROVE".equalsIgnoreCase(approvalDto.getAction())) {
            // Check rules
            List<Rule> rules = ruleRepository.findByWorkflow(instance.getWorkflow());
            final Map<String, Object> finalContext = (context == null) ? Collections.emptyMap() : context;
            for (Rule rule : rules) {
                if (ruleEngineService.evaluate(rule, finalContext)) {
                    // If a rule is met, we can have different outcomes. For simplicity, let's auto-approve.
                    instance.setStatus(WorkflowInstance.Status.APPROVED);
                    return workflowInstanceRepository.save(instance);
                }
            }

            // Move to the next stage
            WorkflowStage currentStage = instance.getCurrentStage();
            Optional<WorkflowStage> nextStageOpt = workflowStageRepository.findByWorkflowAndStageOrder(
                    instance.getWorkflow(), currentStage.getStageOrder() + 1);

            if (nextStageOpt.isPresent()) {
                instance.setCurrentStage(nextStageOpt.get());
            } else {
                // This is the final stage
                instance.setStatus(WorkflowInstance.Status.APPROVED);
            }
        } else if ("REJECT".equalsIgnoreCase(approvalDto.getAction())) {
            instance.setStatus(WorkflowInstance.Status.REJECTED);
        }

        return workflowInstanceRepository.save(instance);
    }
}
