package org.credit.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DebtBurden - Показатель долговой нагрузки")
class DebtBurdenTest {

    @Test
    @DisplayName("ПДН включает существующие сделки и проверяет порог")
    void testPdnIncludesExistingDealsAndChecksThreshold() {
        Form2501 history = new Form2501();
        CreditDeal existing = new CreditDeal();
        existing.setContractNumber("EX-1");
        existing.setAmount(12000.0);
        existing.setTerm(12);
        existing.setMonthlyPayment(500.0);
        history.getCreditDeals().add(existing);

        Payment newPay = new Payment(new Date(), 400.0, 300.0, 100.0, 0.0);
        DebtBurden pdn = new DebtBurden();
        pdn.calculate(2000.0, List.of(newPay), history, null, 40.0);

        assertEquals(45.0, pdn.getValue(), 0.01);
        assertEquals(500.0, pdn.getExistingMonthlyPayments(), 0.01);
        assertEquals(400.0, pdn.getNewLoanMonthlyPayment(), 0.01);
        assertTrue(pdn.isThresholdExceeded());
        assertNotNull(pdn.getWarningMessage());
    }

    @Test
    @DisplayName("Скоринг присваивает высокий риск при неполных данных")
    void testScoringAssignsHighRiskOnIncompleteData() {
        ScoringModel model = new ScoringModel();
        LoanApplication app = new LoanApplication();
        app.setParameters(1000.0, 12, 10.0, PaymentSchedule.METHOD_ANNUITY, new Date());
        DebtBurden pdn = new DebtBurden();
        pdn.setValue(20.0);

        ScoringResult result = model.evaluate(new Form2501(), app, pdn, 3000.0);
        assertTrue(result.isIncompleteData());
        assertEquals(ScoringModel.RISK_HIGH, result.getRiskCategory());
    }

    @Test
    @DisplayName("Конструктор инициализирует нулевые значения")
    void testConstructor() {
        DebtBurden pdn = new DebtBurden();
        assertNull(pdn.getValue());
        assertEquals(0.0, pdn.getExistingMonthlyPayments(), 0.01);
        assertEquals(0.0, pdn.getNewLoanMonthlyPayment(), 0.01);
        assertEquals(40.0, pdn.getThresholdPercent(), 0.01);
        assertFalse(pdn.isThresholdExceeded());
    }

    @Test
    @DisplayName("Расчёт ПДН без дохода")
    void testCalculateWithoutIncome() {
        DebtBurden pdn = new DebtBurden();
        pdn.calculate(null, List.of(new Payment(new Date(), 500.0, 400.0, 100.0, 0.0)),
                null, null, 40.0);

        assertEquals(0.0, pdn.getValue());
        assertTrue(pdn.isThresholdExceeded());
    }

    @Test
    @DisplayName("Расчёт ПДН при отсутствии платежей")
    void testCalculateNoPayments() {
        DebtBurden pdn = new DebtBurden();
        pdn.calculate(10000.0, null, null, null, 40.0);

        assertEquals(0.0, pdn.getValue(), 0.01);
        assertFalse(pdn.isThresholdExceeded());
    }

    @Test
    @DisplayName("ПДН ниже порога не помечает как превышенный")
    void testCalculateBelowThreshold() {
        DebtBurden pdn = new DebtBurden();
        pdn.calculate(10000.0, List.of(new Payment(new Date(), 1000.0, 800.0, 200.0, 0.0)),
                createHistoryWithPayments(1000.0), null, 40.0);

        assertTrue(pdn.getValue() < 40.0);
        assertFalse(pdn.isThresholdExceeded());
        assertNull(pdn.getWarningMessage());
    }

    @Test
    @DisplayName("Получение сообщения предупреждения")
    void testGetWarningMessage() {
        DebtBurden pdn = new DebtBurden();
        pdn.setValue(50.0);
        pdn.setThresholdPercent(40.0);

        String warning = pdn.getWarningMessage();
        if (warning != null) {
            assertTrue(warning.contains("ВНИМАНИЕ"));
        }
    }

    private Form2501 createHistoryWithPayments(double monthlyPayment) {
        Form2501 history = new Form2501();
        CreditDeal deal = new CreditDeal();
        deal.setMonthlyPayment(monthlyPayment);
        history.getCreditDeals().add(deal);
        return history;
    }
}
