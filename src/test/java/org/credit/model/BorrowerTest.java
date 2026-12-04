package org.credit.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Borrower - Заёмщик")
class BorrowerTest {

    private Borrower borrower;

    @BeforeEach
    void setUp() {
        borrower = new Borrower();
        borrower.setFullName("Иванов Иван Иванович");
        borrower.setCitizenship("РБ");
        borrower.setIdNumber("1234 567890");
        borrower.setBirthDate(new Date());
        borrower.setDocument("Паспорт");
        borrower.setAddress("г. Москва, ул. Пушкина, д. 1");
        borrower.setMonthlyIncome(55000.0);
    }

    @Test
    @DisplayName("Валидный заёмщик проходит проверку")
    void testValidateSuccess() {
        assertTrue(borrower.validate(), "Валидный заёмщик должен проходить проверку");
    }

    @Test
    @DisplayName("Отсутствие ФИО вызывает ошибку валидации")
    void testValidateNullFullName() {
        borrower.setFullName(null);
        assertFalse(borrower.validate());
        List<ValidationError> errors = borrower.validateDetailed();
        assertTrue(errors.stream().anyMatch(e -> e.getField().contains("ФИО")));
    }

    @Test
    @DisplayName("Отсутствие идентификационного номера вызывает ошибку")
    void testValidateNullIdNumber() {
        borrower.setIdNumber(null);
        assertFalse(borrower.validate());
        List<ValidationError> errors = borrower.validateDetailed();
        assertTrue(errors.stream().anyMatch(e -> e.getField().contains("Идентификационный номер")));
    }

    @Test
    @DisplayName("Отсутствие даты рождения вызывает ошибку")
    void testValidateNullBirthDate() {
        borrower.setBirthDate(null);
        assertFalse(borrower.validate());
        List<ValidationError> errors = borrower.validateDetailed();
        assertTrue(errors.stream().anyMatch(e -> e.getField().contains("Дата рождения")));
    }

    @Test
    @DisplayName("Дата рождения в будущем вызывает ошибку")
    void testValidateFutureBirthDate() throws Exception {
        Date future = new Date(System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000);
        borrower.setBirthDate(future);
        assertFalse(borrower.validate());
        List<ValidationError> errors = borrower.validateDetailed();
        assertTrue(errors.stream().anyMatch(e -> e.getField().contains("Дата рождения") && e.getMessage().contains("будущем")));
    }

    @Test
    @DisplayName("Отсутствие дохода вызывает ошибку")
    void testValidateNullIncome() {
        borrower.setMonthlyIncome(null);
        assertFalse(borrower.validate());
        List<ValidationError> errors = borrower.validateDetailed();
        assertTrue(errors.stream().anyMatch(e -> e.getField().contains("Среднемесячный доход")));
    }

    @Test
    @DisplayName("Отрицательный доход недопустим")
    void testValidateNegativeIncome() {
        borrower.setMonthlyIncome(-100.0);
        assertFalse(borrower.validate());
        List<ValidationError> errors = borrower.validateDetailed();
        assertTrue(errors.stream().anyMatch(e -> e.getMessage().contains("отрицательным")));
    }

    @Test
    @DisplayName("Разбор ФИО в структурированные поля")
    void testParseFullName() {
        borrower.setFullName("Петров Пётр Петрович");
        assertEquals("Петров", borrower.getLastName());
        assertEquals("Пётр", borrower.getFirstName());
        assertEquals("Петрович", borrower.getMiddleName());
        assertEquals("Петров Пётр Петрович", borrower.getFullName());
    }

    @Test
    @DisplayName("Установка отдельных полей ФИО перестраивает имя")
    void testSetIndividualNameParts() {
        borrower.setLastName("Сидоров");
        borrower.setFirstName("Иван");
        borrower.setMiddleName("Сидорович");
        assertEquals("Сидоров Иван Сидорович", borrower.getFullName());
    }

    @Test
    @DisplayName("Пустое ФИО обрабатывается корректно")
    void testEmptyFullName() {
        borrower.setFullName("");
        assertEquals("", borrower.getFullName());
        assertNull(borrower.getLastName());
        assertNull(borrower.getFirstName());
        assertNull(borrower.getMiddleName());
    }

    @Test
    @DisplayName("Разбор документа в структурированные поля")
    void testParseDocument() {
        borrower.setDocumentType("Паспорт");
        borrower.setDocumentSeriesNumber("1234 567890");
        Date issueDate = new Date();
        borrower.setDocumentIssueDate(issueDate);
        assertNotNull(borrower.getDocument());
        assertTrue(borrower.getDocument().contains("Паспорт"));
        assertTrue(borrower.getDocument().contains("выд."));
    }

    @Test
    @DisplayName("Установка плоского документа заполняет тип")
    void testSetFlatDocument() {
        borrower.setDocument("Паспорт РБ 1234 567890");
        assertEquals("Паспорт РБ 1234 567890", borrower.getDocument());
        assertEquals("Паспорт", borrower.getDocumentType());
    }

    @Test
    @DisplayName("Сбор адреса из частей (через rebuildAddress)")
    void testBuildAddress() {
        borrower.setCountry("РБ");
        borrower.setRegion("Минская обл");
        borrower.setLocality("Минск");
        assertEquals("РБ, Минская обл, Минск" ,borrower.getAddress());
    }

    @Test
    @DisplayName("Установка адреса")
    void testSetAddress() {
        borrower.setAddress("РБ, Минская обл, Минск");
        assertEquals("РБ, Минская обл, Минск" ,borrower.getAddress());
    }

    @Test
    @DisplayName("Метод getIncome возвращает месячный доход")
    void testGetIncome() {
        assertEquals(55000.0, borrower.getIncome());
        assertEquals(55000.0, borrower.getMonthlyIncome());
    }

    @Test
    @DisplayName("Методы getId и setId работают корректно")
    void testIdAccessor() {
        assertEquals(0, borrower.getId());
        borrower.setId(123L);
        assertEquals(123L, borrower.getId());
    }

    @Test
    @DisplayName("Методы clientLogin работают корректно")
    void testClientLoginAccessor() {
        assertNull(borrower.getClientLogin());
        borrower.setClientLogin("client123");
        assertEquals("client123", borrower.getClientLogin());
    }

    @Test
    void testValidateEmptyCitizenship() {
        borrower.setCitizenship("");
        assertTrue(borrower.validate());
    }

    @Test
    void testValidateNullCitizenship() {
        borrower.setCitizenship(null);
        assertTrue(borrower.validate());
    }
}
