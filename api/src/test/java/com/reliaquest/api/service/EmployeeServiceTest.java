package com.reliaquest.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.reliaquest.api.model.ApiResponse;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeService Tests")
class EmployeeServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private EmployeeService employeeService;

    private String mockServerUrl;
    private Employee testEmployee1;
    private Employee testEmployee2;
    private Employee testEmployee3;
    private EmployeeInput testEmployeeInput;

    @BeforeEach
    void setUp() {
        mockServerUrl = "http://localhost:8112/api/v1/employee";
        ReflectionTestUtils.setField(employeeService, "mockServerUrl", mockServerUrl);

        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID id3 = UUID.randomUUID();

        testEmployee1 = Employee.builder()
                .id(id1)
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();

        testEmployee2 = Employee.builder()
                .id(id2)
                .name("Jane Smith")
                .salary(150000)
                .age(35)
                .title("Senior Software Engineer")
                .email("jane.smith@company.com")
                .build();

        testEmployee3 = Employee.builder()
                .id(id3)
                .name("Bob Johnson")
                .salary(80000)
                .age(28)
                .title("Junior Developer")
                .email("bob.johnson@company.com")
                .build();

        testEmployeeInput = new EmployeeInput();
        testEmployeeInput.setName("Alice Brown");
        testEmployeeInput.setSalary(120000);
        testEmployeeInput.setAge(32);
        testEmployeeInput.setTitle("Product Manager");
    }

    @Test
    @DisplayName("getAllEmployees should return list of employees successfully")
    void getAllEmployees_Success() {
        // Given
        Employee[] employeesArray = {testEmployee1, testEmployee2};
        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeesArray);
        apiResponse.setStatus("Successfully processed request.");

        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        List<Employee> result = employeeService.getAllEmployees();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(testEmployee1, result.get(0));
        assertEquals(testEmployee2, result.get(1));
        verify(restTemplate, times(1))
                .exchange(eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("getAllEmployees should return empty list when response body is null")
    void getAllEmployees_NullResponseBody() {
        // Given
        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        List<Employee> result = employeeService.getAllEmployees();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getAllEmployees should return empty list when data is null")
    void getAllEmployees_NullData() {
        // Given
        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);

        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        List<Employee> result = employeeService.getAllEmployees();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getAllEmployees should throw exception when RestTemplate throws exception")
    void getAllEmployees_RestTemplateException() {
        // Given
        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.getAllEmployees());
        assertTrue(exception.getMessage().contains("Failed to fetch employees from mock server"));
    }

    @Test
    @DisplayName("getEmployeesByNameSearch should return filtered employees successfully")
    void getEmployeesByNameSearch_Success() {
        // Given
        Employee[] employeesArray = {testEmployee1, testEmployee2, testEmployee3};
        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeesArray);

        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        List<Employee> result = employeeService.getEmployeesByNameSearch("John");

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(e -> e.getName().equals("John Doe")));
        assertTrue(result.stream().anyMatch(e -> e.getName().equals("Bob Johnson")));
    }

    @Test
    @DisplayName("getEmployeesByNameSearch should return empty list when no matches found")
    void getEmployeesByNameSearch_NoMatches() {
        // Given
        Employee[] employeesArray = {testEmployee1, testEmployee2};
        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeesArray);

        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        List<Employee> result = employeeService.getEmployeesByNameSearch("NonExistent");

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getEmployeesByNameSearch should be case-insensitive")
    void getEmployeesByNameSearch_CaseInsensitive() {
        // Given
        Employee[] employeesArray = {testEmployee1};
        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeesArray);

        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        List<Employee> result = employeeService.getEmployeesByNameSearch("JOHN");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testEmployee1, result.get(0));
    }

    @Test
    @DisplayName("getEmployeesByNameSearch should throw exception when getAllEmployees fails")
    void getEmployeesByNameSearch_Exception() {
        // Given
        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        // When & Then
        RuntimeException exception =
                assertThrows(RuntimeException.class, () -> employeeService.getEmployeesByNameSearch("John"));
        assertTrue(exception.getMessage().contains("Failed to search employees by name"));
    }

    @Test
    @DisplayName("getEmployeeById should return employee successfully")
    void getEmployeeById_Success() {
        // Given
        String id = testEmployee1.getId().toString();
        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(testEmployee1);

        ResponseEntity<ApiResponse<Employee>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl + "/" + testEmployee1.getId()),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        Employee result = employeeService.getEmployeeById(id);

        // Then
        assertNotNull(result);
        assertEquals(testEmployee1, result);
        verify(restTemplate, times(1))
                .exchange(
                        eq(mockServerUrl + "/" + testEmployee1.getId()),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("getEmployeeById should throw exception when employee not found (404)")
    void getEmployeeById_NotFound() {
        // Given
        String id = UUID.randomUUID().toString();
        UUID uuid = UUID.fromString(id);

        ResponseEntity<ApiResponse<Employee>> responseEntity = new ResponseEntity<>(null, HttpStatus.NOT_FOUND);

        when(restTemplate.exchange(
                        eq(mockServerUrl + "/" + uuid),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.getEmployeeById(id));
        assertTrue(exception.getMessage().contains("Employee not found with id: " + id)
                || exception.getMessage().contains("Failed to fetch employee by id"));
    }

    @Test
    @DisplayName("getEmployeeById should throw exception when HttpClientErrorException.NotFound is thrown")
    void getEmployeeById_HttpClientErrorExceptionNotFound() {
        // Given
        String id = UUID.randomUUID().toString();
        UUID uuid = UUID.fromString(id);

        when(restTemplate.exchange(
                        eq(mockServerUrl + "/" + uuid),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.getEmployeeById(id));
        assertTrue(exception.getMessage().contains("Employee not found with id: " + id)
                || exception.getMessage().contains("Failed to fetch employee by id"));
    }

    @Test
    @DisplayName("getEmployeeById should throw exception when response body is null")
    void getEmployeeById_NullResponseBody() {
        // Given
        String id = UUID.randomUUID().toString();
        UUID uuid = UUID.fromString(id);

        ResponseEntity<ApiResponse<Employee>> responseEntity = new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl + "/" + uuid),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.getEmployeeById(id));
        assertTrue(exception.getMessage().contains("Employee not found with id: " + id)
                || exception.getMessage().contains("Failed to fetch employee by id"));
    }

    @Test
    @DisplayName("getEmployeeById should throw exception when data is null")
    void getEmployeeById_NullData() {
        // Given
        String id = UUID.randomUUID().toString();
        UUID uuid = UUID.fromString(id);

        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);

        ResponseEntity<ApiResponse<Employee>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl + "/" + uuid),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.getEmployeeById(id));
        assertTrue(exception.getMessage().contains("Employee not found with id: " + id)
                || exception.getMessage().contains("Failed to fetch employee by id"));
    }

    @Test
    @DisplayName("getEmployeeById should throw exception for invalid UUID format")
    void getEmployeeById_InvalidUUID() {
        // Given
        String invalidId = "invalid-uuid";

        // When & Then
        RuntimeException exception =
                assertThrows(RuntimeException.class, () -> employeeService.getEmployeeById(invalidId));
        assertTrue(exception.getMessage().contains("Invalid employee id format: " + invalidId));
        verify(restTemplate, never())
                .exchange(anyString(), any(HttpMethod.class), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("getEmployeeById should throw exception when RestTemplate throws exception")
    void getEmployeeById_RestTemplateException() {
        // Given
        String id = UUID.randomUUID().toString();
        UUID uuid = UUID.fromString(id);

        when(restTemplate.exchange(
                        eq(mockServerUrl + "/" + uuid),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.getEmployeeById(id));
        assertTrue(exception.getMessage().contains("Failed to fetch employee by id"));
    }

    @Test
    @DisplayName("getHighestSalaryOfEmployees should return highest salary successfully")
    void getHighestSalaryOfEmployees_Success() {
        // Given
        Employee[] employeesArray = {testEmployee1, testEmployee2, testEmployee3};
        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeesArray);

        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        Integer result = employeeService.getHighestSalaryOfEmployees();

        // Then
        assertNotNull(result);
        assertEquals(150000, result);
    }

    @Test
    @DisplayName("getHighestSalaryOfEmployees should return 0 when no employees exist")
    void getHighestSalaryOfEmployees_NoEmployees() {
        // Given
        Employee[] employeesArray = {};
        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeesArray);

        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        Integer result = employeeService.getHighestSalaryOfEmployees();

        // Then
        assertNotNull(result);
        assertEquals(0, result);
    }

    @Test
    @DisplayName("getHighestSalaryOfEmployees should filter out null salaries")
    void getHighestSalaryOfEmployees_NullSalaries() {
        // Given
        Employee employeeWithNullSalary = Employee.builder()
                .id(UUID.randomUUID())
                .name("No Salary")
                .salary(null)
                .age(25)
                .title("Intern")
                .email("intern@company.com")
                .build();

        Employee[] employeesArray = {testEmployee1, employeeWithNullSalary};
        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeesArray);

        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        Integer result = employeeService.getHighestSalaryOfEmployees();

        // Then
        assertNotNull(result);
        assertEquals(100000, result);
    }

    @Test
    @DisplayName("getHighestSalaryOfEmployees should throw exception when getAllEmployees fails")
    void getHighestSalaryOfEmployees_Exception() {
        // Given
        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        // When & Then
        RuntimeException exception =
                assertThrows(RuntimeException.class, () -> employeeService.getHighestSalaryOfEmployees());
        assertTrue(exception.getMessage().contains("Failed to calculate highest salary"));
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should return top 10 names successfully")
    void getTopTenHighestEarningEmployeeNames_Success() {
        // Given
        Employee[] employeesArray = {testEmployee1, testEmployee2, testEmployee3};
        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeesArray);

        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("Jane Smith", result.get(0)); // Highest salary
        assertEquals("John Doe", result.get(1));
        assertEquals("Bob Johnson", result.get(2));
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should return only 10 when more than 10 employees exist")
    void getTopTenHighestEarningEmployeeNames_MoreThanTen() {
        // Given
        Employee[] employeesArray = new Employee[15];
        for (int i = 0; i < 15; i++) {
            employeesArray[i] = Employee.builder()
                    .id(UUID.randomUUID())
                    .name("Employee " + i)
                    .salary(100000 - (i * 1000))
                    .age(30)
                    .title("Developer")
                    .email("emp" + i + "@company.com")
                    .build();
        }

        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeesArray);

        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should filter out employees with null salary or name")
    void getTopTenHighestEarningEmployeeNames_FilterNulls() {
        // Given
        Employee employeeWithNullSalary = Employee.builder()
                .id(UUID.randomUUID())
                .name("No Salary")
                .salary(null)
                .age(25)
                .title("Intern")
                .email("intern@company.com")
                .build();

        Employee employeeWithNullName = Employee.builder()
                .id(UUID.randomUUID())
                .name(null)
                .salary(50000)
                .age(25)
                .title("Intern")
                .email("intern2@company.com")
                .build();

        Employee[] employeesArray = {testEmployee1, employeeWithNullSalary, employeeWithNullName};
        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeesArray);

        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0));
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should return empty list when no valid employees")
    void getTopTenHighestEarningEmployeeNames_NoValidEmployees() {
        // Given
        Employee[] employeesArray = {};
        ApiResponse<Employee[]> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeesArray);

        ResponseEntity<ApiResponse<Employee[]>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should throw exception when getAllEmployees fails")
    void getTopTenHighestEarningEmployeeNames_Exception() {
        // Given
        when(restTemplate.exchange(
                        eq(mockServerUrl), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        // When & Then
        RuntimeException exception =
                assertThrows(RuntimeException.class, () -> employeeService.getTopTenHighestEarningEmployeeNames());
        assertTrue(exception.getMessage().contains("Failed to fetch top 10 highest earning employee names"));
    }

    @Test
    @DisplayName("createEmployee should return created employee successfully")
    void createEmployee_Success() {
        // Given
        Employee createdEmployee = Employee.builder()
                .id(UUID.randomUUID())
                .name(testEmployeeInput.getName())
                .salary(testEmployeeInput.getSalary())
                .age(testEmployeeInput.getAge())
                .title(testEmployeeInput.getTitle())
                .email("alice.brown@company.com")
                .build();

        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(createdEmployee);

        ResponseEntity<ApiResponse<Employee>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.CREATED);

        ArgumentCaptor<HttpEntity<EmployeeInput>> requestCaptor = ArgumentCaptor.forClass(HttpEntity.class);

        when(restTemplate.exchange(
                        eq(mockServerUrl),
                        eq(HttpMethod.POST),
                        requestCaptor.capture(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When
        Employee result = employeeService.createEmployee(testEmployeeInput);

        // Then
        assertNotNull(result);
        assertEquals(createdEmployee, result);
        assertEquals(testEmployeeInput, requestCaptor.getValue().getBody());
        verify(restTemplate, times(1))
                .exchange(
                        eq(mockServerUrl),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("createEmployee should throw exception when response body is null")
    void createEmployee_NullResponseBody() {
        // Given
        ResponseEntity<ApiResponse<Employee>> responseEntity = new ResponseEntity<>(null, HttpStatus.CREATED);

        when(restTemplate.exchange(
                        eq(mockServerUrl),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When & Then
        RuntimeException exception =
                assertThrows(RuntimeException.class, () -> employeeService.createEmployee(testEmployeeInput));
        assertTrue(exception.getMessage().contains("Failed to create employee"));
    }

    @Test
    @DisplayName("createEmployee should throw exception when data is null")
    void createEmployee_NullData() {
        // Given
        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);

        ResponseEntity<ApiResponse<Employee>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.CREATED);

        when(restTemplate.exchange(
                        eq(mockServerUrl),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When & Then
        RuntimeException exception =
                assertThrows(RuntimeException.class, () -> employeeService.createEmployee(testEmployeeInput));
        assertTrue(exception.getMessage().contains("Failed to create employee"));
    }

    @Test
    @DisplayName("createEmployee should throw exception when RestTemplate throws exception")
    void createEmployee_RestTemplateException() {
        // Given
        when(restTemplate.exchange(
                        eq(mockServerUrl),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        // When & Then
        RuntimeException exception =
                assertThrows(RuntimeException.class, () -> employeeService.createEmployee(testEmployeeInput));
        assertTrue(exception.getMessage().contains("Failed to create employee"));
    }

    @Test
    @DisplayName("deleteEmployeeById should return employee name successfully")
    void deleteEmployeeById_Success() {
        // Given
        String id = testEmployee1.getId().toString();

        // Mock getEmployeeById call
        ApiResponse<Employee> getApiResponse = new ApiResponse<>();
        getApiResponse.setData(testEmployee1);

        ResponseEntity<ApiResponse<Employee>> getResponseEntity = new ResponseEntity<>(getApiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl + "/" + testEmployee1.getId()),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(getResponseEntity);

        // Mock delete call
        ApiResponse<Boolean> deleteApiResponse = new ApiResponse<>();
        deleteApiResponse.setData(true);

        ResponseEntity<ApiResponse<Boolean>> deleteResponseEntity =
                new ResponseEntity<>(deleteApiResponse, HttpStatus.OK);

        ArgumentCaptor<HttpEntity> deleteRequestCaptor = ArgumentCaptor.forClass(HttpEntity.class);

        when(restTemplate.exchange(
                        eq(mockServerUrl),
                        eq(HttpMethod.DELETE),
                        deleteRequestCaptor.capture(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(deleteResponseEntity);

        // When
        String result = employeeService.deleteEmployeeById(id);

        // Then
        assertNotNull(result);
        assertEquals("John Doe", result);
        verify(restTemplate, times(1))
                .exchange(
                        eq(mockServerUrl + "/" + testEmployee1.getId()),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class));
        verify(restTemplate, times(1))
                .exchange(
                        eq(mockServerUrl),
                        eq(HttpMethod.DELETE),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("deleteEmployeeById should throw exception when employee not found")
    void deleteEmployeeById_EmployeeNotFound() {
        // Given
        String id = UUID.randomUUID().toString();

        ResponseEntity<ApiResponse<Employee>> responseEntity = new ResponseEntity<>(null, HttpStatus.NOT_FOUND);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.deleteEmployeeById(id));
        assertTrue(exception.getMessage().contains("Employee not found with id: " + id)
                || exception.getMessage().contains("Failed to delete employee with id: " + id));
        verify(restTemplate, never())
                .exchange(
                        eq(mockServerUrl),
                        eq(HttpMethod.DELETE),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("deleteEmployeeById should throw exception when employee name is null")
    void deleteEmployeeById_NullEmployeeName() {
        // Given
        String id = UUID.randomUUID().toString();
        UUID uuid = UUID.fromString(id);

        Employee employeeWithNullName = Employee.builder()
                .id(uuid)
                .name(null)
                .salary(100000)
                .age(30)
                .title("Developer")
                .email("dev@company.com")
                .build();

        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeeWithNullName);

        ResponseEntity<ApiResponse<Employee>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl + "/" + uuid),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.deleteEmployeeById(id));
        assertTrue(exception.getMessage().contains("Employee name not found for id: " + id)
                || exception.getMessage().contains("Failed to delete employee with id: " + id));
    }

    @Test
    @DisplayName("deleteEmployeeById should throw exception when employee name is blank")
    void deleteEmployeeById_BlankEmployeeName() {
        // Given
        String id = UUID.randomUUID().toString();
        UUID uuid = UUID.fromString(id);

        Employee employeeWithBlankName = Employee.builder()
                .id(uuid)
                .name("   ")
                .salary(100000)
                .age(30)
                .title("Developer")
                .email("dev@company.com")
                .build();

        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeeWithBlankName);

        ResponseEntity<ApiResponse<Employee>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl + "/" + uuid),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.deleteEmployeeById(id));
        assertTrue(exception.getMessage().contains("Employee name not found for id: " + id)
                || exception.getMessage().contains("Failed to delete employee with id: " + id));
    }

    @Test
    @DisplayName("deleteEmployeeById should throw exception when delete response is false")
    void deleteEmployeeById_DeleteFails() {
        // Given
        String id = testEmployee1.getId().toString();

        // Mock getEmployeeById call
        ApiResponse<Employee> getApiResponse = new ApiResponse<>();
        getApiResponse.setData(testEmployee1);

        ResponseEntity<ApiResponse<Employee>> getResponseEntity = new ResponseEntity<>(getApiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl + "/" + testEmployee1.getId()),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(getResponseEntity);

        // Mock delete call with false
        ApiResponse<Boolean> deleteApiResponse = new ApiResponse<>();
        deleteApiResponse.setData(false);

        ResponseEntity<ApiResponse<Boolean>> deleteResponseEntity =
                new ResponseEntity<>(deleteApiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl),
                        eq(HttpMethod.DELETE),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(deleteResponseEntity);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.deleteEmployeeById(id));
        assertTrue(exception.getMessage().contains("Failed to delete employee with id: " + id));
    }

    @Test
    @DisplayName("deleteEmployeeById should throw exception when delete response body is null")
    void deleteEmployeeById_NullDeleteResponse() {
        // Given
        String id = testEmployee1.getId().toString();

        // Mock getEmployeeById call
        ApiResponse<Employee> getApiResponse = new ApiResponse<>();
        getApiResponse.setData(testEmployee1);

        ResponseEntity<ApiResponse<Employee>> getResponseEntity = new ResponseEntity<>(getApiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl + "/" + testEmployee1.getId()),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(getResponseEntity);

        // Mock delete call with null response
        ResponseEntity<ApiResponse<Boolean>> deleteResponseEntity = new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl),
                        eq(HttpMethod.DELETE),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(deleteResponseEntity);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.deleteEmployeeById(id));
        assertTrue(exception.getMessage().contains("Failed to delete employee with id: " + id));
    }

    @Test
    @DisplayName("deleteEmployeeById should throw exception when RestTemplate throws exception")
    void deleteEmployeeById_RestTemplateException() {
        // Given
        String id = testEmployee1.getId().toString();

        // Mock getEmployeeById call
        ApiResponse<Employee> getApiResponse = new ApiResponse<>();
        getApiResponse.setData(testEmployee1);

        ResponseEntity<ApiResponse<Employee>> getResponseEntity = new ResponseEntity<>(getApiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(mockServerUrl + "/" + testEmployee1.getId()),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(getResponseEntity);

        // Mock delete call throwing exception
        when(restTemplate.exchange(
                        eq(mockServerUrl),
                        eq(HttpMethod.DELETE),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection error"));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> employeeService.deleteEmployeeById(id));
        assertTrue(exception.getMessage().contains("Failed to delete employee with id: " + id));
    }
}
