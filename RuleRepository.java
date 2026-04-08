package com.example.workflow.repository;

import com.example.workflow.entity.Rule;
import com.example.workflow.entity.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RuleRepository extends JpaRepository<Rule, Long> {
    List<Rule> findByWorkflow(Workflow workflow);
}
