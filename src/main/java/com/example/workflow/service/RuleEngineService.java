package com.example.workflow.service;

import com.example.workflow.entity.Rule;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RuleEngineService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public boolean evaluate(Rule rule, Map<String, Object> context) {
        try {
            JsonNode ruleNode = objectMapper.readTree(rule.getRuleJson());
            String condition = ruleNode.get("condition").asText();
            // Example: "amount < 1000"
            String[] parts = condition.split(" ");
            String field = parts[0];
            String operator = parts[1];
            double value = Double.parseDouble(parts[2]);

            if (context.containsKey(field)) {
                double contextValue = ((Number) context.get(field)).doubleValue();
                switch (operator) {
                    case "<":
                        return contextValue < value;
                    case ">":
                        return contextValue > value;
                    case "==":
                        return contextValue == value;
                    // Add more operators as needed
                    default:
                        return false;
                }
            }
            return false;
        } catch (JsonProcessingException e) {
            // Handle JSON parsing exception
            e.printStackTrace();
            return false;
        }
    }
}
