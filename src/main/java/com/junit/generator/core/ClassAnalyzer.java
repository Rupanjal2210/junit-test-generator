package com.junit.generator.core;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.WhileStmt;
import com.github.javaparser.ast.comments.JavadocComment;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClassAnalyzer {

    public List<String> analyzeClass(String className) {
        List<String> methodNames = new ArrayList<>();
        try {
            Class<?> clazz = Class.forName(className);
            Method[] methods = clazz.getDeclaredMethods();
            for (Method method : methods) {
                methodNames.add(method.getName());
            }
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return methodNames;
    }

    /**
     * Analyzes a method's source code to extract control flow, edge cases, and business rules.
     *
     * @param method     The method to analyze
     * @param sourceFile Path to the source file containing the method
     * @return MethodAnalysisResult containing edge cases and business rules
     */
    public MethodAnalysisResult analyzeMethodLogic(Method method, Path sourceFile) {
        MethodAnalysisResult result = new MethodAnalysisResult(method);

        if (sourceFile == null || !Files.exists(sourceFile)) {
            return result; // Return empty result if source file not available
        }

        try {
            CompilationUnit cu = StaticJavaParser.parse(sourceFile);
            Optional<MethodDeclaration> methodDecl = findMethodDeclaration(cu, method.getName());

            if (methodDecl.isEmpty()) {
                return result;
            }

            MethodDeclaration md = methodDecl.get();

            // Extract control flow branches (if/else)
            md.findAll(IfStmt.class).forEach(ifStmt -> {
                String condition = ifStmt.getCondition().toString();
                result.addControlFlowBranch("if (" + condition + ")");
                
                // Generate edge case tests for branches
                result.addEdgeCase(new TestCase(
                        "testWhen" + sanitizeCondition(condition),
                        "Test when: " + condition,
                        "Verify behavior when condition is true",
                        null,
                        TestCase.TestCaseType.BUSINESS_LOGIC
                ));
                
                if (ifStmt.getElseStmt().isPresent()) {
                    result.addEdgeCase(new TestCase(
                            "testWhenNot" + sanitizeCondition(condition),
                            "Test when: !(" + condition + ")",
                            "Verify behavior when condition is false",
                            null,
                            TestCase.TestCaseType.BUSINESS_LOGIC
                    ));
                }
            });

            // Extract null checks
            md.findAll(BinaryExpr.class).forEach(expr -> {
                if (isNullCheck(expr)) {
                    String variable = extractVariableName(expr);
                    result.addEdgeCase(new TestCase(
                            "testNull" + capitalize(variable),
                            "Test null handling for: " + variable,
                            "Verify null check behavior",
                            null,
                            TestCase.TestCaseType.NULL_CHECK
                    ));
                }
            });

            // Extract loop patterns (for/while) → boundary tests
            if (!md.findAll(ForStmt.class).isEmpty() || !md.findAll(WhileStmt.class).isEmpty()) {
                result.addEdgeCase(new TestCase(
                        "testWithEmptyIteration",
                        "Test with empty collection/zero iterations",
                        "Verify behavior with no loop iterations",
                        null,
                        TestCase.TestCaseType.EMPTY_COLLECTION
                ));
                result.addEdgeCase(new TestCase(
                        "testWithSingleIteration",
                        "Test with single iteration",
                        "Verify behavior with one iteration",
                        null,
                        TestCase.TestCaseType.BOUNDARY_VALUE
                ));
            }

            // Parse Javadoc for business rules
            md.getJavadoc().ifPresent(javadoc -> {
                parseJavadocForBusinessRules(md.getJavadocComment().orElse(null), result);
            });

        } catch (IOException e) {
            // If parsing fails, return empty result
            System.err.println("Failed to parse source file: " + e.getMessage());
        }

        return result;
    }

    private Optional<MethodDeclaration> findMethodDeclaration(CompilationUnit cu, String methodName) {
        return cu.findAll(MethodDeclaration.class).stream()
                .filter(md -> md.getNameAsString().equals(methodName))
                .findFirst();
    }

    private boolean isNullCheck(BinaryExpr expr) {
        return (expr.getOperator() == BinaryExpr.Operator.EQUALS || 
                expr.getOperator() == BinaryExpr.Operator.NOT_EQUALS) &&
               (expr.getRight().toString().equals("null") || expr.getLeft().toString().equals("null"));
    }

    private String extractVariableName(BinaryExpr expr) {
        String left = expr.getLeft().toString();
        String right = expr.getRight().toString();
        return left.equals("null") ? right : left;
    }

    private String sanitizeCondition(String condition) {
        // Remove special characters and create a valid method name
        return condition.replaceAll("[^a-zA-Z0-9]", "")
                .replaceAll("^[0-9]", "Num")
                .substring(0, Math.min(condition.length(), 30));
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    private void parseJavadocForBusinessRules(JavadocComment javadoc, MethodAnalysisResult result) {
        String javadocText = javadoc.getContent();
        
        // Extract @implNote, @apiNote tags as business rules
        String[] lines = javadocText.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("@implNote") || trimmed.startsWith("@apiNote")) {
                String rule = trimmed.substring(trimmed.indexOf(" ") + 1);
                result.addBusinessRule(rule);
            }
            // Extract @param descriptions that mention validation
            if (trimmed.startsWith("@param") && 
                (trimmed.contains("must") || trimmed.contains("should") || 
                 trimmed.contains("cannot") || trimmed.contains("required"))) {
                result.addBusinessRule(trimmed);
            }
        }
    }

    public boolean isPublicClass(String className) {
        try {
            Class<?> clazz = Class.forName(className);
            return (clazz.getModifiers() & java.lang.reflect.Modifier.PUBLIC) != 0;
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean hasDefaultConstructor(String className) {
        try {
            Class<?> clazz = Class.forName(className);
            return clazz.getDeclaredConstructor() != null;
        } catch (NoSuchMethodException | ClassNotFoundException e) {
            return false;
        }
    }

    // Alias method for backward compatibility
    public List<String> analyze(String className) {
        return analyzeClass(className);
    }
}