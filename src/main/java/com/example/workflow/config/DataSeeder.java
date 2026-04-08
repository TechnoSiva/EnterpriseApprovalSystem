package com.example.workflow.config;

import com.example.workflow.dto.WorkflowDto;
import com.example.workflow.dto.WorkflowStageDto;
import com.example.workflow.entity.Rule;
import com.example.workflow.entity.User;
import com.example.workflow.entity.Workflow;
import com.example.workflow.repository.RuleRepository;
import com.example.workflow.repository.UserRepository;
import com.example.workflow.service.WorkflowService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final WorkflowService workflowService;
    private final RuleRepository ruleRepository;

    public DataSeeder(UserRepository userRepository, WorkflowService workflowService, RuleRepository ruleRepository) {
        this.userRepository = userRepository;
        this.workflowService = workflowService;
        this.ruleRepository = ruleRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Create users
        User manager = new User();
        manager.setName("Manager");
        manager.setRole("MANAGER");
        userRepository.save(manager);

        User hr = new User();
        hr.setName("HR");
        hr.setRole("HR");
        userRepository.save(hr);

        User finance = new User();
        finance.setName("Finance");
        finance.setRole("FINANCE");
        userRepository.save(finance);

        // Create Leave Approval Workflow
        WorkflowDto leaveWorkflowDto = new WorkflowDto();
        leaveWorkflowDto.setName("Leave Approval");
        WorkflowStageDto leaveStage1 = new WorkflowStageDto();
        leaveStage1.setStageOrder(1);
        leaveStage1.setRole("MANAGER");
        WorkflowStageDto leaveStage2 = new WorkflowStageDto();
        leaveStage2.setStageOrder(2);
        leaveStage2.setRole("HR");
        leaveWorkflowDto.setStages(Arrays.asList(leaveStage1, leaveStage2));
        Workflow leaveWorkflow = workflowService.createWorkflow(leaveWorkflowDto);

        // Create Expense Approval Workflow
        WorkflowDto expenseWorkflowDto = new WorkflowDto();
        expenseWorkflowDto.setName("Expense Approval");
        WorkflowStageDto expenseStage1 = new WorkflowStageDto();
        expenseStage1.setStageOrder(1);
        expenseStage1.setRole("MANAGER");
        WorkflowStageDto expenseStage2 = new WorkflowStageDto();
        expenseStage2.setStageOrder(2);
        expenseStage2.setRole("FINANCE");
        expenseWorkflowDto.setStages(Arrays.asList(expenseStage1, expenseStage2));
        Workflow expenseWorkflow = workflowService.createWorkflow(expenseWorkflowDto);

        // Create a rule for expense workflow
        Rule rule = new Rule();
        rule.setWorkflow(expenseWorkflow);
        rule.setRuleJson("{\"condition\": \"amount < 1000\"}");
        ruleRepository.save(rule);
    }
}
