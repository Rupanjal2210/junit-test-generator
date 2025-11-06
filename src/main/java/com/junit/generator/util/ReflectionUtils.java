package com.junit.generator.util;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class ReflectionUtils {

    public static Method[] getPublicMethods(Class<?> clazz) {
        return clazz.getMethods();
    }

    public static boolean isPublic(Method method) {
        return Modifier.isPublic(method.getModifiers());
    }

    public static boolean isStatic(Method method) {
        return Modifier.isStatic(method.getModifiers());
    }

    public static boolean isVoid(Method method) {
        return method.getReturnType() == void.class;
    }

    public static Class<?>[] getParameterTypes(Method method) {
        return method.getParameterTypes();
    }

    /**
     * Gets all declared fields from a class.
     * @param clazz the class to get fields from
     * @return array of declared fields
     */
    public static Field[] getDeclaredFields(Class<?> clazz) {
        if (clazz == null) {
            return new Field[0];
        }
        return clazz.getDeclaredFields();
    }

    /**
     * Gets all declared methods from a class.
     * @param clazz the class to get methods from
     * @return array of declared methods
     */
    public static Method[] getDeclaredMethods(Class<?> clazz) {
        if (clazz == null) {
            return new Method[0];
        }
        return clazz.getDeclaredMethods();
    }

    /**
     * Invokes a method on an object with given arguments.
     * @param object the object to invoke the method on
     * @param method the method to invoke
     * @param args the arguments to pass to the method
     * @return the result of the method invocation
     * @throws ReflectionException if method invocation fails
     */
    public static Object invokeMethod(Object object, Method method, Object... args) throws ReflectionException {
        if (method == null) {
            throw new ReflectionException("Method cannot be null");
        }
        if (object == null && !Modifier.isStatic(method.getModifiers())) {
            throw new ReflectionException("Object cannot be null for non-static method: " + method.getName());
        }
        
        try {
            method.setAccessible(true);
            return method.invoke(object, args);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new ReflectionException("Failed to invoke method: " + method.getName(), e);
        }
    }

    /**
     * Gets the value of a field from an object.
     * @param object the object to get the field value from
     * @param field the field to get the value of
     * @return the field value
     * @throws ReflectionException if field access fails
     */
    public static Object getFieldValue(Object object, Field field) throws ReflectionException {
        try {
            field.setAccessible(true);
            return field.get(object);
        } catch (IllegalAccessException e) {
            throw new ReflectionException("Failed to get field value: " + field.getName(), e);
        }
    }

    /**
     * Gets the value of a field by name from an object.
     * @param object the object to get the field value from
     * @param fieldName the name of the field
     * @return the field value
     * @throws ReflectionException if field access fails
     */
    public static Object getFieldValue(Object object, String fieldName) throws ReflectionException {
        try {
            Field field = object.getClass().getDeclaredField(fieldName);
            return getFieldValue(object, field);
        } catch (NoSuchFieldException e) {
            throw new ReflectionException("Field not found: " + fieldName, e);
        }
    }

    /**
     * Sets the value of a field on an object.
     * @param object the object to set the field value on
     * @param field the field to set the value of
     * @param value the value to set
     * @throws ReflectionException if field access fails
     */
    public static void setFieldValue(Object object, Field field, Object value) throws ReflectionException {
        try {
            field.setAccessible(true);
            field.set(object, value);
        } catch (IllegalAccessException e) {
            throw new ReflectionException("Failed to set field value: " + field.getName(), e);
        }
    }

    /**
     * Sets the value of a field by name on an object.
     * @param object the object to set the field value on
     * @param fieldName the name of the field
     * @param value the value to set
     * @throws ReflectionException if field access fails
     */
    public static void setFieldValue(Object object, String fieldName, Object value) throws ReflectionException {
        try {
            Field field = object.getClass().getDeclaredField(fieldName);
            setFieldValue(object, field, value);
        } catch (NoSuchFieldException e) {
            throw new ReflectionException("Field not found: " + fieldName, e);
        }
    }

    /**
     * Checks if a field is public.
     * @param field the field to check
     * @return true if the field is public, false otherwise
     */
    public static boolean isPublic(Field field) {
        return Modifier.isPublic(field.getModifiers());
    }

    /**
     * Checks if a field is static.
     * @param field the field to check
     * @return true if the field is static, false otherwise
     */
    public static boolean isStatic(Field field) {
        return Modifier.isStatic(field.getModifiers());
    }

    /**
     * Checks if a field is final.
     * @param field the field to check
     * @return true if the field is final, false otherwise
     */
    public static boolean isFinal(Field field) {
        return Modifier.isFinal(field.getModifiers());
    }

    /**
     * Custom exception for reflection operations.
     */
    public static class ReflectionException extends Exception {
        public ReflectionException(String message) {
            super(message);
        }

        public ReflectionException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}