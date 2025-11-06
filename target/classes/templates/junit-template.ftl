// Enhanced FreeMarker template for generating comprehensive JUnit test classes with edge cases.
// Supports nested test classes, @DisplayName annotations, and edge case scenarios.

package ${packageName};

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("${className} Tests")
class ${className}Test {

<#if methods??>
<#list methods as method>
    @Nested
    @DisplayName("${method.name} tests")
    class ${method.name?cap_first}Tests {

        @Test
        @DisplayName("Happy path - should work correctly with valid input")
        void test${method.name?cap_first}HappyPath() {
            // Arrange

            // Act

            // Assert
            fail("Test not implemented yet");
        }

<#if method.edgeCases?? && (method.edgeCases?size > 0)>
<#list method.edgeCases as edgeCase>
        @Test
        @DisplayName("${edgeCase.description}")
        void ${edgeCase.name}() {
<#if edgeCase.assertionHint??>
            // ${edgeCase.assertionHint}
</#if>
<#if edgeCase.expectedException??>
            assertThrows(${edgeCase.expectedException}.class, () -> {
                // TODO: Call method that should throw exception
            });
<#else>
            // Arrange

            // Act

            // Assert
            fail("Test not implemented yet");
</#if>
        }

</#list>
</#if>
    }

</#list>
<#else>
    @Test
    @DisplayName("Test ${methodName}")
    void test${methodName}() {
        // Arrange

        // Act

        // Assert
        fail("Test not implemented yet");
    }
</#if>
}