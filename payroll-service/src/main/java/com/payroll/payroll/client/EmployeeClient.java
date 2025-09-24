package com.payroll.payroll.client;

import com.payroll.payroll.dto.EmployeeDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "employee-service")
public interface EmployeeClient {
    
    @GetMapping("/api/employees/{id}")
    EmployeeDto getEmployeeById(@PathVariable Long id);
}