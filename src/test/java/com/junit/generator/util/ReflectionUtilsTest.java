package com.junit.generator.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.DisplayName;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ReflectionUtils Tests")
class ReflectionUtilsTest {

    // Test class for reflection operations
    static class TestClass {
        public String publicField = "public";
        private String privateField = "private";
        protected String protectedField = "protected";
        static String staticField = "static";
        public final String finalField = "final";

        public void publicMethod() {}
        private void privateMethod() {}
        protected void protectedMethod() {}
        public static void staticMethod() {}
        public String returnMethod() { return "return"; }
        public void parameterMethod(String param, int number) {}
    }

    private TestClass testObject;

    @BeforeEach
    void setUp() {
        testObject = new TestClass();
    }

    @Nested
    @DisplayName("Method Reflection Tests")
    class MethodReflectionTests {

        @Test
        @DisplayName("Should get all public methods from class")
        void testGetPublicMethods() {
            Method[] methods = ReflectionUtils.getPublicMethods(TestClass.class);
            
            assertNotNull(methods);
            assertTrue(methods.length > 0);
            
            // Check for our known public method
            boolean foundPublicMethod = false;
            for (Method method : methods) {
                if ("publicMethod".equals(method.getName())) {
                    foundPublicMethod = true;
                    break;
                }
            }
            assertTrue(foundPublicMethod, "Should find publicMethod");
        }

        @Test
        @DisplayName("Should get all declared methods from class")
        void testGetDeclaredMethods() {
            Method[] methods = ReflectionUtils.getDeclaredMethods(TestClass.class);
            
            assertNotNull(methods);
            assertTrue(methods.length >= 5); // At least our 5 test methods
            
            // Check for both public and private methods
            boolean foundPublicMethod = false;
            boolean foundPrivateMethod = false;
            for (Method method : methods) {
                if ("publicMethod".equals(method.getName())) {
                    foundPublicMethod = true;
                }
                if ("privateMethod".equals(method.getName())) {
                    foundPrivateMethod = true;
                }
            }
            assertTrue(foundPublicMethod, "Should find publicMethod");
            assertTrue(foundPrivateMethod, "Should find privateMethod");
        }

        @Test
        @DisplayName("Should return empty array for null class")
        void testGetDeclaredMethodsWithNull() {
            Method[] methods = ReflectionUtils.getDeclaredMethods(null);
            assertNotNull(methods);
            assertEquals(0, methods.length);
        }

        @Test
        @DisplayName("Should correctly identify public methods")
        void testIsPublicMethod() throws NoSuchMethodException {
            Method publicMethod = TestClass.class.getMethod("publicMethod");
            Method privateMethod = TestClass.class.getDeclaredMethod("privateMethod");
            
            assertTrue(ReflectionUtils.isPublic(publicMethod));
            assertFalse(ReflectionUtils.isPublic(privateMethod));
        }

        @Test
        @DisplayName("Should correctly identify static methods")
        void testIsStaticMethod() throws NoSuchMethodException {
            Method staticMethod = TestClass.class.getMethod("staticMethod");
            Method instanceMethod = TestClass.class.getMethod("publicMethod");
            
            assertTrue(ReflectionUtils.isStatic(staticMethod));
            assertFalse(ReflectionUtils.isStatic(instanceMethod));
        }

        @Test
        @DisplayName("Should correctly identify void methods")
        void testIsVoidMethod() throws NoSuchMethodException {
            Method voidMethod = TestClass.class.getMethod("publicMethod");
            Method returnMethod = TestClass.class.getMethod("returnMethod");
            
            assertTrue(ReflectionUtils.isVoid(voidMethod));
            assertFalse(ReflectionUtils.isVoid(returnMethod));
        }

        @Test
        @DisplayName("Should get correct parameter types")
        void testGetParameterTypes() throws NoSuchMethodException {
            Method parameterMethod = TestClass.class.getMethod("parameterMethod", String.class, int.class);
            Method noParamMethod = TestClass.class.getMethod("publicMethod");
            
            Class<?>[] paramTypes = ReflectionUtils.getParameterTypes(parameterMethod);
            assertNotNull(paramTypes);
            assertEquals(2, paramTypes.length);
            assertEquals(String.class, paramTypes[0]);
            assertEquals(int.class, paramTypes[1]);
            
            Class<?>[] noParamTypes = ReflectionUtils.getParameterTypes(noParamMethod);
            assertNotNull(noParamTypes);
            assertEquals(0, noParamTypes.length);
        }

        @Test
        @DisplayName("Should invoke method successfully")
        void testInvokeMethod() throws NoSuchMethodException, ReflectionUtils.ReflectionException {
            Method returnMethod = TestClass.class.getMethod("returnMethod");
            
            Object result = ReflectionUtils.invokeMethod(testObject, returnMethod);
            assertEquals("return", result);
        }

        @Test
        @DisplayName("Should throw ReflectionException for invalid method invocation")
        void testInvokeMethodWithException() throws NoSuchMethodException {
            Method returnMethod = TestClass.class.getMethod("returnMethod");
            
            assertThrows(ReflectionUtils.ReflectionException.class, () -> {
                ReflectionUtils.invokeMethod(null, returnMethod);
            });
        }
    }

    @Nested
    @DisplayName("Field Reflection Tests")
    class FieldReflectionTests {

