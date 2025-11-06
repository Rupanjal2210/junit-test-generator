package com.junit.generator.core;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Holds the analysis results for a method, including edge cases and business rules.
 */
public class MethodAnalysisResult {
    private final Method method;
    private final List<TestCase> edgeCases;
    private final List<String> businessRules;
    private final List<String> controlFlowBranches;

    public MethodAnalysisResult(Method method) {
        this.method = method;
        this.edgeCases = new ArrayList<>();
        this.businessRules = new ArrayList<>();
        this.controlFlowBranches = new ArrayList<>();
    }

    public MethodAnalysisResult(Method method, List<TestCase> edgeCases, List<String> businessRules) {
        this.method = method;
        this.edgeCases = new ArrayList<>(edgeCases);
        this.businessRules = new ArrayList<>(businessRules);
        this.controlFlowBranches = new ArrayList<>();
    }

    public Method getMethod() {
        return method;
    }

    public List<TestCase> getEdgeCases() {
        return edgeCases;
    }

    public void addEdgeCase(TestCase testCase) {
        this.edgeCases.add(testCase);
    }

    public List<String> getBusinessRules() {
        return businessRules;
    }

    public void addBusinessRule(String rule) {
        this.businessRules.add(rule);
    }

    public List<String> getControlFlowBranches() {
        return controlFlowBranches;
    }

    public void addControlFlowBranch(String branch) {
        this.controlFlowBranches.add(branch);
    }

    public String getMethodName() {
        return method.getName();
    }

    @Override
    public String toString() {
        return "MethodAnalysisResult{" +
                "method=" + method.getName() +
                ", edgeCases=" + edgeCases.size() +
                ", businessRules=" + businessRules.size() +
                ", controlFlowBranches=" + controlFlowBranches.size() +
                '}';
    }
}
