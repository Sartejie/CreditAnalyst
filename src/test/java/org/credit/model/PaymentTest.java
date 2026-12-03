package org.credit.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Payment - Платёж")
class PaymentTest {

    @Test
    void testConstructorWithDouble() {
        Date date = new Date();
        Payment p = new Payment(date, 1000.0, 800.0, 200.0, 500.0);
        assertEquals(date, p.getDate());
        assertEquals(1000.0, p.getTotalAmount());
        assertEquals(800.0, p.getPrincipalAmount());
    }

    @Test
    void testConstructorWithBigDecimal() {
        Payment p = new Payment(new Date(), BigDecimal.valueOf(1000.0), BigDecimal.valueOf(800.0), BigDecimal.valueOf(200.0), BigDecimal.valueOf(500.0));
        assertEquals(1000.0, p.getTotalAmount());
    }

    @Test
    void testNullValuesScaleToZero() {
        Payment p = new Payment(new Date(), 0.0, 0.0, 0.0, 0.0);
        assertEquals(0.0, p.getTotalAmount());
        assertEquals(0.0, p.getPrincipalAmount());
    }

    @Test
    void testSetters() {
        Payment p = new Payment(new Date(), 1000.0, 800.0, 200.0, 500.0);
        p.setTotalAmount(1500.0);
        p.setPrincipalAmount(1200.0);
        assertEquals(1500.0, p.getTotalAmount());
        assertEquals(1200.0, p.getPrincipalAmount());
    }

    @Test
    void testIdAccessors() {
        Payment p = new Payment(new Date(), 1000.0, 800.0, 200.0, 500.0);
        p.setId(123L);
        p.setActiveLoanId(456L);
        assertEquals(123L, p.getId());
        assertEquals(456L, p.getActiveLoanId());
    }

    @Test
    void testPeriodNumber() {
        Payment p = new Payment(new Date(), 1000.0, 800.0, 200.0, 500.0);
        p.setPeriodNumber(5);
        assertEquals(5, p.getPeriodNumber());
    }

    @Test
    void testType() {
        Payment p = new Payment(new Date(), 1000.0, 800.0, 200.0, 500.0);
        p.setType("СТАНДАРТНЫЙ");
        assertEquals("СТАНДАРТНЫЙ", p.getType());
    }

    @Test
    void testBigDecimalAccessors() {
        Payment p = new Payment(new Date(), 1000.0, 800.0, 200.0, 500.0);
        assertEquals(BigDecimal.valueOf(1000.0).setScale(2), p.getTotalAmountBD());
    }
}
