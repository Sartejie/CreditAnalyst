package org.credit.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для класса LoanApplication (заявка на кредит).
 * Покрывают валидацию, расчёт графиков платежей, ПДН и скоринг.
 */
@DisplayName("LoanApplication - Заявка на кредит")
class LoanApplicationTest {
    private LoanApplication application;

    @BeforeEach
    void setUp() {
        application = new LoanApplication();
        // Используем точное название метода, как в PaymentSchedule и UI
        application.setParameters(
                1000000.0,
                24,
                15.0,
                "Аннуитетные платежи",
                new Date()
        );
    }

    // ================== ТЕСТЫ ВАЛИДАЦИИ ==================

    @Test
    @DisplayName("Валидная заявка проходит проверку")
    void testValidateSuccess() {
        assertTrue(application.validate(), "Валидная заявка должна проходить проверку");
    }

    @Test
    @DisplayName("Отсутствие суммы вызывает ошибку")
    void testValidateNullAmount() {
        application.setParameters(null, 24, 15.0, "Аннуитетные платежи", new Date());
        assertFalse(application.validate(), "Заявка без суммы не должна проходить");
    }

    @Test
    @DisplayName("Отрицательная сумма вызывает ошибку")
    void testValidateNegativeAmount() {
        application.setParameters(-1000.0, 24, 15.0, "Аннуитетные платежи", new Date());
        assertFalse(application.validate(), "Отрицательная сумма недопустима");
    }

    @Test
    @DisplayName("Отрицательный срок вызывает ошибку")
    void testValidateNegativeTerm() {
        application.setParameters(1000000.0, -5, 15.0, "Аннуитетные платежи", new Date());
        assertFalse(application.validate(), "Отрицательный срок недопустим");
    }

    @Test
    @DisplayName("Отсутствие ставки вызывает ошибку")
    void testValidateNullRate() {
        application.setParameters(1000000.0, 24, null, "Аннуитетные платежи", new Date());
        assertFalse(application.validate(), "Отсутствие ставки недопустимо");
    }

    @Test
    @DisplayName("Отрицательная ставка вызывает ошибку")
    void testValidateNegativeRate() {
        application.setParameters(1000000.0, 24, -5.0, "Аннуитетные платежи", new Date());
        assertFalse(application.validate(), "Отрицательная ставка недопустима");
    }

    @Test
    @DisplayName("Пустой метод погашения вызывает ошибку")
    void testValidateEmptyMethod() {
        application.setParameters(1000000.0, 24, 15.0, "  ", new Date());
        assertFalse(application.validate(), "Пустой метод погашения недопустим");
    }

    @Test
    @DisplayName("Отсутствие даты заявки вызывает ошибку")
    void testValidateNullApplicationDate() {
        application.setParameters(1000000.0, 24, 15.0, "Аннуитетные платежи", null);
        assertFalse(application.validate(), "Отсутствие даты заявки недопустимо");
    }

    // ================== ТЕСТЫ ГРАФИКА ПЛАТЕЖЕЙ ==================

    @Test
    @DisplayName("Аннуитетный график рассчитан корректно")
    void testCalculateScheduleAnnuitet() {
        PaymentSchedule schedule = application.calculateSchedule();
        List<Payment> payments = schedule.getPayments();

        assertNotNull(schedule);
        assertEquals(1000000.0, schedule.getLoanAmount());
        assertEquals(24, schedule.getTermMonths());
        assertEquals(24, payments.size(), "Количество платежей должно совпадать со сроком");

        // При аннуитете все платежи (кроме последнего, из-за округления) одинаковые
        double firstPayment = payments.get(0).getTotalAmount();
        double lastPayment = payments.get(payments.size() - 1).getTotalAmount();
        assertEquals(firstPayment, lastPayment, 1.0, "Платежи при аннуитете должны быть равны");

        // Проверка, что остаток долга в конце равен 0
        assertEquals(0.0, payments.get(payments.size() - 1).getRemainingBalance(), 0.01, "Остаток долга должен быть 0");

        // Проверка, что общая сумма равна сумме всех платежей
        double sumOfPayments = payments.stream().mapToDouble(Payment::getTotalAmount).sum();
        assertEquals(schedule.getTotalAmount(), sumOfPayments, 1.0, "Общая сумма должна совпадать");

        assertTrue(schedule.getTotalAmount() > 1000000.0, "Переплата должна быть больше 0");
    }

    @Test
    @DisplayName("Дифференцированный график рассчитан корректно")
    void testCalculateScheduleDifferentiated() {
        application.setParameters(1000000.0, 24, 15.0, "Дифференцированные платежи", new Date());
        PaymentSchedule schedule = application.calculateSchedule();
        List<Payment> payments = schedule.getPayments();

        assertEquals(24, payments.size());

        // При дифференцированном платеже сумма первого платежа больше последнего
        double firstPayment = payments.get(0).getTotalAmount();
        double lastPayment = payments.get(payments.size() - 1).getTotalAmount();
        assertTrue(firstPayment > lastPayment, "При дифф. платеже сумма к концу срока должна уменьшаться");

        assertEquals(0.0, payments.get(payments.size() - 1).getRemainingBalance(), 0.01);
    }

