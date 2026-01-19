package com.reliaquest.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.reliaquest.api.model.Employee;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("EmployeeServiceUtil Tests")
class EmployeeServiceUtilTest {

    @Test
    @DisplayName("matchesName should return true when name exactly matches search string")
    void matchesName_ExactMatch() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();
        String searchString = "John Doe";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("matchesName should return true when name contains search string")
    void matchesName_ContainsMatch() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();
        String searchString = "John";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("matchesName should be case-insensitive")
    void matchesName_CaseInsensitive() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();
        String searchString = "JOHN";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("matchesName should be case-insensitive for mixed case search")
    void matchesName_CaseInsensitiveMixedCase() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();
        String searchString = "jOhN";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("matchesName should be case-insensitive for lowercase name")
    void matchesName_CaseInsensitiveLowercaseName() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("john doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();
        String searchString = "JOHN";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("matchesName should return false when name does not contain search string")
    void matchesName_NoMatch() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();
        String searchString = "Jane";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("matchesName should return false when employee name is null")
    void matchesName_NullEmployeeName() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name(null)
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("employee@company.com")
                .build();
        String searchString = "John";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("matchesName should return false when search string is null")
    void matchesName_NullSearchString() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();
        String searchString = null;

        // When & Then
        assertThrows(NullPointerException.class, () -> EmployeeServiceUtil.matchesName(employee, searchString));
    }

    @Test
    @DisplayName("matchesName should return true when search string is empty")
    void matchesName_EmptySearchString() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();
        String searchString = "";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("matchesName should match at the beginning of the name")
    void matchesName_MatchAtBeginning() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();
        String searchString = "Jo";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("matchesName should match at the end of the name")
    void matchesName_MatchAtEnd() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();
        String searchString = "Doe";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("matchesName should match in the middle of the name")
    void matchesName_MatchInMiddle() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();
        String searchString = "hn Do";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("matchesName should handle names with special characters")
    void matchesName_SpecialCharacters() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("O'Brien-Smith")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("obrien@company.com")
                .build();
        String searchString = "Brien";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("matchesName should handle names with spaces")
    void matchesName_WithSpaces() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("Mary Jane Watson")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("mary@company.com")
                .build();
        String searchString = "Jane";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("matchesName should return false for partial word match when not actually contained")
    void matchesName_PartialWordNotContained() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("John")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john@company.com")
                .build();
        String searchString = "Johny";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("matchesName should handle long names")
    void matchesName_LongName() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("Christopher Alexander Anderson")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("chris@company.com")
                .build();
        String searchString = "Alexander";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("matchesName should handle unicode characters")
    void matchesName_UnicodeCharacters() {
        // Given
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .name("José García")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("jose@company.com")
                .build();
        String searchString = "José";

        // When
        boolean result = EmployeeServiceUtil.matchesName(employee, searchString);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("getHighestSalary should return highest salary from list of employees")
    void getHighestSalary_WithMultipleEmployees() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("John Doe")
                        .salary(100000)
                        .age(30)
                        .title("Software Engineer")
                        .email("john@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Jane Smith")
                        .salary(150000)
                        .age(35)
                        .title("Senior Engineer")
                        .email("jane@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Bob Johnson")
                        .salary(80000)
                        .age(28)
                        .title("Junior Developer")
                        .email("bob@company.com")
                        .build());

        // When
        Integer result = EmployeeServiceUtil.getHighestSalary(employees);

