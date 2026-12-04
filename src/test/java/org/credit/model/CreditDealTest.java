package org.credit.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для класса CreditDeal (кредитная сделка).
 * Покрывают валидацию, расчёт платёжей и отображение деталей.
 */
@DisplayName("CreditDeal - Кредитная сделка")
class CreditDealTest {

    private CreditDeal deal;

    @BeforeEach
    void setUp() {
        deal = new CreditDeal();
        deal.setContractNumber("CR-2023-001");
        deal.setDealType("Кредит");
        deal.setCreditType("Потребительский");
        deal.setAmount(150000.0);
        deal.setCurrency("RUB");
        deal.setTerm(24);
        deal.setSecurity("Залог авто");
    }

    @Test
    @DisplayName("Метод getDetails возвращает информацию о сделке")
    void testGetDetails() {
        String details = deal.getDetails();

        assertTrue(details.contains("CR-2023-001"));
        assertTrue(details.contains("Потребительский"));
        assertTrue(details.contains("150000,00") || details.contains("150000.00"));
        assertTrue(details.contains("24 мес."));
    }

    @Test
    @DisplayName("Сделка с валидными данными проходит проверку")
    void testValidateSuccess() {
        List<ValidationError> errors = deal.validateDetailed(1);
        assertTrue(errors.isEmpty(), "Валидная сделка не должна иметь ошибок");
    }

    @Test
    @DisplayName("Пустой номер договора вызывает ошибку")
    void testValidateEmptyContractNumber() {
        deal.setContractNumber("");
        List<ValidationError> errors = deal.validateDetailed(1);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getField().contains("Номер договора"));
    }

    @Test
    @DisplayName("Нулевая или отрицательная сумма вызывает ошибку")
    void testValidateInvalidAmount() {
        deal.setAmount(0.0);
        List<ValidationError> errors = deal.validateDetailed(1);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getField().contains("Сумма кредита"));
    }

    @Test
    @DisplayName("Нулевой или отрицательный срок вызывает ошибку")
    void testValidateInvalidTerm() {
        deal.setTerm(0);
        List<ValidationError> errors = deal.validateDetailed(1);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getField().contains("Срок кредита"));
    }

    @Test
    @DisplayName("Отрицательный срок возобновляемости вызывает ошибку")
    void testValidateNegativeRenewalTerm() {
        deal.setRenewalTerm(-1);
        List<ValidationError> errors = deal.validateDetailed(1);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getField().contains("Срок возобновляемости"));
    }

    @Test
    @DisplayName("Дата возврата не позже даты заключения вызывает ошибку")
    void testValidateRepaymentDateBeforeConclusion() {
        Date conclusionDate = new Date();
        Date repaymentDate = new Date(conclusionDate.getTime() - 1000000L);
        deal.setConclusionDate(conclusionDate);
        deal.setRepaymentDate(repaymentDate);
        List<ValidationError> errors = deal.validateDetailed(1);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getField().contains("Срок возврата"));
    }

    @Test
    @DisplayName("Отрицательное значение просрочки вызывает ошибку")
    void testValidateNegativeOverdueDays() {
        deal.setOverdueDays(-5);
        List<ValidationError> errors = deal.validateDetailed(1);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getField().contains("Длительность просрочки"));
    }

    @Test
    @DisplayName("Отрицательная сумма просрочки вызывает ошибку")
    void testValidateNegativeOverdueAmount() {
        deal.setOverdueAmount(-100.0);
        List<ValidationError> errors = deal.validateDetailed(1);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getField().contains("Сумма просрочки"));
    }

    @Test
    @DisplayName("Отрицательный ежемесячный платёж вызывает ошибку")
    void testValidateNegativeMonthlyPayment() {
        deal.setMonthlyPayment(-500.0);
        List<ValidationError> errors = deal.validateDetailed(1);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getField().contains("Ежемесячный платёж"));
    }

    @Test
    @DisplayName("Метод getEstimatedMonthlyPayment возвращает платеж по договору")
    void testGetEstimatedMonthlyPayment() {
        deal.setMonthlyPayment(5000.0);
        assertEquals(5000.0, deal.getEstimatedMonthlyPayment().doubleValue(), 0.01);
    }

    @Test
    @DisplayName("Метод getEstimatedMonthlyPayment рассчитывает платеж из суммы и срока")
    void testGetEstimatedMonthlyPaymentFromAmountAndTerm() {
        deal.setMonthlyPayment(null);
        assertEquals(6250.0, deal.getEstimatedMonthlyPayment().doubleValue(), 0.01);
    }

    @Test
    @DisplayName("Метод getEstimatedMonthlyPayment возвращает 0 при отсутствии данных")
    void testGetEstimatedMonthlyPaymentNoData() {
        deal.setAmount(null);
        deal.setTerm(null);
        deal.setMonthlyPayment(null);
        assertEquals(0.0, deal.getEstimatedMonthlyPayment().doubleValue(), 0.01);
    }

    @Test
    void testValidateWithNullAmount() {
        deal.setAmount(null);
        List<ValidationError> errors = deal.validateDetailed(1);
        assertEquals(1, errors.size());
    }

    @Test
    void testGetEstimatedMonthlyPaymentWithNulls() {
        deal.setAmount(null);
        deal.setTerm(null);
        deal.setMonthlyPayment(null);
        assertEquals(0.0, deal.getEstimatedMonthlyPayment().doubleValue(), 0.01);
    }

    @Test
    void testGetEstimatedMonthlyPaymentWithZeroAmount() {
        deal.setAmount(0.0);
        deal.setTerm(12);
        assertEquals(0.0, deal.getEstimatedMonthlyPayment().doubleValue(), 0.01);
    }
}