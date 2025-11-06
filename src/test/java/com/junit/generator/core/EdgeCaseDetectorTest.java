package com.junit.generator.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EdgeCaseDetector Tests")
class EdgeCaseDetectorTest {

    private EdgeCaseDetector detector;

    @BeforeEach
    void setUp() {
        detector = new EdgeCaseDetector();
    }

    @Nested
    @DisplayName("String Parameter Detection")
    class StringParameterTests {

        @Test
        @DisplayName("Should detect null, empty, and whitespace edge cases for String parameters")
        void testDetectStringEdgeCases() throws Exception {
            Method method = SampleClass.class.getMethod("processName", String.class);
            List<TestCase> cases = detector.detectEdgeCases(method);

            assertTrue(cases.stream().anyMatch(tc -> tc.getName().contains("Null")),
                    "Should include null test case");
            assertTrue(cases.stream().anyMatch(tc -> tc.getName().contains("Empty")),
                    "Should include empty test case");
            assertTrue(cases.stream().anyMatch(tc -> tc.getName().contains("Whitespace")),
                    "Should include whitespace test case");
        }
    }

    @Nested
    @DisplayName("Collection Parameter Detection")
    class CollectionParameterTests {

        @Test
        @DisplayName("Should detect empty, single, and multiple element tests for List parameters")
        void testDetectCollectionEdgeCases() throws Exception {
            Method method = SampleClass.class.getMethod("processList", List.class);
            List<TestCase> cases = detector.detectEdgeCases(method);

            assertTrue(cases.stream().anyMatch(tc -> tc.getDescription().contains("empty")),
                    "Should include empty collection test");
            assertTrue(cases.stream().anyMatch(tc -> tc.getDescription().contains("single element")),
                    "Should include single element test");
            assertTrue(cases.stream().anyMatch(tc -> tc.getDescription().contains("multiple")),
                    "Should include multiple elements test");
        }
    }

    @Nested
    @DisplayName("Numeric Parameter Detection")
    class NumericParameterTests {

        @Test
        @DisplayName("Should detect zero, negative, and max value tests for integer parameters")
        void testDetectNumericEdgeCases() throws Exception {
            Method method = SampleClass.class.getMethod("calculateSum", int.class, int.class);
            List<TestCase> cases = detector.detectEdgeCases(method);

            assertTrue(cases.stream().anyMatch(tc -> tc.getName().contains("Zero")),
                    "Should include zero value test");
            assertTrue(cases.stream().anyMatch(tc -> tc.getName().contains("Negative")),
                    "Should include negative value test");
            assertTrue(cases.stream().anyMatch(tc -> tc.getName().contains("Max")),
                    "Should include max value test");
        }
    }

    @Nested
    @DisplayName("Optional Return Type Detection")
    class OptionalReturnTypeTests {

        @Test
        @DisplayName("Should detect empty and present Optional tests")
        void testDetectOptionalEdgeCases() throws Exception {
            Method method = SampleClass.class.getMethod("findById", String.class);
            List<TestCase> cases = detector.detectEdgeCases(method);

            assertTrue(cases.stream().anyMatch(tc -> tc.getName().contains("ReturnsEmpty")),
                    "Should include empty Optional test");
            assertTrue(cases.stream().anyMatch(tc -> tc.getName().contains("ReturnsPresent")),
                    "Should include present Optional test");
        }
    }

    @Nested
    @DisplayName("Exception Detection")
    class ExceptionTests {

        @Test
        @DisplayName("Should detect exception throwing test cases")
        void testDetectExceptionEdgeCases() throws Exception {
            Method method = SampleClass.class.getMethod("riskyOperation");
            List<TestCase> cases = detector.detectEdgeCases(method);

            assertTrue(cases.stream().anyMatch(tc -> tc.getExpectedException() != null),
                    "Should include exception test case");
        }
    }

    @Nested
    @DisplayName("Array Parameter Detection")
    class ArrayParameterTests {

        @Test
        @DisplayName("Should detect null and empty array tests")
        void testDetectArrayEdgeCases() throws Exception {
            Method method = SampleClass.class.getMethod("processArray", String[].class);
            List<TestCase> cases = detector.detectEdgeCases(method);

            assertTrue(cases.stream().anyMatch(tc -> tc.getName().contains("NullArray")),
                    "Should include null array test");
            assertTrue(cases.stream().anyMatch(tc -> tc.getName().contains("EmptyArray")),
                    "Should include empty array test");
        }
    }

    @Nested
    @DisplayName("Boolean Return Type Detection")
    class BooleanReturnTypeTests {

        @Test
        @DisplayName("Should detect true and false return tests")
        void testDetectBooleanEdgeCases() throws Exception {
            Method method = SampleClass.class.getMethod("isValid", String.class);
            List<TestCase> cases = detector.detectEdgeCases(method);

            assertTrue(cases.stream().anyMatch(tc -> tc.getName().contains("ReturnsTrue")),
                    "Should include returns true test");
            assertTrue(cases.stream().anyMatch(tc -> tc.getName().contains("ReturnsFalse")),
                    "Should include returns false test");
        }
    }

    // Sample class for testing
    public static class SampleClass {
        public void processName(String name) {}
        public void processList(List<String> items) {}
        public int calculateSum(int a, int b) { return a + b; }
        public Optional<String> findById(String id) { return Optional.empty(); }
        public void riskyOperation() throws IllegalArgumentException {}
        public void processArray(String[] items) {}
        public boolean isValid(String input) { return false; }
        public void processMap(Map<String, Object> map) {}
    }
}
