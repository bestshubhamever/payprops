package com.payroll.payroll.service;

import com.payroll.payroll.client.EmployeeClient;
import com.payroll.payroll.dto.EmployeeDto;
import com.payroll.payroll.dto.PayrollRequest;
import com.payroll.payroll.entity.PayrollRecord;
import com.payroll.payroll.repository.PayrollRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PayrollService {

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private EmployeeClient employeeClient;

    public Page<PayrollRecord> getAllPayrollRecords(Pageable pageable) {
        return payrollRepository.findAll(pageable);
    }

    public Optional<PayrollRecord> getPayrollRecordById(Long id) {
        return payrollRepository.findById(id);
    }

    public List<PayrollRecord> getPayrollRecordsByEmployeeId(Long employeeId) {
        return payrollRepository.findByEmployeeId(employeeId);
    }

    public List<PayrollRecord> getPayrollRecordsByStatus(PayrollRecord.PayrollStatus status) {
        return payrollRepository.findByStatus(status);
    }

    public List<PayrollRecord> getPayrollRecordsByPeriod(LocalDate startDate, LocalDate endDate) {
        return payrollRepository.findByPayPeriodBetween(startDate, endDate);
    }

    public PayrollRecord createPayrollRecord(PayrollRequest request) {
        // Check if payroll record already exists for this employee and period
        Optional<PayrollRecord> existing = payrollRepository.findByEmployeeIdAndPayPeriodStartAndPayPeriodEnd(
                request.getEmployeeId(), request.getPayPeriodStart(), request.getPayPeriodEnd());
        
        if (existing.isPresent()) {
            throw new RuntimeException("Payroll record already exists for this employee and period");
        }

        // Get employee details
        EmployeeDto employee = employeeClient.getEmployeeById(request.getEmployeeId());
        if (employee == null) {
            throw new RuntimeException("Employee not found");
        }

        PayrollRecord payrollRecord = new PayrollRecord();
        payrollRecord.setEmployeeId(request.getEmployeeId());
        payrollRecord.setPayPeriodStart(request.getPayPeriodStart());
        payrollRecord.setPayPeriodEnd(request.getPayPeriodEnd());
        payrollRecord.setGrossSalary(employee.getSalary());
        
        // Set additional fields
        payrollRecord.setOvertimeHours(request.getOvertimeHours());
        payrollRecord.setOvertimeRate(request.getOvertimeRate());
        payrollRecord.setOvertimePay(request.getOvertimeHours().multiply(request.getOvertimeRate()));
        payrollRecord.setBonus(request.getBonus());
        payrollRecord.setAllowances(request.getAllowances());
        payrollRecord.setTaxDeduction(request.getTaxDeduction());
        payrollRecord.setInsuranceDeduction(request.getInsuranceDeduction());
        payrollRecord.setOtherDeductions(request.getOtherDeductions());
        
        payrollRecord.setCreatedAt(LocalDateTime.now());
        payrollRecord.setUpdatedAt(LocalDateTime.now());
        payrollRecord.calculateNetSalary();

        return payrollRepository.save(payrollRecord);
    }

    public PayrollRecord updatePayrollRecord(Long id, PayrollRequest request) {
        PayrollRecord payrollRecord = payrollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payroll record not found"));

        if (payrollRecord.getStatus() == PayrollRecord.PayrollStatus.PROCESSED ||
            payrollRecord.getStatus() == PayrollRecord.PayrollStatus.PAID) {
            throw new RuntimeException("Cannot update processed or paid payroll record");
        }

        // Update fields
        payrollRecord.setOvertimeHours(request.getOvertimeHours());
        payrollRecord.setOvertimeRate(request.getOvertimeRate());
        payrollRecord.setOvertimePay(request.getOvertimeHours().multiply(request.getOvertimeRate()));
        payrollRecord.setBonus(request.getBonus());
        payrollRecord.setAllowances(request.getAllowances());
        payrollRecord.setTaxDeduction(request.getTaxDeduction());
        payrollRecord.setInsuranceDeduction(request.getInsuranceDeduction());
        payrollRecord.setOtherDeductions(request.getOtherDeductions());
        
        payrollRecord.setUpdatedAt(LocalDateTime.now());
        payrollRecord.calculateNetSalary();

        return payrollRepository.save(payrollRecord);
    }

    public PayrollRecord updatePayrollStatus(Long id, PayrollRecord.PayrollStatus status) {
        PayrollRecord payrollRecord = payrollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payroll record not found"));

        payrollRecord.setStatus(status);
        payrollRecord.setUpdatedAt(LocalDateTime.now());
        
        if (status == PayrollRecord.PayrollStatus.PROCESSED) {
            payrollRecord.setProcessedDate(LocalDateTime.now());
        }

        return payrollRepository.save(payrollRecord);
    }

    public void deletePayrollRecord(Long id) {
        PayrollRecord payrollRecord = payrollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payroll record not found"));

        if (payrollRecord.getStatus() == PayrollRecord.PayrollStatus.PROCESSED ||
            payrollRecord.getStatus() == PayrollRecord.PayrollStatus.PAID) {
            throw new RuntimeException("Cannot delete processed or paid payroll record");
        }

        payrollRepository.deleteById(id);
    }

    public BigDecimal calculateTotalPayrollCost(LocalDate startDate, LocalDate endDate) {
        List<PayrollRecord> records = payrollRepository.findByPayPeriodBetween(startDate, endDate);
        return records.stream()
                .map(PayrollRecord::getNetSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}