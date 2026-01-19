package com.reliaquest.api.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import com.reliaquest.api.service.EmployeeService;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeController Tests")
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    private Employee testEmployee;
    private EmployeeInput testEmployeeInput;
    private UUID testEmployeeId;

    @BeforeEach
    void setUp() {
        testEmployeeId = UUID.randomUUID();
        testEmployee = Employee.builder()
                .id(testEmployeeId)
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();

        testEmployeeInput = new EmployeeInput();
        testEmployeeInput.setName("Jane Smith");
        testEmployeeInput.setSalary(120000);
        testEmployeeInput.setAge(28);
        testEmployeeInput.setTitle("Senior Software Engineer");
    }

    @Test
    @DisplayName("getAllEmployees should return list of employees successfully")
    void getAllEmployees_Success() {
        // Given
        List<Employee> employees = Arrays.asList(testEmployee);
        when(employeeService.getAllEmployees()).thenReturn(employees);

        // When
        ResponseEntity<List<Employee>> response = employeeController.getAllEmployees();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(testEmployee, response.getBody().get(0));
        verify(employeeService).getAllEmployees();
    }

    @Test
    @DisplayName("getAllEmployees should return empty list when no employees exist")
    void getAllEmployees_EmptyList() {
        // Given
        when(employeeService.getAllEmployees()).thenReturn(Collections.emptyList());

        // When
        ResponseEntity<List<Employee>> response = employeeController.getAllEmployees();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().size());
        verify(employeeService).getAllEmployees();
    }

    @Test
    @DisplayName("getAllEmployees should return INTERNAL_SERVER_ERROR when service throws exception")
    void getAllEmployees_ServiceException() {
        // Given
        when(employeeService.getAllEmployees()).thenThrow(new RuntimeException("Service error"));

        // When
        ResponseEntity<List<Employee>> response = employeeController.getAllEmployees();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(employeeService).getAllEmployees();
    }

    @Test
    @DisplayName("getEmployeesByNameSearch should return filtered employees successfully")
    void getEmployeesByNameSearch_Success() {
        // Given
        String searchString = "John";
        List<Employee> employees = Arrays.asList(testEmployee);
        when(employeeService.getEmployeesByNameSearch(searchString)).thenReturn(employees);

        // When
        ResponseEntity<List<Employee>> response = employeeController.getEmployeesByNameSearch(searchString);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(testEmployee, response.getBody().get(0));
        verify(employeeService).getEmployeesByNameSearch(searchString);
    }

    @Test
    @DisplayName("getEmployeesByNameSearch should return empty list when no matches found")
    void getEmployeesByNameSearch_NoMatches() {
        // Given
        String searchString = "NonExistent";
        when(employeeService.getEmployeesByNameSearch(searchString)).thenReturn(Collections.emptyList());

        // When
        ResponseEntity<List<Employee>> response = employeeController.getEmployeesByNameSearch(searchString);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().size());
        verify(employeeService).getEmployeesByNameSearch(searchString);
    }

    @Test
    @DisplayName("getEmployeesByNameSearch should return INTERNAL_SERVER_ERROR when service throws exception")
    void getEmployeesByNameSearch_ServiceException() {
        // Given
        String searchString = "John";
        when(employeeService.getEmployeesByNameSearch(searchString)).thenThrow(new RuntimeException("Service error"));

        // When
        ResponseEntity<List<Employee>> response = employeeController.getEmployeesByNameSearch(searchString);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(employeeService).getEmployeesByNameSearch(searchString);
    }

    @Test
    @DisplayName("getEmployeeById should return employee successfully")
    void getEmployeeById_Success() {
        // Given
        String id = testEmployeeId.toString();
        when(employeeService.getEmployeeById(id)).thenReturn(testEmployee);

        // When
        ResponseEntity<Employee> response = employeeController.getEmployeeById(id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(testEmployee, response.getBody());
        verify(employeeService).getEmployeeById(id);
    }

    @Test
    @DisplayName("getEmployeeById should return NOT_FOUND when employee not found")
    void getEmployeeById_NotFound() {
        // Given
        String id = testEmployeeId.toString();
        when(employeeService.getEmployeeById(id)).thenThrow(new RuntimeException("Employee not found with id: " + id));

        // When
        ResponseEntity<Employee> response = employeeController.getEmployeeById(id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(employeeService).getEmployeeById(id);
    }

    @Test
    @DisplayName("getEmployeeById should return INTERNAL_SERVER_ERROR for other exceptions")
    void getEmployeeById_OtherException() {
        // Given
        String id = testEmployeeId.toString();
        when(employeeService.getEmployeeById(id)).thenThrow(new RuntimeException("Other error"));

        // When
        ResponseEntity<Employee> response = employeeController.getEmployeeById(id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(employeeService).getEmployeeById(id);
    }

    @Test
    @DisplayName("getHighestSalaryOfEmployees should return highest salary successfully")
    void getHighestSalaryOfEmployees_Success() {
        // Given
        Integer highestSalary = 150000;
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(highestSalary);

        // When
        ResponseEntity<Integer> response = employeeController.getHighestSalaryOfEmployees();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(highestSalary, response.getBody());
        verify(employeeService).getHighestSalaryOfEmployees();
    }

    @Test
    @DisplayName("getHighestSalaryOfEmployees should return INTERNAL_SERVER_ERROR when service throws exception")
    void getHighestSalaryOfEmployees_ServiceException() {
        // Given
        when(employeeService.getHighestSalaryOfEmployees()).thenThrow(new RuntimeException("Service error"));

        // When
        ResponseEntity<Integer> response = employeeController.getHighestSalaryOfEmployees();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(employeeService).getHighestSalaryOfEmployees();
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should return list of names successfully")
    void getTopTenHighestEarningEmployeeNames_Success() {
        // Given
        List<String> topNames = Arrays.asList("Alice", "Bob", "Charlie");
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(topNames);

        // When
        ResponseEntity<List<String>> response = employeeController.getTopTenHighestEarningEmployeeNames();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().size());
        assertEquals(topNames, response.getBody());
        verify(employeeService).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should return empty list when no employees exist")
    void getTopTenHighestEarningEmployeeNames_EmptyList() {
        // Given
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(Collections.emptyList());

        // When
        ResponseEntity<List<String>> response = employeeController.getTopTenHighestEarningEmployeeNames();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().size());
        verify(employeeService).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    @DisplayName(
            "getTopTenHighestEarningEmployeeNames should return INTERNAL_SERVER_ERROR when service throws exception")
    void getTopTenHighestEarningEmployeeNames_ServiceException() {
        // Given
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenThrow(new RuntimeException("Service error"));

        // When
        ResponseEntity<List<String>> response = employeeController.getTopTenHighestEarningEmployeeNames();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(employeeService).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    @DisplayName("createEmployee should return created employee successfully")
    void createEmployee_Success() {
        // Given
        when(employeeService.createEmployee(any(EmployeeInput.class))).thenReturn(testEmployee);

        // When
        ResponseEntity<Employee> response = employeeController.createEmployee(testEmployeeInput);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(testEmployee, response.getBody());
        verify(employeeService).createEmployee(testEmployeeInput);
    }

    @Test
    @DisplayName("createEmployee should return INTERNAL_SERVER_ERROR when service throws exception")
    void createEmployee_ServiceException() {
        // Given
        when(employeeService.createEmployee(any(EmployeeInput.class))).thenThrow(new RuntimeException("Service error"));

        // When
        ResponseEntity<Employee> response = employeeController.createEmployee(testEmployeeInput);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(employeeService).createEmployee(testEmployeeInput);
    }

    @Test
    @DisplayName("deleteEmployeeById should return employee name successfully")
    void deleteEmployeeById_Success() {
        // Given
        String id = testEmployeeId.toString();
        String employeeName = "John Doe";
        when(employeeService.deleteEmployeeById(id)).thenReturn(employeeName);

        // When
        ResponseEntity<String> response = employeeController.deleteEmployeeById(id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(employeeName, response.getBody());
        verify(employeeService).deleteEmployeeById(id);
    }

    @Test
    @DisplayName("deleteEmployeeById should return NOT_FOUND when employee not found")
    void deleteEmployeeById_NotFound() {
        // Given
        String id = testEmployeeId.toString();
        when(employeeService.deleteEmployeeById(id))
                .thenThrow(new RuntimeException("Employee not found with id: " + id));

        // When
        ResponseEntity<String> response = employeeController.deleteEmployeeById(id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(employeeService).deleteEmployeeById(id);
    }

    @Test
    @DisplayName("deleteEmployeeById should return INTERNAL_SERVER_ERROR for other exceptions")
    void deleteEmployeeById_OtherException() {
        // Given
        String id = testEmployeeId.toString();
        when(employeeService.deleteEmployeeById(id)).thenThrow(new RuntimeException("Other error"));

        // When
        ResponseEntity<String> response = employeeController.deleteEmployeeById(id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(employeeService).deleteEmployeeById(id);
    }

    @Test
    @DisplayName("getAllEmployees should handle multiple employees")
    void getAllEmployees_MultipleEmployees() {
        // Given
        Employee employee1 = Employee.builder()
                .id(UUID.randomUUID())
                .name("Employee One")
                .salary(50000)
                .age(25)
                .title("Junior Developer")
                .email("emp1@company.com")
                .build();

        Employee employee2 = Employee.builder()
                .id(UUID.randomUUID())
                .name("Employee Two")
                .salary(75000)
                .age(30)
                .title("Developer")
                .email("emp2@company.com")
                .build();

        List<Employee> employees = Arrays.asList(employee1, employee2);
        when(employeeService.getAllEmployees()).thenReturn(employees);

        // When
        ResponseEntity<List<Employee>> response = employeeController.getAllEmployees();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(employeeService).getAllEmployees();
    }

    @Test
    @DisplayName("getEmployeesByNameSearch should handle case-insensitive search")
    void getEmployeesByNameSearch_CaseInsensitive() {
        // Given
        String searchString = "JOHN";
        List<Employee> employees = Arrays.asList(testEmployee);
        when(employeeService.getEmployeesByNameSearch(searchString)).thenReturn(employees);

        // When
        ResponseEntity<List<Employee>> response = employeeController.getEmployeesByNameSearch(searchString);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(employeeService).getEmployeesByNameSearch(searchString);
    }
}
