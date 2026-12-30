package com.openclassrooms.api.service;

import java.util.Optional;
import org.springframework.stereotype.Service;
import com.openclassrooms.api.model.Employee;
import com.openclassrooms.api.repository.EmployeeRepository;

import lombok.Data;

@Data 
@Service //annotation Spring pour indiquer que la classe est un bean, et que son rôle est de fournir des services

public class EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id); 
    }

    public Iterable<Employee> getEmployees() {
        return employeeRepository.findAll();
    }

    private static final org.springframework.security.crypto.password.PasswordEncoder ENCODER =
        new org.springframework.security.crypto.password.Pbkdf2PasswordEncoder("", 16, 600000,
            org.springframework.security.crypto.password.Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256);

    public Employee requireEmployee(Long id) {
        return getEmployeeById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
            org.springframework.http.HttpStatus.NOT_FOUND));
    }

    @org.springframework.transaction.annotation.Transactional
    public void deleteEmployee(Long id) {
        employeeRepository.delete(requireEmployee(id));
    }

    @org.springframework.transaction.annotation.Transactional
    public Employee saveEmployee(Long id, String firstName, String lastName, String email, String password) {
        Employee employee = id == null ? new Employee() : requireEmployee(id);
        if (password != null) {
            if (password.isBlank() || password.length() < 12 || password.length() > 128) {
                throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
            }
            employee.setPassword(ENCODER.encode(password));
        } else if (id == null) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
        }
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        return employeeRepository.save(employee);
    }
}
