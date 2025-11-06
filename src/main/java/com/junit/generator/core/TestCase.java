package com.junit.generator.core;

/**
 * Represents a generated test case with metadata for edge cases and business logic scenarios.
 */
public class TestCase {
    private final String name;
    private final String description;
    private final String assertionHint;
    private final String expectedException;
    private final TestCaseType type;

    public enum TestCaseType {
        HAPPY_PATH,
        NULL_CHECK,
        EMPTY_COLLECTION,
        BOUNDARY_VALUE,
        EXCEPTION_PATH,
        BUSINESS_LOGIC
    }

    public TestCase(String name, String description) {
        this(name, description, null, null, TestCaseType.HAPPY_PATH);
    }

    public TestCase(String name, String description, String assertionHint) {
        this(name, description, assertionHint, null, TestCaseType.HAPPY_PATH);
    }

    public TestCase(String name, String description, String assertionHint, String expectedException, TestCaseType type) {
        this.name = name;
        this.description = description;
        this.assertionHint = assertionHint;
        this.expectedException = expectedException;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getAssertionHint() {
        return assertionHint;
    }

    public String getExpectedException() {
        return expectedException;
    }

    public TestCaseType getType() {
        return type;
    }

    @Override
    public String toString() {
        return "TestCase{name='" + name + "', description='" + description + "'}";
    }
}