        @Test
        @DisplayName("Should get all declared fields from class")
        void testGetDeclaredFields() {
            Field[] fields = ReflectionUtils.getDeclaredFields(TestClass.class);
            
            assertNotNull(fields);
            assertEquals(5, fields.length); // Our 5 test fields
            
            // Check for known fields
            boolean foundPublicField = false;
            boolean foundPrivateField = false;
            for (Field field : fields) {
                if ("publicField".equals(field.getName())) {
                    foundPublicField = true;
                }
                if ("privateField".equals(field.getName())) {
                    foundPrivateField = true;
                }
            }
            assertTrue(foundPublicField, "Should find publicField");
            assertTrue(foundPrivateField, "Should find privateField");
        }

        @Test
        @DisplayName("Should return empty array for null class")
        void testGetDeclaredFieldsWithNull() {
            Field[] fields = ReflectionUtils.getDeclaredFields(null);
            assertNotNull(fields);
            assertEquals(0, fields.length);
        }

        @Test
        @DisplayName("Should get field value by Field object")
        void testGetFieldValueByField() throws NoSuchFieldException, ReflectionUtils.ReflectionException {
            Field publicField = TestClass.class.getField("publicField");
            Field privateField = TestClass.class.getDeclaredField("privateField");
            
            Object publicValue = ReflectionUtils.getFieldValue(testObject, publicField);
            assertEquals("public", publicValue);
            
            Object privateValue = ReflectionUtils.getFieldValue(testObject, privateField);
            assertEquals("private", privateValue);
        }

        @Test
        @DisplayName("Should get field value by field name")
        void testGetFieldValueByName() throws ReflectionUtils.ReflectionException {
            Object publicValue = ReflectionUtils.getFieldValue(testObject, "publicField");
            assertEquals("public", publicValue);
            
            Object privateValue = ReflectionUtils.getFieldValue(testObject, "privateField");
            assertEquals("private", privateValue);
        }

        @Test
        @DisplayName("Should throw ReflectionException for non-existent field")
        void testGetFieldValueWithInvalidField() {
            assertThrows(ReflectionUtils.ReflectionException.class, () -> {
                ReflectionUtils.getFieldValue(testObject, "nonExistentField");
            });
        }

        @Test
        @DisplayName("Should set field value by Field object")
        void testSetFieldValueByField() throws NoSuchFieldException, ReflectionUtils.ReflectionException {
            Field publicField = TestClass.class.getField("publicField");
            Field privateField = TestClass.class.getDeclaredField("privateField");
            
            ReflectionUtils.setFieldValue(testObject, publicField, "newPublic");
            assertEquals("newPublic", testObject.publicField);
            
            ReflectionUtils.setFieldValue(testObject, privateField, "newPrivate");
            Object privateValue = ReflectionUtils.getFieldValue(testObject, privateField);
            assertEquals("newPrivate", privateValue);
        }

        @Test
        @DisplayName("Should set field value by field name")
        void testSetFieldValueByName() throws ReflectionUtils.ReflectionException {
            ReflectionUtils.setFieldValue(testObject, "publicField", "newPublic");
            assertEquals("newPublic", testObject.publicField);
            
            ReflectionUtils.setFieldValue(testObject, "privateField", "newPrivate");
            Object privateValue = ReflectionUtils.getFieldValue(testObject, "privateField");
            assertEquals("newPrivate", privateValue);
        }

        @Test
        @DisplayName("Should throw ReflectionException for non-existent field when setting")
        void testSetFieldValueWithInvalidField() {
            assertThrows(ReflectionUtils.ReflectionException.class, () -> {
                ReflectionUtils.setFieldValue(testObject, "nonExistentField", "value");
            });
        }

        @Test
        @DisplayName("Should correctly identify public fields")
        void testIsPublicField() throws NoSuchFieldException {
            Field publicField = TestClass.class.getField("publicField");
            Field privateField = TestClass.class.getDeclaredField("privateField");
            
            assertTrue(ReflectionUtils.isPublic(publicField));
            assertFalse(ReflectionUtils.isPublic(privateField));
        }

        @Test
        @DisplayName("Should correctly identify static fields")
        void testIsStaticField() throws NoSuchFieldException {
            Field staticField = TestClass.class.getDeclaredField("staticField");
            Field instanceField = TestClass.class.getField("publicField");
            
            assertTrue(ReflectionUtils.isStatic(staticField));
            assertFalse(ReflectionUtils.isStatic(instanceField));
        }

        @Test
        @DisplayName("Should correctly identify final fields")
        void testIsFinalField() throws NoSuchFieldException {
            Field finalField = TestClass.class.getField("finalField");
            Field regularField = TestClass.class.getField("publicField");
            
            assertTrue(ReflectionUtils.isFinal(finalField));
            assertFalse(ReflectionUtils.isFinal(regularField));
        }
    }

    @Nested
    @DisplayName("Exception Tests")
    class ExceptionTests {

        @Test
        @DisplayName("Should create ReflectionException with message")
        void testReflectionExceptionWithMessage() {
            ReflectionUtils.ReflectionException exception = 
                new ReflectionUtils.ReflectionException("Test message");
            
            assertEquals("Test message", exception.getMessage());
            assertNull(exception.getCause());
        }

        @Test
        @DisplayName("Should create ReflectionException with message and cause")
        void testReflectionExceptionWithMessageAndCause() {
            Throwable cause = new RuntimeException("Cause");
            ReflectionUtils.ReflectionException exception = 
                new ReflectionUtils.ReflectionException("Test message", cause);
            
            assertEquals("Test message", exception.getMessage());
            assertEquals(cause, exception.getCause());
        }
    }
}