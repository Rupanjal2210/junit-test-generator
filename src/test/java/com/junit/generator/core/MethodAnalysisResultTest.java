package com.junit.generator.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MethodAnalysisResult Tests")
class MethodAnalysisResultTest {

    private Method sampleMethod;
    private MethodAnalysisResult result;

    @BeforeEach
    void setUp() throws Exception {
        sampleMethod = String.class.getMethod("substring", int.class);
        result = new MethodAnalysisResult(sampleMethod);
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should initialize with method and empty lists")
        void testConstructorInitialization() {
            assertNotNull(result.getMethod());
            assertEquals(sampleMethod, result.getMethod());
            assertNotNull(result.getEdgeCases());
            assertTrue(result.getEdgeCases().isEmpty());
            assertNotNull(result.getBusinessRules());
            assertTrue(result.getBusinessRules().isEmpty());
        }
    }

    @Nested
    @DisplayName("Edge Case Management")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should add edge case")
        void testAddEdgeCase() {
            TestCase testCase = new TestCase("testNull", "Test null input");
            result.addEdgeCase(testCase);

            assertEquals(1, result.getEdgeCases().size());
            assertEquals(testCase, result.getEdgeCases().get(0));
        }

        @Test
        @DisplayName("Should add multiple edge cases")
        void testAddMultipleEdgeCases() {
            result.addEdgeCase(new TestCase("test1", "desc1"));
            result.addEdgeCase(new TestCase("test2", "desc2"));
            result.addEdgeCase(new TestCase("test3", "desc3"));

            assertEquals(3, result.getEdgeCases().size());
        }
    }

    @Nested
    @DisplayName("Business Rule Management")
    class BusinessRuleTests {

        @Test
        @DisplayName("Should add business rule")
        void testAddBusinessRule() {
            result.addBusinessRule("Input must not be null");

            assertEquals(1, result.getBusinessRules().size());
            assertEquals("Input must not be null", result.getBusinessRules().get(0));
        }

        @Test
        @DisplayName("Should add multiple business rules")
        void testAddMultipleBusinessRules() {
            result.addBusinessRule("Rule 1");
            result.addBusinessRule("Rule 2");

            assertEquals(2, result.getBusinessRules().size());
        }
    }

    @Nested
    @DisplayName("Control Flow Branch Management")
    class ControlFlowTests {

        @Test
        @DisplayName("Should add control flow branch")
        void testAddControlFlowBranch() {
            result.addControlFlowBranch("if (value > 0)");

            assertEquals(1, result.getControlFlowBranches().size());
            assertEquals("if (value > 0)", result.getControlFlowBranches().get(0));
        }
    }

    @Nested
    @DisplayName("Method Name Retrieval")
    class MethodNameTests {

        @Test
        @DisplayName("Should return method name")
        void testGetMethodName() {
            assertEquals("substring", result.getMethodName());
        }
    }

    @Test
    @DisplayName("ToString should contain method info")
    void testToString() {
        String str = result.toString();
        assertTrue(str.contains("substring"));
        assertTrue(str.contains("edgeCases"));
        assertTrue(str.contains("businessRules"));
    }
}
