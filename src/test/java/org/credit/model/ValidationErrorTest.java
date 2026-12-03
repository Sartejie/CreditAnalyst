package org.credit.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ValidationError - Ошибка валидации")
class ValidationErrorTest {

    @Test
    void testConstructor() {
        ValidationError e = new ValidationError("Секция", "Поле", "Сообщение");
        assertEquals("Секция", e.getSection());
        assertEquals("Поле", e.getField());
        assertEquals("Сообщение", e.getMessage());
    }

    @Test
    void testToString() {
        ValidationError e = new ValidationError("Секция", "Поле", "Сообщение");
        String s = e.toString();
        assertTrue(s.contains("Секция"));
        assertTrue(s.contains("Поле"));
    }
}
