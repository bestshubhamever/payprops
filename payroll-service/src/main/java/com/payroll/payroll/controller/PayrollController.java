package com.payroll.payroll.controller;

import com.payroll.payroll.dto.PayrollRequest;
import com.payroll.payroll.entity.PayrollRecord;
import com.payroll.payroll.service.PayrollService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/payroll")
@CrossOrigin(origins = "*")
public class PayrollController {

    @Autowired
    private PayrollService payrollService;

    @GetMapping
    public ResponseEntity<Page<PayrollRecord>> getAllPayrollRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                   Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<PayrollRecord> records = payrollService.getAllPayrollRecords(pageable);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PayrollRecord> getPayrollRecordById(@PathVariable Long id) {
        return payrollService.getPayrollRecordById(id)
                .map(record -> ResponseEntity.ok(record))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<PayrollRecord>> getPayrollRecordsByEmployeeId(@PathVariable Long employeeId) {
        List<PayrollRecord> records = payrollService.getPayrollRecordsByEmployeeId(employeeId);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<PayrollRecord>> getPayrollRecordsByStatus(@PathVariable PayrollRecord.PayrollStatus status) {
        List<PayrollRecord> records = payrollService.getPayrollRecordsByStatus(status);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/period")
    public ResponseEntity<List<PayrollRecord>> getPayrollRecordsByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<PayrollRecord> records = payrollService.getPayrollRecordsByPeriod(startDate, endDate);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/cost")
    public ResponseEntity<BigDecimal> getTotalPayrollCost(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        BigDecimal totalCost = payrollService.calculateTotalPayrollCost(startDate, endDate);
        return ResponseEntity.ok(totalCost);
    }

    @PostMapping
    public ResponseEntity<?> createPayrollRecord(@Valid @RequestBody PayrollRequest request) {
        try {
            PayrollRecord record = payrollService.createPayrollRecord(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(record);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePayrollRecord(@PathVariable Long id, 
                                                @Valid @RequestBody PayrollRequest request) {
        try {
            PayrollRecord record = payrollService.updatePayrollRecord(id, request);
            return ResponseEntity.ok(record);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updatePayrollStatus(@PathVariable Long id, 
                                                @RequestParam PayrollRecord.PayrollStatus status) {
        try {
            PayrollRecord record = payrollService.updatePayrollStatus(id, status);
            return ResponseEntity.ok(record);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePayrollRecord(@PathVariable Long id) {
        try {
            payrollService.deletePayrollRecord(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}