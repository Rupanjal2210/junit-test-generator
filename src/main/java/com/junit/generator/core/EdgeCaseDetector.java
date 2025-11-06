package com.junit.generator.core;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.*;

/**
 * Detects common edge cases based on method signatures and parameter types.
 * Uses pattern-based heuristics to generate test scenarios.
 */
public class EdgeCaseDetector {

    /**
     * Detects edge cases for a given method based on its signature.
     *
     * @param method The method to analyze
     * @return List of test cases representing edge cases
     */
    public List<TestCase> detectEdgeCases(Method method) {
        List<TestCase> cases = new ArrayList<>();

        // Pattern 1: Collections → test empty, single, multiple
        if (hasCollectionParameter(method)) {
            cases.add(new TestCase(
                    "testWithEmptyCollection",
                    "Should handle empty collection",
                    "Verify behavior with empty list/set/map",
                    null,
                    TestCase.TestCaseType.EMPTY_COLLECTION
            ));
            cases.add(new TestCase(
                    "testWithSingleElement",
                    "Should handle single element in collection",
                    "Verify behavior with one item",
                    null,
                    TestCase.TestCaseType.BOUNDARY_VALUE
            ));
            cases.add(new TestCase(
                    "testWithMultipleElements",
                    "Should handle multiple elements",
                    "Verify behavior with multiple items",
                    null,
                    TestCase.TestCaseType.HAPPY_PATH
            ));
        }

        // Pattern 2: String params → null, empty, whitespace
        for (Parameter param : method.getParameters()) {
            if (param.getType() == String.class) {
                String paramName = param.getName();
                cases.add(new TestCase(
                        "testWithNull" + capitalize(paramName),
                        "Should handle null " + paramName,
                        "Verify null handling for " + paramName,
                        "NullPointerException",
                        TestCase.TestCaseType.NULL_CHECK
                ));
                cases.add(new TestCase(
                        "testWithEmpty" + capitalize(paramName),
                        "Should handle empty " + paramName,
                        "Verify empty string handling",
                        null,
                        TestCase.TestCaseType.BOUNDARY_VALUE
                ));
                cases.add(new TestCase(
                        "testWithWhitespace" + capitalize(paramName),
                        "Should handle whitespace-only " + paramName,
                        "Verify whitespace handling",
                        null,
                        TestCase.TestCaseType.BOUNDARY_VALUE
                ));
            }
        }

        // Pattern 3: Numeric params → zero, negative, boundary values
        if (hasNumericParameter(method)) {
            cases.add(new TestCase(
                    "testWithZeroValue",
                    "Should handle zero value",
                    "Verify behavior with zero input",
                    null,
                    TestCase.TestCaseType.BOUNDARY_VALUE
            ));
            cases.add(new TestCase(
                    "testWithNegativeValue",
                    "Should handle negative value",
                    "Verify behavior with negative input",
                    null,
                    TestCase.TestCaseType.BOUNDARY_VALUE
            ));
            cases.add(new TestCase(
                    "testWithMaxValue",
                    "Should handle maximum value",
                    "Verify behavior with Integer.MAX_VALUE or equivalent",
                    null,
                    TestCase.TestCaseType.BOUNDARY_VALUE
            ));
        }

        // Pattern 4: Return type Optional → test empty case
        if (method.getReturnType().getName().contains("Optional")) {
            cases.add(new TestCase(
                    "testReturnsEmpty",
                    "Should return empty Optional when appropriate",
                    "Verify Optional.empty() case",
                    null,
                    TestCase.TestCaseType.BOUNDARY_VALUE
            ));
            cases.add(new TestCase(
                    "testReturnsPresent",
                    "Should return present Optional with value",
                    "Verify Optional.of() case",
                    null,
                    TestCase.TestCaseType.HAPPY_PATH
            ));
        }

        // Pattern 5: Throws exceptions → test exception path
        for (Class<?> exception : method.getExceptionTypes()) {
            cases.add(new TestCase(
                    "testThrows" + exception.getSimpleName(),
                    "Should throw " + exception.getSimpleName() + " when appropriate",
                    "Verify exception is thrown",
                    exception.getSimpleName(),
                    TestCase.TestCaseType.EXCEPTION_PATH
            ));
        }

        // Pattern 6: Array parameters → null, empty, single element
        if (hasArrayParameter(method)) {
            cases.add(new TestCase(
                    "testWithNullArray",
                    "Should handle null array",
                    "Verify null array handling",
                    "NullPointerException",
                    TestCase.TestCaseType.NULL_CHECK
            ));
            cases.add(new TestCase(
                    "testWithEmptyArray",
                    "Should handle empty array",
                    "Verify empty array handling",
                    null,
                    TestCase.TestCaseType.EMPTY_COLLECTION
            ));
        }

        // Pattern 7: Boolean return → test both true and false paths
        if (method.getReturnType() == boolean.class || method.getReturnType() == Boolean.class) {
            cases.add(new TestCase(
                    "testReturnsTrue",
                    "Should return true when condition is met",
                    "Verify true case",
                    null,
                    TestCase.TestCaseType.HAPPY_PATH
            ));
            cases.add(new TestCase(
                    "testReturnsFalse",
                    "Should return false when condition is not met",
                    "Verify false case",
                    null,
                    TestCase.TestCaseType.HAPPY_PATH
            ));
        }

        return cases;
    }

    private boolean hasCollectionParameter(Method method) {
        return Arrays.stream(method.getParameterTypes())
                .anyMatch(type -> Collection.class.isAssignableFrom(type) || Map.class.isAssignableFrom(type));
    }

    private boolean hasNumericParameter(Method method) {
        return Arrays.stream(method.getParameterTypes())
                .anyMatch(type -> type == int.class || type == Integer.class ||
                        type == long.class || type == Long.class ||
                        type == double.class || type == Double.class ||
                        type == float.class || type == Float.class ||
                        type == short.class || type == Short.class ||
                        type == byte.class || type == Byte.class);
    }

    private boolean hasArrayParameter(Method method) {
        return Arrays.stream(method.getParameterTypes())
                .anyMatch(Class::isArray);
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