    @Test
    @DisplayName("Единовременный график с ежемесячными процентами")
    void testCalculateScheduleLumpSumMonthlyInterest() {
        application.setParameters(12000.0, 6, 12.0, "Единовременный (проценты ежемесячно)", new Date());
        PaymentSchedule schedule = application.calculateSchedule();
        List<Payment> payments = schedule.getPayments();

        assertEquals(6, payments.size());

        for (int i = 0; i < 5; i++) {
            assertEquals(0.0, payments.get(i).getPrincipalAmount(), 0.001);
            assertEquals(120.0, payments.get(i).getInterestAmount(), 0.01);
            assertEquals(12000.0, payments.get(i).getRemainingBalance(), 0.01);
        }
        Payment last = payments.get(5);
        assertEquals(12000.0, last.getPrincipalAmount(), 0.01);
        assertEquals(120.0, last.getInterestAmount(), 0.01);
        assertEquals(12120.0, last.getTotalAmount(), 0.01);
        assertEquals(0.0, last.getRemainingBalance(), 0.001);
    }

    @Test
    @DisplayName("Единовременный график с процентами в конце")
    void testCalculateScheduleLumpSumEndInterest() {
        application.setParameters(12000.0, 6, 12.0, "Единовременный (проценты в конце срока)", new Date());
        PaymentSchedule schedule = application.calculateSchedule();
        List<Payment> payments = schedule.getPayments();

        assertEquals(6, payments.size());
        for (int i = 0; i < 5; i++) {
            assertEquals(0.0, payments.get(i).getTotalAmount(), 0.001);
        }
        Payment last = payments.get(5);
        assertEquals(12000.0, last.getPrincipalAmount(), 0.01);
        assertEquals(720.0, last.getInterestAmount(), 0.01);
        assertEquals(0.0, last.getRemainingBalance(), 0.001);
    }

    @Test
    @DisplayName("Нулевая ставка рассчитана корректно")
    void testCalculateScheduleZeroRate() {
        application.setParameters(1000000.0, 10, 0.0, "Аннуитетные платежи", new Date());
        PaymentSchedule schedule = application.calculateSchedule();

        // При нулевой ставке ежемесячный платеж = сумма / срок (1000000 / 10 = 100000)
        assertEquals(100000.0, schedule.getMonthlyPayment(), 0.01, "При нулевой ставке платеж должен быть равен сумме деленной на срок");
        // Общая сумма должна быть равна сумме кредита (без переплаты)
        assertEquals(1000000.0, schedule.getTotalAmount(), 0.01, "Переплата при нулевой ставке должна быть 0");
    }

    @Test
    void testValidateWithZeroTerm() {
        application.setParameters(1000000.0, 0, 15.0, "Аннуитетные платежи", new Date());
        assertFalse(application.validate());
    }

    @Test
    void testValidateWithNullTerm() {
        application.setParameters(1000000.0, null, 15.0, "Аннуитетные платежи", new Date());
        assertFalse(application.validate());
    }

    @Test
    void testValidateWithNegativeTerm() {
        application.setParameters(1000000.0, -5, 15.0, "Аннуитетные платежи", new Date());
        assertFalse(application.validate());
    }

    @Test
    void testValidateWithNullRate() {
        application.setParameters(1000000.0, 24, null, "Аннуитетные платежи", new Date());
        assertFalse(application.validate());
    }

    @Test
    void testValidateWithNegativeRate() {
        application.setParameters(1000000.0, 24, -5.0, "Аннуитетные платежи", new Date());
        assertFalse(application.validate());
    }

    @Test
    void testValidateWithNullAmount() {
        application.setParameters(null, 24, 15.0, "Аннуитетные платежи", new Date());
        assertFalse(application.validate());
    }

    @Test
    void testCalculateScheduleWithNullParameters() {
        LoanApplication app = new LoanApplication();
        PaymentSchedule schedule = app.calculateSchedule();
        assertNotNull(schedule);
        assertTrue(schedule.getPayments().isEmpty());
    }

    @Test
    void testCalculatePDNWithAllNulls() {
        LoanApplication app = new LoanApplication();
        DebtBurden pdn = app.calculatePDN();
        assertEquals(0.0, pdn.getValue(), 0.01);
    }

    @Test
    void testCalculateScoringWithAllNulls() {
        LoanApplication app = new LoanApplication();
        ScoringResult result = app.calculateScoring();
        assertTrue(result.isIncompleteData());
        assertEquals(ScoringModel.RISK_HIGH, result.getRiskCategory());
    }
}