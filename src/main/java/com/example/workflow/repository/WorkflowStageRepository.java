package com.example.workflow.repository;

import com.example.workflow.entity.Workflow;
import com.example.workflow.entity.WorkflowStage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WorkflowStageRepository extends JpaRepository<WorkflowStage, Long> {
    Optional<WorkflowStage> findByWorkflowAndStageOrder(Workflow workflow, int stageOrder);
    List<WorkflowStage> findByWorkflowOrderByStageOrderAsc(Workflow workflow);
}
