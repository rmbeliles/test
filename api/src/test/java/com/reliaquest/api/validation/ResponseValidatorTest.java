package com.reliaquest.api.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.reliaquest.api.model.ApiResponse;
import com.reliaquest.api.model.Employee;
import java.lang.reflect.Constructor;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@DisplayName("ResponseValidator Tests")
class ResponseValidatorTest {

    @Test
    @DisplayName("isValid should return true for successful response with valid data")
    void isValid_SuccessWithValidData() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();

        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(employee);
        apiResponse.setStatus("Successfully processed request.");

        ResponseEntity<ApiResponse<Employee>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("isValid should return true for 201 Created status")
    void isValid_CreatedStatus() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("Jane Smith")
                .salary(120000)
                .age(28)
                .title("Senior Engineer")
                .email("jane@company.com")
                .build();

        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(employee);

        ResponseEntity<ApiResponse<Employee>> response = new ResponseEntity<>(apiResponse, HttpStatus.CREATED);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("isValid should return true for 204 No Content (if body and data exist)")
    void isValid_NoContentStatus() {
        // Given
        ApiResponse<String> apiResponse = new ApiResponse<>();
        apiResponse.setData("Success");

        ResponseEntity<ApiResponse<String>> response = new ResponseEntity<>(apiResponse, HttpStatus.NO_CONTENT);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("isValid should return false when response body is null")
    void isValid_NullBody() {
        // Given
        ResponseEntity<ApiResponse<Employee>> response = new ResponseEntity<>(null, HttpStatus.OK);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValid should return false when response body data is null")
    void isValid_NullData() {
        // Given
        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);
        apiResponse.setStatus("Successfully processed request.");

        ResponseEntity<ApiResponse<Employee>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValid should return false for 4xx client error status")
    void isValid_ClientErrorStatus() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("Test Employee")
                .salary(50000)
                .age(25)
                .title("Developer")
                .email("test@company.com")
                .build();

        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(employee);

        ResponseEntity<ApiResponse<Employee>> response = new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValid should return false for 404 Not Found status")
    void isValid_NotFoundStatus() {
        // Given
        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);

        ResponseEntity<ApiResponse<Employee>> response = new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValid should return false for 5xx server error status")
    void isValid_ServerErrorStatus() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("Test Employee")
                .salary(50000)
                .age(25)
                .title("Developer")
                .email("test@company.com")
                .build();

        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(employee);

        ResponseEntity<ApiResponse<Employee>> response =
                new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValid should return true for array data")
    void isValid_ArrayData() {
        // Given
        Employee[] employees = {
            Employee.builder()
                    .id(UUID.randomUUID())
                    .name("Employee 1")
                    .salary(50000)
                    .age(25)
                    .title("Developer")
                    .email("emp1@company.com")
                    .build(),
            Employee.builder()
                    .id(UUID.randomUUID())
                    .name("Employee 2")
                    .salary(60000)
                    .age(30)
                    .title("Senior Developer")
                    .email("emp2@company.com")
                    .build()
        };

        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(employees);

        ResponseEntity<ApiResponse<Employee[]>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("isValid should return true for string data")
    void isValid_StringData() {
        // Given
        ApiResponse<String> apiResponse = new ApiResponse<>();
        apiResponse.setData("Success message");

        ResponseEntity<ApiResponse<String>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("isValid should return true for integer data")
    void isValid_IntegerData() {
        // Given
        ApiResponse<Integer> apiResponse = new ApiResponse<>();
        apiResponse.setData(100000);

        ResponseEntity<ApiResponse<Integer>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("isValid should return true for boolean data")
    void isValid_BooleanData() {
        // Given
        ApiResponse<Boolean> apiResponse = new ApiResponse<>();
        apiResponse.setData(true);

        ResponseEntity<ApiResponse<Boolean>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("isValid should return false when status is 2xx but data is null")
    void isValid_TwoXxStatusButNullData() {
        // Given
        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);
        apiResponse.setStatus("Successfully processed request.");

        ResponseEntity<ApiResponse<Employee>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValid should return false when status is 2xx but body is null")
    void isValid_TwoXxStatusButNullBody() {
        // Given
        ResponseEntity<ApiResponse<Employee>> response = new ResponseEntity<>(null, HttpStatus.OK);

        // When
        boolean result = ResponseValidator.isValid(response);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("Constructor should throw UnsupportedOperationException")
    void constructor_ShouldThrowException() throws Exception {
        // Given
        Constructor<ResponseValidator> constructor = ResponseValidator.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        // When & Then
        Exception exception = assertThrows(Exception.class, constructor::newInstance);
        assertTrue(exception.getCause() instanceof UnsupportedOperationException);
        assertEquals(
                "Utility class cannot be instantiated", exception.getCause().getMessage());
    }

    @Test
    @DisplayName("ResponseValidator should have static isValid method")
    void staticIsValid_MethodExists() throws Exception {
        // Given & When
        java.lang.reflect.Method staticMethod = ResponseValidator.class.getMethod("isValid", ResponseEntity.class);

        // Then
        assertNotNull(staticMethod);
        assertTrue(java.lang.reflect.Modifier.isStatic(staticMethod.getModifiers()));
        assertTrue(staticMethod.getReturnType().equals(boolean.class));
    }
}
