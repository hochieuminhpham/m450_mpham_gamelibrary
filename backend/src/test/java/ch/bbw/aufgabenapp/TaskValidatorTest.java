package ch.bbw.aufgabenapp;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

public class TaskValidatorTest {

    private final TaskValidator validator = new TaskValidator();

    @ParameterizedTest(name = "Titel mit {0} Zeichen erwartet {1}")
    @CsvSource({
            "0, false",
            "1, true",
            "50, true",
            "100, true",
            "101, false"
    })
    void title_boundaries(int length, boolean expected) {
        String title = "a".repeat(length);
        Assertions.assertEquals(expected, validator.isTitleValid(title));
    }

    @Test
    void title_null_isInvalid() {
        Assertions.assertEquals(false, validator.isTitleValid(null));
    }

    @Test
    void title_onlySpaces_isInvalid() {
        Assertions.assertEquals(false, validator.isTitleValid("   "));
    }


    @ParameterizedTest(name = "Priorität {0} erwartet {1}")
    @CsvSource({
            "0, false",
            "1, true",  
            "3, true",
            "5, true",
            "6, false"
    })
    void priority_boundaries(int priority, boolean expected) {
        Assertions.assertEquals(expected, validator.isPriorityValid(priority));
    }


    @ParameterizedTest(name = "Datum Offset {0} Tage erwartet {1}")
    @CsvSource({
            "-1, false", // gestern
            "0, true",   // heute
            "1, true"
    })
    void dueDate_boundaries(int daysOffset, boolean expected) {
        LocalDate today = LocalDate.of(2026, 10, 20);
        LocalDate dueDate = today.plusDays(daysOffset);
        Assertions.assertEquals(expected, validator.isDueDateValid(dueDate, today));
    }

    @Test
    void dueDate_null_isInvalid() {
        LocalDate today = LocalDate.of(2026, 10, 20);
        Assertions.assertEquals(false, validator.isDueDateValid(null, today));
    }
}