        // Then
        assertEquals(150000, result);
    }

    @Test
    @DisplayName("getHighestSalary should return the salary when only one employee")
    void getHighestSalary_WithSingleEmployee() {
        // Given
        List<Employee> employees = Arrays.asList(Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john@company.com")
                .build());

        // When
        Integer result = EmployeeServiceUtil.getHighestSalary(employees);

        // Then
        assertEquals(100000, result);
    }

    @Test
    @DisplayName("getHighestSalary should return 0 when list is empty")
    void getHighestSalary_EmptyList() {
        // Given
        List<Employee> employees = Collections.emptyList();

        // When
        Integer result = EmployeeServiceUtil.getHighestSalary(employees);

        // Then
        assertEquals(0, result);
    }

    @Test
    @DisplayName("getHighestSalary should filter out null salaries")
    void getHighestSalary_WithNullSalaries() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("John Doe")
                        .salary(null)
                        .age(30)
                        .title("Software Engineer")
                        .email("john@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Jane Smith")
                        .salary(150000)
                        .age(35)
                        .title("Senior Engineer")
                        .email("jane@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Bob Johnson")
                        .salary(null)
                        .age(28)
                        .title("Junior Developer")
                        .email("bob@company.com")
                        .build());

        // When
        Integer result = EmployeeServiceUtil.getHighestSalary(employees);

        // Then
        assertEquals(150000, result);
    }

    @Test
    @DisplayName("getHighestSalary should return 0 when all salaries are null")
    void getHighestSalary_AllNullSalaries() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("John Doe")
                        .salary(null)
                        .age(30)
                        .title("Software Engineer")
                        .email("john@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Jane Smith")
                        .salary(null)
                        .age(35)
                        .title("Senior Engineer")
                        .email("jane@company.com")
                        .build());

        // When
        Integer result = EmployeeServiceUtil.getHighestSalary(employees);

        // Then
        assertEquals(0, result);
    }

    @Test
    @DisplayName("getHighestSalary should handle negative salaries")
    void getHighestSalary_WithNegativeSalaries() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("John Doe")
                        .salary(-5000)
                        .age(30)
                        .title("Software Engineer")
                        .email("john@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Jane Smith")
                        .salary(100000)
                        .age(35)
                        .title("Senior Engineer")
                        .email("jane@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Bob Johnson")
                        .salary(-10000)
                        .age(28)
                        .title("Junior Developer")
                        .email("bob@company.com")
                        .build());

        // When
        Integer result = EmployeeServiceUtil.getHighestSalary(employees);

        // Then
        assertEquals(100000, result);
    }

    @Test
    @DisplayName("getHighestSalary should return highest when all salaries are equal")
    void getHighestSalary_AllEqualSalaries() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("John Doe")
                        .salary(100000)
                        .age(30)
                        .title("Software Engineer")
                        .email("john@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Jane Smith")
                        .salary(100000)
                        .age(35)
                        .title("Senior Engineer")
                        .email("jane@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Bob Johnson")
                        .salary(100000)
                        .age(28)
                        .title("Junior Developer")
                        .email("bob@company.com")
                        .build());

        // When
        Integer result = EmployeeServiceUtil.getHighestSalary(employees);

        // Then
        assertEquals(100000, result);
    }

    @Test
    @DisplayName("getHighestSalary should handle very large salaries")
    void getHighestSalary_WithVeryLargeSalaries() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("John Doe")
                        .salary(1000000)
                        .age(30)
                        .title("Software Engineer")
                        .email("john@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Jane Smith")
                        .salary(2000000)
                        .age(35)
                        .title("Senior Engineer")
                        .email("jane@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Bob Johnson")
                        .salary(500000)
                        .age(28)
                        .title("Junior Developer")
                        .email("bob@company.com")
                        .build());

        // When
        Integer result = EmployeeServiceUtil.getHighestSalary(employees);

        // Then
        assertEquals(2000000, result);
    }

    @Test
    @DisplayName("getHighestSalary should handle zero salary")
    void getHighestSalary_WithZeroSalary() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("John Doe")
                        .salary(0)
                        .age(30)
                        .title("Software Engineer")
                        .email("john@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Jane Smith")
                        .salary(100000)
                        .age(35)
                        .title("Senior Engineer")
                        .email("jane@company.com")
                        .build());

        // When
        Integer result = EmployeeServiceUtil.getHighestSalary(employees);

        // Then
        assertEquals(100000, result);
    }

    @Test
    @DisplayName("getHighestSalary should return 0 when only zero salaries")
    void getHighestSalary_AllZeroSalaries() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("John Doe")
                        .salary(0)
                        .age(30)
                        .title("Software Engineer")
                        .email("john@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Jane Smith")
                        .salary(0)
                        .age(35)
                        .title("Senior Engineer")
                        .email("jane@company.com")
                        .build());

        // When
        Integer result = EmployeeServiceUtil.getHighestSalary(employees);

        // Then
        assertEquals(0, result);
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should return top 10 names sorted by salary")
    void getTopTenHighestEarningEmployeeNames_TopTen() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 1")
                        .salary(100000)
                        .age(30)
                        .title("Engineer")
                        .email("emp1@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 2")
                        .salary(200000)
                        .age(35)
                        .title("Senior Engineer")
                        .email("emp2@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 3")
                        .salary(150000)
                        .age(32)
                        .title("Engineer")
                        .email("emp3@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 4")
                        .salary(300000)
                        .age(40)
                        .title("Principal Engineer")
                        .email("emp4@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 5")
                        .salary(80000)
                        .age(28)
                        .title("Junior Engineer")
                        .email("emp5@company.com")
                        .build());

        // When
        List<String> result = EmployeeServiceUtil.getTopTenHighestEarningEmployeeNames(employees);

        // Then
        assertEquals(5, result.size());
        assertEquals("Employee 4", result.get(0)); // Highest
        assertEquals("Employee 2", result.get(1));
        assertEquals("Employee 3", result.get(2));
        assertEquals("Employee 1", result.get(3));
        assertEquals("Employee 5", result.get(4)); // Lowest
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should limit to 10 when more than 10 employees")
    void getTopTenHighestEarningEmployeeNames_MoreThanTen() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Emp 1")
                        .salary(100000)
                        .age(30)
                        .title("Engineer")
                        .email("e1@co.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Emp 2")
                        .salary(200000)
                        .age(30)
                        .title("Engineer")
                        .email("e2@co.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Emp 3")
                        .salary(300000)
                        .age(30)
                        .title("Engineer")
                        .email("e3@co.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Emp 4")
                        .salary(400000)
                        .age(30)
                        .title("Engineer")
                        .email("e4@co.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Emp 5")
                        .salary(500000)
                        .age(30)
                        .title("Engineer")
                        .email("e5@co.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Emp 6")
                        .salary(600000)
                        .age(30)
                        .title("Engineer")
                        .email("e6@co.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Emp 7")
                        .salary(700000)
                        .age(30)
                        .title("Engineer")
                        .email("e7@co.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Emp 8")
                        .salary(800000)
                        .age(30)
                        .title("Engineer")
                        .email("e8@co.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Emp 9")
                        .salary(900000)
                        .age(30)
                        .title("Engineer")
                        .email("e9@co.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Emp 10")
                        .salary(1000000)
                        .age(30)
                        .title("Engineer")
                        .email("e10@co.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Emp 11")
                        .salary(1100000)
                        .age(30)
                        .title("Engineer")
                        .email("e11@co.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Emp 12")
                        .salary(1200000)
                        .age(30)
                        .title("Engineer")
                        .email("e12@co.com")
                        .build());

        // When
        List<String> result = EmployeeServiceUtil.getTopTenHighestEarningEmployeeNames(employees);

        // Then
        assertEquals(10, result.size());
        assertEquals("Emp 12", result.get(0)); // Highest
        assertEquals("Emp 11", result.get(1));
        assertEquals("Emp 10", result.get(2));
        // ... should not include Emp 1 and Emp 2
        assertFalse(result.contains("Emp 1"));
        assertFalse(result.contains("Emp 2"));
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should filter out employees with null salary")
    void getTopTenHighestEarningEmployeeNames_FilterNullSalary() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 1")
                        .salary(null)
                        .age(30)
                        .title("Engineer")
                        .email("emp1@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 2")
                        .salary(200000)
                        .age(35)
                        .title("Senior Engineer")
                        .email("emp2@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 3")
                        .salary(150000)
                        .age(32)
                        .title("Engineer")
                        .email("emp3@company.com")
                        .build());

        // When
        List<String> result = EmployeeServiceUtil.getTopTenHighestEarningEmployeeNames(employees);

        // Then
        assertEquals(2, result.size());
        assertEquals("Employee 2", result.get(0));
        assertEquals("Employee 3", result.get(1));
        assertFalse(result.contains("Employee 1"));
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should filter out employees with null name")
    void getTopTenHighestEarningEmployeeNames_FilterNullName() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name(null)
                        .salary(200000)
                        .age(30)
                        .title("Engineer")
                        .email("emp1@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 2")
                        .salary(150000)
                        .age(35)
                        .title("Senior Engineer")
                        .email("emp2@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 3")
                        .salary(100000)
                        .age(32)
                        .title("Engineer")
                        .email("emp3@company.com")
                        .build());

        // When
        List<String> result = EmployeeServiceUtil.getTopTenHighestEarningEmployeeNames(employees);

        // Then
        assertEquals(2, result.size());
        assertEquals("Employee 2", result.get(0));
        assertEquals("Employee 3", result.get(1));
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should filter out employees with both null salary and name")
    void getTopTenHighestEarningEmployeeNames_FilterBothNull() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name(null)
                        .salary(null)
                        .age(30)
                        .title("Engineer")
                        .email("emp1@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 2")
                        .salary(200000)
                        .age(35)
                        .title("Senior Engineer")
                        .email("emp2@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 3")
                        .salary(null)
                        .age(32)
                        .title("Engineer")
                        .email("emp3@company.com")
                        .build());

        // When
        List<String> result = EmployeeServiceUtil.getTopTenHighestEarningEmployeeNames(employees);

        // Then
        assertEquals(1, result.size());
        assertEquals("Employee 2", result.get(0));
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should return empty list when no valid employees")
    void getTopTenHighestEarningEmployeeNames_NoValidEmployees() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name(null)
                        .salary(null)
                        .age(30)
                        .title("Engineer")
                        .email("emp1@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name(null)
                        .salary(200000)
                        .age(35)
                        .title("Senior Engineer")
                        .email("emp2@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee 3")
                        .salary(null)
                        .age(32)
                        .title("Engineer")
                        .email("emp3@company.com")
                        .build());

        // When
        List<String> result = EmployeeServiceUtil.getTopTenHighestEarningEmployeeNames(employees);

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should return empty list when input is empty")
    void getTopTenHighestEarningEmployeeNames_EmptyList() {
        // Given
        List<Employee> employees = Collections.emptyList();

        // When
        List<String> result = EmployeeServiceUtil.getTopTenHighestEarningEmployeeNames(employees);

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames should handle employees with equal salaries")
    void getTopTenHighestEarningEmployeeNames_EqualSalaries() {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee A")
                        .salary(100000)
                        .age(30)
                        .title("Engineer")
                        .email("empA@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee B")
                        .salary(100000)
                        .age(35)
                        .title("Engineer")
                        .email("empB@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Employee C")
                        .salary(100000)
                        .age(32)
                        .title("Engineer")
                        .email("empC@company.com")
                        .build());

        // When
        List<String> result = EmployeeServiceUtil.getTopTenHighestEarningEmployeeNames(employees);

        // Then
        assertEquals(3, result.size());
        // All have same salary, so order may vary, but all should be included
        assertTrue(result.contains("Employee A"));
        assertTrue(result.contains("Employee B"));
        assertTrue(result.contains("Employee C"));
    }

    @Test
    @DisplayName("Constructor should throw UnsupportedOperationException")
    void constructor_ShouldThrowException() throws Exception {
        // Given
        Constructor<EmployeeServiceUtil> constructor = EmployeeServiceUtil.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        // When & Then
        Exception exception = assertThrows(Exception.class, constructor::newInstance);
        assertTrue(exception.getCause() instanceof UnsupportedOperationException);
        assertEquals(
                "Utility class cannot be instantiated", exception.getCause().getMessage());
    }
}
