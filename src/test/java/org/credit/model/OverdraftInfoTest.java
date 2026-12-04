package org.credit.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OverdraftInfo - Овердрафт")
class OverdraftInfoTest {

    @Test
    void testConstructor() {
        Date d = new Date();
        OverdraftInfo info = new OverdraftInfo(d, 1000.0, d);
        assertEquals(1000.0, info.getLimitAmount());
    }

    @Test
    void testSetters() {
        OverdraftInfo info = new OverdraftInfo();
        Date d = new Date();
        info.setContractDate(d);
        info.setLimitAmount(2000.0);
        info.setLimitSetDate(d);
        assertEquals(2000.0, info.getLimitAmount());
    }

    @Test
    void testValidateSuccess() {
        OverdraftInfo info = new OverdraftInfo();
        info.setContractDate(new Date());
        info.setLimitAmount(1000.0);
        info.setLimitSetDate(new Date());
        assertTrue(info.validateDetailed(1).isEmpty());
    }

    @Test
    void testValidateInvalidLimitAmount() {
        OverdraftInfo info = new OverdraftInfo();
        info.setContractDate(new Date());
        info.setLimitAmount(0.0);
        info.setLimitSetDate(new Date());
        assertEquals(1, info.validateDetailed(1).size());
    }

    @Test
    void testValidateNullContractDate() {
        OverdraftInfo info = new OverdraftInfo();
        info.setLimitAmount(1000.0);
        info.setLimitSetDate(new Date());
        assertEquals(1, info.validateDetailed(1).size());
    }

    @Test
    void testValidateWithZeroLimitAmount() {
        OverdraftInfo info = new OverdraftInfo();
        info.setContractDate(new Date());
        info.setLimitAmount(0.0);
        info.setLimitSetDate(new Date());
        List<ValidationError> errors = info.validateDetailed(1);
        assertEquals(1, errors.size());
    }

    @Test
    void testValidateWithNullContractDate() {
        OverdraftInfo info = new OverdraftInfo();
        info.setLimitAmount(1000.0);
        info.setLimitSetDate(new Date());
        List<ValidationError> errors = info.validateDetailed(1);
        assertEquals(1, errors.size());
    }

    @Test
    void testValidateWithNullLimitSetDate() {
        OverdraftInfo info = new OverdraftInfo();
        info.setContractDate(new Date());
        info.setLimitAmount(1000.0);
        List<ValidationError> errors = info.validateDetailed(1);
        assertEquals(1, errors.size());
    }
}
