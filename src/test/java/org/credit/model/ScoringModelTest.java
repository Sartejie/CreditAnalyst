package org.credit.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScoringModelTest {

    private ScoringModel scoringModel;
    private final Double testIncome = 100_000.0;

    @BeforeEach
    void setUp() {
        scoringModel = new ScoringModel();
    }

    private Form2501 createValidHistory(CreditDeal... deals) {
        Form2501 history = new Form2501();
        ArrayList<CreditDeal> dealList = new ArrayList<>();
        if (deals != null) {
            Collections.addAll(dealList, deals);
        }
        if (dealList.isEmpty()) {
            CreditDeal safeDeal = new CreditDeal();
            safeDeal.setContractNumber("12345");
            safeDeal.setAmount(10000.0);
            safeDeal.setRiskGroup("low");
            dealList.add(safeDeal);
        }
        history.setCreditDeals(dealList);
        return history;
    }

    private LoanApplication createLoan(Double amount) {
        LoanApplication loan = new LoanApplication();
        loan.setParameters(amount, 12, 15.0, "ANNUITY", new java.util.Date());
        return loan;
    }

    private DebtBurden createPdn(Double value) {
        return new DebtBurden() {
            @Override
            public Double getValue() {
                return value;
            }
        };
    }

    @Test
    @DisplayName("Идеальный заемщик получает максимальный балл")
    void testEvaluate_PerfectApplicant_ReturnsHighScoreLowRisk() {
        Form2501 history = createValidHistory();
        LoanApplication loan = createLoan(1_000_000.0);
        DebtBurden pdn = createPdn(20.0);

        ScoringResult result = scoringModel.evaluate(history, loan, pdn, testIncome);

        assertAll(
                () -> assertEquals(850, result.getScore(), "Балл должен быть максимальным"),
                () -> assertEquals("Низкий риск (Low Risk)", result.getRiskCategory())
        );
    }

    @Test
    @DisplayName("Высокий ПДН (выше 50%) снижает балл на 150")
    void testEvaluate_HighPdn_ReducesScore() {
        Form2501 history = createValidHistory();
        LoanApplication loan = createLoan(1_000_000.0);
        DebtBurden pdn = createPdn(60.0);

        ScoringResult result = scoringModel.evaluate(history, loan, pdn, testIncome);

        assertEquals(700, result.getScore());
    }

    @Test
    @DisplayName("Критический ПДН (выше 70%) снижает балл на 300")
    void testEvaluate_CriticalPdn_ReducesScoreAndChangesRisk() {
        Form2501 history = createValidHistory();
        LoanApplication loan = createLoan(1_000_000.0);
        DebtBurden pdn = createPdn(80.0);

        ScoringResult result = scoringModel.evaluate(history, loan, pdn, testIncome);

        assertAll(
                () -> assertEquals(550, result.getScore()),
                () -> assertEquals("Средний риск (Medium Risk)", result.getRiskCategory())
        );
    }

    @Test
    @DisplayName("Отсутствие или невалидность истории снижает балл на 100")
    void testEvaluate_InvalidHistory_ReducesScore() {
        LoanApplication loan = createLoan(1_000_000.0);
        DebtBurden pdn = createPdn(20.0);
        Form2501 emptyHistory = new Form2501();

        ScoringResult result = scoringModel.evaluate(emptyHistory, loan, pdn, testIncome);

        assertEquals(750, result.getScore());
    }

    @Test
    @DisplayName("Плохая группа риска в старом кредите снижает балл на 150")
    void testEvaluate_BadCreditHistoryRiskGroup_ReducesScore() {
        CreditDeal badDeal = new CreditDeal();
        badDeal.setContractNumber("BAD-001");
        badDeal.setAmount(50_000.0);
        badDeal.setRiskGroup("high");

        Form2501 history = createValidHistory(badDeal);
        LoanApplication loan = createLoan(1_000_000.0);
        DebtBurden pdn = createPdn(20.0);

        ScoringResult result = scoringModel.evaluate(history, loan, pdn, testIncome);

        assertEquals(700, result.getScore());
    }

    @Test
    @DisplayName("Превышение старого долга над годовым доходом снижает балл на 100")
    void testEvaluate_ExistingDebtExceedsAnnualIncome_ReducesScore() {
        CreditDeal bigDebt = new CreditDeal();
        bigDebt.setContractNumber("BIG-002");
        bigDebt.setAmount(1_500_000.0);
        bigDebt.setRiskGroup("low");

        Form2501 history = createValidHistory(bigDebt);
        LoanApplication loan = createLoan(1_000_000.0);
        DebtBurden pdn = createPdn(20.0);

        ScoringResult result = scoringModel.evaluate(history, loan, pdn, testIncome);

        assertEquals(750, result.getScore());
    }

    @Test
    @DisplayName("Сумма кредита свыше 5 млн снижает балл на 150")
    void testEvaluate_LoanAmountExceedsLimit_ReducesScore() {
        Form2501 history = createValidHistory();
        LoanApplication loan = createLoan(6_000_000.0);
        DebtBurden pdn = createPdn(20.0);

        ScoringResult result = scoringModel.evaluate(history, loan, pdn, testIncome);

        assertEquals(600, result.getScore());
        assertEquals("Средний риск (Medium Risk)", result.getRiskCategory());
    }

    @Test
    @DisplayName("Соотношение кредита к доходу (DTI) > 10 снижает балл на 100")
    void testEvaluate_HighDebtToIncomeRatio_ReducesScore() {
        Form2501 history = createValidHistory();
        LoanApplication loan = createLoan(1_500_000.0);
        DebtBurden pdn = createPdn(20.0);

        ScoringResult result = scoringModel.evaluate(history, loan, pdn, testIncome);

        assertEquals(750, result.getScore());
    }

    @Test
    @DisplayName("Худший сценарий: накопление штрафов упирается в минимум 300 баллов")
    void testEvaluate_WorstCaseScenario_ScoreFloorsAt300() {
        CreditDeal badDeal = new CreditDeal();
        badDeal.setContractNumber("BAD-003");
        badDeal.setAmount(2_000_000.0);
        badDeal.setRiskGroup("5");

        Form2501 history = createValidHistory(badDeal);
        LoanApplication loan = createLoan(7_000_000.0);
        DebtBurden pdn = createPdn(90.0);

        ScoringResult result = scoringModel.evaluate(history, loan, pdn, testIncome);

        assertAll(
                () -> assertEquals(300, result.getScore(), "Балл не должен опускаться ниже 300"),
                () -> assertEquals("Высокий риск (High Risk)", result.getRiskCategory())
        );
    }

    @Test
    @DisplayName("Null вместо истории кредитов снижает балл на 100")
    void testEvaluate_NullHistory_ReducesScore() {
        LoanApplication loan = createLoan(1_000_000.0);
        DebtBurden pdn = createPdn(20.0);

        ScoringResult result = scoringModel.evaluate(null, loan, pdn, testIncome);

        assertEquals(750, result.getScore());
    }

    @Test
    @DisplayName("Высокая ставка снижает балл")
    void testEvaluate_HighRate_ReducesScore() {
        Form2501 history = createValidHistory();
        LoanApplication loan = createLoan(1_000_000.0);
        loan.setRate(30.0);
        DebtBurden pdn = createPdn(20.0);

        ScoringResult result = scoringModel.evaluate(history, loan, pdn, testIncome);

        // Балл должен быть ниже максимума
        assertTrue(result.getScore() < 850);
    }

    @Test
    @DisplayName("Длительный срок снижает балл")
    void testEvaluate_LongTerm_ReducesScore() {
        Form2501 history = createValidHistory();
        LoanApplication loan = createLoan(1_000_000.0);
        loan.setTerm(72);
        DebtBurden pdn = createPdn(20.0);

        ScoringResult result = scoringModel.evaluate(history, loan, pdn, testIncome);

        assertTrue(result.getScore() < 850);
    }

    @Test
    @DisplayName("Отсутствие дохода помечается как неполные данные")
    void testEvaluate_NoIncome_MarksIncompleteData() {
        Form2501 history = createValidHistory();
        LoanApplication loan = createLoan(1_000_000.0);
        DebtBurden pdn = createPdn(20.0);

        ScoringResult result = scoringModel.evaluate(history, loan, pdn, null);

        assertTrue(result.isIncompleteData());
        assertEquals(ScoringModel.RISK_HIGH, result.getRiskCategory());
    }

    @Test
    @DisplayName("Отсутствие заявки помечается как неполные данные")
    void testEvaluate_NoLoan_MarksIncompleteData() {
        Form2501 history = createValidHistory();
        DebtBurden pdn = createPdn(20.0);

        ScoringResult result = scoringModel.evaluate(history, null, pdn, testIncome);

        assertTrue(result.isIncompleteData());
    }

    @Test
    @DisplayName("Отсутствие ПДН помечается как неполные данные")
    void testEvaluate_NoPdn_MarksIncompleteData() {
        Form2501 history = createValidHistory();
        LoanApplication loan = createLoan(1_000_000.0);

        ScoringResult result = scoringModel.evaluate(history, loan, null, testIncome);

        assertTrue(result.isIncompleteData());
    }

    @Test
    @DisplayName("Большое количество сделок снижает балл")
    void testEvaluate_ManyDeals_ReducesScore() {
        CreditDeal deal1 = new CreditDeal();
        deal1.setContractNumber("D1");
        deal1.setAmount(1000.0);
        deal1.setRiskGroup("low");

        CreditDeal deal2 = new CreditDeal();
        deal2.setContractNumber("D2");
        deal2.setAmount(1000.0);
        deal2.setRiskGroup("low");

        CreditDeal deal3 = new CreditDeal();
        deal3.setContractNumber("D3");
        deal3.setAmount(1000.0);
        deal3.setRiskGroup("low");

        CreditDeal deal4 = new CreditDeal();
        deal4.setContractNumber("D4");
        deal4.setAmount(1000.0);
        deal4.setRiskGroup("low");

        Form2501 history = createValidHistory(deal1, deal2, deal3, deal4);
        LoanApplication loan = createLoan(1_000_000.0);
        DebtBurden pdn = createPdn(20.0);

        ScoringResult result = scoringModel.evaluate(history, loan, pdn, testIncome);

        assertTrue(result.getScore() < 850);
    }
}
