package org.credit.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PaymentSchedule - График платежей")
class PaymentScheduleTest {

    @Test
    void testConstructor() {
        PaymentSchedule schedule = new PaymentSchedule();
        assertNull(schedule.getLoanAmount());
        assertTrue(schedule.getPayments().isEmpty());
    }

    @Test
    void testSetters() {
        PaymentSchedule schedule = new PaymentSchedule();
        schedule.setLoanAmount(100000.0);
        schedule.setTermMonths(12);
        schedule.setInterestRate(15.0);
        schedule.setMethod("Аннуитет");

        assertEquals(100000.0, schedule.getLoanAmount());
        assertEquals(12, schedule.getTermMonths());
        assertEquals(15.0, schedule.getInterestRate());
    }

    @Test
    void testGenerateAnnuity() {
        PaymentSchedule schedule = new PaymentSchedule();
        schedule.setLoanAmount(100000.0);
        schedule.setTermMonths(12);
        schedule.setInterestRate(12.0);
        schedule.generate("Аннуитетные платежи");

        List<Payment> payments = schedule.getPayments();
        assertEquals(12, payments.size());
        assertNotNull(schedule.getMonthlyPayment());
    }

    @Test
    void testGenerateDifferentiated() {
        PaymentSchedule schedule = new PaymentSchedule();
        schedule.setLoanAmount(100000.0);
        schedule.setTermMonths(12);
        schedule.setInterestRate(12.0);
        schedule.generate("Дифференцированные платежи");

        List<Payment> payments = schedule.getPayments();
        assertEquals(12, payments.size());

        double first = payments.get(0).getTotalAmount();
        double last = payments.get(payments.size() - 1).getTotalAmount();
        assertTrue(first > last);
    }

    @Test
    void testCalculateInterest30360() {
        java.math.BigDecimal interest = PaymentSchedule.calculateInterest30360(
                java.math.BigDecimal.valueOf(100000), java.math.BigDecimal.valueOf(12), 30);
        assertEquals(1000.0, interest.doubleValue(), 0.01);
    }
}
