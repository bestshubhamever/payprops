package com.payroll.payroll.repository;

import com.payroll.payroll.entity.PayrollRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollRepository extends JpaRepository<PayrollRecord, Long> {
    List<PayrollRecord> findByEmployeeId(Long employeeId);
    List<PayrollRecord> findByStatus(PayrollRecord.PayrollStatus status);
    
    @Query("SELECT p FROM PayrollRecord p WHERE p.payPeriodStart >= :startDate AND p.payPeriodEnd <= :endDate")
    List<PayrollRecord> findByPayPeriodBetween(@Param("startDate") LocalDate startDate, 
                                              @Param("endDate") LocalDate endDate);
    
    @Query("SELECT p FROM PayrollRecord p WHERE p.employeeId = :employeeId AND p.payPeriodStart >= :startDate AND p.payPeriodEnd <= :endDate")
    List<PayrollRecord> findByEmployeeIdAndPayPeriodBetween(@Param("employeeId") Long employeeId,
                                                           @Param("startDate") LocalDate startDate,
                                                           @Param("endDate") LocalDate endDate);
    
    Optional<PayrollRecord> findByEmployeeIdAndPayPeriodStartAndPayPeriodEnd(Long employeeId, 
                                                                           LocalDate payPeriodStart, 
                                                                           LocalDate payPeriodEnd);
}