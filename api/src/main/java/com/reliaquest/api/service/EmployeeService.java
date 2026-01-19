package com.reliaquest.api.service;

import com.reliaquest.api.model.ApiResponse;
import com.reliaquest.api.model.DeleteEmployeeRequest;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import com.reliaquest.api.validation.ResponseValidator;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final RestTemplate restTemplate;

    @Value("${mock.server.url:http://localhost:8112/api/v1/employee}")
    private String mockServerUrl;

    public List<Employee> getAllEmployees() {
        try {
            log.debug("Fetching all employees from mock server");
            ResponseEntity<ApiResponse<Employee[]>> response = restTemplate.exchange(
                    mockServerUrl, HttpMethod.GET, null, new ParameterizedTypeReference<ApiResponse<Employee[]>>() {});

            if (ResponseValidator.isValid(response)) {
                List<Employee> employees = Arrays.asList(response.getBody().getData());
                log.info("Successfully fetched {} employees", employees.size());
                return employees;
            }
            log.warn("Failed to fetch employees: response body is null or empty");
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("Error fetching all employees", e);
            throw new RuntimeException("Failed to fetch employees from mock server", e);
        }
    }

    public List<Employee> getEmployeesByNameSearch(String searchString) {
        try {
            log.debug("Searching employees by name: {}", searchString);
            List<Employee> allEmployees = getAllEmployees();
            List<Employee> filtered = allEmployees.stream()
                    .filter(employee -> EmployeeServiceUtil.matchesName(employee, searchString))
                    .collect(Collectors.toList());
            log.info("Found {} employees matching search string: {}", filtered.size(), searchString);
            return filtered;
        } catch (Exception e) {
            log.error("Error searching employees by name: {}", searchString, e);
            throw new RuntimeException("Failed to search employees by name", e);
        }
    }

    public Employee getEmployeeById(String id) {
        try {
            log.debug("Fetching employee by id: {}", id);
            UUID uuid = UUID.fromString(id);
            ResponseEntity<ApiResponse<Employee>> response = restTemplate.exchange(
                    mockServerUrl + "/" + uuid,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<Employee>>() {});

            if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
                log.warn("Employee not found with id: {}", id);
                throw new RuntimeException("Employee not found with id: " + id);
            }

            if (ResponseValidator.isValid(response)) {
                Employee employee = response.getBody().getData();
                log.info("Successfully fetched employee with id: {}", id);
                return employee;
            }
            log.warn("Failed to fetch employee: response body is null or empty");
            throw new RuntimeException("Employee not found with id: " + id);
        } catch (IllegalArgumentException e) {
            log.error("Invalid UUID format: {}", id, e);
            throw new RuntimeException("Invalid employee id format: " + id, e);
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Employee not found with id: {}", id);
            throw new RuntimeException("Employee not found with id: " + id, e);
        } catch (Exception e) {
            log.error("Error fetching employee by id: {}", id, e);
            throw new RuntimeException("Failed to fetch employee by id", e);
        }
    }

    public Integer getHighestSalaryOfEmployees() {
        try {
            log.debug("Calculating highest salary of employees");
            List<Employee> allEmployees = getAllEmployees();
            Integer highestSalary = EmployeeServiceUtil.getHighestSalary(allEmployees);
            log.info("Highest salary found: {}", highestSalary);
            return highestSalary;
        } catch (Exception e) {
            log.error("Error calculating highest salary", e);
            throw new RuntimeException("Failed to calculate highest salary", e);
        }
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        try {
            log.debug("Fetching top 10 highest earning employee names");
            List<Employee> allEmployees = getAllEmployees();
            List<String> topTenNames = EmployeeServiceUtil.getTopTenHighestEarningEmployeeNames(allEmployees);
            log.info("Found {} top earning employees", topTenNames.size());
            return topTenNames;
        } catch (Exception e) {
            log.error("Error fetching top 10 highest earning employee names", e);
            throw new RuntimeException("Failed to fetch top 10 highest earning employee names", e);
        }
    }

    public Employee createEmployee(EmployeeInput input) {
        try {
            log.debug("Creating employee with input: {}", input);
            HttpEntity<EmployeeInput> request = new HttpEntity<>(input);
            ResponseEntity<ApiResponse<Employee>> response = restTemplate.exchange(
                    mockServerUrl,
                    HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<ApiResponse<Employee>>() {});

            if (ResponseValidator.isValid(response)) {
                Employee employee = response.getBody().getData();
                log.info("Successfully created employee with id: {}", employee.getId());
                return employee;
            }
            log.warn("Failed to create employee: response body is null or empty");
            throw new RuntimeException("Failed to create employee");
        } catch (Exception e) {
            log.error("Error creating employee", e);
            throw new RuntimeException("Failed to create employee", e);
        }
    }

    public String deleteEmployeeById(String id) {
        try {
            log.debug("Deleting employee by id: {}", id);
            // First, get the employee to retrieve the name
            Employee employee = getEmployeeById(id);
            String employeeName = employee.getName();

            if (employeeName == null || employeeName.isBlank()) {
                log.warn("Employee name is null or blank for id: {}", id);
                throw new RuntimeException("Employee name not found for id: " + id);
            }

            // The mock server DELETE endpoint expects a name in the request body
            DeleteEmployeeRequest deleteRequest = new DeleteEmployeeRequest(employeeName);
            HttpEntity<DeleteEmployeeRequest> request = new HttpEntity<>(deleteRequest);
            ResponseEntity<ApiResponse<Boolean>> response = restTemplate.exchange(
                    mockServerUrl,
                    HttpMethod.DELETE,
                    request,
                    new ParameterizedTypeReference<ApiResponse<Boolean>>() {});

            if (ResponseValidator.isValid(response)
                    && Boolean.TRUE.equals(response.getBody().getData())) {
                log.info("Successfully deleted employee with id: {} and name: {}", id, employeeName);
                return employeeName;
            }
            log.warn("Failed to delete employee: response indicates failure");
            throw new RuntimeException("Failed to delete employee with id: " + id);
        } catch (Exception e) {
            log.error("Error deleting employee by id: {}", id, e);
            throw new RuntimeException("Failed to delete employee with id: " + id, e);
        }
    }
}
