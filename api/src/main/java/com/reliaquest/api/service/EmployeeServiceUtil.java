package com.reliaquest.api.service;

import com.reliaquest.api.model.Employee;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Utility class for employee-related operations.
 */
public final class EmployeeServiceUtil {

    private EmployeeServiceUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Checks if an employee's name contains the search string (case-insensitive).
     *
     * @param employee the employee to check
     * @param searchString the search string to match
     * @return true if the employee's name contains the search string, false otherwise
     */
    public static boolean matchesName(Employee employee, String searchString) {
        return employee.getName() != null && employee.getName().toLowerCase().contains(searchString.toLowerCase());
    }

    /**
     * Finds the highest salary among a list of employees.
     * Filters out null salaries and returns 0 if no valid salaries are found.
     *
     * @param employees the list of employees to search
     * @return the highest salary, or 0 if no employees or all salaries are null
     */
    public static Integer getHighestSalary(List<Employee> employees) {
        return employees.stream()
                .map(Employee::getSalary)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0);
    }

    /**
     * Gets the names of the top 10 highest earning employees.
     * Filters out employees with null salary or null name, sorts by salary descending,
     * and returns up to 10 employee names.
     *
     * @param employees the list of employees to process
     * @return list of names of the top 10 highest earning employees (may be less than 10)
     */
    public static List<String> getTopTenHighestEarningEmployeeNames(List<Employee> employees) {
        return employees.stream()
                .filter(employee -> employee.getSalary() != null && employee.getName() != null)
                .sorted((e1, e2) -> e2.getSalary().compareTo(e1.getSalary()))
                .limit(10)
                .map(Employee::getName)
                .collect(Collectors.toList());
    }
}
