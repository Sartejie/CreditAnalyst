package org.credit.db;

import org.credit.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Database - База данных")
class DatabaseTest {

    private String dbUrl;

    @BeforeEach
    void setUp(@TempDir Path tempDir) {
        dbUrl = "jdbc:sqlite:" + tempDir.resolve("test_credit.db").toAbsolutePath();
    }

    @Test
    @DisplayName("Аутентификация специалиста")
    void testAuthenticateSpecialist() {
        try (Database db = new Database(dbUrl)) {
            User user = db.authenticate("analyst", "analyst123");
            assertNotNull(user);
            assertTrue(user.isAuthenticated());
            assertEquals("analyst", user.getLogin());
            assertEquals(CreditSpecialist.ROLE, user.getRole());
        }
    }

    @Test
    @DisplayName("Аутентификация клиента")
    void testAuthenticateClient() {
        try (Database db = new Database(dbUrl)) {
            User user = db.authenticate("client", "client123");
            assertNotNull(user);
            assertTrue(user.isAuthenticated());
            assertEquals("client", user.getLogin());
            assertEquals(Client.ROLE, user.getRole());
        }
    }

    @Test
    @DisplayName("Неавторизованный доступ")
    void testAuthenticateInvalidCredentials() {
        try (Database db = new Database(dbUrl)) {
            assertNull(db.authenticate("invalid", "wrong"));
            assertNull(db.authenticate(null, null));
        }
    }

    @Test
    @DisplayName("Сохранение и загрузка заёмщика")
    void testSaveAndLoadBorrower() {
        try (Database db = new Database(dbUrl)) {
            Borrower borrower = new Borrower();
            borrower.setFullName("Иванов Иван Иванович");
            borrower.setIdNumber("1234567890");
            borrower.setBirthDate(new Date());
            borrower.setCitizenship("РФ");
            borrower.setAddress("Москва");
            borrower.setMonthlyIncome(50000.0);
            borrower.setClientLogin("client123");

            long id = db.saveBorrower(borrower);
            assertTrue(id > 0);

            Borrower loaded = db.getBorrowerById(id);
            assertNotNull(loaded);
            assertEquals("Иванов Иван Иванович", loaded.getFullName());
        }
    }

    @Test
    @DisplayName("Загрузка всех кредитов")
    void testGetAllLoans() {
        try (Database db = new Database(dbUrl)) {
            List<ActiveLoan> loans = db.getAllLoans();
            assertNotNull(loans);
        }
    }

    @Test
    @DisplayName("Загрузка кредитов клиента")
    void testGetLoansByClient() {
        try (Database db = new Database(dbUrl)) {
            List<ActiveLoan> loans = db.getLoansByClient("client");
            assertNotNull(loans);
        }
    }

    @Test
    @DisplayName("Сохранение и загрузка правил скоринга")
    void testSaveAndLoadScoringRules() {
        try (Database db = new Database(dbUrl)) {
            Map<String, Double> rules = Map.of("base_score", 850.0, "low_risk_threshold", 700.0);
            db.saveScoringRules(rules);

            Map<String, Double> loaded = db.loadScoringRules();
            assertNotNull(loaded);
            assertEquals(850.0, loaded.get("base_score"), 0.01);
        }
    }
}
